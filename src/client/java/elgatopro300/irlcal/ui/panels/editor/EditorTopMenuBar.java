package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.bbs.platform.RenderApi;
import elgatopro300.irlcal.gizmo.GizmoSpace;
import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.graphics.CLIcon;
import elgatopro300.irlcal.graphics.CalLightsIcons;
import elgatopro300.irlcal.manager.LightSaveManager;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.CALKeys;
import elgatopro300.irlcal.ui.CALTheme;
import elgatopro300.irlcal.ui.CLUIContext;
import elgatopro300.irlcal.ui.state.EditorSessionState;

/**
 * Top menu bar, dropdown menus (Files, Windows), CML dock tab headers, and compact icon viewport controls.
 */
public class EditorTopMenuBar
{
    public static final int TOP_MENU_H = 20;
    public static final int TABS_H = 20;

    private static final int ICON_BTN_W = 20;
    private static final int ICON_BTN_H = 16;
    private static final int ICON_BTN_GAP = 3;

    private int activeMenuDropdown;
    private int lastScreenW = 1280;
    private int lastScreenH = 720;
    private String hoveredTooltip;

    public boolean hasActiveDropdown()
    {
        return this.activeMenuDropdown != 0;
    }

    public void renderTopAndToolbar(
        CLUIContext ctx,
        EditorSessionState session,
        int width,
        int height,
        int topY,
        int animLeftW,
        int animRightW,
        int contentH
    )
    {
        this.lastScreenW = width;
        this.lastScreenH = height;
        this.hoveredTooltip = null;

        this.renderTopMenu(ctx, width, topY);
        this.renderPanelTabs(ctx, session, width, topY, animLeftW, animRightW, contentH);
    }

    public void renderDropdowns(CLUIContext ctx, EditorSessionState session)
    {
        if (this.activeMenuDropdown == 1)
        {
            int dropX = this.filesMenuX();
            int dropW = 132;
            int itemH = 18;
            String[] labels = {
                CALKeys.SETTINGS.get(),
                CALKeys.SAVE.get(),
                CALKeys.PATCH_MENU.get(),
                CALKeys.EXIT.get()
            };

            this.renderDropdownMenu(ctx, dropX, TOP_MENU_H, dropW, itemH, labels, 3);
        }
        else if (this.activeMenuDropdown == 2)
        {
            int dropX = this.windowsMenuX();
            int dropW = 124;
            int itemH = 18;
            String[] labels = {
                (session.showLeftSidebar ? "[v] " : "[ ] ") + CALKeys.SCHEME.get(),
                (session.showRightSidebar ? "[v] " : "[ ] ") + CALKeys.INSPECTOR.get(),
                (session.showTimeline ? "[v] " : "[ ] ") + CALKeys.TIMELINE.get()
            };

            this.renderDropdownMenu(ctx, dropX, TOP_MENU_H, dropW, itemH, labels, -1);
        }
        else if (this.hoveredTooltip != null)
        {
            CALTheme.drawTooltip(ctx, this.hoveredTooltip, this.lastScreenW, this.lastScreenH);
        }
    }

