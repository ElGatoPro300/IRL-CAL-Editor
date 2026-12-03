package elgatopro300.irlcal.core.light.shadow;

import elgatopro300.irlcal.core.light.LightRegistry;

import net.minecraft.client.world.ClientWorld;

import java.util.Collections;
import java.util.List;

/**
 * Point-light shadow bake pass: priority-ordered 6-face cube block acquisition,
 * uncached/pure-static/overlay rendering with per-face dynamic tracking, and batched pyramid + EVSM flush.
 */
final class PointShadowBakePass
{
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
        ShadowBakerProfiler.probeSection("bake-point");

        int pointRank = 0;
        int behindPoints = 0;

        for (int k = 0; k < lightCount; k++)
        {
            int i = LightRegistry.orderedIndex(k);

            if (LightRegistry.getType(i) != 0)
            {
                continue;
            }

            float lx = LightRegistry.getX(i);
            float ly = LightRegistry.getY(i);
            float lz = LightRegistry.getZ(i);
            double lxD = LightRegistry.getXd(i);
            double lyD = LightRegistry.getYd(i);
            double lzD = LightRegistry.getZd(i);
            float radius = LightRegistry.getRange(i);

            if (radius < 1e-3F)
            {
                continue;
            }

            boolean behind = haveFwd && (lx - camX) * fwdX + (ly - camY) * fwdY + (lz - camZ) * fwdZ < -radius;
            boolean castsShadows = LightRegistry.getShadows(i);
            long id = LightRegistry.getId(i);

            if (ShadowClipTelemetry.ENABLED)
            {
                ShadowClipTelemetry.beginScan(id, false);
            }

            int entInRange = castsShadows ? ShadowCasterCollector.scanInRange(lx, ly, lz, radius, 0F, 0F, 0F, 0F, false) : 0;
            List<BlockShadowEntry> blocks = castsShadows && (!behind || entInRange == 0)
                ? ShadowCasterCollector.collectBlocks(id, world, lx, ly, lz, radius) : Collections.emptyList();

            if (entInRange == 0 && blocks.isEmpty())
            {
                continue;
            }

            int rank = pointRank++;
            int prevTile = ShadowTilePool.ownedPrevTile(ShadowTilePool.pointSlotOwner, id);
            int lastTier = prevTile >= 0 ? ShadowTilePool.tierForIndex(prevTile, ShadowTilePool.POINT_TIER_END) : ShadowTilePool.TIER_NONE;
            int desired = ShadowTilePool.desiredTier(rank, lastTier, ShadowTilePool.POINT_TIER_END);
            boolean pastPool = ShadowTilePool.tierForIndex(rank, ShadowTilePool.POINT_TIER_END) == ShadowTilePool.TIER_NONE;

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
                behindPoints++;

                if (prevTile >= 0 && desired != ShadowTilePool.TIER_NONE && desired <= lastTier)
                {
                    ShadowTilePool.pointSlotActive[prevTile] = ShadowTilePool.frameIndex;
                }

                continue;
            }

            int myBlock = acquirePointBlock(i, id, prevTile, desired, pastPool);

            if (myBlock < 0)
            {
                continue;
            }

            long sig = ShadowCasterCollector.lightGeomSig(lx, ly, lz, 0F, 0F, 0F, radius, 1F, castsShadows) + ShadowCasterCollector.staticOccSigScratch;
            sig ^= ShadowCasterCollector.staticInRangeScratch * ShadowCasterCollector.STATIC_COUNT_MIX;
            boolean dyn = ShadowCasterCollector.dynamicInRangeScratch;
            boolean hasStatic = ShadowCasterCollector.staticInRangeScratch > 0 || !blocks.isEmpty();

            LightRegistry.setShadowTile(i, myBlock);

            if (!cache)
            {
                bakeUncached(id, myBlock, sig, blocks, dyn, entInRange, lxD, lyD, lzD, radius, tickDelta);
                continue;
            }

            if (!dyn && !ShadowTilePool.wasDynamic.contains(id))
            {
                bakePureStatic(i, id, myBlock, prevTile, sig, blocks, lxD, lyD, lzD, radius, tickDelta);
                continue;
            }

