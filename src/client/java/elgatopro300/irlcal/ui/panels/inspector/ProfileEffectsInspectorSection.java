package elgatopro300.irlcal.ui.panels.inspector;

import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.light.LightProfileRegistration;
import elgatopro300.irlcal.manager.LightEffectsProfile;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIKeys;
import elgatopro300.irlcal.ui.elements.UISwitch;
import elgatopro300.irlcal.ui.elements.UITrackpad;

/**
 * Collapsible inspector section for per-light volumetric and outline profile overrides.
 */
public class ProfileEffectsInspectorSection
{
    private final LightInstance light;
    private final Runnable onUpdate;

    private final UISwitch customVlSwitch;
    private final UISwitch vlEnabledSwitch;
    private final UISwitch vlShadowsSwitch;
    private final UISwitch vlNoiseSwitch;
    private final UITrackpad trackVlIntensity;
    private final UITrackpad trackVlMaxDist;
    private final UITrackpad trackVlTipBoost;
    private final UITrackpad trackVlTipRadius;

    private final UISwitch customOutlineSwitch;
    private final UISwitch outlineEnabledSwitch;
    private final UISwitch outlineFrontSwitch;
    private final UISwitch outlineGlowSwitch;
    private final UITrackpad trackOutStrength;
    private final UITrackpad trackOutPixelSize;
    private final UITrackpad trackOutFresnel;
    private final UITrackpad trackOutBack;
    private final UITrackpad trackOutFrontStrength;
    private final UITrackpad trackOutGlowStrength;

    private boolean expanded;
    private float animHeight = -1F;

    public ProfileEffectsInspectorSection(LightInstance light, Runnable onUpdate)
    {
        this.light = light;
        this.onUpdate = onUpdate;
        LightEffectsProfile p = light.getProfile();

        this.customVlSwitch = new UISwitch(UIKeys.PROFILE_CUSTOM_VL, p.customVl, val -> { this.light.getProfile().customVl = val; this.notifyUpdate(); });
        this.vlEnabledSwitch = new UISwitch(UIKeys.PANEL_FOG_ENABLED, p.vlEnabled, val -> { this.light.getProfile().vlEnabled = val; this.notifyUpdate(); });
        this.vlShadowsSwitch = new UISwitch(UIKeys.VL_SHADOWS_TOGGLE, p.vlShadows, val -> { this.light.getProfile().vlShadows = val; this.notifyUpdate(); });
        this.vlNoiseSwitch = new UISwitch(UIKeys.VL_NOISE_TOGGLE, p.vlNoise, val -> { this.light.getProfile().vlNoise = val; this.notifyUpdate(); });

        this.trackVlIntensity = new UITrackpad(UIKeys.VL_INTENSITY, p.vlIntensity, 0F, 5F, val -> { this.light.getProfile().vlIntensity = val; this.notifyUpdate(); }).setArrowStep(0.05F);
        this.trackVlMaxDist = new UITrackpad(UIKeys.VL_MAX_DIST, p.vlMaxDist, 1F, 256F, val -> { this.light.getProfile().vlMaxDist = val; this.notifyUpdate(); }).setArrowStep(2F);
        this.trackVlTipBoost = new UITrackpad(UIKeys.VL_TIP_BOOST, p.vlTipBoost, 0F, 4F, val -> { this.light.getProfile().vlTipBoost = val; this.notifyUpdate(); }).setArrowStep(0.1F);
        this.trackVlTipRadius = new UITrackpad(UIKeys.VL_TIP_RADIUS, p.vlTipRadius, 0.01F, 4F, val -> { this.light.getProfile().vlTipRadius = val; this.notifyUpdate(); }).setArrowStep(0.1F);

        this.customOutlineSwitch = new UISwitch(UIKeys.PROFILE_CUSTOM_OUTLINE, p.customOutline, val -> { this.light.getProfile().customOutline = val; this.notifyUpdate(); });
        this.outlineEnabledSwitch = new UISwitch(UIKeys.OUTLINE_ENABLED, p.outline, val -> { this.light.getProfile().outline = val; this.notifyUpdate(); });
        this.outlineFrontSwitch = new UISwitch(UIKeys.OUTLINE_FRONT_TOGGLE, p.outlineFront, val -> { this.light.getProfile().outlineFront = val; this.notifyUpdate(); });
        this.outlineGlowSwitch = new UISwitch(UIKeys.OUTLINE_GLOW_TOGGLE, p.outlineGlow, val -> { this.light.getProfile().outlineGlow = val; this.notifyUpdate(); });

        this.trackOutStrength = new UITrackpad(UIKeys.OUTLINE_STRENGTH, p.outlineStrength, 0F, 3F, val -> { this.light.getProfile().outlineStrength = val; this.notifyUpdate(); }).setArrowStep(0.05F);
        this.trackOutPixelSize = new UITrackpad(UIKeys.OUTLINE_PIXEL_SIZE, p.outlinePixelSize, 0F, 6F, val -> { this.light.getProfile().outlinePixelSize = Math.round(val); this.notifyUpdate(); }).setArrowStep(1F);
        this.trackOutFresnel = new UITrackpad(UIKeys.OUTLINE_FRESNEL_POWER, p.outlineFresnel, 1F, 4F, val -> { this.light.getProfile().outlineFresnel = val; this.notifyUpdate(); }).setArrowStep(0.1F);
        this.trackOutBack = new UITrackpad(UIKeys.OUTLINE_BACK, p.outlineBack, 0F, 2F, val -> { this.light.getProfile().outlineBack = val; this.notifyUpdate(); }).setArrowStep(0.05F);
        this.trackOutFrontStrength = new UITrackpad(UIKeys.OUTLINE_FRONT_STRENGTH, p.outlineFrontStrength, 0F, 1.5F, val -> { this.light.getProfile().outlineFrontStrength = val; this.notifyUpdate(); }).setArrowStep(0.05F);
        this.trackOutGlowStrength = new UITrackpad(UIKeys.OUTLINE_GLOW_STRENGTH, p.outlineGlowStrength, 0F, 0.75F, val -> { this.light.getProfile().outlineGlowStrength = val; this.notifyUpdate(); }).setArrowStep(0.02F);
    }

