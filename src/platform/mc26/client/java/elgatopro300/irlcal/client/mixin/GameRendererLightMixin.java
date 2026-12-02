package elgatopro300.irlcal.client.mixin;

import elgatopro300.irlcal.light.LightFramePipeline;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.joml.Matrix4f;

@Mixin(value = GameRenderer.class, priority = 900)
public abstract class GameRendererLightMixin
{
    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void irlite$collectLights(DeltaTracker deltaTracker, CallbackInfo ci)
    {
        LightFramePipeline.begin(deltaTracker.getGameTimeDeltaPartialTick(true));
        LightFramePipeline.upload();
    }

    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void cal$captureFallbackMatrices(DeltaTracker deltaTracker, CallbackInfo ci)
    {
        CameraRenderState cam = ((GameRenderer) (Object) this).getGameRenderState().levelRenderState.cameraRenderState;
        if (cam != null && cam.viewRotationMatrix != null && cam.projectionMatrix != null)
        {
            LightFramePipeline.captureFallback(new Matrix4f(cam.viewRotationMatrix), new Matrix4f(cam.projectionMatrix));
        }
    }

    @Inject(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;)V",
            shift = At.Shift.AFTER
        ),
        require = 1
    )
    private void cal$flushLightGuides(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci)
    {
        LightFramePipeline.flushGuides();
    }
}