    public boolean handleDropdownClick(
        int mx,
        int my,
        EditorSessionState session,
        Runnable onOpenSettings,
        Runnable onOpenPatcher,
        Runnable onLayoutChanged
    )
    {
        if (this.activeMenuDropdown == 0)
        {
            return false;
        }

        if (this.activeMenuDropdown == 1)
        {
            int dropX = this.filesMenuX();
            int dropW = 132;
            int itemH = 18;

            if (mx >= dropX && mx < dropX + dropW && my >= TOP_MENU_H && my < TOP_MENU_H + itemH * 4)
            {
                int clickedIdx = (my - TOP_MENU_H) / itemH;

                if (clickedIdx == 0)
                {
                    onOpenSettings.run();
                }
                else if (clickedIdx == 1)
                {
                    LightSaveManager.forceSaveCurrent();
                    RenderApi.chat(CALKeys.SAVED_SUCCESS.get());
                }
                else if (clickedIdx == 2)
                {
                    onOpenPatcher.run();
                }
                else if (clickedIdx == 3)
                {
                    if (RenderApi.screen() != null)
                    {
                        CalPlatform.closeCurrentScreen();
                    }
                    else
                    {
                        CalPlatform.clearScreen();
                    }
                }

                this.activeMenuDropdown = 0;
                return true;
            }
        }
        else if (this.activeMenuDropdown == 2)
        {
            int dropX = this.windowsMenuX();
            int dropW = 124;
            int itemH = 18;

            if (mx >= dropX && mx < dropX + dropW && my >= TOP_MENU_H && my < TOP_MENU_H + itemH * 3)
            {
                int clickedIdx = (my - TOP_MENU_H) / itemH;

                if (clickedIdx == 0)
                {
                    session.showLeftSidebar = !session.showLeftSidebar;
                }
                else if (clickedIdx == 1)
                {
                    session.showRightSidebar = !session.showRightSidebar;

                    if (session.showRightSidebar)
                    {
                        session.showTimeline = false;
                    }
                }
                else if (clickedIdx == 2)
                {
                    session.showTimeline = !session.showTimeline;

                    if (session.showTimeline)
                    {
                        session.showRightSidebar = false;
                    }
                }

                onLayoutChanged.run();
                this.activeMenuDropdown = 0;
                return true;
            }
        }

        this.activeMenuDropdown = 0;
        return true;
    }

    public boolean handleTopTabClick(int mx, int my)
    {
        if (my < 0 || my >= TOP_MENU_H)
        {
            return false;
        }

        int filesX = this.filesMenuX();
        int filesW = this.menuItemWidth(CALKeys.FILES.get());

        if (mx >= filesX && mx < filesX + filesW)
        {
            this.activeMenuDropdown = this.activeMenuDropdown == 1 ? 0 : 1;
            return true;
        }

        int windowsX = this.windowsMenuX();
        int windowsW = this.menuItemWidth(CALKeys.WINDOWS.get());

        if (mx >= windowsX && mx < windowsX + windowsW)
        {
            this.activeMenuDropdown = this.activeMenuDropdown == 2 ? 0 : 2;
            return true;
        }

        return false;
    }

    public boolean handleToolbarClick(
        int mx,
        int my,
        int leftPanelW,
        int centerRightX,
        EditorSessionState session,
        Runnable onLayoutChanged
    )
    {
        int btnY = TOP_MENU_H + 2;

        if (my < btnY || my >= btnY + ICON_BTN_H)
        {
            return false;
        }

        int stripX = this.toolbarStripX(leftPanelW, centerRightX);

        if (mx >= stripX && mx < stripX + ICON_BTN_W)
        {
            LightGizmo.INSTANCE.setRenderLightIcons(!LightGizmo.INSTANCE.isRenderLightIcons());
            return true;
        }

        int timelineX = stripX + ICON_BTN_W + ICON_BTN_GAP;

        if (mx >= timelineX && mx < timelineX + ICON_BTN_W)
        {
            session.showTimeline = !session.showTimeline;
            session.showRightSidebar = !session.showTimeline;
            onLayoutChanged.run();
            return true;
        }

        int spaceX = timelineX + ICON_BTN_W + ICON_BTN_GAP;

        if (mx >= spaceX && mx < spaceX + ICON_BTN_W)
        {
            LightGizmo.INSTANCE.toggleSpace();
            return true;
        }

        return false;
    }

    private void renderTopMenu(CLUIContext ctx, int width, int topY)
    {
        ctx.batcher.box(0, topY, width, topY + TOP_MENU_H, CALTheme.CONTROL_BAR);
        CALTheme.drawDividerH(ctx, 0, topY + TOP_MENU_H - 1, width);

        if (CalLightsIcons.LIGHT != null)
        {
            ctx.batcher.icon(CalLightsIcons.LIGHT, 6, topY + 2, CALTheme.ACCENT_PRIMARY);
        }

        ctx.batcher.text(CALKeys.TITLE.get(), 24, topY + 6, CALTheme.TEXT_PRIMARY);

        this.renderTopMenuItem(ctx, this.filesMenuX(), topY, CALKeys.FILES.get(), this.activeMenuDropdown == 1);
        this.renderTopMenuItem(ctx, this.windowsMenuX(), topY, CALKeys.WINDOWS.get(), this.activeMenuDropdown == 2);
    }

