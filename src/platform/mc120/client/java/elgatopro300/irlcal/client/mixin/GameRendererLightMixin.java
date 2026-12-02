package elgatopro300.irlcal.client.mixin;

import elgatopro300.irlcal.light.LightFramePipeline;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.joml.Matrix4f;

@Mixin(value = GameRenderer.class, priority = 900)
public abstract class GameRendererLightMixin
{
    @Shadow
    private double getFov(Camera camera, float tickDelta, boolean changingFov)
    {
        return 0D;
    }

    @Shadow
    public abstract Matrix4f getBasicProjectionMatrix(double fov);

    @Inject(method = "renderWorld", at = @At("HEAD"))
    private void irlite$collectLights(float tickDelta, long limitTime, MatrixStack matrices, CallbackInfo ci)
    {
        LightFramePipeline.begin(tickDelta);
    }

    @Inject(
        method = "renderWorld",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/Camera;update(Lnet/minecraft/world/BlockView;Lnet/minecraft/entity/Entity;ZZF)V",
            shift = At.Shift.AFTER,
            ordinal = 0
        ),
        require = 1
    )
    private void irlite$uploadLights(float tickDelta, long limitTime, MatrixStack matrices, CallbackInfo ci)
    {
        LightFramePipeline.upload();
    }

    @Inject(method = "renderWorld", at = @At("RETURN"))
    private void cal$captureFallbackMatrices(float tickDelta, long limitTime, MatrixStack matrices, CallbackInfo ci)
    {
        Camera cam = MinecraftClient.getInstance().gameRenderer.getCamera();
        Matrix4f modelView = new Matrix4f()
            .rotateX((float) Math.toRadians(cam.getPitch()))
            .rotateY((float) Math.toRadians(cam.getYaw() + 180F));
        Matrix4f projection = this.getBasicProjectionMatrix(this.getFov(cam, tickDelta, true));
        LightFramePipeline.captureFallback(modelView, projection);
    }

    @Inject(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/GameRenderer;renderWorld(FJLnet/minecraft/client/util/math/MatrixStack;)V",
            shift = At.Shift.AFTER
        ),
        require = 1
    )
    private void cal$flushLightGuides(float tickDelta, long startTime, boolean tick, CallbackInfo ci)
    {
        LightFramePipeline.flushGuides();
    }
}
