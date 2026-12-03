package elgatopro300.irlcal.core.light.shadow;

import elgatopro300.irlcal.core.light.LightRegistry;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;

import java.util.Collections;
import java.util.List;

/**
 * Spotlight shadow bake pass: priority-ordered tier acquisition, uncached/pure-static/overlay
 * depth rendering, partial-tile scissor/copy/refilter, and batched pyramid + EVSM flush.
 */
final class SpotShadowBakePass
{
    private static final boolean NO_PARTIAL = Boolean.getBoolean("irlite.noPartialFilter");
    private static final boolean PARTIAL_FULL_FILTERS = Boolean.getBoolean("irlite.partialFullFilters");
    private static final boolean DYNRECT_DEBUG = Boolean.getBoolean("irlite.dynRectDebug");

    static void bakeAll(
        ClientWorld world,
        int lightCount,
        boolean cache,
        double camX,
        double camY,
        double camZ,
        boolean haveFwd,
        double fwdX,
        double fwdY,
        double fwdZ,
        float tickDelta
    )
    {
        ShadowBakerProfiler.probeSection("bake-spot");

        int spotRank = 0;
        int behindSpots = 0;

        for (int k = 0; k < lightCount; k++)
        {
            int i = LightRegistry.orderedIndex(k);

            if (LightRegistry.getType(i) != 1)
            {
                continue;
            }

            float lx = LightRegistry.getX(i);
            float ly = LightRegistry.getY(i);
            float lz = LightRegistry.getZ(i);
            double lxD = LightRegistry.getXd(i);
            double lyD = LightRegistry.getYd(i);
            double lzD = LightRegistry.getZd(i);
            float range = LightRegistry.getRange(i);

            if (range < 1e-3F)
            {
                continue;
            }

            boolean behind = haveFwd && (lx - camX) * fwdX + (ly - camY) * fwdY + (lz - camZ) * fwdZ < -range;
            boolean castsShadows = LightRegistry.getShadows(i);
            long id = LightRegistry.getId(i);

            float dx = LightRegistry.getDirX(i);
            float dy = LightRegistry.getDirY(i);
            float dz = LightRegistry.getDirZ(i);
            float cosOuter = LightRegistry.getCosOuter(i);
            float coneTheta = (float) Math.acos(MathHelper.clamp(cosOuter, -1F, 1F));
            float dlen = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            boolean cone = dlen > 1e-4F;
            float ndx = cone ? dx / dlen : 0F;
            float ndy = cone ? dy / dlen : 0F;
            float ndz = cone ? dz / dlen : 0F;

            if (ShadowClipTelemetry.ENABLED)
            {
                ShadowClipTelemetry.beginScan(id, true);
            }

            int entInRange = castsShadows ? ShadowCasterCollector.scanInRange(lx, ly, lz, range, ndx, ndy, ndz, coneTheta, cone) : 0;
            List<BlockShadowEntry> blocks = castsShadows && (!behind || entInRange == 0)
                ? ShadowCasterCollector.collectBlocks(id, world, lx, ly, lz, range) : Collections.emptyList();

            if (entInRange == 0 && blocks.isEmpty())
            {
                continue;
            }

            int rank = spotRank++;
            int prevTile = ShadowTilePool.ownedPrevTile(ShadowTilePool.spotTileOwner, id);
            int lastTier = prevTile >= 0 ? ShadowTilePool.tierForIndex(prevTile, ShadowTilePool.SPOT_TIER_END) : ShadowTilePool.TIER_NONE;
            int desired = ShadowTilePool.desiredTier(rank, lastTier, ShadowTilePool.SPOT_TIER_END);
            boolean pastPool = ShadowTilePool.tierForIndex(rank, ShadowTilePool.SPOT_TIER_END) == ShadowTilePool.TIER_NONE;

            if (pastPool && desired != ShadowTilePool.TIER_NONE)
            {
                int held = (ShadowTilePool.contentionHold.containsKey(id) ? ShadowTilePool.contentionHold.get(id) : 0) + 1;

                if (held <= ShadowTilePool.holdCap(id))
                {
                    ShadowTilePool.contentionHold.put(id, held);
                }
                else
                {
                    desired = ShadowTilePool.TIER_NONE;
                }
            }

            if (behind)
            {
                behindSpots++;

                if (prevTile >= 0 && desired != ShadowTilePool.TIER_NONE && desired <= lastTier)
                {
                    ShadowTilePool.spotTileActive[prevTile] = ShadowTilePool.frameIndex;
                }

                continue;
            }

            int myTile = acquireSpotTile(i, id, prevTile, desired, pastPool);

            if (myTile < 0)
            {
                continue;
            }

            long sig = ShadowCasterCollector.lightGeomSig(lx, ly, lz, dx, dy, dz, range, cosOuter, castsShadows) + ShadowCasterCollector.staticOccSigScratch;
            sig ^= ShadowCasterCollector.staticInRangeScratch * ShadowCasterCollector.STATIC_COUNT_MIX;
            boolean dyn = ShadowCasterCollector.dynamicInRangeScratch;
            boolean hasStatic = ShadowCasterCollector.staticInRangeScratch > 0 || !blocks.isEmpty();
            float outerDeg = (float) Math.toDegrees(coneTheta * 2D);

            LightRegistry.setShadowTile(i, myTile);

            if (!cache)
            {
                bakeUncached(id, myTile, prevTile, sig, blocks, dyn, entInRange, lxD, lyD, lzD, dx, dy, dz, range, outerDeg, tickDelta);
                continue;
            }

            if (!dyn && !ShadowTilePool.wasDynamic.contains(id))
            {
                bakePureStatic(i, id, myTile, prevTile, sig, blocks, lxD, lyD, lzD, dx, dy, dz, range, outerDeg, tickDelta);
                continue;
            }

            bakeOverlay(id, myTile, prevTile, sig, blocks, dyn, hasStatic, lx, ly, lz, lxD, lyD, lzD, dx, dy, dz, ndx, ndy, ndz, cone, range, outerDeg, tickDelta);
        }

        ShadowBakerProfiler.probeSection("bake-spot-pyr");
        SpotShadowPyramid.flushDirty();
        ShadowBakerProfiler.probeSection("bake-spot-evsm");
        SpotShadowEvsm.flushDirty();
        ShadowBakerProfiler.recordSpotDemand(spotRank, behindSpots);
    }

