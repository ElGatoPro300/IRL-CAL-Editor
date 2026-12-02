package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.graphics.Icon;
import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.light.LightConfig;
import elgatopro300.irlcal.light.SettingsPresets;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.EditorSettings;
import elgatopro300.irlcal.ui.IKey;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIKeys;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.elements.UITrackpad;
import elgatopro300.irlcal.ui.input.KeyNameHelper;
import elgatopro300.irlcal.ui.state.EditorSessionState;
import elgatopro300.irlcal.ui.theme.UIThemePalette;

/**
 * Modal Settings popup styled after BBS CML 3.0 {@code UISettingsOverlayPanel},
 * managing General, Interface, Keybinds, Presets, and engine configuration tabs.
 */
public class EditorSettingsPopup
{
    public static final IKey[] KEY_NAMES = {
        UIKeys.KEY_PLAY_PAUSE,
        UIKeys.KEY_ADD_KEYFRAME,
        UIKeys.KEY_DELETE_KEYFRAME,
        UIKeys.KEY_UNDO,
        UIKeys.KEY_REDO,
        UIKeys.KEY_SELECT_ALL,
        UIKeys.KEY_COPY,
        UIKeys.KEY_PASTE,
        UIKeys.KEY_CUT,
        UIKeys.KEY_TOGGLE_PANELS,
        UIKeys.KEY_QUICK_LIGHT,
        UIKeys.KEY_OPEN_CLOSE
    };

    private static final int MODAL_W = 600;
    private static final int MODAL_H = 336;
    private static final int HEADER_H = 22;
    private static final int FOOTER_H = 28;
    private static final int SIDE_W = 152;
    private static final int LANG_BTN_W = 220;
    private static final int LANG_COL_W = 195;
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

    private final SettingsEngineTabs engineTabs = new SettingsEngineTabs();
    private final SettingsGizmoTab gizmoTab = new SettingsGizmoTab();

    private boolean visible;
    private float popupScale;
    private int selectedCategory;
    private int contentScrollY;
    private boolean showLanguageDropdown;
    private boolean draggingGizmoSlider;

    public static int getSettingKey(int idx)
    {
        return switch (idx)
        {
            case 0 -> EditorSettings.INSTANCE.keyPlayPause;
            case 1 -> EditorSettings.INSTANCE.keyAddKeyframe;
            case 2 -> EditorSettings.INSTANCE.keyDeleteKeyframe;
            default -> 0;
        };
    }

    public static void setSettingKey(int idx, int keyCode)
    {
        switch (idx)
        {
            case 0 -> EditorSettings.INSTANCE.keyPlayPause = keyCode;
            case 1 -> EditorSettings.INSTANCE.keyAddKeyframe = keyCode;
            case 2 -> EditorSettings.INSTANCE.keyDeleteKeyframe = keyCode;
        }

        EditorSettings.INSTANCE.save();
    }

    public boolean isVisible()
    {
        return this.visible;
    }

    public void open()
    {
        this.visible = true;
    }

    public void openCategory(int category)
    {
        this.selectedCategory = category;
        this.contentScrollY = 0;
        this.visible = true;
    }

    public void close(EditorSessionState session)
    {
        this.visible = false;
        this.showLanguageDropdown = false;
        session.activeRebindingKeyIndex = -1;
    }

    public boolean scroll(int mx, int my, double amount, int screenW, int screenH)
    {
        if (!this.visible)
        {
            return false;
        }

        int pX = (screenW - MODAL_W) / 2;
        int pY = (screenH - MODAL_H) / 2;

        if (mx >= pX + SIDE_W && mx < pX + MODAL_W && my >= pY + HEADER_H && my < pY + MODAL_H - FOOTER_H)
        {
            this.contentScrollY = Math.max(-140, Math.min(0, this.contentScrollY + (int) (amount * 16)));
            return true;
        }

        return true;
    }