    /**
     * Renders the collapsible per-light profile header and active volumetric/outline rows.
     */
    public int render(UIContext ctx, int x, int currentY, int w)
    {
        LightEffectsProfile p = this.light.getProfile();
        int rowStep = InspectorUiHelper.ELEMENT_H + InspectorUiHelper.GAP;
        int rows = 4 + (p.customVl ? 7 : 0) + (p.customOutline ? 9 : 0);
        float targetH = this.expanded ? (rowStep * rows) : 0F;

        this.animHeight = InspectorUiHelper.animateHeight(this.animHeight, targetH);
        this.syncSwitches(p);

        InspectorUiHelper.drawAccordionHeader(
            ctx,
            x,
            currentY,
            w,
            this.expanded,
            Icons.PROPERTIES,
            0xFFFFFFFF,
            UIKeys.PROFILE_TITLE.get(),
            0xFF4A148C,
            0xFF6A1B9A
        );
        currentY += InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;

        int animH = (int) this.animHeight;

        if (animH > 0)
        {
            ctx.batcher.clip(x + 2, currentY, w - 4, animH);
            this.renderBody(ctx, x, currentY, w, rowStep, p);
            ctx.batcher.unclip();
            currentY += animH;
        }

        return currentY;
    }

    public boolean mouseClicked(int mx, int my, int relativeMy, int btn, int x, int currentY, int w)
    {
        int rowStep = InspectorUiHelper.ELEMENT_H + InspectorUiHelper.GAP;
        LightEffectsProfile p = this.light.getProfile();

        if (InspectorUiHelper.isHeaderHit(mx, relativeMy, x, currentY, w))
        {
            this.expanded = !this.expanded;
            return true;
        }

        if (!this.expanded)
        {
            return false;
        }

        int drawY = currentY + InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;

        if (this.customVlSwitch.mouseClicked(mx, my, btn)) return true;
        drawY += rowStep;

        if (InspectorUiHelper.isRowButtonHit(mx, relativeMy, x, drawY, w))
        {
            LightProfileRegistration.copyGlobals(p, true);
            this.notifyUpdate();
            return true;
        }
        drawY += rowStep;

        if (p.customVl)
        {
            if (this.vlEnabledSwitch.mouseClicked(mx, my, btn)
                || this.vlShadowsSwitch.mouseClicked(mx, my, btn)
                || this.vlNoiseSwitch.mouseClicked(mx, my, btn)
                || this.trackVlIntensity.mouseClicked(mx, my, btn)
                || this.trackVlMaxDist.mouseClicked(mx, my, btn)
                || this.trackVlTipBoost.mouseClicked(mx, my, btn)
                || this.trackVlTipRadius.mouseClicked(mx, my, btn))
            {
                return true;
            }
            drawY += rowStep * 7;
        }

        if (this.customOutlineSwitch.mouseClicked(mx, my, btn)) return true;
        drawY += rowStep;

        if (InspectorUiHelper.isRowButtonHit(mx, relativeMy, x, drawY, w))
        {
            LightProfileRegistration.copyGlobals(p, false);
            this.notifyUpdate();
            return true;
        }
        drawY += rowStep;

        if (p.customOutline)
        {
            return this.outlineEnabledSwitch.mouseClicked(mx, my, btn)
                || this.outlineFrontSwitch.mouseClicked(mx, my, btn)
                || this.outlineGlowSwitch.mouseClicked(mx, my, btn)
                || this.trackOutStrength.mouseClicked(mx, my, btn)
                || this.trackOutPixelSize.mouseClicked(mx, my, btn)
                || this.trackOutFresnel.mouseClicked(mx, my, btn)
                || this.trackOutBack.mouseClicked(mx, my, btn)
                || this.trackOutFrontStrength.mouseClicked(mx, my, btn)
                || this.trackOutGlowStrength.mouseClicked(mx, my, btn);
        }

        return false;
    }

