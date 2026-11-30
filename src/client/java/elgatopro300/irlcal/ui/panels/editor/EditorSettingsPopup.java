package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.CALLightsClient;
import elgatopro300.irlcal.light.LightConfig;
import elgatopro300.irlcal.light.SettingsPresets;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.CALKeys;
import elgatopro300.irlcal.ui.CLUIContext;
import elgatopro300.irlcal.ui.CalSettings;
import elgatopro300.irlcal.ui.IKey;
import elgatopro300.irlcal.ui.elements.CLUITrackpad;
import elgatopro300.irlcal.ui.input.KeyNameHelper;
import elgatopro300.irlcal.ui.state.EditorSessionState;

/**
 * Modal Settings popup managing General, Interface, Keybinds, Presets, and delegating engine tabs to {@link SettingsEngineTabs}.
 */
public class EditorSettingsPopup
{
    public static final IKey[] KEY_NAMES = {
        CALKeys.KEY_PLAY_PAUSE,
        CALKeys.KEY_ADD_KEYFRAME,
        CALKeys.KEY_DELETE_KEYFRAME,
        CALKeys.KEY_UNDO,
        CALKeys.KEY_REDO,
        CALKeys.KEY_SELECT_ALL,
        CALKeys.KEY_COPY,
        CALKeys.KEY_PASTE,
        CALKeys.KEY_CUT,
        CALKeys.KEY_TOGGLE_PANELS,
        CALKeys.KEY_QUICK_LIGHT,
        CALKeys.KEY_OPEN_CLOSE
    };

    private static final int MODAL_W = 590;
    private static final int MODAL_H = 320;
    private static final int HEADER_H = 22;
    private static final int SIDE_W = 145;
    private static final int LANG_BTN_W = 200;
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
    private boolean showLanguageDropdown;
    private boolean draggingGizmoSlider;

    public static int getSettingKey(int idx)
    {
        return switch (idx)
        {
            case 0 -> CalSettings.INSTANCE.keyPlayPause;
            case 1 -> CalSettings.INSTANCE.keyAddKeyframe;
            case 2 -> CalSettings.INSTANCE.keyDeleteKeyframe;
            default -> 0;
        };
    }

    public static void setSettingKey(int idx, int keyCode)
    {
        switch (idx)
        {
            case 0 -> CalSettings.INSTANCE.keyPlayPause = keyCode;
            case 1 -> CalSettings.INSTANCE.keyAddKeyframe = keyCode;
            case 2 -> CalSettings.INSTANCE.keyDeleteKeyframe = keyCode;
        }

        CalSettings.INSTANCE.save();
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
        this.visible = true;
    }

    public void close(EditorSessionState session)
    {
        this.visible = false;
        session.activeRebindingKeyIndex = -1;
    }

    public void render(CLUIContext ctx, EditorSessionState session, int screenW, int screenH)
    {
        float targetScale = this.visible ? 1F : 0F;

        if (CalSettings.INSTANCE.simplifyAnimations)
        {
            this.popupScale = targetScale;
        }
        else
        {
            this.popupScale += (targetScale - this.popupScale) * 0.25F;
        }

        if (this.popupScale <= 0.01F)
        {
            return;
        }

        int alpha = (int) (0x90 * this.popupScale);

        ctx.batcher.box(0, 0, screenW, screenH, (alpha << 24) | 0x0B0B0E);

        ctx.batcher.pushScaleCentered(screenW / 2F, screenH / 2F, this.popupScale);

        int pX = (screenW - MODAL_W) / 2;
        int pY = (screenH - MODAL_H) / 2;
        int contentX = pX + SIDE_W + 10;

        this.renderChrome(ctx, pX, pY);
        this.renderSidebarCategories(ctx, pX, pY);
        this.renderCategoryContent(ctx, session, pY, contentX);
        this.renderCloseFooterButton(ctx, pX, pY);

        if (this.showLanguageDropdown)
        {
            this.renderLanguageDropdown(ctx, contentX, pY + HEADER_H + 52);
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
        int contentX = pX + SIDE_W + 10;

        if (this.showLanguageDropdown)
        {
            return this.handleLanguageDropdownClick(mx, my, contentX, pY);
        }

        if (mx >= pX + MODAL_W - 22 && mx < pX + MODAL_W - 6 && my >= pY + 4 && my < pY + 18)
        {
            this.close(session);
            return true;
        }

        int closeBtnX = pX + MODAL_W - 66;
        int closeBtnY = pY + MODAL_H - 26;

        if (mx >= closeBtnX && mx < closeBtnX + 56 && my >= closeBtnY && my < closeBtnY + 16)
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

                if (my >= catY && my < catY + 18)
                {
                    this.selectedCategory = i;
                    session.activeRebindingKeyIndex = -1;
                    return true;
                }
            }
        }

