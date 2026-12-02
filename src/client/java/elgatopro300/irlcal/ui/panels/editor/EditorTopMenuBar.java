package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.bbs.platform.RenderApi;
import elgatopro300.irlcal.gizmo.GizmoSpace;
import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.graphics.CLIcon;
import elgatopro300.irlcal.graphics.CalLightsIcons;
import elgatopro300.irlcal.manager.CALUndoManager;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.LightManager;
import elgatopro300.irlcal.manager.LightSaveManager;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.CALKeys;
import elgatopro300.irlcal.ui.CALTheme;
import elgatopro300.irlcal.ui.CLUIContext;
import elgatopro300.irlcal.ui.dock.CalDockLayout;
import elgatopro300.irlcal.ui.state.EditorSessionState;

import net.minecraft.util.math.Vec3d;

import java.util.concurrent.ThreadLocalRandom;

/**
 * BBS CML 3.0-styled top menu bar ({@code File | Edit | Tools | Window | Help}),
 * folder-style dock tab headers, and compact viewport icon strip.
 */
public class EditorTopMenuBar
{
    public static final int TOP_MENU_H = 18;
    public static final int TABS_H = 20;

    private static final int ICON_BTN_W = 20;
    private static final int ICON_BTN_H = 16;
    private static final int ICON_BTN_GAP = 3;

    private final EditorDropdownMenu dropdownMenu = new EditorDropdownMenu();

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