    public void render(UIContext ctx, EditorSessionState session, int screenW, int screenH)
    {
        float targetScale = this.visible ? 1F : 0F;

        this.popupScale = UITheme.animateStep(this.popupScale, targetScale, 0.25F);

        if (this.popupScale <= 0.01F)
        {
            return;
        }

        int alpha = (int) (0x90 * this.popupScale);

        ctx.batcher.box(0, 0, screenW, screenH, (alpha << 24) | 0x0B0B0E);
        ctx.batcher.pushScaleCentered(screenW / 2F, screenH / 2F, this.popupScale);

        int pX = (screenW - MODAL_W) / 2;
        int pY = (screenH - MODAL_H) / 2;
        int contentX = pX + SIDE_W + 12;

        this.renderChrome(ctx, pX, pY);
        this.renderSidebarCategories(ctx, pX, pY);

        int viewH = MODAL_H - HEADER_H - FOOTER_H;

        ctx.batcher.clip(pX + SIDE_W + 1, pY + HEADER_H + 1, MODAL_W - SIDE_W - 2, viewH - 2);
        this.renderCategoryContent(ctx, session, pY + this.contentScrollY, contentX);
        ctx.batcher.unclip();

        this.renderCloseFooterButton(ctx, pX, pY);

        if (this.showLanguageDropdown)
        {
            this.renderLanguageDropdown(ctx, contentX, pY + HEADER_H + 54 + this.contentScrollY);
        }

        ctx.batcher.popTransform();
    }

    public boolean mouseClicked(int mx, int my, int btn, EditorSessionState session, int screenW, int screenH)
    {
        if (!this.visible)
        {
            return false;
        }

        int pX = (screenW - MODAL_W) / 2;
        int pY = (screenH - MODAL_H) / 2;
        int contentX = pX + SIDE_W + 12;
        int scrolledY = pY + this.contentScrollY;

        if (this.showLanguageDropdown)
        {
            return this.handleLanguageDropdownClick(mx, my, contentX, scrolledY);
        }

        if (mx >= pX + MODAL_W - 22 && mx < pX + MODAL_W - 4 && my >= pY + 2 && my < pY + HEADER_H - 2)
        {
            this.close(session);
            return true;
        }

        int closeBtnX = pX + MODAL_W - 68;
        int closeBtnY = pY + MODAL_H - 22;

        if (mx >= closeBtnX && mx < closeBtnX + 58 && my >= closeBtnY && my < closeBtnY + 16)
        {
            this.close(session);
            return true;
        }

        if (mx >= pX + 2 && mx < pX + SIDE_W - 2)
        {
            int startCatY = pY + HEADER_H + 6;

            for (int i = 0; i <= 9; i++)
            {
                int catY = startCatY + i * 22;

                if (my >= catY && my < catY + 20)
                {
                    this.selectedCategory = i;
                    this.contentScrollY = 0;
                    session.activeRebindingKeyIndex = -1;
                    return true;
                }
            }
        }

        if (my >= pY + HEADER_H && my < pY + MODAL_H - FOOTER_H
            && this.handleCategoryClick(mx, my, btn, session, scrolledY, contentX))
        {
            return true;
        }

        if (mx >= pX && mx < pX + MODAL_W && my >= pY && my < pY + MODAL_H)
        {
            return true;
        }

        this.close(session);
        return true;
    }