    private void renderTopMenuItem(CLUIContext ctx, int itemX, int topY, String label, boolean active)
    {
        int itemW = this.menuItemWidth(label);
        boolean hover = ctx.mouseX >= itemX && ctx.mouseX < itemX + itemW && ctx.mouseY >= topY && ctx.mouseY < topY + TOP_MENU_H;

        if (active || hover)
        {
            ctx.batcher.box(itemX, topY + 2, itemX + itemW, topY + TOP_MENU_H - 2, active ? CALTheme.SURFACE_LIGHT : CALTheme.SURFACE_RAISED);
        }

        if (active)
        {
            ctx.batcher.box(itemX, topY + TOP_MENU_H - 2, itemX + itemW, topY + TOP_MENU_H, CALTheme.ACCENT_PRIMARY);
        }

        ctx.batcher.text(label, itemX + 6, topY + 6, (active || hover) ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_SECONDARY);
    }

    private void renderPanelTabs(
        CLUIContext ctx,
        EditorSessionState session,
        int width,
        int topY,
        int animLeftW,
        int animRightW,
        int contentH
    )
    {
        int tabY = topY + TOP_MENU_H;
        int centerRightX = width - animRightW;
        int centerW = Math.max(0, centerRightX - animLeftW);

        ctx.batcher.box(animLeftW, tabY, centerRightX, tabY + TABS_H, CALTheme.SURFACE_DARK);
        CALTheme.drawDividerH(ctx, animLeftW, tabY + TABS_H - 1, centerW);

        if (centerW > 110)
        {
            String previewLabel = CALKeys.VIEWPORT.get();
            int previewTabW = Math.min(centerW - 76, CalPlatform.textWidth(previewLabel) + 34);

            if (previewTabW > 40)
            {
                CALTheme.drawTabHeader(ctx, animLeftW, tabY, previewTabW, TABS_H, CalLightsIcons.VIDEO_CAMERA, previewLabel, true);
                CALTheme.drawDividerV(ctx, animLeftW + previewTabW, tabY, TABS_H);
            }
        }

        if (animLeftW > 0)
        {
            CALTheme.drawTabHeader(ctx, 0, tabY, animLeftW, TABS_H, CalLightsIcons.LIST, CALKeys.SCHEME.get(), true);
        }

        if (animRightW > 0)
        {
            CALTheme.drawTabHeader(ctx, centerRightX, tabY, animRightW, TABS_H, CalLightsIcons.GEAR, CALKeys.INSPECTOR.get(), true);
        }

        ctx.batcher.outline(animLeftW, tabY + TABS_H, centerRightX, contentH, CALTheme.OUTLINE_SUBTLE, 1);

        if (centerW >= 72)
        {
            this.renderCenterIconStrip(ctx, session, topY, animLeftW, centerRightX);
        }
    }

