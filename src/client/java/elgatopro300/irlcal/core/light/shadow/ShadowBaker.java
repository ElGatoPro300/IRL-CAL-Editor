package elgatopro300.irlcal.core.light.shadow;

import elgatopro300.irlcal.core.light.LightRegistry;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

/**
 * Shadow bake driver facade. Coordinates caster collection, sticky tile pool budgets,
 * spotlight/point-light bake passes, and end-of-frame cache eviction.
 */
public final class ShadowBaker
{
    private static final LongOpenHashSet liveIds = new LongOpenHashSet();

    private static ClientWorld overlayWorld;
    private static int lastQuality = Integer.MIN_VALUE;

    public static void bake(ClientWorld world, Vec3d cameraPos, Vec3d cameraForward, float tickDelta)
    {
        try
        {
            bakeProfiled(world, cameraPos, cameraForward, tickDelta);
        }
        catch (RuntimeException | Error failure)
        {
            ShadowTilePool.clearOverlays();
            throw failure;
        }
    }

    public static void onShadersDisabled()
    {
        ShadowTilePool.resetTileState();
        liveIds.clear();
        BlockShadowCache.retainOnly(liveIds);
        ShadowRenderer.retainBlockVbos(liveIds);
        ShadowRenderer.releaseScratch();
        SpotlightDepthAtlas.delete();
        PointDepthAtlas.delete();
    }

    public static void invalidateOverlays()
    {
        ShadowTilePool.clearOverlays();
    }

    static int ownedPointBlocks(int t)
    {
        return ShadowTilePool.ownedPointBlocks(t);
    }

    private static void bakeProfiled(ClientWorld world, Vec3d cameraPos, Vec3d cameraForward, float tickDelta)
    {
        if (!ShadowBakerProfiler.PROFILE)
        {
            bakeInner(world, cameraPos, cameraForward, tickDelta);

            if (ShadowClipTelemetry.ENABLED)
            {
                ShadowClipTelemetry.recordFrame();
            }

            return;
        }

        long t0 = System.nanoTime();

        try
        {
            bakeInner(world, cameraPos, cameraForward, tickDelta);
        }
        finally
        {
            ShadowBakerProfiler.recordFrame(
                System.nanoTime() - t0,
                ShadowCasterCollector.occCount,
                ShadowTilePool.SPOT_TIER_END[ShadowTilePool.SPOT_TIER_END.length - 1],
                ShadowTilePool.POINT_TIER_END[ShadowTilePool.POINT_TIER_END.length - 1]
            );

            if (ShadowClipTelemetry.ENABLED)
            {
                ShadowClipTelemetry.recordFrame();
            }
        }
    }

    private static void bakeInner(ClientWorld world, Vec3d cameraPos, Vec3d cameraForward, float tickDelta)
    {
        if (overlayWorld != world)
        {
            ShadowTilePool.resetTileState();
            overlayWorld = world;
        }

        if (world == null || cameraPos == null)
        {
            return;
        }

        if (!ShadowEngine.config().shadowsEnabled() || LightRegistry.getCount() == 0)
        {
            ShadowTilePool.resetTileState();
            liveIds.clear();
            BlockShadowCache.retainOnly(liveIds);
            ShadowRenderer.retainBlockVbos(liveIds);
            return;
        }

        int quality = ShadowEngine.config().shadowQuality();

        IRLShadowQuality.applyFromSetting(quality);

        if (quality != lastQuality)
        {
            ShadowTilePool.resetTileState();
            lastQuality = quality;
        }

        ShadowTilePool.refreshPointCaps();
        ShadowCasterCollector.collect(world, cameraPos, tickDelta);

        int n = LightRegistry.getCount();
        boolean cache = ShadowEngine.config().shadowCache();
        int budget = ShadowEngine.config().shadowBakeBudget();

        ShadowTilePool.beginFrame(budget, cache);
        ShadowRenderer.beginBake();

        double camX = cameraPos.x;
        double camY = cameraPos.y;
        double camZ = cameraPos.z;
        boolean haveFwd = cameraForward != null;
        double fwdX = haveFwd ? cameraForward.x : 0D;
        double fwdY = haveFwd ? cameraForward.y : 0D;
        double fwdZ = haveFwd ? cameraForward.z : 0D;

        SpotShadowBakePass.bakeAll(world, n, cache, camX, camY, camZ, haveFwd, fwdX, fwdY, fwdZ, tickDelta);

        ShadowTilePool.resetMandatoryBudget(budget);

        PointShadowBakePass.bakeAll(world, n, cache, camX, camY, camZ, haveFwd, fwdX, fwdY, fwdZ, tickDelta);

        ShadowBakerProfiler.probeSection("bake-tail");
        ShadowTilePool.sweepDirtyState();

        liveIds.clear();

        if (ShadowEngine.config().shadowBlocks())
        {
            for (int i = 0; i < n; i++)
            {
                liveIds.add(LightRegistry.getId(i));
            }
        }

        BlockShadowCache.retainOnly(liveIds);
        ShadowRenderer.retainBlockVbos(liveIds);
    }

    private ShadowBaker()
    {
    }
}
