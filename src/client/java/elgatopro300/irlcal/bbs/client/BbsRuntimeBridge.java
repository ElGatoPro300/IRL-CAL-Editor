package elgatopro300.irlcal.bbs.client;

import elgatopro300.irlcal.bbs.client.light.LightCollector;
import elgatopro300.irlcal.bbs.client.light.ModelBlockScan;
import elgatopro300.irlcal.bbs.client.light.ReplayOutlineContext;
import elgatopro300.irlcal.bbs.client.light.ShadowResourceVersions;
import elgatopro300.irlcal.bbs.client.runtime.ClientRuntime;
import elgatopro300.irlcal.bbs.platform.RenderApi;
import elgatopro300.irlcal.core.light.shadow.IRLiteBbsCasterSource;
import elgatopro300.irlcal.core.light.shadow.ShadowCasterSource;
import elgatopro300.irlcal.light.LightDriver;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/**
 * Isolated optional BBS/CML integration entrypoint invoked only when {@code bbs} is loaded.
 * Keeps {@code elgatopro300.irlcal.*} free of hard {@code mchorse.bbs_mod.*} classloading.
 */
public final class BbsRuntimeBridge
{
    private BbsRuntimeBridge()
    {}

    /** Initializes BBS runtime tracking, silhouette reload listeners, and config synchronization. */
    public static void init()
    {
        ClientRuntime.install();
        IrliteConfigSync.init();
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientRuntime.get().reset());
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(
            new SimpleSynchronousResourceReloadListener()
            {
                @Override
                public Identifier getFabricId()
                {
                    return RenderApi.identifier("irlite", "shadow_silhouettes");
                }

                @Override
                public void reload(ResourceManager manager)
                {
                    ShadowResourceVersions.reloaded();
                }
            }
        );
    }

    /** Creates the composite BBS entity, model-block, and replay shadow caster source. */
    public static ShadowCasterSource createCasterSource()
    {
        return new IRLiteBbsCasterSource();
    }

    /** Prepares BBS runtime frame state, light guides, replay outline tags, and config sync. */
    public static void beginFrame()
    {
        ClientRuntime.get().beginFrame(MinecraftClient.getInstance().world);
        ClientRuntime.get().guides().beginFrame();
        ModelBlockScan.beginFrame();
        ReplayOutlineContext.beginFrame();
        IrliteConfigSync.sync();
    }

    /** Collects CAL lights first (pushing unified globals) and then appends BBS form/replay lights. */
    public static void collectUnified(ClientWorld world, Vec3d cameraPos, float tickDelta)
    {
        LightDriver.collect(world, cameraPos, tickDelta);
        LightCollector.collect(world, cameraPos, tickDelta);
    }
}