            bakeOverlay(id, myBlock, sig, blocks, dyn, hasStatic, lxD, lyD, lzD, radius, tickDelta);
        }

        ShadowBakerProfiler.probeSection("bake-point-pyr");
        PointShadowPyramid.flushDirty();
        ShadowBakerProfiler.probeSection("bake-point-evsm");
        PointShadowEvsm.flushDirty();
        ShadowBakerProfiler.recordPointDemand(pointRank, behindPoints);
    }

    private static int acquirePointBlock(int lightIdx, long id, int prevTile, int desired, boolean pastPool)
    {
        if (desired == ShadowTilePool.TIER_NONE)
        {
            return ShadowTilePool.acquireSpareTile(ShadowTilePool.pointSlotOwner, ShadowTilePool.pointSlotActive, id, ShadowTilePool.POINT_TIER_END, ShadowTilePool.POINT_TIER_CAP);
        }

        int myBlock = ShadowTilePool.acquireTileTiered(ShadowTilePool.pointSlotOwner, ShadowTilePool.pointSlotActive, id, desired, ShadowTilePool.POINT_TIER_END, ShadowTilePool.POINT_TIER_CAP);

        if (myBlock < 0)
        {
            if (prevTile >= 0)
            {
                int held = (ShadowTilePool.contentionHold.containsKey(id) ? ShadowTilePool.contentionHold.get(id) : 0) + 1;

                if (held <= ShadowTilePool.holdCap(id))
                {
                    ShadowTilePool.contentionHold.put(id, held);
                    LightRegistry.setShadowTile(lightIdx, prevTile);
                    ShadowTilePool.pointSlotActive[prevTile] = ShadowTilePool.frameIndex;
                }
            }

            return -1;
        }

        if (!pastPool)
        {
            ShadowTilePool.contentionHold.remove(id);
        }

        return myBlock;
    }

    private static void bakeUncached(
        long id,
        int myBlock,
        long sig,
        List<BlockShadowEntry> blocks,
        boolean dyn,
        int entInRange,
        double lxD,
        double lyD,
        double lzD,
        float radius,
        float tickDelta
    )
    {
        ShadowBakerProfiler.incPointBakes();
        ShadowBakerProfiler.probeCount(ShadowBakerProfiler.POINT_BAKE_KEY[ShadowTilePool.tierForIndex(myBlock, ShadowTilePool.POINT_TIER_END)], 1);

        for (int face = 0; face < 6; face++)
        {
            ShadowRenderer.beginPointFace(myBlock, face, lxD, lyD, lzD, radius, false, true);

            if (entInRange > 0)
            {
                ShadowCasterCollector.renderInRangeFace(face, ShadowCasterCollector.CASTERS_ALL, tickDelta);
            }

            if (!blocks.isEmpty())
            {
                ShadowRenderer.renderBlocksDepth(id, blocks);
            }

            ShadowRenderer.endPass();
        }

        PointShadowPyramid.markDirty(myBlock);
        PointShadowEvsm.markDirty(myBlock, radius);
        ShadowTilePool.rememberLive(id, sig, myBlock, blocks, dyn);
        ShadowTilePool.releaseOldTile(ShadowTilePool.pointSlotOwner, id, myBlock);
    }

    private static void bakePureStatic(
        int lightIdx,
        long id,
        int myBlock,
        int prevTile,
        long sig,
        List<BlockShadowEntry> blocks,
        double lxD,
        double lyD,
        double lzD,
        float radius,
        float tickDelta
    )
    {
        boolean dirty = !ShadowTilePool.lastTile.containsKey(id)
            || ShadowTilePool.lastSig.get(id) != sig
            || ShadowTilePool.lastBlocks.get(id) != blocks
            || ShadowTilePool.lastTile.get(id) != myBlock;

        if (!dirty)
        {
            ShadowTilePool.rememberLive(id, sig, myBlock, blocks, false);
            return;
        }

        boolean mustBake = !ShadowTilePool.lastTile.containsKey(id) || ShadowTilePool.lastTile.get(id) != myBlock;

        if (ShadowTilePool.allowStaticBake(mustBake ? ShadowTilePool.BAKE_MANDATORY : ShadowTilePool.BAKE_DEFERRABLE))
        {
            ShadowBakerProfiler.incPointBakes();
            ShadowBakerProfiler.probeCount(ShadowBakerProfiler.POINT_BAKE_KEY[ShadowTilePool.tierForIndex(myBlock, ShadowTilePool.POINT_TIER_END)], 1);

            for (int face = 0; face < 6; face++)
            {
                ShadowRenderer.beginPointFace(myBlock, face, lxD, lyD, lzD, radius, false, true);

                if (ShadowCasterCollector.staticInRangeScratch > 0)
                {
                    ShadowCasterCollector.renderInRangeFace(face, ShadowCasterCollector.CASTERS_STATIC, tickDelta);
                }

                if (!blocks.isEmpty())
                {
                    ShadowRenderer.renderBlocksDepth(id, blocks);
                }

                ShadowRenderer.endPass();
            }

            PointShadowPyramid.markDirty(myBlock);
            PointShadowEvsm.markDirty(myBlock, radius);
            ShadowTilePool.rememberLive(id, sig, myBlock, blocks, false);
            ShadowTilePool.releaseOldTile(ShadowTilePool.pointSlotOwner, id, myBlock);
        }
        else if (mustBake)
        {
            if (prevTile >= 0 && prevTile != myBlock)
            {
                LightRegistry.setShadowTile(lightIdx, prevTile);
                ShadowTilePool.pointSlotActive[prevTile] = ShadowTilePool.frameIndex;
                ShadowTilePool.pointSlotOwner[myBlock] = ShadowTilePool.NO_OWNER;
            }
            else
            {
                LightRegistry.setShadowPending(lightIdx);
            }
        }
    }

    private static void bakeOverlay(
        long id,
        int myBlock,
        long sig,
        List<BlockShadowEntry> blocks,
        boolean dyn,
        boolean hasStatic,
        double lxD,
        double lyD,
        double lzD,
        float radius,
        float tickDelta
    )
    {
        long overlayPolicy = ShadowCasterCollector.overlayPolicy(lxD, lyD, lzD);
        int overlayTier = ShadowTilePool.tierForIndex(myBlock, ShadowTilePool.POINT_TIER_END);
        int overlayLocal = myBlock - PointDepthAtlas.tierStartBlock(overlayTier);

        if (dyn && !ShadowTilePool.NO_OVERLAY_REUSE && PointShadowPyramid.readyForReuse(overlayTier, overlayLocal)
            && PointShadowEvsm.readyForReuse(overlayTier, overlayLocal)
            && ShadowTilePool.staticBaseCurrent(id, sig, myBlock, blocks, hasStatic)
            && ShadowTilePool.pointOverlays.reusable(id, myBlock, sig, blocks, overlayPolicy, ShadowCasterCollector.overlayMembers))
        {
            ShadowBakerProfiler.probeCount("pt.reuse", 1);
            return;
        }

        long overlayFailures = ShadowRenderer.casterFailures();

        if (hasStatic)
        {
            bakeOverlayWithStatic(id, myBlock, sig, blocks, dyn, lxD, lyD, lzD, radius, tickDelta);
        }
        else
        {
            if (dyn)
            {
                ShadowBakerProfiler.incPointOverlays();
                ShadowBakerProfiler.probeCount("pt.dyn.f", Integer.bitCount(ShadowCasterCollector.dynFaceMaskScratch));
            }

            ShadowBakerProfiler.probeCount("pt.clear.f", 6);

            for (int face = 0; face < 6; face++)
            {
                ShadowRenderer.beginPointFace(myBlock, face, lxD, lyD, lzD, radius, false, true);

                if (dyn)
                {
                    ShadowCasterCollector.renderInRangeFace(face, ShadowCasterCollector.CASTERS_DYNAMIC, tickDelta);
                }

                ShadowRenderer.endPass();
            }

            ShadowTilePool.releaseOldTile(ShadowTilePool.pointSlotOwner, id, myBlock);
        }

        ShadowTilePool.pointOverlays.completed(
            id,
            myBlock,
            sig,
            blocks,
            overlayPolicy,
            ShadowCasterCollector.overlayMembers,
            dyn && !ShadowTilePool.NO_OVERLAY_REUSE && ShadowRenderer.casterFailures() == overlayFailures
                && ShadowTilePool.staticBaseCurrent(id, sig, myBlock, blocks, hasStatic)
        );

        PointShadowPyramid.markDirty(myBlock);
        PointShadowEvsm.markDirty(myBlock, radius);

        if (dyn)
        {
            ShadowTilePool.wasDynamic.add(id);
            ShadowTilePool.lastTile.put(id, myBlock);
        }
        else
        {
            ShadowTilePool.rememberLive(id, sig, myBlock, blocks, false);
        }
    }

    private static void bakeOverlayWithStatic(
        long id,
        int myBlock,
        long sig,
        List<BlockShadowEntry> blocks,
        boolean dyn,
        double lxD,
        double lyD,
        double lzD,
        float radius,
        float tickDelta
    )
    {
        boolean staticStale = !ShadowTilePool.lastStaticTile.containsKey(id)
            || ShadowTilePool.lastStaticSig.get(id) != sig
            || ShadowTilePool.lastStaticBlocks.get(id) != blocks
            || ShadowTilePool.lastStaticTile.get(id) != myBlock;
        boolean staticMustBake = !dyn
            || !ShadowTilePool.lastStaticTile.containsKey(id)
            || ShadowTilePool.lastStaticTile.get(id) != myBlock;
        boolean bakedStatic = false;

        if (staticStale && ShadowTilePool.allowStaticBake(staticMustBake ? ShadowTilePool.BAKE_FORCED : ShadowTilePool.BAKE_DEFERRABLE))
        {
            bakedStatic = true;
            ShadowBakerProfiler.incPointBakes();
            ShadowBakerProfiler.probeCount(ShadowBakerProfiler.POINT_BAKE_KEY[ShadowTilePool.tierForIndex(myBlock, ShadowTilePool.POINT_TIER_END)], 1);

            for (int face = 0; face < 6; face++)
            {
                ShadowRenderer.beginPointFace(myBlock, face, lxD, lyD, lzD, radius, true, true);

                if (ShadowCasterCollector.staticInRangeScratch > 0)
                {
                    ShadowCasterCollector.renderInRangeFace(face, ShadowCasterCollector.CASTERS_STATIC, tickDelta);
                }

                if (!blocks.isEmpty())
                {
                    ShadowRenderer.renderBlocksDepth(id, blocks);
                }

                ShadowRenderer.endPass();
            }

            ShadowTilePool.lastStaticSig.put(id, sig);
            ShadowTilePool.lastStaticTile.put(id, myBlock);
            ShadowTilePool.lastStaticBlocks.put(id, blocks);
            ShadowTilePool.releaseOldTile(ShadowTilePool.pointSlotOwner, id, myBlock);
        }

        int dynNow = ShadowCasterCollector.dynFaceMaskScratch;

        ShadowBakerProfiler.probeDetailedSection("bake-point-copy");

        if (bakedStatic)
        {
            PointDepthAtlas.copyStaticToLive(myBlock);
            ShadowBakerProfiler.probeCount("pt.copy.f", 6);
        }
        else
        {
            int copyMask = dynNow | ShadowTilePool.lastFaceDynamic.get(id);

            ShadowBakerProfiler.probeCount("pt.copy.f", Integer.bitCount(copyMask));

            for (int face = 0; face < 6; face++)
            {
                if ((copyMask & (1 << face)) != 0)
                {
                    PointDepthAtlas.copyStaticFaceToLive(myBlock, face);
                }
            }
        }

        ShadowBakerProfiler.probeDetailedSection("bake-point");

        if (dyn)
        {
            ShadowBakerProfiler.incPointOverlays();
            ShadowBakerProfiler.probeCount("pt.dyn.f", Integer.bitCount(dynNow));

            for (int face = 0; face < 6; face++)
            {
                if ((dynNow & (1 << face)) == 0)
                {
                    continue;
                }

                ShadowRenderer.beginPointFace(myBlock, face, lxD, lyD, lzD, radius, false, false);
                ShadowCasterCollector.renderInRangeFace(face, ShadowCasterCollector.CASTERS_DYNAMIC, tickDelta);
                ShadowRenderer.endPass();
            }
        }

        ShadowTilePool.lastFaceDynamic.put(id, dynNow);
    }

    private PointShadowBakePass()
    {
    }
}
