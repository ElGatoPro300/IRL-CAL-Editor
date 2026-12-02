package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.EditorSettings;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIKeys;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.elements.UIColorPicker;
import elgatopro300.irlcal.ui.theme.UIThemePalette;

import java.util.Locale;

/**
 * BBS CML 3.0-styled Appearance settings tab ({@code Apariencia}):
 * two collapsible cards ({@code Language & Theme} and {@code Interface & Controls}),
 * two-column property rows, live primary/secondary hex color pickers, gradient sliders,
 * switches, and checkmark language dropdown.
 */
public class SettingsAppearanceTab
{
    private static final int ROW_H = 22;
    private static final int CARD_HEADER_H = 20;
    private static final int CONTROL_W = 136;
    private static final int LANG_COL_W = 176;
    private static final int LANG_ITEM_H = 18;
    private static final int LANG_COLS = 2;

    private static final String[] LANG_CODES = {
        "", "ar_ar", "az_az", "zh_cn", "zh_tw", "de_de", "en_us", "es_es",
        "fa_ir", "fr_fr", "he_il", "hu_hu", "id_id", "ko_kr", "pl_pl", "pt_br",
        "pt_pt", "ru_ru", "th_th", "tr_tr", "uk_ua", "vi_vn", "ur_pk"
    };
    private static final String[] LANG_LABELS = {
        "Minecraft (auto)", "العربية (ar_AR)", "Azərbaycan (az_AZ)", "中文 (zh_CN)",
        "中文 (繁體) (zh_TW)", "Deutsch (de_DE)", "English (en_US)", "Español (es_ES)",
        "فارسی (fa_IR)", "Français (fr_FR)", "עברית (he_IL)", "Magyar (hu_HU)",
        "Bahasa Indonesia (id_ID)", "한국어 (ko_KR)", "Polski (pl_PL)", "Português (pt_BR)",
        "Português (pt_PT)", "Русский (ru_RU)", "ภาษาไทย (th_TH)", "Türkçe (tr_TR)",
        "Українська (uk_UA)", "Tiếng Việt (vi_VN)", "اردو (ur_PK)"
    };

    private boolean langThemeExpanded = true;
    private boolean controlsExpanded = true;
    private boolean showLanguageDropdown;
    private int activeColorPickerTarget; /* 0 = none, 1 = primary, 2 = secondary */
    private UIColorPicker colorPicker;
    private boolean draggingScaleSlider;
    private boolean draggingGizmoSlider;

    public void closePopovers()
    {
        this.showLanguageDropdown = false;
        this.activeColorPickerTarget = 0;
        this.draggingScaleSlider = false;
        this.draggingGizmoSlider = false;
    }

    public boolean hasActivePopover()
    {
        return this.showLanguageDropdown || this.activeColorPickerTarget != 0;
    }

