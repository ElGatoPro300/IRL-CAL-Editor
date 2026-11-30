package elgatopro300.irlcal.client.mixin.iris;

import elgatopro300.irlcal.light.CalFramePipeline;

import net.irisshaders.iris.uniforms.CapturedRenderingState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.joml.Matrix4f;

/**
 * Forwards Iris 1.8+ gbuffer view and projection matrices to {@link CalFramePipeline}.
 */
@Mixin(value = CapturedRenderingState.class, remap = false)
public class CapturedRenderingStateClusterMixin
{
    @Inject(method = "setGbufferProjection", at = @At("TAIL"), remap = false)
    private void cal$captureGbufferMatrices(CallbackInfo ci)
    {
        CapturedRenderingState state = CapturedRenderingState.INSTANCE;

        CalFramePipeline.captureMatrices(
            new Matrix4f(state.getGbufferModelView()),
            new Matrix4f(state.getGbufferProjection())
        );
    }
}