    private void renderCenterIconStrip(CLUIContext ctx, EditorSessionState session, int topY, int animLeftW, int centerRightX)
    {
        int btnY = topY + TOP_MENU_H + 2;
        int stripX = this.toolbarStripX(animLeftW, centerRightX);

        boolean renderIcons = LightGizmo.INSTANCE.isRenderLightIcons();
        this.renderCenterIconButton(
            ctx,
            stripX,
            btnY,
            renderIcons ? CalLightsIcons.VISIBLE : CalLightsIcons.INVISIBLE,
            renderIcons,
            CALKeys.LIGHT_ICONS.get()
        );

        int timelineX = stripX + ICON_BTN_W + ICON_BTN_GAP;
        CLIcon timelineIcon = session.showTimeline ? CalLightsIcons.GEAR : CalLightsIcons.FILM;
        String timelineTip = session.showTimeline ? CALKeys.INSPECTOR.get() : CALKeys.TIMELINE.get();

        this.renderCenterIconButton(ctx, timelineX, btnY, timelineIcon, session.showTimeline, timelineTip);

        int spaceX = timelineX + ICON_BTN_W + ICON_BTN_GAP;
        boolean isLocal = LightGizmo.INSTANCE.getSpace() == GizmoSpace.LOCAL;
        CLIcon spaceIcon = isLocal ? CalLightsIcons.SPACE_LOCAL : CalLightsIcons.SPACE_GLOBAL;
        String spaceTip = (isLocal ? CALKeys.GIZMO_SPACE_LOCAL : CALKeys.GIZMO_SPACE_GLOBAL).get();

        this.renderCenterIconButton(ctx, spaceX, btnY, spaceIcon, isLocal, spaceTip);
    }

    private void renderCenterIconButton(CLUIContext ctx, int x, int y, CLIcon icon, boolean active, String tooltip)
    {
        boolean hover = ctx.mouseX >= x && ctx.mouseX < x + ICON_BTN_W && ctx.mouseY >= y && ctx.mouseY < y + ICON_BTN_H;
        int tint = (active || hover) ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_SECONDARY;

        CALTheme.drawIconButton(ctx, x, y, ICON_BTN_W, ICON_BTN_H, icon, tint, active, hover);

        if (hover)
        {
            this.hoveredTooltip = tooltip;
        }
    }

    private void renderDropdownMenu(
        CLUIContext ctx,
        int dropX,
        int dropY,
        int dropW,
        int itemH,
        String[] labels,
        int dangerIndex
    )
    {
        int dropH = itemH * labels.length;

        ctx.batcher.box(dropX + 2, dropY + 2, dropX + dropW + 2, dropY + dropH + 2, 0x66000000);
        ctx.batcher.box(dropX, dropY, dropX + dropW, dropY + dropH, CALTheme.SURFACE_BASE);
        ctx.batcher.outline(dropX, dropY, dropX + dropW, dropY + dropH, CALTheme.OUTLINE_RAISED, 1);

        for (int i = 0; i < labels.length; i++)
        {
            int itemTop = dropY + i * itemH;
            boolean hover = ctx.mouseX >= dropX && ctx.mouseX < dropX + dropW && ctx.mouseY >= itemTop && ctx.mouseY < itemTop + itemH;
            int barCol = i == dangerIndex ? CALTheme.ACCENT_RED : CALTheme.ACCENT_PRIMARY;
            int hoverText = i == dangerIndex ? CALTheme.ACCENT_RED : CALTheme.TEXT_ACTIVE;

            ctx.batcher.box(dropX + 1, itemTop + 1, dropX + dropW - 1, itemTop + itemH - 1, hover ? CALTheme.SURFACE_LIGHT : CALTheme.SURFACE_BASE);

            if (hover)
            {
                ctx.batcher.box(dropX + 1, itemTop + 2, dropX + 3, itemTop + itemH - 2, barCol);
            }

            ctx.batcher.text(labels[i], dropX + 8, itemTop + 5, hover ? hoverText : CALTheme.TEXT_PRIMARY);
        }
    }

    private int filesMenuX()
    {
        return 30 + CalPlatform.textWidth(CALKeys.TITLE.get()) + 12;
    }

    private int windowsMenuX()
    {
        return this.filesMenuX() + this.menuItemWidth(CALKeys.FILES.get()) + 4;
    }

    private int menuItemWidth(String label)
    {
        return CalPlatform.textWidth(label) + 12;
    }

    private int toolbarStripX(int animLeftW, int centerRightX)
    {
        int totalStripW = ICON_BTN_W * 3 + ICON_BTN_GAP * 2;

        return Math.max(animLeftW + 4, centerRightX - totalStripW - 6);
    }
}