    public boolean mouseReleased(int mx, int my, int btn)
    {
        return this.trackVlIntensity.mouseReleased(mx, my, btn)
            || this.trackVlMaxDist.mouseReleased(mx, my, btn)
            || this.trackVlTipBoost.mouseReleased(mx, my, btn)
            || this.trackVlTipRadius.mouseReleased(mx, my, btn)
            || this.trackOutStrength.mouseReleased(mx, my, btn)
            || this.trackOutPixelSize.mouseReleased(mx, my, btn)
            || this.trackOutFresnel.mouseReleased(mx, my, btn)
            || this.trackOutBack.mouseReleased(mx, my, btn)
            || this.trackOutFrontStrength.mouseReleased(mx, my, btn)
            || this.trackOutGlowStrength.mouseReleased(mx, my, btn);
    }

    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy)
    {
        return this.trackVlIntensity.mouseDragged(mx, my, btn, dx, dy)
            || this.trackVlMaxDist.mouseDragged(mx, my, btn, dx, dy)
            || this.trackVlTipBoost.mouseDragged(mx, my, btn, dx, dy)
            || this.trackVlTipRadius.mouseDragged(mx, my, btn, dx, dy)
            || this.trackOutStrength.mouseDragged(mx, my, btn, dx, dy)
            || this.trackOutPixelSize.mouseDragged(mx, my, btn, dx, dy)
            || this.trackOutFresnel.mouseDragged(mx, my, btn, dx, dy)
            || this.trackOutBack.mouseDragged(mx, my, btn, dx, dy)
            || this.trackOutFrontStrength.mouseDragged(mx, my, btn, dx, dy)
            || this.trackOutGlowStrength.mouseDragged(mx, my, btn, dx, dy);
    }

    private void syncSwitches(LightEffectsProfile p)
    {
        this.customVlSwitch.setValue(p.customVl);
        this.vlEnabledSwitch.setValue(p.vlEnabled);
        this.vlShadowsSwitch.setValue(p.vlShadows);
        this.vlNoiseSwitch.setValue(p.vlNoise);
        this.customOutlineSwitch.setValue(p.customOutline);
        this.outlineEnabledSwitch.setValue(p.outline);
        this.outlineFrontSwitch.setValue(p.outlineFront);
        this.outlineGlowSwitch.setValue(p.outlineGlow);
    }

    private void renderBody(UIContext ctx, int x, int currentY, int w, int rowStep, LightEffectsProfile p)
    {
        int drawY = currentY;

        this.customVlSwitch.resize(x, drawY, w, InspectorUiHelper.ELEMENT_H);
        this.customVlSwitch.render(ctx);
        drawY += rowStep;

        InspectorUiHelper.drawCenteredButton(ctx, x, drawY, w, UIKeys.PROFILE_COPY_GLOBALS.get() + " (VL)");
        drawY += rowStep;

        if (p.customVl)
        {
            this.vlEnabledSwitch.resize(x, drawY, w, InspectorUiHelper.ELEMENT_H);
            this.vlEnabledSwitch.render(ctx);
            drawY += rowStep;

            this.renderTrack(ctx, this.trackVlIntensity, p.vlIntensity, x, drawY, w);
            drawY += rowStep;
            this.renderTrack(ctx, this.trackVlMaxDist, p.vlMaxDist, x, drawY, w);
            drawY += rowStep;

            this.vlShadowsSwitch.resize(x, drawY, w, InspectorUiHelper.ELEMENT_H);
            this.vlShadowsSwitch.render(ctx);
            drawY += rowStep;

            this.renderTrack(ctx, this.trackVlTipBoost, p.vlTipBoost, x, drawY, w);
            drawY += rowStep;
            this.renderTrack(ctx, this.trackVlTipRadius, p.vlTipRadius, x, drawY, w);
            drawY += rowStep;

            this.vlNoiseSwitch.resize(x, drawY, w, InspectorUiHelper.ELEMENT_H);
            this.vlNoiseSwitch.render(ctx);
            drawY += rowStep;
        }

        this.customOutlineSwitch.resize(x, drawY, w, InspectorUiHelper.ELEMENT_H);
        this.customOutlineSwitch.render(ctx);
        drawY += rowStep;

        InspectorUiHelper.drawCenteredButton(ctx, x, drawY, w, UIKeys.PROFILE_COPY_GLOBALS.get() + " (Rim)");
        drawY += rowStep;

        if (p.customOutline)
        {
            this.outlineEnabledSwitch.resize(x, drawY, w, InspectorUiHelper.ELEMENT_H);
            this.outlineEnabledSwitch.render(ctx);
            drawY += rowStep;

            this.renderTrack(ctx, this.trackOutStrength, p.outlineStrength, x, drawY, w);
            drawY += rowStep;
            this.renderTrack(ctx, this.trackOutPixelSize, p.outlinePixelSize, x, drawY, w);
            drawY += rowStep;
            this.renderTrack(ctx, this.trackOutFresnel, p.outlineFresnel, x, drawY, w);
            drawY += rowStep;
            this.renderTrack(ctx, this.trackOutBack, p.outlineBack, x, drawY, w);
            drawY += rowStep;

            this.outlineFrontSwitch.resize(x, drawY, w, InspectorUiHelper.ELEMENT_H);
            this.outlineFrontSwitch.render(ctx);
            drawY += rowStep;
            this.renderTrack(ctx, this.trackOutFrontStrength, p.outlineFrontStrength, x, drawY, w);
            drawY += rowStep;

            this.outlineGlowSwitch.resize(x, drawY, w, InspectorUiHelper.ELEMENT_H);
            this.outlineGlowSwitch.render(ctx);
            drawY += rowStep;
            this.renderTrack(ctx, this.trackOutGlowStrength, p.outlineGlowStrength, x, drawY, w);
        }
    }

    private void renderTrack(UIContext ctx, UITrackpad track, float value, int x, int y, int w)
    {
        track.resize(x + 10, y, w - 20, InspectorUiHelper.ELEMENT_H);
        track.setValue(value);
        track.render(ctx);
    }

    private void notifyUpdate()
    {
        if (this.onUpdate != null)
        {
            this.onUpdate.run();
        }
    }
}
