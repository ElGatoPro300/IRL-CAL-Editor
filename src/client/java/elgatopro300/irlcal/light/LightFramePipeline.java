package elgatopro300.irlcal.light;

import elgatopro300.irlcal.bbs.client.BbsRuntimeBridge;
import elgatopro300.irlcal.bbs.client.diag.VlProfiler;
import elgatopro300.irlcal.bbs.client.runtime.ClientRuntime;
import elgatopro300.irlcal.core.light.FramePipeline;
import elgatopro300.irlcal.core.light.iris.IrisShadersState;
import elgatopro300.irlcal.gizmo.LightGizmo;

import net.fabricmc.loader.api.FabricLoader;

import org.joml.Matrix4f;

/**
 * Shared frame pipeline orchestrator invoked by version-specific {@code GameRendererLightMixin}
 * and {@code CapturedRenderingStateClusterMixin} across all supported Minecraft versions.
 */
public final class LightFramePipeline
{
    private static final boolean BBS_LOADED = FabricLoader.getInstance().isModLoaded("bbs");
    private static boolean irisCapturedThisFrame;

    private LightFramePipeline()
    {}

    /** Collects scene lights, runs shadow bakes, and profiles the bake pass. */
    public static void begin(float tickDelta)
    {
        irisCapturedThisFrame = false;
        VlProfiler.frameTick();

        if (BBS_LOADED)
        {
            BbsRuntimeBridge.beginFrame();
        }

        VlProfiler.beginPass(VlProfiler.PASS_BAKE);
        long pipelineT0 = System.nanoTime();
        try
        {
            FramePipeline.frame(
                tickDelta,
                IrisShadersState::shadersDisabled,
                BBS_LOADED ? BbsRuntimeBridge::collectUnified : LightDriver::collect,
                LightDriver::resetAutoShadowRamp
            );
        }
        catch (RuntimeException | Error e)
        {
            VlProfiler.invalidateFrame();
            throw e;
        }
        finally
        {
            VlProfiler.cpuSample("pipeline", System.nanoTime() - pipelineT0);
            VlProfiler.endPass();
        }
    }

    /** Uploads pending SSBO light state after the current frame camera updates. */
    public static void upload()
    {
        long started = System.nanoTime();
        FramePipeline.uploadIfPending();
        VlProfiler.cpuSample("upload", System.nanoTime() - started);
    }

    /** Captures Iris gbuffer matrices for cluster culling and the 3D editor gizmo/guides. */
    public static void captureMatrices(Matrix4f modelView, Matrix4f projection)
    {
        FramePipeline.onGbufferMatricesCaptured(modelView, projection);
        LightGizmo.INSTANCE.captureMatrices(modelView, projection);
        irisCapturedThisFrame = true;
    }

    /** Captures fallback camera matrices when Iris gbuffer capture did not run (shaders off). */
    public static void captureFallback(Matrix4f modelView, Matrix4f projection)
    {
        if (!irisCapturedThisFrame)
        {
            LightGizmo.INSTANCE.captureMatrices(modelView, projection);
        }
    }

    /** Renders in-world wireframe light guides and BBS deferred form guides after compositing. */
    public static void flushGuides()
    {
        LightGuideRenderer.renderIfOutsideEditor();

        if (BBS_LOADED)
        {
            ClientRuntime.get().guides().flush();
        }
    }
}
