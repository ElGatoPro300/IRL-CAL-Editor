package elgatopro300.irlcal.ui.panels;

import elgatopro300.irlcal.animation.LightAnimation;
import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.LightManager;
import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIElement;
import elgatopro300.irlcal.ui.UIKeys;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.elements.UIColorPicker;
import elgatopro300.irlcal.ui.elements.UISwitch;
import elgatopro300.irlcal.ui.elements.UITrackpad;
import elgatopro300.irlcal.ui.panels.inspector.GoboInspectorSection;
import elgatopro300.irlcal.ui.panels.inspector.InspectorUiHelper;
import elgatopro300.irlcal.ui.panels.inspector.ProfileEffectsInspectorSection;
import elgatopro300.irlcal.ui.panels.inspector.SpotDetailsInspectorSection;

import net.minecraft.client.MinecraftClient;

/**
 * Right-sidebar inspector orchestrator for a selected {@link LightInstance}.
 */
public class LightInspectorPanel extends UIElement
{
    private final LightInstance light;
    private final Runnable onUpdate;

    private final UITrackpad trackX;
    private final UITrackpad trackY;
    private final UITrackpad trackZ;
    private final UITrackpad trackIntensity;
    private UIColorPicker colorPicker;

    private final UITrackpad trackBeamStrength;
    private final UITrackpad trackVlDensity;
    private final UITrackpad trackAnisotropy;
    private final UITrackpad trackBulbSize;

    private final UISwitch fogSwitch;
    private final UISwitch shadowSwitch;
    private final UISwitch animationSwitch;
    private final UISwitch entitiesOnlySwitch;
    private final UISwitch blocksOnlySwitch;

    private final SpotDetailsInspectorSection spotDetailsSection;
    private final GoboInspectorSection goboSection;
    private final ProfileEffectsInspectorSection profileSection;
    private final AnimationEditorPanel animationPanel;

    private boolean animationExpanded;
    private boolean transformExpanded = true;
    private boolean lightExpanded = true;
    private boolean fogExpanded = true;
    private boolean shadowExpanded = true;
    private boolean exclusionsExpanded;
    private boolean nameFocused;
    private int renameCursorIdx;

    private float animationAnimH = -1F;
    private float transformAnimH = -1F;
    private float lightAnimH = -1F;
    private float fogAnimH = -1F;
    private float shadowAnimH = -1F;
    private float exclusionsAnimH = -1F;
    private int scrollY;