    private static int acquireSpotTile(int lightIdx, long id, int prevTile, int desired, boolean pastPool)
    {
        if (desired == ShadowTilePool.TIER_NONE)
        {
            return ShadowTilePool.acquireSpareTile(ShadowTilePool.spotTileOwner, ShadowTilePool.spotTileActive, id, ShadowTilePool.SPOT_TIER_END, ShadowTilePool.SPOT_TIER_END);
        }

        int myTile = ShadowTilePool.acquireTileTiered(ShadowTilePool.spotTileOwner, ShadowTilePool.spotTileActive, id, desired, ShadowTilePool.SPOT_TIER_END, ShadowTilePool.SPOT_TIER_END);

        if (myTile < 0)
        {
            if (prevTile >= 0)
            {
                int held = (ShadowTilePool.contentionHold.containsKey(id) ? ShadowTilePool.contentionHold.get(id) : 0) + 1;

                if (held <= ShadowTilePool.holdCap(id))
                {
                    ShadowTilePool.contentionHold.put(id, held);
                    LightRegistry.setShadowTile(lightIdx, prevTile);
                    ShadowTilePool.spotTileActive[prevTile] = ShadowTilePool.frameIndex;
                }
            }

            return -1;
        }

        if (!pastPool)
        {
            ShadowTilePool.contentionHold.remove(id);
        }

        return myTile;
    }

