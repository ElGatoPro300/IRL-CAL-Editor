package elgatopro300.cal_lights.ui.panels.editor;

import elgatopro300.cal_lights.gizmo.GizmoMode;
import elgatopro300.cal_lights.gizmo.GizmoSpace;
import elgatopro300.cal_lights.gizmo.LightGizmo;
import elgatopro300.cal_lights.graphics.CalLightsIcons;
import elgatopro300.cal_lights.manager.LightSaveManager;
import elgatopro300.cal_lights.ui.CALKeys;
import elgatopro300.cal_lights.ui.CLUIContext;
import elgatopro300.cal_lights.ui.IKey;
import elgatopro300.cal_lights.ui.state.EditorSessionState;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * Top menu bar, dropdown menus (Files, Windows), panel headers, and viewport toolbar.
 */
public class EditorTopMenuBar
{
    public static final int TOP_MENU_H = 20;
    public static final int TABS_H = 20;

    private int activeMenuDropdown;

    public boolean hasActiveDropdown()
    {
        return this.activeMenuDropdown != 0;
    }

    public void renderTopAndToolbar(
        CLUIContext ctx,
        EditorSessionState session,
        int width,
        int topY,
        int animLeftW,
        int animRightW,
        int contentH
    )
    {
        ctx.batcher.box(0, topY, width, topY + TOP_MENU_H, 0xFF121216);
        ctx.batcher.outline(0, topY, width, topY + TOP_MENU_H, 0xFF1C1C24, 1);
        ctx.batcher.text(CALKeys.TITLE.get(), 8, topY + 6, 0xFFFFAA00);

        boolean hoverFiles = ctx.mouseX >= 110 && ctx.mouseX < 165 && ctx.mouseY >= 0 && ctx.mouseY < TOP_MENU_H;
        int filesCol = this.activeMenuDropdown == 1 ? 0xFFFFAA00 : (hoverFiles ? 0xFFFFFFFF : 0xFFCCCCCC);

        ctx.batcher.text(CALKeys.FILES.get(), 115, topY + 6, filesCol);

        boolean hoverWindows = ctx.mouseX >= 165 && ctx.mouseX < 240 && ctx.mouseY >= 0 && ctx.mouseY < TOP_MENU_H;
        int windowsCol = this.activeMenuDropdown == 2 ? 0xFFFFAA00 : (hoverWindows ? 0xFFFFFFFF : 0xFFCCCCCC);

        ctx.batcher.text(CALKeys.WINDOWS.get(), 170, topY + 6, windowsCol);

        ctx.batcher.box(animLeftW, topY + TOP_MENU_H, width - animRightW, topY + TOP_MENU_H + TABS_H, 0xFF121216);
        ctx.batcher.outline(animLeftW, topY + TOP_MENU_H, width - animRightW, topY + TOP_MENU_H + TABS_H, 0xFF1C1C24, 1);

        if (animLeftW > 0)
        {
            ctx.batcher.box(0, topY + TOP_MENU_H, animLeftW, topY + TOP_MENU_H + TABS_H, 0xFF1C1C24);
            ctx.batcher.text(CALKeys.SCHEME.get(), 10, topY + TOP_MENU_H + 5, 0xFFFFAA00);
            ctx.batcher.outline(0, topY + TOP_MENU_H, animLeftW, topY + TOP_MENU_H + TABS_H, 0xFF2A2A35, 1);
        }

        if (animRightW > 0)
        {
            ctx.batcher.box(width - animRightW, topY + TOP_MENU_H, width, topY + TOP_MENU_H + TABS_H, 0xFF1C1C24);
            ctx.batcher.icon(CalLightsIcons.GEAR, width - animRightW + 8, topY + TOP_MENU_H + 2, 0xFFFFAA00);
            ctx.batcher.text(CALKeys.INSPECTOR.get(), width - animRightW + 26, topY + TOP_MENU_H + 5, 0xFFFFAA00);
            ctx.batcher.outline(width - animRightW, topY + TOP_MENU_H, width, topY + TOP_MENU_H + TABS_H, 0xFF2A2A35, 1);
        }

        ctx.batcher.outline(animLeftW, topY + TOP_MENU_H + TABS_H, width - animRightW, contentH, 0xFF22222A, 1);

        this.renderToolbarButtons(ctx, session, topY, animLeftW);
    }