    public void renderDropdowns(
        CLUIContext ctx,
        EditorSessionState session,
        Runnable onOpenSettings,
        Runnable onOpenKeybinds,
        Runnable onOpenPatcher,
        Runnable onLayoutChanged,
        Runnable onSelectionChanged
    )
    {
        if (this.activeMenuDropdown != 0)
        {
            this.buildDropdown(
                this.activeMenuDropdown,
                session,
                onOpenSettings,
                onOpenKeybinds,
                onOpenPatcher,
                onLayoutChanged,
                onSelectionChanged
            );
            this.dropdownMenu.render(ctx, this.menuX(this.activeMenuDropdown), TOP_MENU_H);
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
        Runnable onOpenKeybinds,
        Runnable onOpenPatcher,
        Runnable onLayoutChanged,
        Runnable onSelectionChanged
    )
    {
        if (this.activeMenuDropdown == 0)
        {
            return false;
        }

        this.buildDropdown(
            this.activeMenuDropdown,
            session,
            onOpenSettings,
            onOpenKeybinds,
            onOpenPatcher,
            onLayoutChanged,
            onSelectionChanged
        );

        int dropX = this.menuX(this.activeMenuDropdown);

        if (this.dropdownMenu.mouseClicked(mx, my, dropX, TOP_MENU_H))
        {
            this.activeMenuDropdown = 0;
            return true;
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

        for (int idx = 1; idx <= 5; idx++)
        {
            int x = this.menuX(idx);
            int w = this.menuItemWidth(this.menuLabel(idx));

            if (mx >= x && mx < x + w)
            {
                this.activeMenuDropdown = this.activeMenuDropdown == idx ? 0 : idx;
                return true;
            }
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

    private void buildDropdown(
        int menuIdx,
        EditorSessionState session,
        Runnable onOpenSettings,
        Runnable onOpenKeybinds,
        Runnable onOpenPatcher,
        Runnable onLayoutChanged,
        Runnable onSelectionChanged
    )
    {
        this.dropdownMenu.clear();

        switch (menuIdx)
        {
            case 1 ->
            {
                this.dropdownMenu
                    .action(CalLightsIcons.SAVE, CALKeys.SAVE.get(), "Ctrl+S", false, () ->
                    {
                        LightSaveManager.forceSaveCurrent();
                        RenderApi.chat(CALKeys.SAVED_SUCCESS.get());
                    })
                    .action(CalLightsIcons.GEAR, CALKeys.SETTINGS.get(), "", false, onOpenSettings)
                    .action(CalLightsIcons.WRENCH, CALKeys.PATCH_MENU.get(), "", false, onOpenPatcher)
                    .separator()
                    .action(CalLightsIcons.CLOSE, CALKeys.EXIT.get(), "Esc", true, this::exitEditor);
            }
            case 2 ->
            {
                this.dropdownMenu
                    .action(CalLightsIcons.UNDO, CALKeys.KEY_UNDO.get(), "Ctrl+Z", false, () ->
                    {
                        CALUndoManager.undo();
                        onSelectionChanged.run();
                    })
                    .action(CalLightsIcons.REDO, CALKeys.KEY_REDO.get(), "Ctrl+Y", false, () ->
                    {
                        CALUndoManager.redo();
                        onSelectionChanged.run();
                    })
                    .separator()
                    .action(CalLightsIcons.TRASH, CALKeys.KEY_DELETE_KEYFRAME.get(), "Del", true, () ->
                    {
                        LightInstance sel = LightGizmo.INSTANCE.getSelectedLight();

                        if (sel != null)
                        {
                            CALUndoManager.pushState();

                            if (sel.isSpot)
                            {
                                LightManager.INSTANCE.removeSpot(sel.id);
                            }
                            else
                            {
                                LightManager.INSTANCE.removePoint(sel.id);
                            }

                            LightGizmo.INSTANCE.setSelectedLight(null);
                            onSelectionChanged.run();
                        }
                    });
            }
            case 3 ->
            {
                this.dropdownMenu
                    .action(CalLightsIcons.LIGHT, CALKeys.ADD_POINT_SHORT.get(), "", false, () -> this.createLight(false, onSelectionChanged))
                    .action(CalLightsIcons.FRUSTUM, CALKeys.ADD_SPOT_SHORT.get(), "", false, () -> this.createLight(true, onSelectionChanged))
                    .separator()
                    .toggle(CALKeys.LIGHT_ICONS.get(), LightGizmo.INSTANCE.isRenderLightIcons(), "", () ->
                        LightGizmo.INSTANCE.setRenderLightIcons(!LightGizmo.INSTANCE.isRenderLightIcons()))
                    .toggle(CALKeys.GIZMO_SPACE_LOCAL.get(), LightGizmo.INSTANCE.getSpace() == GizmoSpace.LOCAL, "", () ->
                        LightGizmo.INSTANCE.toggleSpace());
            }
            case 4 ->
            {
                this.dropdownMenu
                    .toggle(CALKeys.SCHEME.get(), session.showLeftSidebar, "", () ->
                    {
                        session.showLeftSidebar = !session.showLeftSidebar;
                        onLayoutChanged.run();
                    })
                    .toggle(CALKeys.INSPECTOR.get(), session.showRightSidebar, "", () ->
                    {
                        session.showRightSidebar = !session.showRightSidebar;
                        onLayoutChanged.run();
                    })
                    .toggle(CALKeys.TIMELINE.get(), session.showTimeline, "", () ->
                    {
                        session.showTimeline = !session.showTimeline;
                        onLayoutChanged.run();
                    })
                    .separator()
                    .action(CalLightsIcons.LAYOUT, CALKeys.LAYOUT_DEFAULT.get(), "", false, () -> this.applyPreset(session, CalDockLayout.Preset.DEFAULT, onLayoutChanged))
                    .action(CalLightsIcons.LAYOUT, CALKeys.LAYOUT_STUDIO.get(), "", false, () -> this.applyPreset(session, CalDockLayout.Preset.STUDIO, onLayoutChanged))
                    .action(CalLightsIcons.FILM, CALKeys.LAYOUT_TIMELINE.get(), "", false, () -> this.applyPreset(session, CalDockLayout.Preset.TIMELINE, onLayoutChanged))
                    .action(CalLightsIcons.MAXIMIZE, CALKeys.LAYOUT_MINIMAL.get(), "", false, () -> this.applyPreset(session, CalDockLayout.Preset.MINIMAL, onLayoutChanged))
                    .separator()
                    .toggle(CALKeys.LAYOUT_SWAP_SIDES.get(), session.swappedSides, "", () ->
                    {
                        session.swappedSides = !session.swappedSides;
                        onLayoutChanged.run();
                    })
                    .action(CalLightsIcons.REFRESH, CALKeys.LAYOUT_RESET.get(), "", false, () ->
                    {
                        session.resetDockLayout();
                        onLayoutChanged.run();
                    });
            }
            case 5 ->
            {
                this.dropdownMenu
                    .action(CalLightsIcons.KEY_CAP, CALKeys.KEYBINDS.get(), "", false, onOpenKeybinds)
                    .action(CalLightsIcons.GEAR, CALKeys.SETTINGS.get(), "", false, onOpenSettings);
            }
        }
    }

    private void applyPreset(EditorSessionState session, CalDockLayout.Preset preset, Runnable onLayoutChanged)
    {
        session.applyDockPreset(preset);
        onLayoutChanged.run();
    }

    private void createLight(boolean spot, Runnable onSelectionChanged)
    {
        CALUndoManager.pushState();
        Vec3d p = RenderApi.cameraPosition(RenderApi.camera());
        int id = ThreadLocalRandom.current().nextInt(100000, 999999);
        LightInstance light = spot
            ? LightManager.INSTANCE.updateSpot(id, (float) p.x, (float) p.y, (float) p.z, 0F, -1F, 0F, 1F, 1F, 1F, 1F, 35F, 10F, 12F)
            : LightManager.INSTANCE.updatePoint(id, (float) p.x, (float) p.y, (float) p.z, 1F, 1F, 1F, 1F, 6F);

        light.persistent = true;
        LightGizmo.INSTANCE.setSelectedLight(light);
        onSelectionChanged.run();
    }

    private void exitEditor()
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

    private void renderTopMenu(CLUIContext ctx, int width, int topY)
    {
        ctx.batcher.box(0, topY, width, topY + TOP_MENU_H, CALTheme.surfaceDarkest());
        CALTheme.drawDividerH(ctx, 0, topY + TOP_MENU_H - 1, width);

        if (CalLightsIcons.LIGHT != null)
        {
            ctx.batcher.icon(CalLightsIcons.LIGHT, 6, topY + 1, CALTheme.primaryColor());
        }

        ctx.batcher.text(CALKeys.TITLE.get(), 24, topY + 5, CALTheme.TEXT_ACTIVE);

        for (int idx = 1; idx <= 5; idx++)
        {
            this.renderTopMenuItem(ctx, this.menuX(idx), topY, this.menuLabel(idx), this.activeMenuDropdown == idx);
        }
    }

    private void renderTopMenuItem(CLUIContext ctx, int itemX, int topY, String label, boolean active)
    {
        int itemW = this.menuItemWidth(label);
        boolean hover = ctx.mouseX >= itemX && ctx.mouseX < itemX + itemW
            && ctx.mouseY >= topY && ctx.mouseY < topY + TOP_MENU_H;

        if (active || hover)
        {
            ctx.batcher.box(itemX, topY + 1, itemX + itemW, topY + TOP_MENU_H - 1, active ? CALTheme.surfaceLight() : CALTheme.surfaceRaised());
        }

        if (active)
        {
            ctx.batcher.box(itemX, topY + TOP_MENU_H - 2, itemX + itemW, topY + TOP_MENU_H, CALTheme.primaryColor());
        }

        ctx.batcher.text(label, itemX + 7, topY + 5, (active || hover) ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_SECONDARY);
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

        ctx.batcher.box(animLeftW, tabY, centerRightX, tabY + TABS_H, CALTheme.surfaceDarkest());
        CALTheme.drawDividerH(ctx, animLeftW, tabY + TABS_H - 1, centerW);

        if (centerW > 110)
        {
            String previewLabel = CALKeys.VIEWPORT.get();
            int previewTabW = Math.min(centerW - 76, Math.max(76, CalPlatform.textWidth(previewLabel) + 34));

            if (previewTabW > 40)
            {
                CALTheme.drawDockTab(ctx, animLeftW, tabY, previewTabW, TABS_H, CalLightsIcons.VIDEO_CAMERA, previewLabel, true, false);
            }
        }

        if (animLeftW > 0)
        {
            CLIcon leftIcon = session.swappedSides ? CalLightsIcons.PROPERTIES : CalLightsIcons.LIST;
            String leftTitle = session.swappedSides ? CALKeys.INSPECTOR.get() : CALKeys.SCHEME.get();

            CALTheme.drawTabHeader(ctx, 0, tabY, animLeftW, TABS_H, leftIcon, leftTitle, true);
        }

        if (animRightW > 0)
        {
            CLIcon rightIcon = session.swappedSides ? CalLightsIcons.LIST : CalLightsIcons.PROPERTIES;
            String rightTitle = session.swappedSides ? CALKeys.SCHEME.get() : CALKeys.INSPECTOR.get();

            CALTheme.drawTabHeader(ctx, centerRightX, tabY, animRightW, TABS_H, rightIcon, rightTitle, true);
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

        this.renderCenterIconButton(
            ctx,
            timelineX,
            btnY,
            CalLightsIcons.FILM,
            session.showTimeline,
            CALKeys.TIMELINE.get()
        );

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

    private String menuLabel(int idx)
    {
        return switch (idx)
        {
            case 1 -> CALKeys.FILES.get();
            case 2 -> CALKeys.MENU_EDIT.get();
            case 3 -> CALKeys.MENU_TOOLS.get();
            case 4 -> CALKeys.WINDOWS.get();
            default -> CALKeys.MENU_HELP.get();
        };
    }

    private int menuX(int idx)
    {
        int x = 30 + CalPlatform.textWidth(CALKeys.TITLE.get()) + 10;

        for (int i = 1; i < idx; i++)
        {
            x += this.menuItemWidth(this.menuLabel(i)) + 2;
        }

        return x;
    }

    private int menuItemWidth(String label)
    {
        return CalPlatform.textWidth(label) + 14;
    }

    private int toolbarStripX(int animLeftW, int centerRightX)
    {
        int totalStripW = ICON_BTN_W * 3 + ICON_BTN_GAP * 2;

        return Math.max(animLeftW + 4, centerRightX - totalStripW - 6);
    }
}