    private static void bakeUncached(
        long id,
        int myTile,
        int prevTile,
        long sig,
        List<BlockShadowEntry> blocks,
        boolean dyn,
        int entInRange,
        double lxD,
        double lyD,
        double lzD,
        float dx,
        float dy,
        float dz,
        float range,
        float outerDeg,
        float tickDelta
    )
    {
        ShadowBakerProfiler.incSpotBakes();
        ShadowBakerProfiler.probeCount(ShadowBakerProfiler.SPOT_BAKE_KEY[ShadowTilePool.tierForIndex(myTile, ShadowTilePool.SPOT_TIER_END)], 1);
        ShadowRenderer.beginSpot(myTile, lxD, lyD, lzD, dx, dy, dz, range, outerDeg, false, true);

        if (entInRange > 0)
        {
            ShadowCasterCollector.renderInRangeCone(ShadowCasterCollector.CASTERS_ALL, tickDelta);
        }

        if (!blocks.isEmpty())
        {
            ShadowRenderer.renderBlocksDepth(id, blocks);
        }

        ShadowRenderer.endPass();
        SpotShadowPyramid.markDirty(myTile);
        SpotShadowEvsm.markDirty(myTile, range);
        ShadowTilePool.lastDynRect.remove(id);
        ShadowTilePool.rememberLive(id, sig, myTile, blocks, dyn);
        ShadowTilePool.releaseOldTile(ShadowTilePool.spotTileOwner, id, myTile);
    }

    private static void bakePureStatic(
        int lightIdx,
        long id,
        int myTile,
        int prevTile,
        long sig,
        List<BlockShadowEntry> blocks,
        double lxD,
        double lyD,
        double lzD,
        float dx,
        float dy,
        float dz,
        float range,
        float outerDeg,
        float tickDelta
    )
    {
        boolean dirty = !ShadowTilePool.lastTile.containsKey(id)
            || ShadowTilePool.lastSig.get(id) != sig
            || ShadowTilePool.lastBlocks.get(id) != blocks
            || ShadowTilePool.lastTile.get(id) != myTile;

        if (!dirty)
        {
            ShadowTilePool.rememberLive(id, sig, myTile, blocks, false);
            return;
        }

        boolean mustBake = !ShadowTilePool.lastTile.containsKey(id) || ShadowTilePool.lastTile.get(id) != myTile;

        if (ShadowTilePool.allowStaticBake(mustBake ? ShadowTilePool.BAKE_MANDATORY : ShadowTilePool.BAKE_DEFERRABLE))
        {
            ShadowBakerProfiler.incSpotBakes();
            ShadowBakerProfiler.probeCount(ShadowBakerProfiler.SPOT_BAKE_KEY[ShadowTilePool.tierForIndex(myTile, ShadowTilePool.SPOT_TIER_END)], 1);
            ShadowRenderer.beginSpot(myTile, lxD, lyD, lzD, dx, dy, dz, range, outerDeg, false, true);

            if (ShadowCasterCollector.staticInRangeScratch > 0)
            {
                ShadowCasterCollector.renderInRangeCone(ShadowCasterCollector.CASTERS_STATIC, tickDelta);
            }

            if (!blocks.isEmpty())
            {
                ShadowRenderer.renderBlocksDepth(id, blocks);
            }

            ShadowRenderer.endPass();
            SpotShadowPyramid.markDirty(myTile);
            SpotShadowEvsm.markDirty(myTile, range);
            ShadowTilePool.rememberLive(id, sig, myTile, blocks, false);
            ShadowTilePool.releaseOldTile(ShadowTilePool.spotTileOwner, id, myTile);
        }
        else if (mustBake)
        {
            if (prevTile >= 0 && prevTile != myTile)
            {
                LightRegistry.setShadowTile(lightIdx, prevTile);
                ShadowTilePool.spotTileActive[prevTile] = ShadowTilePool.frameIndex;
                ShadowTilePool.spotTileOwner[myTile] = ShadowTilePool.NO_OWNER;
            }
            else
            {
                LightRegistry.setShadowPending(lightIdx);
            }
        }
    }