    public void renderDropdowns(CLUIContext ctx, EditorSessionState session)
    {
        if (this.activeMenuDropdown == 1)
        {
            int dropX = 110;
            int dropW = 120;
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
            int dropX = 165;
            int dropW = 110;
            int itemH = 18;
            String[] labels = {
                (session.showLeftSidebar ? "[v] " : "[ ] ") + CALKeys.SCHEME.get(),
                (session.showRightSidebar ? "[v] " : "[ ] ") + CALKeys.INSPECTOR.get(),
                (session.showTimeline ? "[v] " : "[ ] ") + CALKeys.TIMELINE.get()
            };

            this.renderDropdownMenu(ctx, dropX, TOP_MENU_H, dropW, itemH, labels, -1);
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
            int dropX = 110;
            int dropW = 120;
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
                    MinecraftClient mc = MinecraftClient.getInstance();

                    if (mc.player != null)
                    {
                        mc.player.sendMessage(Text.literal(CALKeys.SAVED_SUCCESS.get()), false);
                    }
                }
                else if (clickedIdx == 2)
                {
                    onOpenPatcher.run();
                }
                else if (clickedIdx == 3)
                {
                    MinecraftClient mc = MinecraftClient.getInstance();

                    if (mc.currentScreen != null)
                    {
                        mc.currentScreen.close();
                    }
                    else
                    {
                        mc.setScreen(null);
                    }
                }

                this.activeMenuDropdown = 0;
                return true;
            }
        }
        else if (this.activeMenuDropdown == 2)
        {
            int dropX = 165;
            int dropW = 110;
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

        if (mx >= 110 && mx < 165)
        {
            this.activeMenuDropdown = 1;
            return true;
        }

        if (mx >= 165 && mx < 240)
        {
            this.activeMenuDropdown = 2;
            return true;
        }

        return false;
    }

    public boolean handleToolbarClick(int mx, int my, int leftPanelW, EditorSessionState session, Runnable onLayoutChanged)
    {
        if (mx >= leftPanelW + 10 && mx < leftPanelW + 110 && my >= TOP_MENU_H + 2 && my < TOP_MENU_H + 18)
        {
            LightGizmo.INSTANCE.setRenderLightIcons(!LightGizmo.INSTANCE.isRenderLightIcons());
            return true;
        }

        if (mx >= leftPanelW + 115 && mx < leftPanelW + 225 && my >= TOP_MENU_H + 2 && my < TOP_MENU_H + 18)
        {
            session.showTimeline = !session.showTimeline;
            session.showRightSidebar = !session.showTimeline;
            onLayoutChanged.run();
            return true;
        }

        int modeStartX = leftPanelW + 235;
        GizmoMode[] modes = { GizmoMode.TRANSLATE, GizmoMode.SCALE, GizmoMode.ROTATE, GizmoMode.COMBINED, GizmoMode.TOP };
        int modeBtnW = 54;

        for (int i = 0; i < modes.length; i++)
        {
            int btnX = modeStartX + i * (modeBtnW + 3);

            if (mx >= btnX && mx < btnX + modeBtnW && my >= TOP_MENU_H + 2 && my < TOP_MENU_H + 18)
            {
                LightGizmo.INSTANCE.setMode(modes[i]);
                return true;
            }
        }

        int spaceX = modeStartX + modes.length * (modeBtnW + 3) + 4;

        if (mx >= spaceX && mx < spaceX + 54 && my >= TOP_MENU_H + 2 && my < TOP_MENU_H + 18)
        {
            LightGizmo.INSTANCE.toggleSpace();
            return true;
        }

        return false;
    }

    private void renderToolbarButtons(CLUIContext ctx, EditorSessionState session, int topY, int animLeftW)
    {
        boolean renderIcons = LightGizmo.INSTANCE.isRenderLightIcons();
        boolean hoverIcons = ctx.mouseX >= animLeftW + 10 && ctx.mouseX < animLeftW + 110 && ctx.mouseY >= topY + TOP_MENU_H + 2 && ctx.mouseY < topY + TOP_MENU_H + 18;
        int iconsBg = renderIcons ? (hoverIcons ? 0xFF2E7D32 : 0xFF1B5E20) : (hoverIcons ? 0xFF424242 : 0xFF212121);

        ctx.batcher.box(animLeftW + 10, topY + TOP_MENU_H + 2, animLeftW + 110, topY + TOP_MENU_H + 18, iconsBg);
        ctx.batcher.outline(animLeftW + 10, topY + TOP_MENU_H + 2, animLeftW + 110, topY + TOP_MENU_H + 18, renderIcons ? 0xFF81C784 : 0xFF555555, 1);
        ctx.batcher.icon(renderIcons ? CalLightsIcons.VISIBLE : CalLightsIcons.INVISIBLE, animLeftW + 14, topY + TOP_MENU_H + 2, 0xFFFFFFFF);
        ctx.batcher.text(CALKeys.LIGHT_ICONS.get(), animLeftW + 30, topY + TOP_MENU_H + 5, 0xFFFFFFFF);

        boolean hoverToggle = ctx.mouseX >= animLeftW + 115 && ctx.mouseX < animLeftW + 225 && ctx.mouseY >= topY + TOP_MENU_H + 2 && ctx.mouseY < topY + TOP_MENU_H + 18;
        int toggleBg = hoverToggle ? 0xFF3A3A4A : 0xFF1E1E24;

        ctx.batcher.box(animLeftW + 115, topY + TOP_MENU_H + 2, animLeftW + 225, topY + TOP_MENU_H + 18, toggleBg);
        ctx.batcher.outline(animLeftW + 115, topY + TOP_MENU_H + 2, animLeftW + 225, topY + TOP_MENU_H + 18, hoverToggle ? 0xFFFFAA00 : 0xFF3E3E4D, 1);
        ctx.batcher.icon(session.showTimeline ? CalLightsIcons.GEAR : CalLightsIcons.FILM, animLeftW + 119, topY + TOP_MENU_H + 2, 0xFFFFAA00);
        ctx.batcher.text(session.showTimeline ? CALKeys.INSPECTOR.get() : CALKeys.TIMELINE.get(), animLeftW + 137, topY + TOP_MENU_H + 5, 0xFFFFFFFF);

        int modeStartX = animLeftW + 235;
        GizmoMode currentMode = LightGizmo.INSTANCE.getMode();
        GizmoMode[] modes = { GizmoMode.TRANSLATE, GizmoMode.SCALE, GizmoMode.ROTATE, GizmoMode.COMBINED, GizmoMode.TOP };
        IKey[] modeLabels = {
            CALKeys.GIZMO_MODE_MOVE,
            CALKeys.GIZMO_MODE_SCALE,
            CALKeys.GIZMO_MODE_ROTATE,
            CALKeys.GIZMO_MODE_COMBINED,
            CALKeys.GIZMO_MODE_TOP
        };
        int modeBtnW = 54;

        for (int i = 0; i < modes.length; i++)
        {
            int btnX = modeStartX + i * (modeBtnW + 3);
            boolean isSelected = currentMode == modes[i];
            boolean hoverMode = ctx.mouseX >= btnX && ctx.mouseX < btnX + modeBtnW && ctx.mouseY >= topY + TOP_MENU_H + 2 && ctx.mouseY < topY + TOP_MENU_H + 18;
            int bg = isSelected ? 0xFF1565C0 : (hoverMode ? 0xFF3A3A4A : 0xFF1E1E24);
            int border = isSelected ? 0xFF64B5F6 : (hoverMode ? 0xFFFFAA00 : 0xFF3E3E4D);
            String labelStr = modeLabels[i].get();
            int lblW = MinecraftClient.getInstance().textRenderer.getWidth(labelStr);

            ctx.batcher.box(btnX, topY + TOP_MENU_H + 2, btnX + modeBtnW, topY + TOP_MENU_H + 18, bg);
            ctx.batcher.outline(btnX, topY + TOP_MENU_H + 2, btnX + modeBtnW, topY + TOP_MENU_H + 18, border, 1);
            ctx.batcher.text(labelStr, btnX + (modeBtnW - lblW) / 2, topY + TOP_MENU_H + 5, isSelected ? 0xFFFFFFFF : (hoverMode ? 0xFFFFAA00 : 0xFFCCCCCC));
        }

        int spaceX = modeStartX + modes.length * (modeBtnW + 3) + 4;
        boolean isLocal = LightGizmo.INSTANCE.getSpace() == GizmoSpace.LOCAL;
        boolean hoverSpace = ctx.mouseX >= spaceX && ctx.mouseX < spaceX + 54 && ctx.mouseY >= topY + TOP_MENU_H + 2 && ctx.mouseY < topY + TOP_MENU_H + 18;
        String spaceLabel = (isLocal ? CALKeys.GIZMO_SPACE_LOCAL : CALKeys.GIZMO_SPACE_GLOBAL).get();
        int spaceW = MinecraftClient.getInstance().textRenderer.getWidth(spaceLabel);

        ctx.batcher.box(spaceX, topY + TOP_MENU_H + 2, spaceX + 54, topY + TOP_MENU_H + 18, isLocal ? 0xFFD97706 : (hoverSpace ? 0xFF3A3A4A : 0xFF1E1E24));
        ctx.batcher.outline(spaceX, topY + TOP_MENU_H + 2, spaceX + 54, topY + TOP_MENU_H + 18, isLocal ? 0xFFFFCC80 : (hoverSpace ? 0xFFFFAA00 : 0xFF3E3E4D), 1);
        ctx.batcher.text(spaceLabel, spaceX + (54 - spaceW) / 2, topY + TOP_MENU_H + 5, 0xFFFFFFFF);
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

        ctx.batcher.box(dropX, dropY, dropX + dropW, dropY + dropH, 0xFF141418);
        ctx.batcher.outline(dropX, dropY, dropX + dropW, dropY + dropH, 0xFFFFAA00, 1);

        for (int i = 0; i < labels.length; i++)
        {
            int itemTop = dropY + i * itemH;
            boolean hover = ctx.mouseX >= dropX && ctx.mouseX < dropX + dropW && ctx.mouseY >= itemTop && ctx.mouseY < itemTop + itemH;
            int hoverText = i == dangerIndex ? 0xFFEF5350 : 0xFFFFAA00;

            ctx.batcher.box(dropX + 1, itemTop + 1, dropX + dropW - 1, itemTop + itemH - 1, hover ? 0xFF2A2A35 : 0xFF141418);
            ctx.batcher.text(labels[i], dropX + 8, itemTop + 5, hover ? hoverText : 0xFFE0E0E0);
        }
    }
}