    public boolean mouseReleased(int mx, int my, int btn)
    {
        if (btn == 0)
        {
            this.draggingGizmoSlider = false;
        }

        if (!this.visible)
        {
            return false;
        }

        this.gizmoTab.mouseReleased(mx, my, btn);
        this.engineTabs.mouseReleased(this.selectedCategory, mx, my, btn);
        return true;
    }

    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy, int screenW)
    {
        if (!this.visible)
        {
            return false;
        }

        if (btn == 0 && this.selectedCategory == 1 && this.draggingGizmoSlider)
        {
            int pX = (screenW - MODAL_W) / 2;
            int contentX = pX + SIDE_W + 12;
            float t = Math.max(0F, Math.min(1F, (float) (mx - contentX) / 160F));

            EditorSettings.INSTANCE.gizmoSize = t * 20F;
            EditorSettings.INSTANCE.save();
            return true;
        }

        this.gizmoTab.mouseDragged(mx, my, btn, dx, dy);
        this.engineTabs.mouseDragged(this.selectedCategory, mx, my, btn, dx, dy);
        return true;
    }

    public boolean keyPressed(int keyCode, EditorSessionState session)
    {
        if (!this.visible)
        {
            return false;
        }

        if (session.activeRebindingKeyIndex >= 0)
        {
            if (keyCode == CalInputKeys.KEY_ESCAPE)
            {
                session.activeRebindingKeyIndex = -1;
            }
            else
            {
                setSettingKey(session.activeRebindingKeyIndex, keyCode);
                session.activeRebindingKeyIndex = -1;
            }

            return true;
        }

        if (UITrackpad.activeEditingTrackpad != null && UITrackpad.activeEditingTrackpad.handleKeyPressed(keyCode, 0, 0))
        {
            return true;
        }

        if (keyCode == CalInputKeys.KEY_ESCAPE)
        {
            this.close(session);
            return true;
        }

        return true;
    }

    private void renderChrome(UIContext ctx, int pX, int pY)
    {
        UITheme.drawDropShadow(ctx, pX, pY, MODAL_W, MODAL_H, 4);
        ctx.batcher.box(pX, pY, pX + MODAL_W, pY + MODAL_H, UITheme.surfaceBase());
        ctx.batcher.outline(pX, pY, pX + MODAL_W, pY + MODAL_H, UITheme.outlineRaised(), 1);

        ctx.batcher.box(pX, pY, pX + MODAL_W, pY + HEADER_H, UITheme.surfaceRaised());
        UITheme.drawDividerH(ctx, pX, pY + HEADER_H - 1, MODAL_W);

        if (Icons.GEAR != null)
        {
            ctx.batcher.icon(Icons.GEAR, pX + 8, pY + 3, UITheme.primaryColor());
        }

        ctx.batcher.text(UIKeys.SETTINGS.get(), pX + 26, pY + 7, UITheme.TEXT_PRIMARY);

        boolean hoverX = ctx.mouseX >= pX + MODAL_W - 22 && ctx.mouseX < pX + MODAL_W - 4 && ctx.mouseY >= pY + 2 && ctx.mouseY < pY + HEADER_H - 2;

        if (Icons.CLOSE != null)
        {
            ctx.batcher.icon(Icons.CLOSE, pX + MODAL_W - 20, pY + 3, hoverX ? UITheme.ACCENT_RED : UITheme.TEXT_SECONDARY);
        }
        else
        {
            ctx.batcher.text("X", pX + MODAL_W - 16, pY + 7, hoverX ? UITheme.ACCENT_RED : UITheme.TEXT_SECONDARY);
        }

        ctx.batcher.box(pX + 1, pY + HEADER_H, pX + SIDE_W, pY + MODAL_H - 1, UITheme.surfaceRecessed());
        UITheme.drawDividerV(ctx, pX + SIDE_W, pY + HEADER_H, MODAL_H - HEADER_H);
        UITheme.drawDividerH(ctx, pX + SIDE_W + 1, pY + MODAL_H - FOOTER_H, MODAL_W - SIDE_W - 2);
    }

    private void renderSidebarCategories(UIContext ctx, int pX, int pY)
    {
        int startY = pY + HEADER_H + 6;
        String[] categoryNames = {
            UIKeys.GENERAL.get(),
            UIKeys.INTERFACE.get(),
            UIKeys.KEYBINDS.get(),
            UIKeys.PRESETS.get(),
            UIKeys.SHADOWS.get(),
            UIKeys.VOLUMETRICS.get(),
            UIKeys.OUTLINE.get(),
            UIKeys.AUTO_LIGHTS.get(),
            UIKeys.GIZMO_TAB.get(),
            UIKeys.SURFACE_TAB.get()
        };
        Icon[] categoryIcons = {
            Icons.GEAR,
            Icons.EDITOR,
            Icons.KEY_CAP,
            Icons.SAVED,
            Icons.FADING,
            Icons.PARTICLE,
            Icons.OUTLINE,
            Icons.LIGHT,
            Icons.ALL_DIRECTIONS,
            Icons.MATERIAL
        };

        for (int i = 0; i < categoryNames.length; i++)
        {
            int rowY = startY + i * 22;
            boolean active = this.selectedCategory == i;
            boolean hover = ctx.mouseX >= pX + 2 && ctx.mouseX < pX + SIDE_W - 2 && ctx.mouseY >= rowY && ctx.mouseY < rowY + 20;

            if (active)
            {
                ctx.batcher.box(pX + 2, rowY, pX + SIDE_W - 1, rowY + 20, UITheme.SURFACE_RAISED);
                ctx.batcher.gradientH(
                    pX + 2,
                    rowY,
                    pX + SIDE_W - 1,
                    rowY + 20,
                    UITheme.withAlpha(UITheme.ACCENT_PRIMARY, 0.24F),
                    UITheme.withAlpha(UITheme.ACCENT_PRIMARY, 0.04F)
                );
                ctx.batcher.box(pX + 2, rowY + 1, pX + 4, rowY + 19, UITheme.ACCENT_PRIMARY);
            }
            else if (hover)
            {
                ctx.batcher.box(pX + 2, rowY, pX + SIDE_W - 1, rowY + 20, UITheme.SURFACE_DARK);
            }

            int iconTint = active ? UITheme.TEXT_ACTIVE : (hover ? UITheme.TEXT_PRIMARY : UITheme.TEXT_SECONDARY);
            int textTint = active ? UITheme.TEXT_ACTIVE : (hover ? UITheme.TEXT_PRIMARY : UITheme.TEXT_SECONDARY);

            if (categoryIcons[i] != null)
            {
                ctx.batcher.icon(categoryIcons[i], pX + 8, rowY + 2, iconTint);
            }

            ctx.batcher.text(categoryNames[i], pX + 28, rowY + 6, textTint);
        }
    }

    private void renderCategoryContent(UIContext ctx, EditorSessionState session, int pY, int contentX)
    {
        int startY = pY + HEADER_H + 10;

        switch (this.selectedCategory)
        {
            case 0 -> this.renderGeneralTab(ctx, contentX, pY);
            case 1 -> this.renderInterfaceTab(ctx, contentX, pY);
            case 2 -> this.renderKeybindsTab(ctx, session, contentX, startY);
            case 3 -> this.renderPresetsTab(ctx, contentX, startY);
            case 8 -> this.gizmoTab.render(ctx, contentX, startY);
            default -> this.engineTabs.renderTab(ctx, this.selectedCategory, contentX, startY);
        }
    }

    private void renderGeneralTab(UIContext ctx, int contentX, int pY)
    {
        ctx.batcher.text(UIKeys.LANGUAGE.get(), contentX, pY + HEADER_H + 10, UITheme.TEXT_PRIMARY);
        ctx.batcher.text(UIKeys.LANGUAGE_SUB.get(), contentX, pY + HEADER_H + 22, UITheme.TEXT_MUTED);

        int btnY = pY + HEADER_H + 36;
        boolean hoverLang = ctx.mouseX >= contentX && ctx.mouseX < contentX + LANG_BTN_W && ctx.mouseY >= btnY && ctx.mouseY < btnY + 18;

        UITheme.drawSurfaceButton(ctx, contentX, btnY, LANG_BTN_W, 18, UITheme.ACCENT_PRIMARY, this.showLanguageDropdown, hoverLang);

        if (Icons.GLOBE != null)
        {
            ctx.batcher.icon(Icons.GLOBE, contentX + 4, btnY + 1, UITheme.TEXT_SECONDARY);
        }

        String currentCode = EditorSettings.INSTANCE.language == null ? "" : EditorSettings.INSTANCE.language;
        String langLabel = LANG_LABELS[0];

        for (int i = 0; i < LANG_CODES.length; i++)
        {
            if (LANG_CODES[i].equals(currentCode))
            {
                langLabel = LANG_LABELS[i];
                break;
            }
        }

        ctx.batcher.text(langLabel, contentX + 24, btnY + 5, UITheme.TEXT_ACTIVE);

        if (Icons.VERTICAL_ARROW != null)
        {
            ctx.batcher.icon(Icons.VERTICAL_ARROW, contentX + LANG_BTN_W - 18, btnY + 1, UITheme.TEXT_SECONDARY);
        }
    }

    private void renderInterfaceTab(UIContext ctx, int contentX, int pY)
    {
        ctx.batcher.text(UIKeys.GUI_SCALE.get(), contentX, pY + HEADER_H + 10, UITheme.TEXT_PRIMARY);
        ctx.batcher.text(UIKeys.GUI_SCALE_SUB.get(), contentX, pY + HEADER_H + 22, UITheme.TEXT_MUTED);

        String[] scaleLabels = { "1", "2", "3", "4" };
        int activeScale = Math.max(0, Math.min(3, EditorSettings.INSTANCE.guiScale - 1));

        SettingsEngineTabs.drawSegmentedBar(ctx, contentX, pY + HEADER_H + 34, 140, 18, scaleLabels, activeScale);

        int sliderSectionY = pY + HEADER_H + 60;

        ctx.batcher.text(UIKeys.GIZMO_SIZE.get(), contentX, sliderSectionY, UITheme.TEXT_PRIMARY);
        ctx.batcher.text(UIKeys.GIZMO_SIZE_SUB.get(EditorSettings.INSTANCE.gizmoSize), contentX, sliderSectionY + 12, UITheme.TEXT_MUTED);

        int sliderY = sliderSectionY + 28;
        int trackW = 160;
        float sliderT = Math.max(0F, Math.min(1F, EditorSettings.INSTANCE.gizmoSize / 20F));
        int handleX = contentX + (int) (sliderT * trackW);

        ctx.batcher.box(contentX, sliderY, contentX + trackW, sliderY + 4, UITheme.SURFACE_RECESSED);
        ctx.batcher.box(contentX, sliderY, handleX, sliderY + 4, UITheme.ACCENT_PRIMARY);
        ctx.batcher.outline(contentX, sliderY, contentX + trackW, sliderY + 4, UITheme.OUTLINE_CONTROL, 1);
        ctx.batcher.box(handleX - 3, sliderY - 3, handleX + 3, sliderY + 7, UITheme.TEXT_ACTIVE);
        ctx.batcher.outline(handleX - 3, sliderY - 3, handleX + 3, sliderY + 7, UITheme.ACCENT_PRIMARY, 1);

        int timeUnitY = pY + HEADER_H + 112;

        ctx.batcher.text(UIKeys.TIME_UNIT.get(), contentX, timeUnitY, UITheme.TEXT_PRIMARY);
        ctx.batcher.text(UIKeys.TIME_FORMAT_DESC.get(), contentX, timeUnitY + 12, UITheme.TEXT_MUTED);
        SettingsEngineTabs.drawSegmentedBar(
            ctx,
            contentX,
            timeUnitY + 28,
            156,
            18,
            new String[] { UIKeys.TICKS.get(), UIKeys.SECONDS.get() },
            EditorSettings.INSTANCE.durationMode.equals("ticks") ? 0 : 1
        );

        int animSectionY = timeUnitY + 54;

        ctx.batcher.text(UIKeys.SIMPLIFY_ANIMS.get(), contentX, animSectionY, UITheme.TEXT_PRIMARY);
        ctx.batcher.text(UIKeys.SIMPLIFY_ANIMS_SUB.get(), contentX, animSectionY + 12, UITheme.TEXT_MUTED);
        SettingsEngineTabs.drawSegmentedBar(
            ctx,
            contentX,
            animSectionY + 28,
            156,
            18,
            new String[] { UIKeys.YES.get(), UIKeys.NO.get() },
            EditorSettings.INSTANCE.simplifyAnimations ? 0 : 1
        );

        int col2X = contentX + 196;
        int themeY = pY + HEADER_H + 10;

        ctx.batcher.text(UIKeys.THEME_ACCENT.get(), col2X, themeY, UITheme.TEXT_PRIMARY);
        ctx.batcher.text(UIKeys.THEME_ACCENT_SUB.get(), col2X, themeY + 12, UITheme.TEXT_MUTED);

        int swatchY = themeY + 28;

        for (int i = 0; i < UIThemePalette.PRESET_PRIMARY.length; i++)
        {
            int sx = col2X + i * 28;
            int pCol = UIThemePalette.opaque(UIThemePalette.PRESET_PRIMARY[i]);
            int sCol = UIThemePalette.opaque(UIThemePalette.PRESET_SECONDARY[i]);
            boolean activeSwatch = (EditorSettings.INSTANCE.primaryColor & 0x00FFFFFF) == UIThemePalette.PRESET_PRIMARY[i];
            boolean hoverSwatch = ctx.mouseX >= sx && ctx.mouseX < sx + 22 && ctx.mouseY >= swatchY && ctx.mouseY < swatchY + 18;

            ctx.batcher.gradientH(sx, swatchY, sx + 22, swatchY + 18, pCol, sCol);
            ctx.batcher.outline(sx, swatchY, sx + 22, swatchY + 18, activeSwatch ? UITheme.TEXT_ACTIVE : (hoverSwatch ? UITheme.TEXT_PRIMARY : UITheme.outlineControl()), activeSwatch ? 2 : 1);
        }

        int coloredY = themeY + 60;

        ctx.batcher.text(UIKeys.THEME_COLORED_UI.get(), col2X, coloredY, UITheme.TEXT_PRIMARY);
        ctx.batcher.text(UIKeys.THEME_COLORED_UI_SUB.get(), col2X, coloredY + 12, UITheme.TEXT_MUTED);
        SettingsEngineTabs.drawSegmentedBar(
            ctx,
            col2X,
            coloredY + 28,
            156,
            18,
            new String[] { UIKeys.YES.get(), UIKeys.NO.get() },
            EditorSettings.INSTANCE.coloredUI ? 0 : 1
        );

        int debugY = coloredY + 60;

        SettingsEngineTabs.drawCheckbox(ctx, col2X, debugY, 180, UIKeys.SHOW_DEBUG_COORDS.get(), EditorSettings.INSTANCE.showDebugCoords);
    }

    private void renderKeybindsTab(UIContext ctx, EditorSessionState session, int contentX, int keyListY)
    {
        for (int i = 0; i < KEY_NAMES.length; i++)
        {
            int col = i / 6;
            int row = i % 6;
            int rowX = contentX + col * 204;
            int rowY = keyListY + row * 22;

            ctx.batcher.text(KEY_NAMES[i].get(), rowX, rowY + 4, UITheme.TEXT_PRIMARY);

            int btnX = rowX + 116;
            int btnW = 78;
            int btnH = 16;
            boolean isRebindable = i < 3;
            boolean isRebinding = isRebindable && session.activeRebindingKeyIndex == i;
            boolean hoverBtn = isRebindable && ctx.mouseX >= btnX && ctx.mouseX < btnX + btnW && ctx.mouseY >= rowY && ctx.mouseY < rowY + btnH;

            if (isRebinding)
            {
                UITheme.drawSurfaceButton(ctx, btnX, rowY, btnW, btnH, UITheme.ACCENT_RED, true, hoverBtn);
            }
            else if (isRebindable)
            {
                UITheme.drawSurfaceButton(ctx, btnX, rowY, btnW, btnH, UITheme.ACCENT_PRIMARY, false, hoverBtn);
            }
            else
            {
                ctx.batcher.box(btnX, rowY, btnX + btnW, rowY + btnH, UITheme.SURFACE_RECESSED);
                ctx.batcher.outline(btnX, rowY, btnX + btnW, rowY + btnH, UITheme.OUTLINE_CONTROL, 1);
            }

            String keyLabel = isRebinding ? "???" : (isRebindable ? KeyNameHelper.getKeyName(getSettingKey(i)) : this.getFixedShortcutLabel(i));
            int keyTextW = CalPlatform.textWidth(keyLabel);

            ctx.batcher.text(keyLabel, btnX + (btnW - keyTextW) / 2, rowY + 4, isRebindable ? UITheme.TEXT_ACTIVE : UITheme.TEXT_MUTED);
        }
    }

    private void renderPresetsTab(UIContext ctx, int contentX, int startY)
    {
        int curY = startY;
        int fullW = 410;

        ctx.batcher.text(UIKeys.PRESETS_QUALITY_TITLE.get(), contentX, curY, UITheme.TEXT_PRIMARY);
        curY += 12;
        SettingsEngineTabs.drawSegmentedBar(ctx, contentX, curY, fullW, 18, SettingsPresets.QUALITY_LABELS, SettingsPresets.quality());
        curY += 32;

        ctx.batcher.text(UIKeys.PRESETS_STYLE_TITLE.get(), contentX, curY, UITheme.TEXT_PRIMARY);
        curY += 12;
        SettingsEngineTabs.drawSegmentedBar(ctx, contentX, curY, fullW, 18, SettingsPresets.STYLE_LABELS, SettingsPresets.style());
        curY += 34;

        ctx.batcher.text(UIKeys.PRESETS_DEV_TITLE.get(), contentX, curY, UITheme.TEXT_PRIMARY);
        curY += 14;
        SettingsEngineTabs.drawCheckbox(ctx, contentX, curY, 220, UIKeys.HOLD_BAKE.get(), LightConfig.holdBake);
        curY += 18;
        SettingsEngineTabs.drawCheckbox(ctx, contentX, curY, 220, UIKeys.HOLD_BAKE_ON_JOIN.get(), LightConfig.holdBakeOnJoin);
    }

    private void renderCloseFooterButton(UIContext ctx, int pX, int pY)
    {
        int btnW = 58;
        int btnH = 16;
        int btnX = pX + MODAL_W - btnW - 10;
        int btnY = pY + MODAL_H - 22;
        boolean hoverClose = ctx.mouseX >= btnX && ctx.mouseX < btnX + btnW && ctx.mouseY >= btnY && ctx.mouseY < btnY + btnH;

        UITheme.drawSurfaceButton(ctx, btnX, btnY, btnW, btnH, UITheme.ACCENT_PRIMARY, false, hoverClose);

        String closeLabel = UIKeys.CLOSE.get();
        int closeW = CalPlatform.textWidth(closeLabel);

        ctx.batcher.text(closeLabel, btnX + (btnW - closeW) / 2, btnY + 4, hoverClose ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
    }

    private void renderLanguageDropdown(UIContext ctx, int dropX, int dropY)
    {
        int rows = (LANG_LABELS.length + LANG_COLS - 1) / LANG_COLS;
        int dropW = LANG_COL_W * LANG_COLS;
        int dropH = LANG_ITEM_H * rows;
        String currentCode = EditorSettings.INSTANCE.language == null ? "" : EditorSettings.INSTANCE.language;

        ctx.batcher.box(dropX + 2, dropY + 2, dropX + dropW + 2, dropY + dropH + 2, 0x66000000);
        ctx.batcher.box(dropX, dropY, dropX + dropW, dropY + dropH, UITheme.SURFACE_BASE);
        ctx.batcher.outline(dropX, dropY, dropX + dropW, dropY + dropH, UITheme.OUTLINE_RAISED, 1);

        for (int i = 0; i < LANG_LABELS.length; i++)
        {
            int col = i / rows;
            int row = i % rows;
            int itemX = dropX + col * LANG_COL_W;
            int itemY = dropY + row * LANG_ITEM_H;
            boolean activeItem = LANG_CODES[i].equals(currentCode);
            boolean hoverItem = ctx.mouseX >= itemX && ctx.mouseX < itemX + LANG_COL_W && ctx.mouseY >= itemY && ctx.mouseY < itemY + LANG_ITEM_H;

            if (activeItem)
            {
                ctx.batcher.box(itemX + 1, itemY + 1, itemX + LANG_COL_W - 1, itemY + LANG_ITEM_H - 1, UITheme.SURFACE_LIGHT);
                ctx.batcher.box(itemX + 1, itemY + 2, itemX + 3, itemY + LANG_ITEM_H - 2, UITheme.ACCENT_PRIMARY);
            }
            else if (hoverItem)
            {
                ctx.batcher.box(itemX + 1, itemY + 1, itemX + LANG_COL_W - 1, itemY + LANG_ITEM_H - 1, UITheme.SURFACE_RAISED);
            }

            int fg = (activeItem || hoverItem) ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY;

            ctx.batcher.text(LANG_LABELS[i], itemX + 7, itemY + 5, fg);
        }
    }

    private boolean handleLanguageDropdownClick(int mx, int my, int contentX, int pY)
    {
        int dropX = contentX;
        int dropY = pY + HEADER_H + 54;
        int rows = (LANG_LABELS.length + LANG_COLS - 1) / LANG_COLS;
        int dropW = LANG_COL_W * LANG_COLS;
        int dropH = LANG_ITEM_H * rows;

        if (mx >= dropX && mx < dropX + dropW && my >= dropY && my < dropY + dropH)
        {
            int col = (mx - dropX) / LANG_COL_W;
            int row = (my - dropY) / LANG_ITEM_H;
            int clickedIdx = col * rows + row;

            if (clickedIdx >= 0 && clickedIdx < LANG_CODES.length)
            {
                String nextLang = LANG_CODES[clickedIdx];

                EditorSettings.INSTANCE.language = nextLang;
                EditorSettings.INSTANCE.englishSelected = nextLang.equals("en_us");
                EditorSettings.INSTANCE.save();
                this.showLanguageDropdown = false;
                return true;
            }
        }

        this.showLanguageDropdown = false;
        return mx >= contentX && mx < contentX + LANG_BTN_W && my >= pY + HEADER_H + 36 && my < pY + HEADER_H + 54;
    }

    private boolean handleCategoryClick(int mx, int my, int btn, EditorSessionState session, int pY, int contentX)
    {
        int startY = pY + HEADER_H + 10;

        return switch (this.selectedCategory)
        {
            case 0 -> this.handleGeneralClick(mx, my, pY, contentX);
            case 1 -> this.handleInterfaceClick(mx, my, pY, contentX);
            case 2 -> this.handleKeybindsClick(mx, my, session, startY, contentX);
            case 3 -> this.handlePresetsClick(mx, my, startY, contentX);
            case 8 -> this.gizmoTab.mouseClicked(mx, my, btn, startY, contentX);
            default -> this.engineTabs.mouseClicked(this.selectedCategory, mx, my, btn, startY, contentX);
        };
    }

    private boolean handleGeneralClick(int mx, int my, int pY, int contentX)
    {
        if (mx >= contentX && mx < contentX + LANG_BTN_W && my >= pY + HEADER_H + 36 && my < pY + HEADER_H + 54)
        {
            this.showLanguageDropdown = !this.showLanguageDropdown;
            return true;
        }

        return false;
    }

    private boolean handleInterfaceClick(int mx, int my, int pY, int contentX)
    {
        if (SettingsEngineTabs.handleSegmentedClick(mx, my, contentX, pY + HEADER_H + 34, 140, 18, 4, i ->
        {
            int sc = i + 1;

            EditorSettings.INSTANCE.guiScale = sc;
            EditorSettings.INSTANCE.save();
            CalPlatform.applyGuiScale(sc);
        }))
        {
            return true;
        }

        int sliderY = pY + HEADER_H + 60 + 28;

        if (mx >= contentX - 4 && mx <= contentX + 164 && my >= sliderY - 6 && my <= sliderY + 8)
        {
            float t = Math.max(0F, Math.min(1F, (float) (mx - contentX) / 160F));

            EditorSettings.INSTANCE.gizmoSize = t * 20F;
            EditorSettings.INSTANCE.save();
            this.draggingGizmoSlider = true;
            return true;
        }

        int timeBtnY = pY + HEADER_H + 112 + 28;

        if (SettingsEngineTabs.handleSegmentedClick(mx, my, contentX, timeBtnY, 156, 18, 2, i ->
        {
            EditorSettings.INSTANCE.durationMode = i == 0 ? "ticks" : "seconds";
            EditorSettings.INSTANCE.save();
        }))
        {
            return true;
        }

        int animBtnY = pY + HEADER_H + 112 + 54 + 28;

        if (SettingsEngineTabs.handleSegmentedClick(mx, my, contentX, animBtnY, 156, 18, 2, i ->
        {
            EditorSettings.INSTANCE.simplifyAnimations = i == 0;
            EditorSettings.INSTANCE.save();
        }))
        {
            return true;
        }

        int col2X = contentX + 196;
        int swatchY = pY + HEADER_H + 10 + 28;

        for (int i = 0; i < UIThemePalette.PRESET_PRIMARY.length; i++)
        {
            int sx = col2X + i * 28;

            if (mx >= sx && mx < sx + 22 && my >= swatchY && my < swatchY + 18)
            {
                EditorSettings.INSTANCE.primaryColor = UIThemePalette.PRESET_PRIMARY[i];
                EditorSettings.INSTANCE.secondaryColor = UIThemePalette.PRESET_SECONDARY[i];
                EditorSettings.INSTANCE.save();
                return true;
            }
        }

        int coloredBtnY = pY + HEADER_H + 10 + 60 + 28;

        if (SettingsEngineTabs.handleSegmentedClick(mx, my, col2X, coloredBtnY, 156, 18, 2, i ->
        {
            EditorSettings.INSTANCE.coloredUI = i == 0;
            EditorSettings.INSTANCE.save();
        }))
        {
            return true;
        }

        int debugY = pY + HEADER_H + 10 + 60 + 60;

        if (mx >= col2X && mx < col2X + 180 && my >= debugY && my < debugY + 16)
        {
            EditorSettings.INSTANCE.showDebugCoords = !EditorSettings.INSTANCE.showDebugCoords;
            EditorSettings.INSTANCE.save();
            return true;
        }

        return false;
    }

    private boolean handleKeybindsClick(int mx, int my, EditorSessionState session, int keyListY, int contentX)
    {
        for (int i = 0; i < KEY_NAMES.length; i++)
        {
            int col = i / 6;
            int row = i % 6;
            int rowX = contentX + col * 204;
            int rowY = keyListY + row * 22;
            int kBtnX = rowX + 116;

            if (mx >= kBtnX && mx < kBtnX + 78 && my >= rowY && my < rowY + 16)
            {
                if (i < 3)
                {
                    session.activeRebindingKeyIndex = i;
                }

                return true;
            }
        }

        return false;
    }

    private boolean handlePresetsClick(int mx, int my, int startY, int contentX)
    {
        int fullW = 410;

        if (SettingsEngineTabs.handleSegmentedClick(mx, my, contentX, startY + 12, fullW, 18, 5, SettingsPresets::applyQuality))
        {
            return true;
        }

        if (SettingsEngineTabs.handleSegmentedClick(mx, my, contentX, startY + 56, fullW, 18, 4, SettingsPresets::applyStyle))
        {
            return true;
        }

        if (SettingsEngineTabs.isCheckboxHit(mx, my, contentX, startY + 102, 220))
        {
            LightConfig.holdBake = !LightConfig.holdBake;
            return true;
        }

        if (SettingsEngineTabs.isCheckboxHit(mx, my, contentX, startY + 120, 220))
        {
            LightConfig.holdBakeOnJoin = !LightConfig.holdBakeOnJoin;
            return true;
        }

        return false;
    }

    private String getFixedShortcutLabel(int idx)
    {
        return switch (idx)
        {
            case 3 -> "Ctrl + Z";
            case 4 -> "Ctrl + Y";
            case 5 -> "Ctrl + A";
            case 6 -> "Ctrl + C";
            case 7 -> "Ctrl + V";
            case 8 -> "Ctrl + X";
            case 9 -> "F1";
            case 10 -> "Ctrl + L";
            case 11 -> "F8";
            default -> "---";
        };
    }
}