    public LightInspectorPanel(LightInstance light, Runnable onUpdate)
    {
        this.light = light;
        this.onUpdate = onUpdate;

        this.trackX = new UITrackpad("X", (float) light.x, -10000F, 10000F, val -> { this.light.x = val; this.notifyUpdate(); });
        this.trackY = new UITrackpad("Y", (float) light.y, -10000F, 10000F, val -> { this.light.y = val; this.notifyUpdate(); });
        this.trackZ = new UITrackpad("Z", (float) light.z, -10000F, 10000F, val -> { this.light.z = val; this.notifyUpdate(); });

        this.trackIntensity = new UITrackpad(UIKeys.PROP_INTENSITY, light.intensity, 0F, 20F, val ->
        {
            this.light.intensity = val;
            this.notifyUpdate();
        }).setArrowStep(0.05F);

        this.colorPicker = new UIColorPicker(light.r, light.g, light.b, () ->
        {
            this.light.r = this.colorPicker.getR();
            this.light.g = this.colorPicker.getG();
            this.light.b = this.colorPicker.getB();
            this.notifyUpdate();
        });

        this.trackBeamStrength = new UITrackpad(UIKeys.PANEL_FOG_DISPERSION, light.beamStrength, 0F, 5F, val ->
        {
            this.light.beamStrength = val;
            this.notifyUpdate();
        }).setArrowStep(0.05F);

        this.trackVlDensity = new UITrackpad(UIKeys.PANEL_FOG_DENSITY, light.vlDensity, 0.005F, 0.5F, val ->
        {
            this.light.vlDensity = val;
            this.notifyUpdate();
        }).setArrowStep(0.005F);

        this.trackAnisotropy = new UITrackpad(UIKeys.PANEL_FOG_ANISOTROPY, light.anisotropy, -0.95F, 0.95F, val ->
        {
            this.light.anisotropy = val;
            this.notifyUpdate();
        }).setArrowStep(0.05F);

        this.trackBulbSize = new UITrackpad(UIKeys.PROP_SHADOW_SOFTNESS_LABEL, light.bulbSize, 0F, 2F, val ->
        {
            this.light.bulbSize = val;
            this.notifyUpdate();
        }).setArrowStep(0.1F);

        this.entitiesOnlySwitch = new UISwitch(UIKeys.PROP_ENTITIES_ONLY, light.entitiesOnly, val -> { this.light.entitiesOnly = val; this.notifyUpdate(); });
        this.blocksOnlySwitch = new UISwitch(UIKeys.PROP_BLOCKS_ONLY, light.blocksOnly, val -> { this.light.blocksOnly = val; this.notifyUpdate(); });
        this.fogSwitch = new UISwitch(UIKeys.PANEL_FOG_ENABLED, light.fogEnabled, val -> { this.light.fogEnabled = val; this.notifyUpdate(); });
        this.shadowSwitch = new UISwitch(UIKeys.PANEL_SHADOW_ENABLED, light.shadowEnabled, val ->
        {
            this.light.shadowEnabled = val;
            this.notifyUpdate();
        });

        this.animationSwitch = new UISwitch(UIKeys.PANEL_FOG_ENABLED, light.animation != null && light.animation.enabled, val ->
        {
            if (this.light.animation == null)
            {
                this.light.animation = new LightAnimation();
            }

            this.light.animation.enabled = val;

            if (this.light.animation.enabled)
            {
                this.light.animation.resetBase();
            }

            this.notifyUpdate();
        });

        this.spotDetailsSection = new SpotDetailsInspectorSection(light, onUpdate);
        this.goboSection = new GoboInspectorSection(light, onUpdate);
        this.profileSection = new ProfileEffectsInspectorSection(light, onUpdate);
        this.animationPanel = new AnimationEditorPanel(light, onUpdate);
    }

    @Override
    public boolean scroll(int mx, int my, double amount)
    {
        if (this.animationExpanded && this.animationPanel != null
            && mx >= this.animationPanel.x && mx < this.animationPanel.x + this.animationPanel.w
            && my >= this.animationPanel.y && my < this.animationPanel.y + this.animationPanel.h)
        {
            return this.animationPanel.scroll(mx, my, amount);
        }

        this.scrollY = Math.max(-800, Math.min(0, this.scrollY + (int) (amount * 16D)));
        return true;
    }