    public void render(UIContext ctx, int x, int y, int w)
    {
        int curY = y;
        int rightColX = x + w - CONTROL_W - 6;

        /* Card 1: Language & Theme */
        boolean hoverCard1 = this.hit(ctx.mouseX, ctx.mouseY, x, curY, w, CARD_HEADER_H);
        UITheme.drawCardHeader(ctx, x, curY, w, CARD_HEADER_H, UIKeys.SETTINGS_CARD_LANG_THEME.get(), 7, this.langThemeExpanded, UITheme.primaryColor(), hoverCard1);
        curY += CARD_HEADER_H + 6;

        if (this.langThemeExpanded)
        {
            /* Language row */
            ctx.batcher.text(UIKeys.LANGUAGE.get(), x + 6, curY + 5, UITheme.TEXT_PRIMARY);
            boolean hoverLang = this.hit(ctx.mouseX, ctx.mouseY, rightColX, curY, CONTROL_W, 18);
            UITheme.drawSurfaceButton(ctx, rightColX, curY, CONTROL_W, 18, UITheme.ACCENT_PRIMARY, this.showLanguageDropdown, hoverLang);
            String langLabel = UITheme.trimToWidth(this.currentLanguageLabel(), CONTROL_W - 22);
            ctx.batcher.text(langLabel, rightColX + 6, curY + 5, UITheme.TEXT_ACTIVE);
            if (Icons.VERTICAL_ARROW != null)
            {
                ctx.batcher.icon(Icons.VERTICAL_ARROW, rightColX + CONTROL_W - 16, curY + 1, UITheme.TEXT_SECONDARY);
            }
            curY += ROW_H;

            /* Primary Color */
            ctx.batcher.text(UIKeys.THEME_PRIMARY_COLOR.get(), x + 6, curY + 5, UITheme.TEXT_PRIMARY);
            boolean hoverPri = this.hit(ctx.mouseX, ctx.mouseY, rightColX, curY, CONTROL_W, 18);
            UITheme.drawHexColorButton(ctx, rightColX, curY, CONTROL_W, 18, EditorSettings.INSTANCE.primaryColor, hoverPri || this.activeColorPickerTarget == 1);
            curY += ROW_H;

            /* Secondary Color */
            ctx.batcher.text(UIKeys.THEME_SECONDARY_COLOR.get(), x + 6, curY + 5, UITheme.TEXT_PRIMARY);
            boolean hoverSec = this.hit(ctx.mouseX, ctx.mouseY, rightColX, curY, CONTROL_W, 18);
            UITheme.drawHexColorButton(ctx, rightColX, curY, CONTROL_W, 18, EditorSettings.INSTANCE.secondaryColor, hoverSec || this.activeColorPickerTarget == 2);
            curY += ROW_H;

            /* Quick accent presets */
            ctx.batcher.text(UIKeys.THEME_ACCENT.get(), x + 6, curY + 5, UITheme.TEXT_SECONDARY);
            int swatchW = 19;
            for (int i = 0; i < UIThemePalette.PRESET_PRIMARY.length; i++)
            {
                int sx = rightColX + i * (swatchW + 4);
                int pCol = UIThemePalette.opaque(UIThemePalette.PRESET_PRIMARY[i]);
                int sCol = UIThemePalette.opaque(UIThemePalette.PRESET_SECONDARY[i]);
                boolean active = (EditorSettings.INSTANCE.primaryColor & 0x00FFFFFF) == UIThemePalette.PRESET_PRIMARY[i];
                boolean hoverSw = this.hit(ctx.mouseX, ctx.mouseY, sx, curY + 1, swatchW, 16);

                ctx.batcher.gradientH(sx, curY + 1, sx + swatchW, curY + 17, pCol, sCol);
                ctx.batcher.outline(sx, curY + 1, sx + swatchW, curY + 17, active ? UITheme.TEXT_ACTIVE : (hoverSw ? UITheme.TEXT_PRIMARY : UITheme.outlineControl()), active ? 2 : 1);
            }
            curY += ROW_H;

            /* Colored UI switch */
            this.renderSwitchRow(ctx, x, curY, w, UIKeys.THEME_COLORED_UI.get(), EditorSettings.INSTANCE.coloredUI);
            curY += ROW_H;

            /* Surface Blur switch */
            this.renderSwitchRow(ctx, x, curY, w, UIKeys.THEME_SURFACE_BLUR.get(), EditorSettings.INSTANCE.surfaceBlur);
            curY += ROW_H;

            /* Animated UI switch */
            this.renderSwitchRow(ctx, x, curY, w, UIKeys.THEME_ANIMATED_UI.get(), !EditorSettings.INSTANCE.simplifyAnimations);
            curY += ROW_H + 6;
        }

        /* Card 2: Interface & Controls */
        boolean hoverCard2 = this.hit(ctx.mouseX, ctx.mouseY, x, curY, w, CARD_HEADER_H);
        UITheme.drawCardHeader(ctx, x, curY, w, CARD_HEADER_H, UIKeys.SETTINGS_CARD_CONTROLS.get(), 4, this.controlsExpanded, 0xFF00C896, hoverCard2);
        curY += CARD_HEADER_H + 6;

        if (this.controlsExpanded)
        {
            /* GUI Scale slider */
            ctx.batcher.text(UIKeys.GUI_SCALE.get(), x + 6, curY + 5, UITheme.TEXT_PRIMARY);
            String scaleStr = String.valueOf(EditorSettings.INSTANCE.guiScale);
            ctx.batcher.text(scaleStr, rightColX - 24, curY + 5, UITheme.TEXT_ACTIVE);
            float scaleT = Math.max(0F, Math.min(1F, (EditorSettings.INSTANCE.guiScale - 1F) / 3F));
            boolean hoverScale = this.hit(ctx.mouseX, ctx.mouseY, rightColX, curY, CONTROL_W, 18);
            UITheme.drawGradientSlider(ctx, rightColX, curY + 2, CONTROL_W, 14, scaleT, hoverScale || this.draggingScaleSlider);
            curY += ROW_H;

            /* Gizmo Size slider */
            ctx.batcher.text(UIKeys.GIZMO_SIZE.get(), x + 6, curY + 5, UITheme.TEXT_PRIMARY);
            String gizmoStr = String.format(Locale.ROOT, "%.1f", EditorSettings.INSTANCE.gizmoSize);
            ctx.batcher.text(gizmoStr, rightColX - 30, curY + 5, UITheme.TEXT_ACTIVE);
            float gizmoT = Math.max(0F, Math.min(1F, EditorSettings.INSTANCE.gizmoSize / 20F));
            boolean hoverGizmo = this.hit(ctx.mouseX, ctx.mouseY, rightColX, curY, CONTROL_W, 18);
            UITheme.drawGradientSlider(ctx, rightColX, curY + 2, CONTROL_W, 14, gizmoT, hoverGizmo || this.draggingGizmoSlider);
            curY += ROW_H;

            /* Time Unit segmented */
            ctx.batcher.text(UIKeys.TIME_UNIT.get(), x + 6, curY + 5, UITheme.TEXT_PRIMARY);
            SettingsEngineTabs.drawSegmentedBar(
                ctx,
                rightColX,
                curY,
                CONTROL_W,
                18,
                new String[] { UIKeys.TICKS.get(), UIKeys.SECONDS.get() },
                EditorSettings.INSTANCE.durationMode.equals("ticks") ? 0 : 1
            );
            curY += ROW_H;

            /* Show Debug Coords */
            this.renderSwitchRow(ctx, x, curY, w, UIKeys.SHOW_DEBUG_COORDS.get(), EditorSettings.INSTANCE.showDebugCoords);
        }
    }

