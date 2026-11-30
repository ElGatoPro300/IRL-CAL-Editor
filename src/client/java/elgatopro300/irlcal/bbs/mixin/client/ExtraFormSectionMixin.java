package elgatopro300.irlcal.bbs.mixin.client;

import elgatopro300.irlcal.bbs.forms.PointLightForm;
import elgatopro300.irlcal.bbs.forms.SpotlightForm;

import mchorse.bbs_mod.forms.categories.FormCategory;
import mchorse.bbs_mod.forms.sections.ExtraFormSection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExtraFormSection.class)
public class ExtraFormSectionMixin
{
    @Shadow
    private FormCategory extra;

    @Inject(method = "initiate", at = @At("TAIL"))
    private void irlite$addLightForms(CallbackInfo ci)
    {
        this.extra.addForm(new PointLightForm());
        this.extra.addForm(new SpotlightForm());
    }
}