    @Override
    public void render(UIContext ctx)
    {
        int rowStep = InspectorUiHelper.ELEMENT_H + InspectorUiHelper.GAP;

        this.animationAnimH = InspectorUiHelper.animateHeight(this.animationAnimH, this.animationExpanded ? rowStep : 0F);
        this.transformAnimH = InspectorUiHelper.animateHeight(this.transformAnimH, this.transformExpanded ? rowStep * 2 : 0F);
        this.lightAnimH = InspectorUiHelper.animateHeight(this.lightAnimH, this.lightExpanded ? (rowStep * 3 + 110 + InspectorUiHelper.GAP) : 0F);
        this.fogAnimH = InspectorUiHelper.animateHeight(this.fogAnimH, this.fogExpanded ? (this.light.fogEnabled ? rowStep * 4 : rowStep) : 0F);
        this.shadowAnimH = InspectorUiHelper.animateHeight(this.shadowAnimH, this.shadowExpanded ? (this.light.shadowEnabled ? rowStep * 2 : rowStep) : 0F);
        this.exclusionsAnimH = InspectorUiHelper.animateHeight(this.exclusionsAnimH, this.exclusionsExpanded ? rowStep * 2 : 0F);

        this.fogSwitch.setValue(this.light.fogEnabled);
        this.shadowSwitch.setValue(this.light.shadowEnabled);
        this.entitiesOnlySwitch.setValue(this.light.entitiesOnly);
        this.blocksOnlySwitch.setValue(this.light.blocksOnly);
        this.animationSwitch.setValue(this.light.animation != null && this.light.animation.enabled);

        if (!UITheme.isSurfaceBlur())
        {
            ctx.batcher.box(this.x, this.y, this.x + this.w, this.y + this.h, UITheme.surfaceBase());
            ctx.batcher.outline(this.x, this.y, this.x + this.w, this.y + this.h, UITheme.OUTLINE_SUBTLE, 1);
        }

        ctx.batcher.box(this.x, this.y, this.x + this.w, this.y + 22, UITheme.isSurfaceBlur() ? 0x2A000000 : UITheme.surfaceDark());
        ctx.batcher.gradientH(
            this.x,
            this.y,
            this.x + this.w,
            this.y + 22,
            UITheme.withAlpha(UITheme.primaryColor(), 0.14F),
            UITheme.withAlpha(UITheme.secondaryColor(), 0.03F)
        );
        UITheme.drawDividerH(ctx, this.x, this.y + 22, this.w);

        int lightCol = 0xFF000000 | ((int) (this.light.r * 255) << 16) | ((int) (this.light.g * 255) << 8) | (int) (this.light.b * 255);
        String title = this.light.isSpot ? UIKeys.PANEL_SPOT_TITLE.get() : UIKeys.PANEL_POINT_TITLE.get();

        ctx.batcher.box(this.x + 6, this.y + 6, this.x + 10, this.y + 16, lightCol);
        ctx.batcher.icon(this.light.isSpot ? Icons.FRUSTUM : Icons.LIGHT, this.x + 13, this.y + 3, lightCol);
        ctx.batcher.text(title, this.x + 32, this.y + 7, UITheme.TEXT_ACTIVE);
        ctx.batcher.clip(this.x + 2, this.y + 25, this.w - 4, this.h - 27);

        int currentY = this.y + 25 + this.scrollY;

        currentY = this.renderAnimationSection(ctx, currentY);
        currentY = this.renderTransformSection(ctx, currentY, rowStep);
        currentY = this.renderLightSection(ctx, currentY, rowStep);
        currentY = this.spotDetailsSection.render(ctx, this.x, currentY, this.w);
        currentY = this.renderFogSection(ctx, currentY, rowStep);
        currentY = this.renderShadowSection(ctx, currentY, rowStep);
        currentY = this.renderExclusionsSection(ctx, currentY, rowStep);
        currentY = this.goboSection.render(ctx, this.x, currentY, this.w);
        this.profileSection.render(ctx, this.x, currentY, this.w);

        ctx.batcher.unclip();
    }