    public void renderOverlays(UIContext ctx, int x, int y, int w)
    {
        int rightColX = x + w - CONTROL_W - 6;

        if (this.showLanguageDropdown)
        {
            this.renderLanguageDropdown(ctx, rightColX - (LANG_COL_W * LANG_COLS - CONTROL_W), y + CARD_HEADER_H + 24);
        }

        if (this.activeColorPickerTarget != 0 && this.colorPicker != null)
        {
            int pickerW = 196;
            int pickerH = 122;
            int px = Math.max(x, x + w - pickerW - 6);
            int py = y + CARD_HEADER_H + (this.activeColorPickerTarget == 1 ? 48 : 70);

            UITheme.drawContextMenuPanel(ctx, px - 6, py - 6, pickerW + 12, pickerH + 12);
            this.colorPicker.resize(px, py, pickerW, pickerH);
            this.colorPicker.render(ctx);
        }
    }

    public boolean mouseClicked(int mx, int my, int btn, int x, int y, int w)
    {
        int rightColX = x + w - CONTROL_W - 6;

        if (this.showLanguageDropdown)
        {
            return this.handleLanguageDropdownClick(mx, my, rightColX - (LANG_COL_W * LANG_COLS - CONTROL_W), y + CARD_HEADER_H + 24);
        }

        if (this.activeColorPickerTarget != 0 && this.colorPicker != null)
        {
            int pickerW = 196;
            int pickerH = 122;
            int px = Math.max(x, x + w - pickerW - 6);
            int py = y + CARD_HEADER_H + (this.activeColorPickerTarget == 1 ? 48 : 70);

            if (this.hit(mx, my, px - 6, py - 6, pickerW + 12, pickerH + 12))
            {
                this.colorPicker.mouseClicked(mx, my, btn);
                return true;
            }

            this.activeColorPickerTarget = 0;
            return true;
        }

        int curY = y;

        if (this.hit(mx, my, x, curY, w, CARD_HEADER_H))
        {
            this.langThemeExpanded = !this.langThemeExpanded;
            return true;
        }

        curY += CARD_HEADER_H + 6;

        if (this.langThemeExpanded)
        {
            if (this.hit(mx, my, rightColX, curY, CONTROL_W, 18))
            {
                this.showLanguageDropdown = true;
                return true;
            }
            curY += ROW_H;

            if (this.hit(mx, my, rightColX, curY, CONTROL_W, 18))
            {
                this.openColorPicker(1, EditorSettings.INSTANCE.primaryColor);
                return true;
            }
            curY += ROW_H;

            if (this.hit(mx, my, rightColX, curY, CONTROL_W, 18))
            {
                this.openColorPicker(2, EditorSettings.INSTANCE.secondaryColor);
                return true;
            }
            curY += ROW_H;

            int swatchW = 19;
            for (int i = 0; i < UIThemePalette.PRESET_PRIMARY.length; i++)
            {
                int sx = rightColX + i * (swatchW + 4);
                if (this.hit(mx, my, sx, curY + 1, swatchW, 16))
                {
                    EditorSettings.INSTANCE.primaryColor = UIThemePalette.PRESET_PRIMARY[i];
                    EditorSettings.INSTANCE.secondaryColor = UIThemePalette.PRESET_SECONDARY[i];
                    EditorSettings.INSTANCE.save();
                    return true;
                }
            }
            curY += ROW_H;

            if (this.hit(mx, my, x, curY, w, 18))
            {
                EditorSettings.INSTANCE.coloredUI = !EditorSettings.INSTANCE.coloredUI;
                EditorSettings.INSTANCE.save();
                return true;
            }
            curY += ROW_H;

            if (this.hit(mx, my, x, curY, w, 18))
            {
                EditorSettings.INSTANCE.surfaceBlur = !EditorSettings.INSTANCE.surfaceBlur;
                EditorSettings.INSTANCE.save();
                return true;
            }
            curY += ROW_H;

            if (this.hit(mx, my, x, curY, w, 18))
            {
                EditorSettings.INSTANCE.simplifyAnimations = !EditorSettings.INSTANCE.simplifyAnimations;
                EditorSettings.INSTANCE.save();
                return true;
            }
            curY += ROW_H + 6;
        }

        if (this.hit(mx, my, x, curY, w, CARD_HEADER_H))
        {
            this.controlsExpanded = !this.controlsExpanded;
            return true;
        }

        curY += CARD_HEADER_H + 6;

        if (this.controlsExpanded)
        {
            if (this.hit(mx, my, rightColX - 4, curY, CONTROL_W + 8, 18))
            {
                this.applyScaleSlider(mx, rightColX);
                this.draggingScaleSlider = true;
                return true;
            }
            curY += ROW_H;

            if (this.hit(mx, my, rightColX - 4, curY, CONTROL_W + 8, 18))
            {
                this.applyGizmoSlider(mx, rightColX);
                this.draggingGizmoSlider = true;
                return true;
            }
            curY += ROW_H;

            if (SettingsEngineTabs.handleSegmentedClick(mx, my, rightColX, curY, CONTROL_W, 18, 2, i ->
            {
                EditorSettings.INSTANCE.durationMode = i == 0 ? "ticks" : "seconds";
                EditorSettings.INSTANCE.save();
            }))
            {
                return true;
            }
            curY += ROW_H;

            if (this.hit(mx, my, x, curY, w, 18))
            {
                EditorSettings.INSTANCE.showDebugCoords = !EditorSettings.INSTANCE.showDebugCoords;
                EditorSettings.INSTANCE.save();
                return true;
            }
        }

        return false;
    }

    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy, int x, int w)
    {
        if (this.activeColorPickerTarget != 0 && this.colorPicker != null)
        {
            return this.colorPicker.mouseDragged(mx, my, btn, dx, dy);
        }

        int rightColX = x + w - CONTROL_W - 6;

        if (btn == 0 && this.draggingScaleSlider)
        {
            this.applyScaleSlider((int) mx, rightColX);
            return true;
        }

        if (btn == 0 && this.draggingGizmoSlider)
        {
            this.applyGizmoSlider((int) mx, rightColX);
            return true;
        }

        return false;
    }

    public void mouseReleased(int mx, int my, int btn)
    {
        this.draggingScaleSlider = false;
        this.draggingGizmoSlider = false;

        if (this.activeColorPickerTarget != 0 && this.colorPicker != null)
        {
            this.colorPicker.mouseReleased(mx, my, btn);
        }
    }

    public boolean keyPressed(int keyCode)
    {
        return this.activeColorPickerTarget != 0 && this.colorPicker != null && this.colorPicker.keyPressed(keyCode, 0, 0);
    }

    public boolean charTyped(char chr)
    {
        return this.activeColorPickerTarget != 0 && this.colorPicker != null && this.colorPicker.charTyped(chr, 0);
    }

    private void openColorPicker(int target, int rgb)
    {
        this.activeColorPickerTarget = target;
        float r = ((rgb >> 16) & 0xFF) / 255F;
        float g = ((rgb >> 8) & 0xFF) / 255F;
        float b = (rgb & 0xFF) / 255F;

        this.colorPicker = new UIColorPicker(r, g, b, () ->
        {
            int nr = Math.max(0, Math.min(255, Math.round(this.colorPicker.getR() * 255F)));
            int ng = Math.max(0, Math.min(255, Math.round(this.colorPicker.getG() * 255F)));
            int nb = Math.max(0, Math.min(255, Math.round(this.colorPicker.getB() * 255F)));
            int packed = (nr << 16) | (ng << 8) | nb;

            if (this.activeColorPickerTarget == 1)
            {
                EditorSettings.INSTANCE.primaryColor = packed;
            }
            else if (this.activeColorPickerTarget == 2)
            {
                EditorSettings.INSTANCE.secondaryColor = packed;
            }

            EditorSettings.INSTANCE.save();
        });
    }

    private void applyScaleSlider(int mx, int rightColX)
    {
        float t = Math.max(0F, Math.min(1F, (float) (mx - rightColX) / (float) CONTROL_W));
        int scale = 1 + Math.round(t * 3F);

        if (EditorSettings.INSTANCE.guiScale != scale)
        {
            EditorSettings.INSTANCE.guiScale = scale;
            EditorSettings.INSTANCE.save();
            CalPlatform.applyGuiScale(scale);
        }
    }

    private void applyGizmoSlider(int mx, int rightColX)
    {
        float t = Math.max(0F, Math.min(1F, (float) (mx - rightColX) / (float) CONTROL_W));

        EditorSettings.INSTANCE.gizmoSize = Math.round(t * 200F) / 10F;
        EditorSettings.INSTANCE.save();
    }

    private void renderSwitchRow(UIContext ctx, int x, int y, int w, String label, boolean on)
    {
        boolean hover = this.hit(ctx.mouseX, ctx.mouseY, x, y, w, 18);

        ctx.batcher.text(label, x + 6, y + 5, hover ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
        UITheme.drawToggleControl(ctx, x + w - 30, y + 3, 24, 12, on ? 1F : 0F, hover ? 1F : 0F, UITheme.ACCENT_PRIMARY);
    }

    private void renderLanguageDropdown(UIContext ctx, int dropX, int dropY)
    {
        int rows = (LANG_LABELS.length + LANG_COLS - 1) / LANG_COLS;
        int dropW = LANG_COL_W * LANG_COLS;
        int dropH = LANG_ITEM_H * rows + 4;

        UITheme.drawContextMenuPanel(ctx, dropX, dropY, dropW, dropH);

        String currentCode = EditorSettings.INSTANCE.language == null ? "" : EditorSettings.INSTANCE.language;

        for (int i = 0; i < LANG_LABELS.length; i++)
        {
            int col = i / rows;
            int row = i % rows;
            int itemX = dropX + col * LANG_COL_W;
            int itemY = dropY + 2 + row * LANG_ITEM_H;
            boolean active = LANG_CODES[i].equals(currentCode);
            boolean hover = this.hit(ctx.mouseX, ctx.mouseY, itemX, itemY, LANG_COL_W, LANG_ITEM_H);

            if (active)
            {
                ctx.batcher.box(itemX + 2, itemY, itemX + LANG_COL_W - 2, itemY + LANG_ITEM_H, UITheme.withAlpha(UITheme.primaryColor(), 0.28F));
                if (Icons.CHECKMARK != null)
                {
                    ctx.batcher.icon(Icons.CHECKMARK, itemX + 4, itemY + 1, UITheme.TEXT_ACTIVE);
                }
            }
            else if (hover)
            {
                ctx.batcher.box(itemX + 2, itemY, itemX + LANG_COL_W - 2, itemY + LANG_ITEM_H, UITheme.surfaceRaised());
            }

            ctx.batcher.text(LANG_LABELS[i], itemX + 22, itemY + 5, (active || hover) ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
        }
    }

    private boolean handleLanguageDropdownClick(int mx, int my, int dropX, int dropY)
    {
        int rows = (LANG_LABELS.length + LANG_COLS - 1) / LANG_COLS;
        int dropW = LANG_COL_W * LANG_COLS;
        int dropH = LANG_ITEM_H * rows + 4;

        if (this.hit(mx, my, dropX, dropY, dropW, dropH))
        {
            int col = (mx - dropX) / LANG_COL_W;
            int row = (my - (dropY + 2)) / LANG_ITEM_H;
            int idx = col * rows + row;

            if (idx >= 0 && idx < LANG_CODES.length)
            {
                String next = LANG_CODES[idx];

                EditorSettings.INSTANCE.language = next;
                EditorSettings.INSTANCE.englishSelected = next.equals("en_us");
                EditorSettings.INSTANCE.save();
            }
        }

        this.showLanguageDropdown = false;
        return true;
    }

    private String currentLanguageLabel()
    {
        String code = EditorSettings.INSTANCE.language == null ? "" : EditorSettings.INSTANCE.language;

        for (int i = 0; i < LANG_CODES.length; i++)
        {
            if (LANG_CODES[i].equals(code))
            {
                return LANG_LABELS[i];
            }
        }

        return LANG_LABELS[0];
    }

    private boolean hit(int mx, int my, int x, int y, int w, int h)
    {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