        if (this.handleCategoryClick(mx, my, btn, session, pY, contentX))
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
            int contentX = (screenW - MODAL_W) / 2 + SIDE_W + 10;
            float t = Math.max(0F, Math.min(1F, (float) (mx - contentX) / 160F));

            CalSettings.INSTANCE.gizmoSize = t * 20F;
            CalSettings.INSTANCE.save();
            return true;
        }

        if (this.selectedCategory == 8 && this.gizmoTab.mouseDragged(mx, my, btn, dx, dy))
        {
            return true;
        }

        this.engineTabs.mouseDragged(this.selectedCategory, mx, my, btn, dx, dy);
        return true;
    }

    public boolean keyPressed(int keyCode, EditorSessionState session)
    {
        if (!this.visible)
        {
            return false;
        }

        if (session.activeRebindingKeyIndex != -1)
        {
            if (CLUITrackpad.activeEditingTrackpad != null && CLUITrackpad.activeEditingTrackpad.handleKeyPressed(keyCode, 0, 0))
        {
            return true;
        }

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

        if (CLUITrackpad.activeEditingTrackpad != null && CLUITrackpad.activeEditingTrackpad.handleKeyPressed(keyCode, 0, 0))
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

    private void renderChrome(CLUIContext ctx, int pX, int pY)
    {
        ctx.batcher.box(pX, pY, pX + MODAL_W, pY + MODAL_H, 0xFF141418);
        ctx.batcher.outline(pX, pY, pX + MODAL_W, pY + MODAL_H, 0xFFFFAA00, 1);

        ctx.batcher.box(pX, pY, pX + MODAL_W, pY + HEADER_H, 0xFF1A1A22);
        ctx.batcher.outline(pX, pY, pX + MODAL_W, pY + HEADER_H, 0xFF2A2A35, 1);
        ctx.batcher.text(CALKeys.SETTINGS.get(), pX + 10, pY + 6, 0xFFFFAA00);

        boolean hoverX = ctx.mouseX >= pX + MODAL_W - 22 && ctx.mouseX < pX + MODAL_W - 6 && ctx.mouseY >= pY + 4 && ctx.mouseY < pY + 18;

        ctx.batcher.text("X", pX + MODAL_W - 18, pY + 6, hoverX ? 0xFFEF5350 : 0xFF9E9E9E);

        ctx.batcher.box(pX, pY + HEADER_H, pX + SIDE_W, pY + MODAL_H, 0xFF111115);
        ctx.batcher.outline(pX, pY + HEADER_H, pX + SIDE_W, pY + MODAL_H, 0xFF22222A, 1);
    }

    private void renderSidebarCategories(CLUIContext ctx, int pX, int pY)
    {
        int startY = pY + HEADER_H + 6;
        String[] categoryNames = {
            CALKeys.GENERAL.get(),
            CALKeys.INTERFACE.get(),
            CALKeys.KEYBINDS.get(),
            CALKeys.PRESETS.get(),
            CALKeys.SHADOWS.get(),
            CALKeys.VOLUMETRICS.get(),
            CALKeys.OUTLINE.get(),
            CALKeys.AUTO_LIGHTS.get(),
            CALKeys.GIZMO_TAB.get(),
            CALKeys.SURFACE_TAB.get()
        };

        for (int i = 0; i < categoryNames.length; i++)
        {
            int rowY = startY + i * 22;
            boolean hover = ctx.mouseX >= pX + 2 && ctx.mouseX < pX + SIDE_W - 2 && ctx.mouseY >= rowY && ctx.mouseY < rowY + 18;
            int bg = this.selectedCategory == i ? 0xFF1D1D26 : (hover ? 0xFF181820 : 0xFF111115);

            ctx.batcher.box(pX + 2, rowY, pX + SIDE_W - 2, rowY + 18, bg);
            ctx.batcher.text(categoryNames[i], pX + 10, rowY + 5, this.selectedCategory == i ? 0xFFFFAA00 : 0xFFCCCCCC);

            if (this.selectedCategory == i)
            {
                ctx.batcher.box(pX + 2, rowY, pX + 5, rowY + 18, 0xFF1976D2);
            }
        }
    }

    private void renderCategoryContent(CLUIContext ctx, EditorSessionState session, int pY, int contentX)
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

    private void renderGeneralTab(CLUIContext ctx, int contentX, int pY)
    {
        ctx.batcher.text(CALKeys.LANGUAGE.get(), contentX, pY + HEADER_H + 10, 0xFFCCCCCC);
        ctx.batcher.text(CALKeys.LANGUAGE_SUB.get(), contentX, pY + HEADER_H + 22, 0xFF777788);

        int btnY = pY + HEADER_H + 34;
        boolean hoverLang = ctx.mouseX >= contentX && ctx.mouseX < contentX + LANG_BTN_W && ctx.mouseY >= btnY && ctx.mouseY < btnY + 18;

        ctx.batcher.box(contentX, btnY, contentX + LANG_BTN_W, btnY + 18, hoverLang ? 0xFF2A2A35 : 0xFF1E1E24);
        ctx.batcher.outline(contentX, btnY, contentX + LANG_BTN_W, btnY + 18, 0xFF3E3E4D, 1);

        String currentCode = CalSettings.INSTANCE.language == null ? "" : CalSettings.INSTANCE.language;
        String langLabel = LANG_LABELS[0];

        for (int i = 0; i < LANG_CODES.length; i++)
        {
            if (LANG_CODES[i].equals(currentCode))
            {
                langLabel = LANG_LABELS[i];
                break;
            }
        }

        ctx.batcher.text(langLabel, contentX + 8, btnY + 5, 0xFFFFFFFF);
    }

    private void renderInterfaceTab(CLUIContext ctx, int contentX, int pY)
    {
        ctx.batcher.text(CALKeys.GUI_SCALE.get(), contentX, pY + HEADER_H + 10, 0xFFCCCCCC);
        ctx.batcher.text(CALKeys.GUI_SCALE_SUB.get(), contentX, pY + HEADER_H + 22, 0xFF777788);

        for (int sc = 1; sc <= 4; sc++)
        {
            int scX = contentX + (sc - 1) * 32;
            int scY = pY + HEADER_H + 34;
            boolean hoverS = ctx.mouseX >= scX && ctx.mouseX < scX + 26 && ctx.mouseY >= scY && ctx.mouseY < scY + 18;
            boolean isCurrent = CalSettings.INSTANCE.guiScale == sc;

            ctx.batcher.box(scX, scY, scX + 26, scY + 18, isCurrent ? 0xFF1976D2 : (hoverS ? 0xFF2A2A35 : 0xFF1E1E24));
            ctx.batcher.outline(scX, scY, scX + 26, scY + 18, isCurrent ? 0xFF64B5F6 : 0xFF3E3E4D, 1);
            ctx.batcher.text(String.valueOf(sc), scX + 10, scY + 5, 0xFFFFFFFF);
        }

        int sliderSectionY = pY + HEADER_H + 58;

        ctx.batcher.text(CALKeys.GIZMO_SIZE.get(), contentX, sliderSectionY, 0xFFCCCCCC);
        ctx.batcher.text(CALKeys.GIZMO_SIZE_SUB.get(CalSettings.INSTANCE.gizmoSize), contentX, sliderSectionY + 12, 0xFF777788);

        int sliderY = sliderSectionY + 28;
        int trackW = 160;
        float sliderT = Math.max(0F, Math.min(1F, CalSettings.INSTANCE.gizmoSize / 20F));
        int handleX = contentX + (int) (sliderT * trackW);

        ctx.batcher.box(contentX, sliderY, handleX, sliderY + 3, 0xFF1976D2);
        ctx.batcher.box(handleX, sliderY, contentX + trackW, sliderY + 3, 0xFF33333D);
        ctx.batcher.outline(contentX, sliderY, contentX + trackW, sliderY + 3, 0xFF212126, 1);
        ctx.batcher.box(handleX - 3, sliderY - 3, handleX + 3, sliderY + 6, 0xFF64B5F6);
        ctx.batcher.outline(handleX - 3, sliderY - 3, handleX + 3, sliderY + 6, 0xFF1976D2, 1);

        int timeUnitY = pY + HEADER_H + 110;

        ctx.batcher.text(CALKeys.TIME_UNIT.get(), contentX, timeUnitY, 0xFFCCCCCC);
        ctx.batcher.text(CALKeys.TIME_FORMAT_DESC.get(), contentX, timeUnitY + 12, 0xFF777788);
        this.drawTogglePair(ctx, contentX, timeUnitY + 28, CALKeys.TICKS.get(), CALKeys.SECONDS.get(), CalSettings.INSTANCE.durationMode.equals("ticks"));

        int animSectionY = timeUnitY + 52;

        ctx.batcher.text(CALKeys.SIMPLIFY_ANIMS.get(), contentX, animSectionY, 0xFFCCCCCC);
        ctx.batcher.text(CALKeys.SIMPLIFY_ANIMS_SUB.get(), contentX, animSectionY + 12, 0xFF777788);
        this.drawTogglePair(ctx, contentX, animSectionY + 28, CALKeys.YES.get(), CALKeys.NO.get(), CalSettings.INSTANCE.simplifyAnimations);
    }

    private void renderKeybindsTab(CLUIContext ctx, EditorSessionState session, int contentX, int keyListY)
    {
        for (int i = 0; i < KEY_NAMES.length; i++)
        {
            int col = i / 6;
            int row = i % 6;
            int rowX = contentX + col * 195;
            int rowY = keyListY + row * 22;

            ctx.batcher.text(KEY_NAMES[i].get(), rowX, rowY + 3, 0xFFCCCCCC);

            int btnX = rowX + 110;
            int btnW = 75;
            int btnH = 14;
            boolean isRebindable = i < 3;
            boolean isRebinding = isRebindable && session.activeRebindingKeyIndex == i;
            boolean hoverBtn = isRebindable && ctx.mouseX >= btnX && ctx.mouseX < btnX + btnW && ctx.mouseY >= rowY && ctx.mouseY < rowY + btnH;
            int btnBg = isRebindable ? (isRebinding ? 0xFFB71C1C : (hoverBtn ? 0xFF2A2A35 : 0xFF1E1E24)) : 0xFF141418;
            int btnOutline = isRebindable ? (isRebinding ? 0xFFEF5350 : 0xFF3E3E4D) : 0xFF282830;

            ctx.batcher.box(btnX, rowY, btnX + btnW, rowY + btnH, btnBg);
            ctx.batcher.outline(btnX, rowY, btnX + btnW, rowY + btnH, btnOutline, 1);

            String keyLabel = isRebinding ? "???" : (isRebindable ? KeyNameHelper.getKeyName(getSettingKey(i)) : this.getFixedShortcutLabel(i));
            int keyTextW = CalPlatform.textWidth(keyLabel);

            ctx.batcher.text(keyLabel, btnX + (btnW - keyTextW) / 2, rowY + 3, isRebindable ? 0xFFFFFFFF : 0xFF888899);
        }
    }

    private void renderPresetsTab(CLUIContext ctx, int contentX, int startY)
    {
        int curY = startY;
        int fullW = 400;

        ctx.batcher.text(CALKeys.PRESETS_QUALITY_TITLE.get(), contentX, curY, 0xFFCCCCCC);
        curY += 12;
        SettingsEngineTabs.drawSegmentedBar(ctx, contentX, curY, fullW, 16, SettingsPresets.QUALITY_LABELS, SettingsPresets.quality());
        curY += 32;

        ctx.batcher.text(CALKeys.PRESETS_STYLE_TITLE.get(), contentX, curY, 0xFFCCCCCC);
        curY += 12;
        SettingsEngineTabs.drawSegmentedBar(ctx, contentX, curY, fullW, 16, SettingsPresets.STYLE_LABELS, SettingsPresets.style());
        curY += 32;

        ctx.batcher.text(CALKeys.PRESETS_DEV_TITLE.get(), contentX, curY, 0xFFCCCCCC);
        curY += 12;
        SettingsEngineTabs.drawCheckbox(ctx, contentX, curY, 200, CALKeys.HOLD_BAKE.get(), LightConfig.holdBake);
        curY += 20;
        SettingsEngineTabs.drawCheckbox(ctx, contentX, curY, 200, CALKeys.HOLD_BAKE_ON_JOIN.get(), LightConfig.holdBakeOnJoin);
    }

    private void renderCloseFooterButton(CLUIContext ctx, int pX, int pY)
    {
        int btnW = 56;
        int btnH = 16;
        int btnX = pX + MODAL_W - btnW - 10;
        int btnY = pY + MODAL_H - btnH - 10;
        boolean hoverClose = ctx.mouseX >= btnX && ctx.mouseX < btnX + btnW && ctx.mouseY >= btnY && ctx.mouseY < btnY + btnH;

        ctx.batcher.box(btnX, btnY, btnX + btnW, btnY + btnH, hoverClose ? 0xFF3A3A4A : 0xFF212126);
        ctx.batcher.outline(btnX, btnY, btnX + btnW, btnY + btnH, hoverClose ? 0xFFFFAA00 : 0xFF3E3E4D, 1);
        ctx.batcher.text(CALKeys.CLOSE.get(), btnX + 12, btnY + 4, 0xFFE0E0E0);
    }

    private void renderLanguageDropdown(CLUIContext ctx, int dropX, int dropY)
    {
        int rows = (LANG_LABELS.length + LANG_COLS - 1) / LANG_COLS;
        int dropW = LANG_COL_W * LANG_COLS;
        int dropH = LANG_ITEM_H * rows;
        String currentCode = CalSettings.INSTANCE.language == null ? "" : CalSettings.INSTANCE.language;

        ctx.batcher.box(dropX, dropY, dropX + dropW, dropY + dropH, 0xFF141418);
        ctx.batcher.outline(dropX, dropY, dropX + dropW, dropY + dropH, 0xFFFFAA00, 1);

        for (int i = 0; i < LANG_LABELS.length; i++)
        {
            int col = i / rows;
            int row = i % rows;
            int itemX = dropX + col * LANG_COL_W;
            int itemY = dropY + row * LANG_ITEM_H;
            boolean activeItem = LANG_CODES[i].equals(currentCode);
            boolean hoverItem = ctx.mouseX >= itemX && ctx.mouseX < itemX + LANG_COL_W && ctx.mouseY >= itemY && ctx.mouseY < itemY + LANG_ITEM_H;
            int bg = activeItem ? 0xFF1976D2 : (hoverItem ? 0xFF2A2A35 : 0xFF141418);
            int fg = (activeItem || hoverItem) ? 0xFFFFFFFF : 0xFFE0E0E0;

            ctx.batcher.box(itemX + 1, itemY + 1, itemX + LANG_COL_W - 1, itemY + LANG_ITEM_H - 1, bg);
            ctx.batcher.text(LANG_LABELS[i], itemX + 6, itemY + 5, fg);
        }
    }

    private boolean handleLanguageDropdownClick(int mx, int my, int contentX, int pY)
    {
        int dropX = contentX;
        int dropY = pY + HEADER_H + 52;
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

                CalSettings.INSTANCE.language = nextLang;
                CalSettings.INSTANCE.englishSelected = nextLang.equals("en_us");
                CalSettings.INSTANCE.save();
                this.showLanguageDropdown = false;
                return true;
            }
        }

        this.showLanguageDropdown = false;
        return mx >= contentX && mx < contentX + LANG_BTN_W && my >= pY + HEADER_H + 34 && my < pY + HEADER_H + 52;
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
        if (mx >= contentX && mx < contentX + LANG_BTN_W && my >= pY + HEADER_H + 34 && my < pY + HEADER_H + 52)
        {
            this.showLanguageDropdown = !this.showLanguageDropdown;
            return true;
        }

        return false;
    }

    private boolean handleInterfaceClick(int mx, int my, int pY, int contentX)
    {
        for (int sc = 1; sc <= 4; sc++)
        {
            int scX = contentX + (sc - 1) * 32;
            int scY = pY + HEADER_H + 34;

            if (mx >= scX && mx < scX + 26 && my >= scY && my < scY + 18)
            {
                CalSettings.INSTANCE.guiScale = sc;
                CalSettings.INSTANCE.save();
                CalPlatform.applyGuiScale(sc);
                return true;
            }
        }

        int sliderY = pY + HEADER_H + 58 + 28;

        if (mx >= contentX - 4 && mx <= contentX + 164 && my >= sliderY - 6 && my <= sliderY + 8)
        {
            float t = Math.max(0F, Math.min(1F, (float) (mx - contentX) / 160F));

            CalSettings.INSTANCE.gizmoSize = t * 20F;
            CalSettings.INSTANCE.save();
            this.draggingGizmoSlider = true;
            return true;
        }

        int timeBtnY = pY + HEADER_H + 110 + 28;

        if (my >= timeBtnY && my < timeBtnY + 18)
        {
            if (mx >= contentX && mx < contentX + 72)
            {
                CalSettings.INSTANCE.durationMode = "ticks";
                CalSettings.INSTANCE.save();
                return true;
            }

            if (mx >= contentX + 80 && mx < contentX + 152)
            {
                CalSettings.INSTANCE.durationMode = "seconds";
                CalSettings.INSTANCE.save();
                return true;
            }
        }

        int animBtnY = pY + HEADER_H + 110 + 52 + 28;

        if (my >= animBtnY && my < animBtnY + 18)
        {
            if (mx >= contentX && mx < contentX + 72)
            {
                CalSettings.INSTANCE.simplifyAnimations = true;
                CalSettings.INSTANCE.save();
                return true;
            }

            if (mx >= contentX + 80 && mx < contentX + 152)
            {
                CalSettings.INSTANCE.simplifyAnimations = false;
                CalSettings.INSTANCE.save();
                return true;
            }
        }

        return false;
    }

    private boolean handleKeybindsClick(int mx, int my, EditorSessionState session, int keyListY, int contentX)
    {
        for (int i = 0; i < KEY_NAMES.length; i++)
        {
            int col = i / 6;
            int row = i % 6;
            int rowX = contentX + col * 195;
            int rowY = keyListY + row * 22;
            int kBtnX = rowX + 110;

            if (mx >= kBtnX && mx < kBtnX + 75 && my >= rowY && my < rowY + 14)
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
        int fullW = 400;

        if (SettingsEngineTabs.handleSegmentedClick(mx, my, contentX, startY + 12, fullW, 16, 5, SettingsPresets::applyQuality))
        {
            return true;
        }

        if (SettingsEngineTabs.handleSegmentedClick(mx, my, contentX, startY + 56, fullW, 16, 4, SettingsPresets::applyStyle))
        {
            return true;
        }

        if (SettingsEngineTabs.isCheckboxHit(mx, my, contentX, startY + 100, 200))
        {
            LightConfig.holdBake = !LightConfig.holdBake;
            return true;
        }

        if (SettingsEngineTabs.isCheckboxHit(mx, my, contentX, startY + 120, 200))
        {
            LightConfig.holdBakeOnJoin = !LightConfig.holdBakeOnJoin;
            return true;
        }

        return false;
    }

    private void drawTogglePair(CLUIContext ctx, int x, int y, String firstLabel, String secondLabel, boolean firstActive)
    {
        this.drawSingleToggle(ctx, x, y, 72, 18, firstLabel, firstActive);
        this.drawSingleToggle(ctx, x + 80, y, 72, 18, secondLabel, !firstActive);
    }

    private void drawSingleToggle(CLUIContext ctx, int x, int y, int w, int h, String label, boolean active)
    {
        boolean hover = ctx.mouseX >= x && ctx.mouseX < x + w && ctx.mouseY >= y && ctx.mouseY < y + h;

        ctx.batcher.box(x, y, x + w, y + h, active ? 0xFF1976D2 : (hover ? 0xFF2A2A35 : 0xFF1E1E24));
        ctx.batcher.outline(x, y, x + w, y + h, active ? 0xFF64B5F6 : 0xFF3E3E4D, 1);

        int textW = CalPlatform.textWidth(label);

        ctx.batcher.text(label, x + (w - textW) / 2, y + 5, 0xFFFFFFFF);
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
            case 10 -> CALLightsClient.createLightKeyBinding != null ? CALLightsClient.createLightKeyBinding.getBoundKeyLocalizedText().getString() : "F7";
            case 11 -> CALLightsClient.editorKeyBinding != null ? CALLightsClient.editorKeyBinding.getBoundKeyLocalizedText().getString() : "F8";
            default -> "";
        };
    }
}