    @Override
    public boolean mouseClicked(int mx, int my, int btn)
    {
        int relativeMy = my - this.scrollY;
        int currentY = this.y + 25;
        int headerStep = InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;
        int rowStep = InspectorUiHelper.ELEMENT_H + InspectorUiHelper.GAP;

        if (InspectorUiHelper.isHeaderHit(mx, relativeMy, this.x, currentY, this.w))
        {
            this.animationExpanded = !this.animationExpanded;
            return true;
        }

        currentY += headerStep;

        if (this.animationExpanded && this.animationSwitch.mouseClicked(mx, my, btn))
        {
            return true;
        }

        currentY += (int) this.animationAnimH;

        if (InspectorUiHelper.isHeaderHit(mx, relativeMy, this.x, currentY, this.w))
        {
            this.transformExpanded = !this.transformExpanded;
            return true;
        }

        currentY += headerStep;

        if (this.transformExpanded && this.handleTransformClick(mx, my, relativeMy, btn, currentY, rowStep))
        {
            return true;
        }

        currentY += (int) this.transformAnimH;

        if (InspectorUiHelper.isHeaderHit(mx, relativeMy, this.x, currentY, this.w))
        {
            this.lightExpanded = !this.lightExpanded;
            return true;
        }

        currentY += headerStep;

        if (this.lightExpanded && this.handleLightSectionClick(mx, my, relativeMy, btn, currentY, rowStep))
        {
            return true;
        }

        currentY += (int) this.lightAnimH;

        if (this.spotDetailsSection.mouseClicked(mx, my, relativeMy, btn, this.x, currentY, this.w))
        {
            return true;
        }

        currentY += headerStep + (int) this.getExpectedSpotHeight();

        if (InspectorUiHelper.isHeaderHit(mx, relativeMy, this.x, currentY, this.w))
        {
            this.fogExpanded = !this.fogExpanded;
            return true;
        }

        currentY += headerStep;

        if (this.fogExpanded)
        {
            if (this.fogSwitch.mouseClicked(mx, my, btn))
            {
                return true;
            }

            if (this.light.fogEnabled && (this.trackBeamStrength.mouseClicked(mx, my, btn)
                || this.trackVlDensity.mouseClicked(mx, my, btn)
                || this.trackAnisotropy.mouseClicked(mx, my, btn)))
            {
                return true;
            }
        }

        currentY += (int) this.fogAnimH;

        if (InspectorUiHelper.isHeaderHit(mx, relativeMy, this.x, currentY, this.w))
        {
            this.shadowExpanded = !this.shadowExpanded;
            return true;
        }

        currentY += headerStep;

        if (this.shadowExpanded)
        {
            if (this.shadowSwitch.mouseClicked(mx, my, btn))
            {
                return true;
            }

            if (this.light.shadowEnabled && this.trackBulbSize.mouseClicked(mx, my, btn))
            {
                return true;
            }
        }

        currentY += (int) this.shadowAnimH;

        if (InspectorUiHelper.isHeaderHit(mx, relativeMy, this.x, currentY, this.w))
        {
            this.exclusionsExpanded = !this.exclusionsExpanded;
            return true;
        }

        currentY += headerStep;

        if (this.exclusionsExpanded && (this.entitiesOnlySwitch.mouseClicked(mx, my, btn) || this.blocksOnlySwitch.mouseClicked(mx, my, btn)))
        {
            return true;
        }

        currentY += (int) this.exclusionsAnimH;

        if (this.goboSection.mouseClicked(mx, my, relativeMy, btn, this.x, currentY, this.w))
        {
            return true;
        }

        currentY += (int) this.goboSection.getOccupiedHeight();
        return this.profileSection.mouseClicked(mx, my, relativeMy, btn, this.x, currentY, this.w);
    }

