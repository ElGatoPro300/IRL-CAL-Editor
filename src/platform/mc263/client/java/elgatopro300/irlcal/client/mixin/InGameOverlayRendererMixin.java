package elgatopro300.irlcal.client.mixin;

import elgatopro300.irlcal.bbs.platform.RenderApi;
import elgatopro300.irlcal.ui.CALEditorScreen;

import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class InGameOverlayRendererMixin
{
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private void cal_cancelInWallOverlay(float partialTick, SubmitNodeCollector collector, PlayerRenderState player, CameraRenderState camera, boolean firstPerson, CallbackInfo ci)
    {
        if (RenderApi.screen() instanceof CALEditorScreen)
        {
            ci.cancel();
        }
    }
}
