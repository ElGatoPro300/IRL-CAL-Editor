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
import elgatopro300.irlcal.ui.animation.Easing;
import elgatopro300.irlcal.ui.animation.UIAnimation;
import elgatopro300.irlcal.ui.animation.UIAnimations;
import elgatopro300.irlcal.ui.elements.UITrackpad;
import elgatopro300.irlcal.ui.input.KeyNameHelper;
import elgatopro300.irlcal.ui.state.EditorSessionState;

import java.util.Locale;

/**
 * Modal Settings overlay modeled directly after BBS CML 3.0 {@code UISettingsOverlayPanel}:
 * Aurora frosted glass shell, centered title bar, searchable grouped category sidebar,
 * and collapsible card options pane.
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

    private static final int MODAL_W = 620;
    private static final int MODAL_H = 368;
    private static final int TITLE_H = 26;
    private static final int SIDE_W = 166;
    private static final int PAD = 8;

    private final SettingsAppearanceTab appearanceTab = new SettingsAppearanceTab();
    private final SettingsEngineTabs engineTabs = new SettingsEngineTabs();
    private final SettingsGizmoTab gizmoTab = new SettingsGizmoTab();
    private final UIAnimation openAnim = new UIAnimation(UIAnimations.DURATION, Easing.EASE_OUT_CUBIC);

    private boolean visible;
    private int selectedCategory = 1; /* 1=Appearance, 2=Keybinds, 3=Presets, 4..7=Engine, 8=Gizmo, 9=Surface */
    private int contentScrollY;
    private String searchQuery = "";
    private boolean searchFocused;
    private boolean uiGroupExpanded = true;
    private boolean engineGroupExpanded = true;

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
        this.selectedCategory = category == 0 ? 1 : category;
        this.contentScrollY = 0;
        this.visible = true;
    }

    public void close(EditorSessionState session)
    {
        this.visible = false;
        this.searchFocused = false;
        this.appearanceTab.closePopovers();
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

        if (mx >= pX + SIDE_W + PAD && mx < pX + MODAL_W - PAD && my >= pY + TITLE_H && my < pY + MODAL_H - PAD)
        {
            this.contentScrollY = Math.max(-220, Math.min(0, this.contentScrollY + (int) (amount * 18D)));
            return true;
        }

        return true;
    }

    public void render(UIContext ctx, EditorSessionState session, int screenW, int screenH)
    {
        this.openAnim.setForward(this.visible);
        float progress = this.openAnim.update();

        if (progress <= 0.01F)
        {
            return;
        }

        int alpha = (int) (0x88 * progress);
        float scale = 0.92F + 0.08F * progress;

        ctx.batcher.box(0, 0, screenW, screenH, (alpha << 24) | 0x07090E);
        ctx.batcher.pushScaleCentered(screenW / 2F, screenH / 2F, scale);

        int pX = (screenW - MODAL_W) / 2;
        int pY = (screenH - MODAL_H) / 2;
        int sideX = pX + PAD;
        int sideY = pY + TITLE_H + PAD;
        int sideH = MODAL_H - TITLE_H - PAD * 2;
        int paneX = sideX + SIDE_W + PAD;
        int paneW = MODAL_W - SIDE_W - PAD * 3;
        int contentX = paneX + 10;
        int contentW = paneW - 20;

        this.renderWindowShell(ctx, pX, pY, sideX, sideY, sideH, paneX, paneW);
        this.renderSearchAndCategories(ctx, sideX, sideY, sideH);

        /* Category header banner inside options pane */
        int bannerY = sideY + 8;

        ctx.batcher.box(contentX, bannerY, contentX + contentW, bannerY + 22, UITheme.isSurfaceBlur() ? 0x28000000 : UITheme.surfaceDark());
        ctx.batcher.gradientH(
            contentX,
            bannerY,
            contentX + contentW,
            bannerY + 22,
            UITheme.withAlpha(UITheme.primaryColor(), 0.22F),
            UITheme.withAlpha(UITheme.secondaryColor(), 0.04F)
        );
        ctx.batcher.box(contentX, bannerY, contentX + 2, bannerY + 22, UITheme.primaryColor());
        ctx.batcher.outline(contentX, bannerY, contentX + contentW, bannerY + 22, UITheme.isSurfaceBlur() ? UITheme.glassOutline() : UITheme.outlineControl(), 1);
        ctx.batcher.text(this.categoryTitle(this.selectedCategory), contentX + 8, bannerY + 7, UITheme.TEXT_ACTIVE);

        int clipTop = bannerY + 28;
        int clipH = sideY + sideH - clipTop - 6;

        ctx.batcher.clip(paneX + 2, clipTop, paneW - 4, clipH);
        this.renderCategoryContent(ctx, session, contentX, clipTop + this.contentScrollY, contentW);
        ctx.batcher.unclip();

        if (this.selectedCategory == 1)
        {
            this.appearanceTab.renderOverlays(ctx, contentX, clipTop + this.contentScrollY, contentW);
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

        if (mx < pX || mx >= pX + MODAL_W || my < pY || my >= pY + MODAL_H)
        {
            if (this.appearanceTab.hasActivePopover())
            {
                this.appearanceTab.closePopovers();
                return true;
            }

            this.close(session);
            return true;
        }

        if (mx >= pX + MODAL_W - 26 && mx < pX + MODAL_W - 2 && my >= pY + 2 && my < pY + TITLE_H - 2)
        {
            this.close(session);
            return true;
        }

        int sideX = pX + PAD;
        int sideY = pY + TITLE_H + PAD;
        int sideH = MODAL_H - TITLE_H - PAD * 2;
        int paneX = sideX + SIDE_W + PAD;
        int paneW = MODAL_W - SIDE_W - PAD * 3;
        int contentX = paneX + 10;
        int contentW = paneW - 20;
        int clipTop = sideY + 8 + 28;

        if (this.selectedCategory == 1 && this.appearanceTab.hasActivePopover())
        {
            return this.appearanceTab.mouseClicked(mx, my, btn, contentX, clipTop + this.contentScrollY, contentW);
        }

        if (mx >= sideX && mx < sideX + SIDE_W && my >= sideY && my < sideY + sideH)
        {
            return this.handleSidebarClick(mx, my, sideX, sideY, session);
        }

        this.searchFocused = false;

        if (mx >= paneX && mx < paneX + paneW && my >= clipTop && my < sideY + sideH)
        {
            this.handleCategoryClick(mx, my, btn, session, contentX, clipTop + this.contentScrollY, contentW);
        }

        return true;
    }

    public boolean mouseReleased(int mx, int my, int btn)
    {
        this.appearanceTab.mouseReleased(mx, my, btn);
        this.gizmoTab.mouseReleased(mx, my, btn);
        this.engineTabs.mouseReleased(this.selectedCategory, mx, my, btn);
        return this.visible;
    }

    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy, int screenW)
    {
        if (!this.visible)
        {
            return false;
        }

        int pX = (screenW - MODAL_W) / 2;
        int paneX = pX + PAD + SIDE_W + PAD;
        int paneW = MODAL_W - SIDE_W - PAD * 3;
        int contentX = paneX + 10;
        int contentW = paneW - 20;

        if (this.selectedCategory == 1 && this.appearanceTab.mouseDragged(mx, my, btn, dx, dy, contentX, contentW))
        {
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
            if (keyCode != CalInputKeys.KEY_ESCAPE)
            {
                setSettingKey(session.activeRebindingKeyIndex, keyCode);
            }

            session.activeRebindingKeyIndex = -1;
            return true;
        }

        if (this.searchFocused)
        {
            if (keyCode == CalInputKeys.KEY_ESCAPE || keyCode == CalInputKeys.KEY_ENTER)
            {
                this.searchFocused = false;
            }
            else if (keyCode == CalInputKeys.KEY_BACKSPACE && !this.searchQuery.isEmpty())
            {
                this.searchQuery = this.searchQuery.substring(0, this.searchQuery.length() - 1);
            }

            return true;
        }

        if (this.selectedCategory == 1 && this.appearanceTab.keyPressed(keyCode))
        {
            return true;
        }

        if (UITrackpad.activeEditingTrackpad != null && UITrackpad.activeEditingTrackpad.handleKeyPressed(keyCode, 0, 0))
        {
            return true;
        }

        if (keyCode == CalInputKeys.KEY_ESCAPE)
        {
            if (this.appearanceTab.hasActivePopover())
            {
                this.appearanceTab.closePopovers();
            }
            else
            {
                this.close(session);
            }

            return true;
        }

        return true;
    }

    public boolean charTyped(char chr, int modifiers)
    {
        if (!this.visible)
        {
            return false;
        }

        if (this.searchFocused && chr >= 32 && chr < 127)
        {
            this.searchQuery += chr;
            return true;
        }

        if (this.selectedCategory == 1 && this.appearanceTab.charTyped(chr))
        {
            return true;
        }

        return UITrackpad.activeEditingTrackpad != null && UITrackpad.activeEditingTrackpad.handleCharTyped(chr, modifiers);
    }

    private void renderWindowShell(UIContext ctx, int pX, int pY, int sideX, int sideY, int sideH, int paneX, int paneW)
    {
        UITheme.drawDropShadow(ctx, pX, pY, MODAL_W, MODAL_H, 4);
        UITheme.drawSurfacePanel(ctx, pX, pY, MODAL_W, MODAL_H);

        /* Centered BBS CML 3.0 title bar */
        ctx.batcher.box(pX + 1, pY + 1, pX + MODAL_W - 1, pY + TITLE_H, 0xFF151922);
        UITheme.drawDividerH(ctx, pX + 1, pY + TITLE_H, MODAL_W - 2);

        String title = UIKeys.SETTINGS.get();
        int titleW = CalPlatform.textWidth(title);

        ctx.batcher.text(title, pX + (MODAL_W - titleW) / 2, pY + 9, UITheme.TEXT_ACTIVE);

        boolean hoverX = ctx.mouseX >= pX + MODAL_W - 26 && ctx.mouseX < pX + MODAL_W - 2
            && ctx.mouseY >= pY + 2 && ctx.mouseY < pY + TITLE_H - 2;

        if (hoverX)
        {
            ctx.batcher.box(pX + MODAL_W - 26, pY + 2, pX + MODAL_W - 2, pY + TITLE_H - 1, UITheme.ACCENT_RED);
        }

        if (Icons.CLOSE != null)
        {
            ctx.batcher.icon(Icons.CLOSE, pX + MODAL_W - 22, pY + 5, hoverX ? UITheme.TEXT_ACTIVE : UITheme.TEXT_SECONDARY);
        }

        UITheme.drawSurfacePane(ctx, sideX, sideY, SIDE_W, sideH);
        UITheme.drawSurfacePane(ctx, paneX, sideY, paneW, sideH);
    }

    private void renderSearchAndCategories(UIContext ctx, int sideX, int sideY, int sideH)
    {
        int searchX = sideX + 6;
        int searchY = sideY + 6;
        int searchW = SIDE_W - 12;
        boolean hoverSearch = ctx.mouseX >= searchX && ctx.mouseX < searchX + searchW && ctx.mouseY >= searchY && ctx.mouseY < searchY + 18;

        UITheme.drawInputBox(ctx, searchX, searchY, searchW, 18, this.searchFocused, hoverSearch);

        if (Icons.SEARCH != null)
        {
            ctx.batcher.icon(Icons.SEARCH, searchX + 2, searchY + 1, this.searchFocused ? UITheme.primaryColor() : UITheme.TEXT_MUTED);
        }

        String disp = this.searchQuery.isEmpty() ? UIKeys.SEARCH.get() : this.searchQuery;

        ctx.batcher.text(UITheme.trimToWidth(disp, searchW - 24), searchX + 20, searchY + 5, this.searchQuery.isEmpty() ? UITheme.TEXT_MUTED : UITheme.TEXT_ACTIVE);

        int curY = searchY + 26;
        int[] uiCats = { 1, 2 };
        int[] engineCats = { 3, 4, 5, 6, 7, 8, 9 };

        curY = this.renderCategoryGroup(ctx, sideX, curY, UIKeys.SETTINGS_GROUP_UI.get(), this.uiGroupExpanded, uiCats);
        curY += 6;
        this.renderCategoryGroup(ctx, sideX, curY, UIKeys.SETTINGS_GROUP_ENGINE.get(), this.engineGroupExpanded, engineCats);
    }

    private int renderCategoryGroup(UIContext ctx, int sideX, int curY, String groupTitle, boolean expanded, int[] cats)
    {
        boolean hoverHeader = ctx.mouseX >= sideX + 4 && ctx.mouseX < sideX + SIDE_W - 4 && ctx.mouseY >= curY && ctx.mouseY < curY + 18;

        ctx.batcher.text(UITheme.trimToWidth(groupTitle, SIDE_W - 26), sideX + 8, curY + 5, hoverHeader ? UITheme.TEXT_ACTIVE : UITheme.primaryColor());

        Icon chevron = expanded ? Icons.VERTICAL_ARROW : Icons.HORIZONTAL_ARROW;

        if (chevron != null)
        {
            ctx.batcher.icon(chevron, sideX + SIDE_W - 20, curY + 1, UITheme.TEXT_SECONDARY);
        }

        curY += 20;

        if (!expanded)
        {
            return curY;
        }

        String q = this.searchQuery.toLowerCase(Locale.ROOT);

        for (int cat : cats)
        {
            String name = this.categoryTitle(cat);

            if (!q.isEmpty() && !name.toLowerCase(Locale.ROOT).contains(q))
            {
                continue;
            }

            boolean active = this.selectedCategory == cat;
            boolean hover = ctx.mouseX >= sideX + 4 && ctx.mouseX < sideX + SIDE_W - 4 && ctx.mouseY >= curY && ctx.mouseY < curY + 20;

            if (active)
            {
                ctx.batcher.gradientH(
                    sideX + 4,
                    curY,
                    sideX + SIDE_W - 4,
                    curY + 20,
                    UITheme.withAlpha(UITheme.primaryColor(), 0.72F),
                    UITheme.withAlpha(UITheme.secondaryColor(), 0.16F)
                );
            }
            else if (hover)
            {
                ctx.batcher.box(sideX + 4, curY, sideX + SIDE_W - 4, curY + 20, UITheme.isSurfaceBlur() ? 0x26FFFFFF : UITheme.surfaceRaised());
            }

            Icon icon = this.categoryIcon(cat);

            if (icon != null)
            {
                ctx.batcher.icon(icon, sideX + 8, curY + 2, (active || hover) ? UITheme.TEXT_ACTIVE : UITheme.TEXT_SECONDARY);
            }

            ctx.batcher.text(UITheme.trimToWidth(name, SIDE_W - 34), sideX + 28, curY + 6, (active || hover) ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
            curY += 21;
        }

        return curY;
    }

    private boolean handleSidebarClick(int mx, int my, int sideX, int sideY, EditorSessionState session)
    {
        int searchY = sideY + 6;

        if (my >= searchY && my < searchY + 18)
        {
            this.searchFocused = true;
            return true;
        }

        this.searchFocused = false;
        int curY = searchY + 26;
        int[] uiCats = { 1, 2 };
        int[] engineCats = { 3, 4, 5, 6, 7, 8, 9 };

        if (my >= curY && my < curY + 20)
        {
            this.uiGroupExpanded = !this.uiGroupExpanded;
            return true;
        }

        curY += 20;

        if (this.uiGroupExpanded)
        {
            int nextY = this.checkCategoryRowClick(my, curY, uiCats, session);

            if (nextY < 0)
            {
                return true;
            }

            curY = nextY;
        }

        curY += 6;

        if (my >= curY && my < curY + 20)
        {
            this.engineGroupExpanded = !this.engineGroupExpanded;
            return true;
        }

        curY += 20;

        if (this.engineGroupExpanded)
        {
            this.checkCategoryRowClick(my, curY, engineCats, session);
        }

        return true;
    }

    private int checkCategoryRowClick(int my, int curY, int[] cats, EditorSessionState session)
    {
        String q = this.searchQuery.toLowerCase(Locale.ROOT);

        for (int cat : cats)
        {
            String name = this.categoryTitle(cat);

            if (!q.isEmpty() && !name.toLowerCase(Locale.ROOT).contains(q))
            {
                continue;
            }

            if (my >= curY && my < curY + 21)
            {
                this.selectedCategory = cat;
                this.contentScrollY = 0;
                this.appearanceTab.closePopovers();
                session.activeRebindingKeyIndex = -1;
                return -1;
            }

            curY += 21;
        }

        return curY;
    }

    private void renderCategoryContent(UIContext ctx, EditorSessionState session, int contentX, int startY, int contentW)
    {
        switch (this.selectedCategory)
        {
            case 1 -> this.appearanceTab.render(ctx, contentX, startY, contentW);
            case 2 -> this.renderKeybindsTab(ctx, session, contentX, startY);
            case 3 -> this.renderPresetsTab(ctx, contentX, startY, contentW);
            case 8 -> this.gizmoTab.render(ctx, contentX, startY);
            default -> this.engineTabs.renderTab(ctx, this.selectedCategory, contentX, startY);
        }
    }

    private void handleCategoryClick(int mx, int my, int btn, EditorSessionState session, int contentX, int startY, int contentW)
    {
        switch (this.selectedCategory)
        {
            case 1 -> this.appearanceTab.mouseClicked(mx, my, btn, contentX, startY, contentW);
            case 2 -> this.handleKeybindsClick(mx, my, session, startY, contentX);
            case 3 -> this.handlePresetsClick(mx, my, startY, contentX, contentW);
            case 8 -> this.gizmoTab.mouseClicked(mx, my, btn, startY, contentX);
            default -> this.engineTabs.mouseClicked(this.selectedCategory, mx, my, btn, startY, contentX);
        }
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
                ctx.batcher.box(btnX, rowY, btnX + btnW, rowY + btnH, UITheme.isSurfaceBlur() ? 0x36000000 : UITheme.surfaceRecessed());
                ctx.batcher.outline(btnX, rowY, btnX + btnW, rowY + btnH, UITheme.outlineControl(), 1);
            }

            String keyLabel = isRebinding ? "???" : (isRebindable ? KeyNameHelper.getKeyName(getSettingKey(i)) : this.getFixedShortcutLabel(i));
            int keyTextW = CalPlatform.textWidth(keyLabel);

            ctx.batcher.text(keyLabel, btnX + (btnW - keyTextW) / 2, rowY + 4, isRebindable ? UITheme.TEXT_ACTIVE : UITheme.TEXT_MUTED);
        }
    }

    private void handleKeybindsClick(int mx, int my, EditorSessionState session, int keyListY, int contentX)
    {
        for (int i = 0; i < KEY_NAMES.length; i++)
        {
            int col = i / 6;
            int row = i % 6;
            int kBtnX = contentX + col * 204 + 116;
            int rowY = keyListY + row * 22;

            if (mx >= kBtnX && mx < kBtnX + 78 && my >= rowY && my < rowY + 16 && i < 3)
            {
                session.activeRebindingKeyIndex = i;
                return;
            }
        }
    }

    private void renderPresetsTab(UIContext ctx, int contentX, int startY, int contentW)
    {
        int curY = startY;

        ctx.batcher.text(UIKeys.PRESETS_QUALITY_TITLE.get(), contentX, curY, UITheme.TEXT_PRIMARY);
        curY += 12;
        SettingsEngineTabs.drawSegmentedBar(ctx, contentX, curY, contentW, 18, SettingsPresets.QUALITY_LABELS, SettingsPresets.quality());
        curY += 32;

        ctx.batcher.text(UIKeys.PRESETS_STYLE_TITLE.get(), contentX, curY, UITheme.TEXT_PRIMARY);
        curY += 12;
        SettingsEngineTabs.drawSegmentedBar(ctx, contentX, curY, contentW, 18, SettingsPresets.STYLE_LABELS, SettingsPresets.style());
        curY += 34;

        ctx.batcher.text(UIKeys.PRESETS_DEV_TITLE.get(), contentX, curY, UITheme.TEXT_PRIMARY);
        curY += 14;
        SettingsEngineTabs.drawCheckbox(ctx, contentX, curY, 220, UIKeys.HOLD_BAKE.get(), LightConfig.holdBake);
        curY += 18;
        SettingsEngineTabs.drawCheckbox(ctx, contentX, curY, 220, UIKeys.HOLD_BAKE_ON_JOIN.get(), LightConfig.holdBakeOnJoin);
    }

    private void handlePresetsClick(int mx, int my, int startY, int contentX, int contentW)
    {
        int curY = startY + 12;

        if (SettingsEngineTabs.handleSegmentedClick(mx, my, contentX, curY, contentW, 18, SettingsPresets.QUALITY_LABELS.length, SettingsPresets::applyQuality))
        {
            return;
        }

        curY += 32 + 12;

        if (SettingsEngineTabs.handleSegmentedClick(mx, my, contentX, curY, contentW, 18, SettingsPresets.STYLE_LABELS.length, SettingsPresets::applyStyle))
        {
            return;
        }

        curY += 34 + 14;

        if (mx >= contentX && mx < contentX + 220 && my >= curY && my < curY + 16)
        {
            LightConfig.holdBake = !LightConfig.holdBake;
            return;
        }

        curY += 18;

        if (mx >= contentX && mx < contentX + 220 && my >= curY && my < curY + 16)
        {
            LightConfig.holdBakeOnJoin = !LightConfig.holdBakeOnJoin;
        }
    }

    private String categoryTitle(int cat)
    {
        return switch (cat)
        {
            case 1 -> UIKeys.SETTINGS_APPEARANCE.get();
            case 2 -> UIKeys.KEYBINDS.get();
            case 3 -> UIKeys.PRESETS.get();
            case 4 -> UIKeys.SHADOWS.get();
            case 5 -> UIKeys.VOLUMETRICS.get();
            case 6 -> UIKeys.OUTLINE.get();
            case 7 -> UIKeys.AUTO_LIGHTS.get();
            case 8 -> UIKeys.GIZMO_TAB.get();
            case 9 -> UIKeys.SURFACE_TAB.get();
            default -> UIKeys.SETTINGS_APPEARANCE.get();
        };
    }

    private Icon categoryIcon(int cat)
    {
        return switch (cat)
        {
            case 1 -> Icons.GEAR;
            case 2 -> Icons.KEY_CAP;
            case 3 -> Icons.SAVED;
            case 4 -> Icons.FADING;
            case 5 -> Icons.PARTICLE;
            case 6 -> Icons.OUTLINE;
            case 7 -> Icons.LIGHT;
            case 8 -> Icons.ALL_DIRECTIONS;
            case 9 -> Icons.MATERIAL;
            default -> Icons.GEAR;
        };
    }

    private String getFixedShortcutLabel(int idx)
    {
        return switch (idx)
        {
            case 3 -> "Ctrl+Z";
            case 4 -> "Ctrl+Y";
            case 5 -> "Ctrl+A";
            case 6 -> "Ctrl+C";
            case 7 -> "Ctrl+V";
            case 8 -> "Ctrl+X";
            case 9 -> "H";
            case 10 -> "K";
            case 11 -> "L / Esc";
            default -> "";
        };
    }
}