    @Override
    public boolean mouseReleased(int mx, int my, int btn)
    {
        return this.trackX.mouseReleased(mx, my, btn)
            || this.trackY.mouseReleased(mx, my, btn)
            || this.trackZ.mouseReleased(mx, my, btn)
            || this.trackIntensity.mouseReleased(mx, my, btn)
            || this.colorPicker.mouseReleased(mx, my, btn)
            || this.trackBeamStrength.mouseReleased(mx, my, btn)
            || this.trackVlDensity.mouseReleased(mx, my, btn)
            || this.trackAnisotropy.mouseReleased(mx, my, btn)
            || this.trackBulbSize.mouseReleased(mx, my, btn)
            || this.spotDetailsSection.mouseReleased(mx, my, btn)
            || this.goboSection.mouseReleased(mx, my, btn)
            || this.profileSection.mouseReleased(mx, my, btn)
            || this.animationPanel.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy)
    {
        return this.trackX.mouseDragged(mx, my, btn, dx, dy)
            || this.trackY.mouseDragged(mx, my, btn, dx, dy)
            || this.trackZ.mouseDragged(mx, my, btn, dx, dy)
            || this.trackIntensity.mouseDragged(mx, my, btn, dx, dy)
            || this.colorPicker.mouseDragged(mx, my, btn, dx, dy)
            || this.trackBeamStrength.mouseDragged(mx, my, btn, dx, dy)
            || this.trackVlDensity.mouseDragged(mx, my, btn, dx, dy)
            || this.trackAnisotropy.mouseDragged(mx, my, btn, dx, dy)
            || this.trackBulbSize.mouseDragged(mx, my, btn, dx, dy)
            || this.spotDetailsSection.mouseDragged(mx, my, btn, dx, dy)
            || this.goboSection.mouseDragged(mx, my, btn, dx, dy)
            || this.profileSection.mouseDragged(mx, my, btn, dx, dy)
            || this.animationPanel.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean keyPressed(int key, int scan, int action)
    {
        if (this.nameFocused)
        {
            if (key == CalInputKeys.KEY_LEFT && this.renameCursorIdx > 0)
            {
                this.renameCursorIdx--;
            }
            else if (key == CalInputKeys.KEY_RIGHT && this.renameCursorIdx < this.light.name.length())
            {
                this.renameCursorIdx++;
            }
            else if (key == CalInputKeys.KEY_BACKSPACE && this.renameCursorIdx > 0)
            {
                this.light.name = this.light.name.substring(0, this.renameCursorIdx - 1) + this.light.name.substring(this.renameCursorIdx);
                this.renameCursorIdx--;
            }
            else if (key == CalInputKeys.KEY_DELETE && this.renameCursorIdx < this.light.name.length())
            {
                this.light.name = this.light.name.substring(0, this.renameCursorIdx) + this.light.name.substring(this.renameCursorIdx + 1);
            }
            else if (key == CalInputKeys.KEY_ENTER || key == CalInputKeys.KEY_ESCAPE)
            {
                this.nameFocused = false;
            }

            return true;
        }

        if (UITrackpad.activeEditingTrackpad != null && UITrackpad.activeEditingTrackpad.handleKeyPressed(key, scan, action))
        {
            return true;
        }

        return this.lightExpanded && this.colorPicker != null && this.colorPicker.keyPressed(key, scan, action);
    }

    @Override
    public boolean charTyped(char chr, int modifiers)
    {
        if (this.nameFocused)
        {
            if (chr >= 32 && chr < 127)
            {
                if (this.light.name == null)
                {
                    this.light.name = "";
                }

                this.light.name = this.light.name.substring(0, this.renameCursorIdx) + chr + this.light.name.substring(this.renameCursorIdx);
                this.renameCursorIdx++;
            }

            return true;
        }

        if (UITrackpad.activeEditingTrackpad != null && UITrackpad.activeEditingTrackpad.handleCharTyped(chr, modifiers))
        {
            return true;
        }

        return this.lightExpanded && this.colorPicker != null && this.colorPicker.charTyped(chr, modifiers);
    }

    private int renderAnimationSection(UIContext ctx, int currentY)
    {
        InspectorUiHelper.drawAccordionHeader(ctx, this.x, currentY, this.w, this.animationExpanded, Icons.FILM, UITheme.TEXT_SECONDARY, UIKeys.ANIMATIONS.get(), 0, 0);
        currentY += InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;

        int animH = (int) this.animationAnimH;

        if (animH > 0)
        {
            ctx.batcher.clip(this.x + 2, currentY, this.w - 4, animH);
            this.animationSwitch.resize(this.x, currentY, this.w, InspectorUiHelper.ELEMENT_H);
            this.animationSwitch.render(ctx);
            ctx.batcher.unclip();
            currentY += animH;
        }

        return currentY;
    }

    private int renderTransformSection(UIContext ctx, int currentY, int rowStep)
    {
        InspectorUiHelper.drawAccordionHeader(ctx, this.x, currentY, this.w, this.transformExpanded, Icons.MOVE_TO, UITheme.TEXT_SECONDARY, UIKeys.TRANSFORM.get(), 0, 0);
        currentY += InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;

        int animH = (int) this.transformAnimH;

        if (animH > 0)
        {
            ctx.batcher.clip(this.x + 2, currentY, this.w - 4, animH);
            ctx.batcher.icon(Icons.ALL_DIRECTIONS, this.x + 10, currentY, 0xFFFFFFFF);

            int startX = this.x + 30;
            int colW = (this.w - 44) / 3;

            this.trackX.resize(startX, currentY, colW, InspectorUiHelper.ELEMENT_H);
            this.trackX.setValue((float) this.light.x);
            this.trackX.render(ctx);

            this.trackY.resize(startX + colW + 2, currentY, colW, InspectorUiHelper.ELEMENT_H);
            this.trackY.setValue((float) this.light.y);
            this.trackY.render(ctx);

            this.trackZ.resize(startX + (colW + 2) * 2, currentY, colW, InspectorUiHelper.ELEMENT_H);
            this.trackZ.setValue((float) this.light.z);
            this.trackZ.render(ctx);

            InspectorUiHelper.drawCenteredButton(ctx, this.x, currentY + rowStep, this.w, UIKeys.PROP_PLACE_HERE.get());
            ctx.batcher.unclip();
            currentY += animH;
        }

        return currentY;
    }

    private int renderLightSection(UIContext ctx, int currentY, int rowStep)
    {
        InspectorUiHelper.drawAccordionHeader(ctx, this.x, currentY, this.w, this.lightExpanded, Icons.LIGHT, UITheme.TEXT_SECONDARY, UIKeys.LIGHT_SETTINGS.get(), 0, 0);
        currentY += InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;

        int animH = (int) this.lightAnimH;

        if (animH > 0)
        {
            ctx.batcher.clip(this.x + 2, currentY, this.w - 4, animH);
            this.renderNameInput(ctx, currentY);

            int drawY = currentY + rowStep;

            this.renderTypeSwitchButtons(ctx, drawY);
            drawY += rowStep;

            this.trackIntensity.resize(this.x + 10, drawY, this.w - 20, InspectorUiHelper.ELEMENT_H);
            this.trackIntensity.setValue(this.light.intensity);
            this.trackIntensity.render(ctx);
            drawY += rowStep;

            this.colorPicker.resize(this.x + 10, drawY, this.w - 20, 110);
            this.colorPicker.setColors(this.light.r, this.light.g, this.light.b);
            this.colorPicker.render(ctx);

            ctx.batcher.unclip();
            currentY += animH;
        }

        return currentY;
    }

    private void renderNameInput(UIContext ctx, int yPos)
    {
        ctx.batcher.box(this.x + 10, yPos, this.x + this.w - 10, yPos + InspectorUiHelper.ELEMENT_H, UITheme.SURFACE_RECESSED);
        ctx.batcher.outline(this.x + 10, yPos, this.x + this.w - 10, yPos + InspectorUiHelper.ELEMENT_H, this.nameFocused ? UITheme.ACCENT_PRIMARY : UITheme.OUTLINE_CONTROL, 1);

        String nameText = this.light.name == null ? "" : this.light.name;

        if (nameText.isEmpty() && !this.nameFocused)
        {
            ctx.batcher.text(UIKeys.RENAME_PLACEHOLDER.get(), this.x + 16, yPos + 4, UITheme.TEXT_MUTED);
        }
        else
        {
            ctx.batcher.text(nameText, this.x + 16, yPos + 4, UITheme.TEXT_ACTIVE);

            if (this.nameFocused && System.currentTimeMillis() / 500L % 2L == 0L)
            {
                int safeIdx = Math.min(this.renameCursorIdx, nameText.length());
                int cursorX = this.x + 16 + CalPlatform.textWidth(nameText.substring(0, safeIdx));

                ctx.batcher.box(cursorX, yPos + 3, cursorX + 1, yPos + 13, UITheme.TEXT_ACTIVE);
            }
        }
    }

    private void renderTypeSwitchButtons(UIContext ctx, int drawY)
    {
        int btnW = (this.w - 22) / 2;

        this.renderTypeButton(ctx, this.x + 10, drawY, btnW, UIKeys.TYPE_POINT.get(), !this.light.isSpot);
        this.renderTypeButton(ctx, this.x + 10 + btnW + 2, drawY, btnW, UIKeys.TYPE_SPOT.get(), this.light.isSpot);
    }

    private void renderTypeButton(UIContext ctx, int btnX, int btnY, int btnW, String label, boolean active)
    {
        boolean hover = ctx.mouseX >= btnX && ctx.mouseX < btnX + btnW && ctx.mouseY >= btnY && ctx.mouseY < btnY + InspectorUiHelper.ELEMENT_H;
        int textW = CalPlatform.textWidth(label);

        UITheme.drawSurfaceButton(ctx, btnX, btnY, btnW, InspectorUiHelper.ELEMENT_H, UITheme.ACCENT_PRIMARY, active, hover);
        ctx.batcher.text(label, btnX + (btnW - textW) / 2, btnY + 4, (active || hover) ? UITheme.TEXT_ACTIVE : UITheme.TEXT_SECONDARY);
    }

    private int renderFogSection(UIContext ctx, int currentY, int rowStep)
    {
        InspectorUiHelper.drawAccordionHeader(ctx, this.x, currentY, this.w, this.fogExpanded, Icons.PARTICLE, UITheme.TEXT_SECONDARY, UIKeys.PANEL_VOLUMETRIC_FOG.get(), 0, 0);
        currentY += InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;

        int animH = (int) this.fogAnimH;

        if (animH > 0)
        {
            ctx.batcher.clip(this.x + 2, currentY, this.w - 4, animH);
            this.fogSwitch.resize(this.x, currentY, this.w, InspectorUiHelper.ELEMENT_H);
            this.fogSwitch.render(ctx);

            if (this.light.fogEnabled)
            {
                int drawY = currentY + rowStep;

                this.trackBeamStrength.resize(this.x + 10, drawY, this.w - 20, InspectorUiHelper.ELEMENT_H);
                this.trackBeamStrength.setValue(this.light.beamStrength);
                this.trackBeamStrength.render(ctx);
                drawY += rowStep;

                this.trackVlDensity.resize(this.x + 10, drawY, this.w - 20, InspectorUiHelper.ELEMENT_H);
                this.trackVlDensity.setValue(this.light.vlDensity);
                this.trackVlDensity.render(ctx);
                drawY += rowStep;

                this.trackAnisotropy.resize(this.x + 10, drawY, this.w - 20, InspectorUiHelper.ELEMENT_H);
                this.trackAnisotropy.setValue(this.light.anisotropy);
                this.trackAnisotropy.render(ctx);
            }

            ctx.batcher.unclip();
            currentY += animH;
        }

        return currentY;
    }

    private int renderShadowSection(UIContext ctx, int currentY, int rowStep)
    {
        InspectorUiHelper.drawAccordionHeader(ctx, this.x, currentY, this.w, this.shadowExpanded, Icons.FADING, UITheme.TEXT_SECONDARY, UIKeys.PANEL_SHADOWS.get(), 0, 0);
        currentY += InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;

        int animH = (int) this.shadowAnimH;

        if (animH > 0)
        {
            ctx.batcher.clip(this.x + 2, currentY, this.w - 4, animH);
            this.shadowSwitch.resize(this.x, currentY, this.w, InspectorUiHelper.ELEMENT_H);
            this.shadowSwitch.render(ctx);

            if (this.light.shadowEnabled)
            {
                this.trackBulbSize.resize(this.x + 10, currentY + rowStep, this.w - 20, InspectorUiHelper.ELEMENT_H);
                this.trackBulbSize.setValue(this.light.bulbSize);
                this.trackBulbSize.render(ctx);
            }

            ctx.batcher.unclip();
            currentY += animH;
        }

        return currentY;
    }

    private int renderExclusionsSection(UIContext ctx, int currentY, int rowStep)
    {
        InspectorUiHelper.drawAccordionHeader(ctx, this.x, currentY, this.w, this.exclusionsExpanded, Icons.INVISIBLE, UITheme.TEXT_SECONDARY, UIKeys.PANEL_EXCLUSIONS.get(), 0, 0);
        currentY += InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;

        int animH = (int) this.exclusionsAnimH;

        if (animH > 0)
        {
            ctx.batcher.clip(this.x + 2, currentY, this.w - 4, animH);
            this.entitiesOnlySwitch.resize(this.x, currentY, this.w, InspectorUiHelper.ELEMENT_H);
            this.entitiesOnlySwitch.render(ctx);
            this.blocksOnlySwitch.resize(this.x, currentY + rowStep, this.w, InspectorUiHelper.ELEMENT_H);
            this.blocksOnlySwitch.render(ctx);
            ctx.batcher.unclip();
            currentY += animH;
        }

        return currentY;
    }

    private boolean handleTransformClick(int mx, int my, int relativeMy, int btn, int currentY, int rowStep)
    {
        if (this.trackX.mouseClicked(mx, my, btn) || this.trackY.mouseClicked(mx, my, btn) || this.trackZ.mouseClicked(mx, my, btn))
        {
            return true;
        }

        if (InspectorUiHelper.isRowButtonHit(mx, relativeMy, this.x, currentY + rowStep, this.w))
        {
            MinecraftClient mc = MinecraftClient.getInstance();

            if (mc.player != null)
            {
                UndoManager.pushState();
                this.light.x = (float) mc.player.getX();
                this.light.y = (float) mc.player.getEyeY();
                this.light.z = (float) mc.player.getZ();
                this.notifyUpdate();
            }

            return true;
        }

        return false;
    }

    private boolean handleLightSectionClick(int mx, int my, int relativeMy, int btn, int currentY, int rowStep)
    {
        if (InspectorUiHelper.isRowButtonHit(mx, relativeMy, this.x, currentY, this.w))
        {
            this.nameFocused = true;

            if (this.light.name == null)
            {
                this.light.name = "";
            }

            this.renameCursorIdx = this.light.name.length();
            return true;
        }

        this.nameFocused = false;

        int drawY = currentY + rowStep;
        int btnW = (this.w - 22) / 2;

        if (mx >= this.x + 10 && mx < this.x + 10 + btnW && relativeMy >= drawY && relativeMy < drawY + InspectorUiHelper.ELEMENT_H)
        {
            if (this.light.isSpot)
            {
                LightManager.INSTANCE.convertLightType(this.light.id, false);
            }

            return true;
        }

        if (mx >= this.x + 10 + btnW + 2 && mx < this.x + this.w - 10 && relativeMy >= drawY && relativeMy < drawY + InspectorUiHelper.ELEMENT_H)
        {
            if (!this.light.isSpot)
            {
                LightManager.INSTANCE.convertLightType(this.light.id, true);
            }

            return true;
        }

        return this.trackIntensity.mouseClicked(mx, my, btn) || this.colorPicker.mouseClicked(mx, my, btn);
    }

    private float getExpectedSpotHeight()
    {
        /* Keep click hit-testing aligned with rendered SpotDetailsInspectorSection animated height */
        int rowStep = InspectorUiHelper.ELEMENT_H + InspectorUiHelper.GAP;

        return this.light.isSpot ? rowStep * 6 : rowStep;
    }

    private void notifyUpdate()
    {
        if (this.onUpdate != null)
        {
            this.onUpdate.run();
        }
    }
}
