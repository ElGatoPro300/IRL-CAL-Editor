package elgatopro300.cal_lights.client.mixin.iris;

import org.qualet.irl.light.FramePipeline;

import net.fabricmc.loader.api.FabricLoader;

import net.irisshaders.iris.uniforms.CapturedRenderingState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.joml.Matrix4f;

/**
 * Forwards Iris gbuffer view and projection matrices to {@link FramePipeline} for light
 * cluster culling and secondary-camera per-pass SSBO retargeting.
 */
@Mixin(value = CapturedRenderingState.class, remap = false)
public class CapturedRenderingStateClusterMixin
{
    @Inject(method = "setGbufferProjection", at = @At("TAIL"), remap = false)
    private void cal$captureGbufferMatrices(CallbackInfo ci)
    {
        if (FabricLoader.getInstance().isModLoaded("irlite"))
        {
            return;
        }

        CapturedRenderingState state = CapturedRenderingState.INSTANCE;

        FramePipeline.onGbufferMatricesCaptured(
            new Matrix4f(state.getGbufferModelView()),
            new Matrix4f(state.getGbufferProjection())
        );
    }
}
