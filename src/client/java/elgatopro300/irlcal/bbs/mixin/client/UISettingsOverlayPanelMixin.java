package elgatopro300.irlcal.bbs.mixin.client;

import elgatopro300.irlcal.bbs.IrliteConfig;
import elgatopro300.irlcal.bbs.client.ui.IRLightsUIKeys;
import elgatopro300.irlcal.bbs.client.ui.debug.UIDebugSection;
import elgatopro300.irlcal.bbs.client.ui.patcher.UIPatcherSection;
import elgatopro300.irlcal.bbs.client.ui.presets.UIPresetSection;

import mchorse.bbs_mod.settings.Settings;
import mchorse.bbs_mod.settings.ui.UISettingsOverlayPanel;
import mchorse.bbs_mod.settings.values.core.ValueGroup;
import mchorse.bbs_mod.ui.framework.elements.IUIElement;
import mchorse.bbs_mod.ui.framework.elements.UIElement;
import mchorse.bbs_mod.ui.framework.elements.UIScrollView;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(UISettingsOverlayPanel.class)
public abstract class UISettingsOverlayPanelMixin
{
    @Shadow public UIScrollView options;
    @Shadow private ValueGroup category;
    @Shadow private String filter;
    @Shadow private Settings settings;

    @Shadow public abstract void refresh();

    @Inject(method = "refreshOptions", at = @At("HEAD"))
    private void irlite$localizeModes(CallbackInfo ci)
    {
        if (this.settings != null && "irlights".equals(this.settings.getId()))
        {
            IrliteConfig.values().shadowQuality.modes(IRLightsUIKeys.LOW, IRLightsUIKeys.MEDIUM,
                IRLightsUIKeys.HIGH, IRLightsUIKeys.ULTRA);
            IrliteConfig.values().outlineTarget.modes(IRLightsUIKeys.ALL, IRLightsUIKeys.ENTITIES, IRLightsUIKeys.BLOCKS);
        }
    }

    /* RETURN, not TAIL: CML returns early for flat (non-bbs) categories, and TAIL only covers the last return */
    @Inject(method = "refreshOptions", at = @At("RETURN"))
    private void irlite$appendSections(CallbackInfo ci)
    {
        if (this.filter == null || this.category == null)
        {
            return;
        }

        // Category ids are only unique within a module, so scope to ours —
        // otherwise a "presets" category in any other mod's settings would get
        // our widgets.
        if (this.settings == null || !"irlights".equals(this.settings.getId()))
        {
            return;
        }

        String id = this.category.getId();
        if ("presets".equals(id))
        {
            // Presets go directly under the section header, above the knobs they
            // drive; everything else appends to the bottom as usual.
            IUIElement anchor = this.options.getChildren().isEmpty()
                ? null
                : this.options.getChildren().get(0);

            for (UIElement element : UIPresetSection.build(this::refresh))
            {
                if (anchor == null)
                {
                    this.options.prepend(element);
                }
                else
                {
                    this.options.addAfter(anchor, element);
                }

                anchor = element;
            }

            UIDebugSection.append(this.options, this::refresh);
            this.options.resize();
        }
        else if ("patcher".equals(id))
        {
            UIPatcherSection.append(this.options, this::refresh);
            this.options.resize();
        }
    }
}
