package elgatopro300.irlcal.client.mixin;

import elgatopro300.irlcal.light.LightFramePipeline;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.joml.Matrix4f;

@Mixin(value = GameRenderer.class, priority = 900)
public abstract class GameRendererLightMixin
{
    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void irlite$collectLights(CallbackInfo ci)
    {
        LevelRenderState levelState = ((GameRenderer) (Object) this).gameRenderState().levelRenderState;
        float partialTicks = levelState != null ? levelState.worldPartialTicks : 0F;
        LightFramePipeline.begin(partialTicks);
        LightFramePipeline.upload();
    }

    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void cal$captureFallbackMatrices(CallbackInfo ci)
    {
        CameraRenderState cam = ((GameRenderer) (Object) this).gameRenderState().levelRenderState.cameraRenderState;
        if (cam != null && cam.viewRotationMatrix != null && cam.projectionMatrix != null)
        {
            LightFramePipeline.captureFallback(new Matrix4f(cam.viewRotationMatrix), new Matrix4f(cam.projectionMatrix));
        }
    }

    @Inject(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel()V",
            shift = At.Shift.AFTER
        ),
        require = 1
    )
    private void cal$flushLightGuides(CallbackInfo ci)
    {
        LightFramePipeline.flushGuides();
    }
}