    private static void bakeOverlay(
        long id,
        int myTile,
        int prevTile,
        long sig,
        List<BlockShadowEntry> blocks,
        boolean dyn,
        boolean hasStatic,
        float lx,
        float ly,
        float lz,
        double lxD,
        double lyD,
        double lzD,
        float dx,
        float dy,
        float dz,
        float ndx,
        float ndy,
        float ndz,
        boolean cone,
        float range,
        float outerDeg,
        float tickDelta
    )
    {
        long overlayPolicy = ShadowCasterCollector.overlayPolicy(lxD, lyD, lzD);

        if (dyn && !ShadowTilePool.NO_OVERLAY_REUSE && SpotShadowPyramid.readyForReuse() && SpotShadowEvsm.readyForReuse()
            && ShadowTilePool.staticBaseCurrent(id, sig, myTile, blocks, hasStatic)
            && ShadowTilePool.spotOverlays.reusable(id, myTile, sig, blocks, overlayPolicy, ShadowCasterCollector.overlayMembers))
        {
            ShadowBakerProfiler.probeCount("sp.reuse", 1);
            return;
        }

        long overlayFailures = ShadowRenderer.casterFailures();
        long filterRect = ShadowRect.FULL;

        if (hasStatic)
        {
            filterRect = bakeOverlayWithStatic(id, myTile, sig, blocks, dyn, lx, ly, lz, lxD, lyD, lzD, dx, dy, dz, ndx, ndy, ndz, cone, range, outerDeg, tickDelta);
        }
        else
        {
            if (dyn)
            {
                ShadowBakerProfiler.incSpotOverlays();
                ShadowBakerProfiler.probeCount("sp.dyn", 1);
            }

            ShadowBakerProfiler.probeCount("sp.clear", 1);
            ShadowRenderer.beginSpot(myTile, lxD, lyD, lzD, dx, dy, dz, range, outerDeg, false, true);

            if (dyn)
            {
                ShadowCasterCollector.renderInRangeCone(ShadowCasterCollector.CASTERS_DYNAMIC, tickDelta);
            }

            ShadowRenderer.endPass();
            ShadowTilePool.lastDynRect.remove(id);
            ShadowTilePool.releaseOldTile(ShadowTilePool.spotTileOwner, id, myTile);
        }

        ShadowTilePool.spotOverlays.completed(
            id,
            myTile,
            sig,
            blocks,
            overlayPolicy,
            ShadowCasterCollector.overlayMembers,
            dyn && !ShadowTilePool.NO_OVERLAY_REUSE && ShadowRenderer.casterFailures() == overlayFailures
                && ShadowTilePool.staticBaseCurrent(id, sig, myTile, blocks, hasStatic)
        );

        if (filterRect == ShadowRect.FULL)
        {
            SpotShadowPyramid.markDirty(myTile);
            SpotShadowEvsm.markDirty(myTile, range);
        }
        else
        {
            SpotShadowPyramid.markDirtyRect(myTile, filterRect);
            SpotShadowEvsm.markDirtyRect(myTile, filterRect, range);
        }

        if (dyn)
        {
            ShadowTilePool.wasDynamic.add(id);
            ShadowTilePool.lastTile.put(id, myTile);
        }
        else
        {
            ShadowTilePool.rememberLive(id, sig, myTile, blocks, false);
        }
    }

