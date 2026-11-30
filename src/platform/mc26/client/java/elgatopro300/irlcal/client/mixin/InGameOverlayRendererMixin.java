package elgatopro300.irlcal.client.mixin;

import elgatopro300.irlcal.bbs.platform.RenderApi;
import elgatopro300.irlcal.ui.CALEditorScreen;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;

@Mixin(ScreenEffectRenderer.class)
public class InGameOverlayRendererMixin
{
    @Inject(method = "renderTex", at = @At("HEAD"), cancellable = true)
    private static void cal_cancelInWallOverlay(TextureAtlasSprite sprite, PoseStack poseStack, MultiBufferSource bufferSource, CallbackInfo ci)
    {
        if (RenderApi.screen() instanceof CALEditorScreen)
        {
            ci.cancel();
        }
    }
}
