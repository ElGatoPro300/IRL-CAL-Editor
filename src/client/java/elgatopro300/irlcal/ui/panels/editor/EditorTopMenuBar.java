package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.bbs.platform.RenderApi;
import elgatopro300.irlcal.gizmo.GizmoSpace;
import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.graphics.Icon;
import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.LightManager;
import elgatopro300.irlcal.manager.LightSaveManager;
import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIKeys;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.dock.DockLayout;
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
        UIContext ctx,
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
        UIContext ctx,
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
            UITheme.drawTooltip(ctx, this.hoveredTooltip, this.lastScreenW, this.lastScreenH);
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

                if (this.activeMenuDropdown != 0)
                {
                    this.dropdownMenu.restartAnimation();
                }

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
                    .action(Icons.SAVE, UIKeys.SAVE.get(), "Ctrl+S", false, () ->
                    {
                        LightSaveManager.forceSaveCurrent();
                        RenderApi.chat(UIKeys.SAVED_SUCCESS.get());
                    })
                    .action(Icons.GEAR, UIKeys.SETTINGS.get(), "", false, onOpenSettings)
                    .action(Icons.WRENCH, UIKeys.PATCH_MENU.get(), "", false, onOpenPatcher)
                    .separator()
                    .action(Icons.CLOSE, UIKeys.EXIT.get(), "Esc", true, this::exitEditor);
            }
            case 2 ->
            {
                this.dropdownMenu
                    .action(Icons.UNDO, UIKeys.KEY_UNDO.get(), "Ctrl+Z", false, () ->
                    {
                        UndoManager.undo();
                        onSelectionChanged.run();
                    })
                    .action(Icons.REDO, UIKeys.KEY_REDO.get(), "Ctrl+Y", false, () ->
                    {
                        UndoManager.redo();
                        onSelectionChanged.run();
                    })
                    .separator()
                    .action(Icons.TRASH, UIKeys.KEY_DELETE_KEYFRAME.get(), "Del", true, () ->
                    {
                        LightInstance sel = LightGizmo.INSTANCE.getSelectedLight();

                        if (sel != null)
                        {
                            UndoManager.pushState();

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
                    .action(Icons.LIGHT, UIKeys.ADD_POINT_SHORT.get(), "", false, () -> this.createLight(false, onSelectionChanged))
                    .action(Icons.FRUSTUM, UIKeys.ADD_SPOT_SHORT.get(), "", false, () -> this.createLight(true, onSelectionChanged))
                    .separator()
                    .toggle(UIKeys.LIGHT_ICONS.get(), LightGizmo.INSTANCE.isRenderLightIcons(), "", () ->
                        LightGizmo.INSTANCE.setRenderLightIcons(!LightGizmo.INSTANCE.isRenderLightIcons()))
                    .toggle(UIKeys.GIZMO_SPACE_LOCAL.get(), LightGizmo.INSTANCE.getSpace() == GizmoSpace.LOCAL, "", () ->
                        LightGizmo.INSTANCE.toggleSpace());
            }
            case 4 ->
            {
                this.dropdownMenu
                    .toggle(UIKeys.SCHEME.get(), session.showLeftSidebar, "", () ->
                    {
                        session.showLeftSidebar = !session.showLeftSidebar;
                        onLayoutChanged.run();
                    })
                    .toggle(UIKeys.INSPECTOR.get(), session.showRightSidebar, "", () ->
                    {
                        session.showRightSidebar = !session.showRightSidebar;
                        onLayoutChanged.run();
                    })
                    .toggle(UIKeys.TIMELINE.get(), session.showTimeline, "", () ->
                    {
                        session.showTimeline = !session.showTimeline;
                        onLayoutChanged.run();
                    })
                    .separator()
                    .action(Icons.LAYOUT, UIKeys.LAYOUT_DEFAULT.get(), "", false, () -> this.applyPreset(session, DockLayout.Preset.DEFAULT, onLayoutChanged))
                    .action(Icons.LAYOUT, UIKeys.LAYOUT_STUDIO.get(), "", false, () -> this.applyPreset(session, DockLayout.Preset.STUDIO, onLayoutChanged))
                    .action(Icons.FILM, UIKeys.LAYOUT_TIMELINE.get(), "", false, () -> this.applyPreset(session, DockLayout.Preset.TIMELINE, onLayoutChanged))
                    .action(Icons.MAXIMIZE, UIKeys.LAYOUT_MINIMAL.get(), "", false, () -> this.applyPreset(session, DockLayout.Preset.MINIMAL, onLayoutChanged))
                    .separator()
                    .toggle(UIKeys.LAYOUT_SWAP_SIDES.get(), session.swappedSides, "", () ->
                    {
                        session.swappedSides = !session.swappedSides;
                        onLayoutChanged.run();
                    })
                    .action(Icons.REFRESH, UIKeys.LAYOUT_RESET.get(), "", false, () ->
                    {
                        session.resetDockLayout();
                        onLayoutChanged.run();
                    });
            }
            case 5 ->
            {
                this.dropdownMenu
                    .action(Icons.KEY_CAP, UIKeys.KEYBINDS.get(), "", false, onOpenKeybinds)
                    .action(Icons.GEAR, UIKeys.SETTINGS.get(), "", false, onOpenSettings);
            }
        }
    }

    private void applyPreset(EditorSessionState session, DockLayout.Preset preset, Runnable onLayoutChanged)
    {
        session.applyDockPreset(preset);
        onLayoutChanged.run();
    }

    private void createLight(boolean spot, Runnable onSelectionChanged)
    {
        UndoManager.pushState();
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

    private void renderTopMenu(UIContext ctx, int width, int topY)
    {
        ctx.batcher.box(0, topY, width, topY + TOP_MENU_H, UITheme.surfaceDarkest());
        UITheme.drawDividerH(ctx, 0, topY + TOP_MENU_H - 1, width);

        if (Icons.LIGHT != null)
        {
            ctx.batcher.icon(Icons.LIGHT, 6, topY + 1, UITheme.primaryColor());
        }

        ctx.batcher.text(UIKeys.TITLE.get(), 24, topY + 5, UITheme.TEXT_ACTIVE);

        for (int idx = 1; idx <= 5; idx++)
        {
            this.renderTopMenuItem(ctx, this.menuX(idx), topY, this.menuLabel(idx), this.activeMenuDropdown == idx);
        }
    }

    private void renderTopMenuItem(UIContext ctx, int itemX, int topY, String label, boolean active)
    {
        int itemW = this.menuItemWidth(label);
        boolean hover = ctx.mouseX >= itemX && ctx.mouseX < itemX + itemW
            && ctx.mouseY >= topY && ctx.mouseY < topY + TOP_MENU_H;

        if (active || hover)
        {
            ctx.batcher.box(itemX, topY + 1, itemX + itemW, topY + TOP_MENU_H - 1, active ? UITheme.surfaceLight() : UITheme.surfaceRaised());
        }

        if (active)
        {
            ctx.batcher.box(itemX, topY + TOP_MENU_H - 2, itemX + itemW, topY + TOP_MENU_H, UITheme.primaryColor());
        }

        ctx.batcher.text(label, itemX + 7, topY + 5, (active || hover) ? UITheme.TEXT_ACTIVE : UITheme.TEXT_SECONDARY);
    }

    private void renderPanelTabs(
        UIContext ctx,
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

        ctx.batcher.box(animLeftW, tabY, centerRightX, tabY + TABS_H, UITheme.surfaceDarkest());
        UITheme.drawDividerH(ctx, animLeftW, tabY + TABS_H - 1, centerW);

        if (centerW > 110)
        {
            String previewLabel = UIKeys.VIEWPORT.get();
            int previewTabW = Math.min(centerW - 76, Math.max(76, CalPlatform.textWidth(previewLabel) + 34));

            if (previewTabW > 40)
            {
                UITheme.drawDockTab(ctx, animLeftW, tabY, previewTabW, TABS_H, Icons.VIDEO_CAMERA, previewLabel, true, false);
            }
        }

        if (animLeftW > 0)
        {
            Icon leftIcon = session.swappedSides ? Icons.PROPERTIES : Icons.LIST;
            String leftTitle = session.swappedSides ? UIKeys.INSPECTOR.get() : UIKeys.SCHEME.get();

            UITheme.drawTabHeader(ctx, 0, tabY, animLeftW, TABS_H, leftIcon, leftTitle, true);
        }

        if (animRightW > 0)
        {
            Icon rightIcon = session.swappedSides ? Icons.LIST : Icons.PROPERTIES;
            String rightTitle = session.swappedSides ? UIKeys.SCHEME.get() : UIKeys.INSPECTOR.get();

            UITheme.drawTabHeader(ctx, centerRightX, tabY, animRightW, TABS_H, rightIcon, rightTitle, true);
        }

        ctx.batcher.outline(animLeftW, tabY + TABS_H, centerRightX, contentH, UITheme.OUTLINE_SUBTLE, 1);

        if (centerW >= 72)
        {
            this.renderCenterIconStrip(ctx, session, topY, animLeftW, centerRightX);
        }
    }

    private void renderCenterIconStrip(UIContext ctx, EditorSessionState session, int topY, int animLeftW, int centerRightX)
    {
        int btnY = topY + TOP_MENU_H + 2;
        int stripX = this.toolbarStripX(animLeftW, centerRightX);

        boolean renderIcons = LightGizmo.INSTANCE.isRenderLightIcons();
        this.renderCenterIconButton(
            ctx,
            stripX,
            btnY,
            renderIcons ? Icons.VISIBLE : Icons.INVISIBLE,
            renderIcons,
            UIKeys.LIGHT_ICONS.get()
        );

        int timelineX = stripX + ICON_BTN_W + ICON_BTN_GAP;

        this.renderCenterIconButton(
            ctx,
            timelineX,
            btnY,
            Icons.FILM,
            session.showTimeline,
            UIKeys.TIMELINE.get()
        );

        int spaceX = timelineX + ICON_BTN_W + ICON_BTN_GAP;
        boolean isLocal = LightGizmo.INSTANCE.getSpace() == GizmoSpace.LOCAL;
        Icon spaceIcon = isLocal ? Icons.SPACE_LOCAL : Icons.SPACE_GLOBAL;
        String spaceTip = (isLocal ? UIKeys.GIZMO_SPACE_LOCAL : UIKeys.GIZMO_SPACE_GLOBAL).get();

        this.renderCenterIconButton(ctx, spaceX, btnY, spaceIcon, isLocal, spaceTip);
    }

    private void renderCenterIconButton(UIContext ctx, int x, int y, Icon icon, boolean active, String tooltip)
    {
        boolean hover = ctx.mouseX >= x && ctx.mouseX < x + ICON_BTN_W && ctx.mouseY >= y && ctx.mouseY < y + ICON_BTN_H;
        int tint = (active || hover) ? UITheme.TEXT_ACTIVE : UITheme.TEXT_SECONDARY;

        UITheme.drawIconButton(ctx, x, y, ICON_BTN_W, ICON_BTN_H, icon, tint, active, hover);

        if (hover)
        {
            this.hoveredTooltip = tooltip;
        }
    }

    private String menuLabel(int idx)
    {
        return switch (idx)
        {
            case 1 -> UIKeys.FILES.get();
            case 2 -> UIKeys.MENU_EDIT.get();
            case 3 -> UIKeys.MENU_TOOLS.get();
            case 4 -> UIKeys.WINDOWS.get();
            default -> UIKeys.MENU_HELP.get();
        };
    }

    private int menuX(int idx)
    {
        int x = 30 + CalPlatform.textWidth(UIKeys.TITLE.get()) + 10;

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