    private static long bakeOverlayWithStatic(
        long id,
        int myTile,
        long sig,
        List<BlockShadowEntry> blocks,
        boolean dyn,
        float lx,
        float ly,
        float lz,
        double lxD,
        double lyD,
        double lzD,
        float dx,
        float dy,
        float dz,
        float ndx,
        float ndy,
        float ndz,
        boolean cone,
        float range,
        float outerDeg,
        float tickDelta
    )
    {
        boolean staticStale = !ShadowTilePool.lastStaticTile.containsKey(id)
            || ShadowTilePool.lastStaticSig.get(id) != sig
            || ShadowTilePool.lastStaticBlocks.get(id) != blocks
            || ShadowTilePool.lastStaticTile.get(id) != myTile;
        boolean staticMustBake = !dyn
            || !ShadowTilePool.lastStaticTile.containsKey(id)
            || ShadowTilePool.lastStaticTile.get(id) != myTile;
        boolean bakedStatic = false;

        if (staticStale && ShadowTilePool.allowStaticBake(staticMustBake ? ShadowTilePool.BAKE_FORCED : ShadowTilePool.BAKE_DEFERRABLE))
        {
            bakedStatic = true;
            ShadowBakerProfiler.incSpotBakes();
            ShadowBakerProfiler.probeCount(ShadowBakerProfiler.SPOT_BAKE_KEY[ShadowTilePool.tierForIndex(myTile, ShadowTilePool.SPOT_TIER_END)], 1);
            ShadowRenderer.beginSpot(myTile, lxD, lyD, lzD, dx, dy, dz, range, outerDeg, true, true);

            if (ShadowCasterCollector.staticInRangeScratch > 0)
            {
                ShadowCasterCollector.renderInRangeCone(ShadowCasterCollector.CASTERS_STATIC, tickDelta);
            }

            if (!blocks.isEmpty())
            {
                ShadowRenderer.renderBlocksDepth(id, blocks);
            }

            ShadowRenderer.endPass();
            ShadowTilePool.lastStaticSig.put(id, sig);
            ShadowTilePool.lastStaticTile.put(id, myTile);
            ShadowTilePool.lastStaticBlocks.put(id, blocks);
            ShadowTilePool.releaseOldTile(ShadowTilePool.spotTileOwner, id, myTile);
        }

        int ts = SpotlightDepthAtlas.tileSizePx(myTile);
        long dynRect = ShadowRect.FULL;

        if (!NO_PARTIAL && ShadowEngine.config().shadowPartialTile() && dyn && !bakedStatic)
        {
            dynRect = ShadowCasterCollector.computeSpotDynRect(lx, ly, lz, lxD, lyD, lzD, ndx, ndy, ndz, cone, range, outerDeg, ts, id);
        }

        long copyRect = (bakedStatic || PARTIAL_FULL_FILTERS) ? ShadowRect.FULL
            : ShadowRect.union(dynRect, ShadowTilePool.lastDynRect.containsKey(id) ? ShadowTilePool.lastDynRect.get(id) : ShadowRect.FULL);

        if (copyRect != ShadowRect.FULL && ShadowRect.coversMost(copyRect, ts, ShadowCasterCollector.COVERS_MOST_NUM, ShadowCasterCollector.COVERS_MOST_DEN))
        {
            copyRect = ShadowRect.FULL;
        }

        ShadowBakerProfiler.probeDetailedSection("bake-spot-copy");

        if (copyRect == ShadowRect.FULL)
        {
            SpotlightDepthAtlas.copyStaticToLive(myTile);
        }
        else
        {
            SpotlightDepthAtlas.copyStaticToLiveRect(
                myTile,
                ShadowRect.x0(copyRect),
                ShadowRect.y0(copyRect),
                ShadowRect.x1(copyRect) - ShadowRect.x0(copyRect),
                ShadowRect.y1(copyRect) - ShadowRect.y0(copyRect)
            );
            ShadowBakerProfiler.probeCount("sp.rect", 1);
        }

        ShadowBakerProfiler.probeCount("sp.copy", 1);
        ShadowBakerProfiler.probeDetailedSection("bake-spot");

        if (dyn)
        {
            ShadowBakerProfiler.incSpotOverlays();
            ShadowBakerProfiler.probeCount("sp.dyn", 1);
            ShadowRenderer.beginSpot(myTile, lxD, lyD, lzD, dx, dy, dz, range, outerDeg, false, false);

            if (dynRect != ShadowRect.FULL)
            {
                ShadowRenderer.restrictScissorSpot(
                    myTile,
                    ShadowRect.x0(dynRect),
                    ShadowRect.y0(dynRect),
                    ShadowRect.x1(dynRect) - ShadowRect.x0(dynRect),
                    ShadowRect.y1(dynRect) - ShadowRect.y0(dynRect)
                );

                if (DYNRECT_DEBUG)
                {
                    ShadowRenderer.debugFillScissoredDepth();
                }
            }

            ShadowCasterCollector.renderInRangeCone(ShadowCasterCollector.CASTERS_DYNAMIC, tickDelta);
            ShadowRenderer.endPass();
            ShadowTilePool.lastDynRect.put(id, dynRect);
        }
        else
        {
            ShadowTilePool.lastDynRect.remove(id);
        }

        return copyRect;
    }

    private SpotShadowBakePass()
    {
    }
}
