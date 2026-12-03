package elgatopro300.irlcal.ui.panels;

import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIElement;
import elgatopro300.irlcal.ui.UIKeys;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.elements.UITrackpad;
import elgatopro300.irlcal.ui.panels.editor.EditorDockResizeController;
import elgatopro300.irlcal.ui.panels.editor.EditorLightShortcuts;
import elgatopro300.irlcal.ui.panels.editor.EditorSettingsPopup;
import elgatopro300.irlcal.ui.panels.editor.EditorStatusBar;
import elgatopro300.irlcal.ui.panels.editor.EditorTopMenuBar;
import elgatopro300.irlcal.ui.panels.editor.GizmoGestureHud;
import elgatopro300.irlcal.ui.panels.editor.GizmoViewportToolbar;
import elgatopro300.irlcal.ui.panels.editor.LightOutlinerPanel;
import elgatopro300.irlcal.ui.panels.editor.ViewportContextMenu;
import elgatopro300.irlcal.ui.state.EditorSessionState;

/**
 * Root orchestrator panel for the CAL Light Editor.
 * Coordinates layout animations, selection synchronization, and input routing across dedicated panel collaborators.
 */
public class UIEditorPanel extends UIElement
{
    private final EditorSessionState session;
    private final EditorDockResizeController dockResize = new EditorDockResizeController();
    private final EditorTopMenuBar topMenuBar = new EditorTopMenuBar();
    private final GizmoViewportToolbar gizmoToolbar = new GizmoViewportToolbar();
    private final LightOutlinerPanel outlinerPanel;
    private final EditorSettingsPopup settingsPopup = new EditorSettingsPopup();
    private final ViewportContextMenu contextMenu;
    private final EditorStatusBar statusBar = new EditorStatusBar();
    private final UIShaderPatcherPanel patcherPanel;

    public boolean closing;
    public boolean showSettingsPopup;
    public boolean showPatcherPopup;
    public boolean searchFocused;

    private UIElement activeSettingsPanel;
    private AnimationEditorPanel timelinePanel;
    private LightInstance lastSelected;

    public UIEditorPanel()
    {
        this(new EditorSessionState());
    }

    public UIEditorPanel(EditorSessionState session)
    {
        this.session = session;
        this.session.loadDockLayout();
        this.outlinerPanel = new LightOutlinerPanel(this::rebuildSettings);
        this.contextMenu = new ViewportContextMenu(this::rebuildSettings);
        this.patcherPanel = new UIShaderPatcherPanel(() -> this.showPatcherPopup = false);

        UndoManager.setRestoreListener(() ->
        {
            this.rebuildSettings();
            this.resize(this.x, this.y, this.w, this.h);
        });

        this.rebuildSettings();
    }

    public void rebuildSettings()
    {
        UITrackpad.activeEditingTrackpad = null;

        LightInstance selected = LightGizmo.INSTANCE.getSelectedLight();

        if (selected == null)
        {
            this.activeSettingsPanel = null;
            this.timelinePanel = null;
        }
        else
        {
            this.activeSettingsPanel = new LightInspectorPanel(selected, () -> {});
            this.timelinePanel = new AnimationEditorPanel(selected, () -> {});
        }

        this.layoutChildren(this.x, this.y, this.w, this.h, selected);
        this.lastSelected = selected;
    }

    @Override
    public void resize(int px, int py, int pw, int ph)
    {
        super.resize(px, py, pw, ph);
        this.layoutChildren(px, py, pw, ph, LightGizmo.INSTANCE.getSelectedLight());
    }

    @Override
    public void render(UIContext ctx)
    {
        LightInstance selected = LightGizmo.INSTANCE.getSelectedLight();

        this.dockResize.updateAnimatedDimensions(this.session, selected, this.closing, this.showPatcherPopup, this.h);
        this.showSettingsPopup = this.settingsPopup.isVisible();
        this.searchFocused = this.outlinerPanel.isSearchFocused();

        int animLeftW = (int) this.dockResize.getCurrentLeftPanelW();
        int animRightW = (int) this.dockResize.getCurrentRightPanelW();
        int animTimelineH = (int) this.dockResize.getCurrentTimelineH();
        int topY = (int) this.dockResize.getCurrentTopMenuY();
        int botY = (int) this.dockResize.getCurrentStatusBarY();
        int contentH = botY - animTimelineH;
        int headerOffset = EditorTopMenuBar.TOP_MENU_H + EditorTopMenuBar.TABS_H;

        if (selected != this.lastSelected)
        {
            this.rebuildSettings();
        }

        int inspectorX = this.session.swappedSides ? this.x : (this.x + this.w - animRightW);
        int inspectorW = this.session.swappedSides ? animLeftW : animRightW;
        int outlinerX = this.session.swappedSides ? (this.x + this.w - animRightW) : this.x;
        int outlinerW = this.session.swappedSides ? animRightW : animLeftW;

        if (this.activeSettingsPanel != null && inspectorW > 0)
        {
            this.activeSettingsPanel.resize(inspectorX, this.y + topY + headerOffset, inspectorW, botY - topY - headerOffset);
        }

        if (this.timelinePanel != null && animTimelineH > 0)
        {
            this.timelinePanel.resize(this.x + animLeftW, this.y + botY - animTimelineH, this.w - animLeftW - animRightW, animTimelineH);
        }

        if (animLeftW > 0)
        {
            UITheme.drawSurfacePanel(ctx, 0, topY + EditorTopMenuBar.TOP_MENU_H, animLeftW, botY - (topY + EditorTopMenuBar.TOP_MENU_H));
        }

        if (animRightW > 0)
        {
            UITheme.drawSurfacePanel(ctx, this.w - animRightW, topY + EditorTopMenuBar.TOP_MENU_H, animRightW, botY - (topY + EditorTopMenuBar.TOP_MENU_H));
        }

        this.topMenuBar.renderTopAndToolbar(ctx, this.session, this.w, this.h, topY, animLeftW, animRightW, contentH);
        this.outlinerPanel.render(ctx, selected, outlinerX, outlinerW, topY, botY, headerOffset);
        this.renderRightInspector(ctx, inspectorX, inspectorW, topY, headerOffset);

        if (!this.closing)
        {
            int viewX = animLeftW;
            int viewY = topY + headerOffset;
            int viewW = this.w - animLeftW - animRightW;
            int viewH = contentH - viewY;

            this.gizmoToolbar.render(ctx, viewX, viewY);
            GizmoGestureHud.render(ctx, viewX, viewY, viewW, viewH);
        }

        if (animTimelineH > 0 && this.timelinePanel != null)
        {
            this.timelinePanel.render(ctx);
        }

        boolean hoverLeft = this.dockResize.isHoverLeftBorder(this.session, ctx.mouseX, ctx.mouseY, animLeftW, topY + EditorTopMenuBar.TOP_MENU_H, botY);
        boolean hoverRight = this.dockResize.isHoverRightBorder(this.session, ctx.mouseX, ctx.mouseY, this.w, animRightW, topY + EditorTopMenuBar.TOP_MENU_H, botY);
        boolean hoverTimeline = this.dockResize.isHoverTimelineBorder(this.session, ctx.mouseX, ctx.mouseY, selected, this.w, animLeftW, animRightW, contentH);

        this.statusBar.renderResizeHandles(
            ctx,
            this.session,
            selected != null,
            this.w,
            this.h,
            EditorTopMenuBar.TOP_MENU_H,
            animLeftW,
            animRightW,
            animTimelineH,
            contentH,
            hoverLeft,
            this.dockResize.isDraggingLeftBorder(),
            hoverRight,
            this.dockResize.isDraggingRightBorder(),
            hoverTimeline,
            this.dockResize.isDraggingTimelineBorder()
        );

        this.topMenuBar.renderDropdowns(
            ctx,
            this.session,
            () ->
            {
                this.settingsPopup.open();
                this.showSettingsPopup = true;
            },
            () ->
            {
                this.settingsPopup.openCategory(2);
                this.showSettingsPopup = true;
            },
            this::openPatcherPopup,
            this::onDockLayoutChanged,
            this::rebuildSettings
        );
        this.settingsPopup.render(ctx, this.session, this.w, this.h);
        this.renderPatcherPopup(ctx);
        this.contextMenu.render(ctx, this.w, this.h);
        this.statusBar.renderStatusBar(ctx, this.session, this.w, botY);
    }

    @Override
    public boolean scroll(int mx, int my, double amount)
    {
        if (this.showPatcherPopup)
        {
            if (this.patcherPanel != null)
            {
                this.patcherPanel.scroll(mx, my, amount);
            }

            return true;
        }

        if (this.settingsPopup.isVisible())
        {
            return this.settingsPopup.scroll(mx, my, amount, this.w, this.h);
        }

        int animLeftW = this.dockResize.effectiveLeftW(this.session);
        int animRightW = this.dockResize.effectiveRightW(this.session);
        int animTimelineH = this.dockResize.effectiveTimelineH(this.session, 140);
        int contentH = this.h - EditorStatusBar.HEIGHT - animTimelineH;

        if (animTimelineH > 0 && this.timelinePanel != null && mx >= 0 && mx < this.w && my >= contentH && my < this.h - EditorStatusBar.HEIGHT)
        {
            this.timelinePanel.scroll(mx, my, amount);
            return true;
        }

        int headerOffset = EditorTopMenuBar.TOP_MENU_H + EditorTopMenuBar.TABS_H;
        int outlinerX = this.session.swappedSides ? (this.w - animRightW) : 0;
        int outlinerW = this.session.swappedSides ? animRightW : animLeftW;
        int inspectorX = this.session.swappedSides ? 0 : (this.w - animRightW);
        int inspectorW = this.session.swappedSides ? animLeftW : animRightW;

        if (outlinerW > 0 && this.outlinerPanel.scroll(mx, my, amount, outlinerX, outlinerW, headerOffset, this.h - EditorStatusBar.HEIGHT))
        {
            return true;
        }

        if (inspectorW > 0 && this.activeSettingsPanel != null && mx >= inspectorX && mx < inspectorX + inspectorW && my >= headerOffset && my < this.h - EditorStatusBar.HEIGHT)
        {
            return this.activeSettingsPanel.scroll(mx, my, amount);
        }

        this.session.cameraSpeedIndex = Math.max(1, Math.min(40, this.session.cameraSpeedIndex + (int) amount));
        this.session.lastScrollY = this.session.getCameraSpeed();
        return true;
    }

    @Override
    public boolean mouseClicked(int mx, int my, int btn)
    {
        if (this.showPatcherPopup)
        {
            if (this.patcherPanel != null)
            {
                this.patcherPanel.mouseClicked(mx, my, btn);
            }

            return true;
        }

        if (UITrackpad.activeEditingTrackpad != null && !UITrackpad.activeEditingTrackpad.isHovered(mx, my))
        {
            UITrackpad.activeEditingTrackpad.commitEdit();
        }

        int leftPanelW = this.dockResize.effectiveLeftW(this.session);
        int animRightW = this.dockResize.effectiveRightW(this.session);
        int animTimelineH = this.dockResize.effectiveTimelineH(this.session, 140);
        int contentH = this.h - EditorStatusBar.HEIGHT - animTimelineH;
        int headerOffset = EditorTopMenuBar.TOP_MENU_H + EditorTopMenuBar.TABS_H;

        if (!this.settingsPopup.isVisible() && !this.topMenuBar.hasActiveDropdown())
        {
            if (this.timelinePanel != null && this.timelinePanel.isShowEasingDropdown())
            {
                this.timelinePanel.mouseClicked(mx, my, btn);
                return true;
            }

            if (animTimelineH > 0 && this.timelinePanel != null && mx >= 0 && mx < this.w && my >= contentH && my < this.h - EditorStatusBar.HEIGHT)
            {
                this.timelinePanel.mouseClicked(mx, my, btn);
                return true;
            }
        }

        if (this.contextMenu.isVisible() && this.contextMenu.handlePopupClick(mx, my, this.w, this.h))
        {
            return true;
        }

        if (btn == 1 && !this.settingsPopup.isVisible() && !this.topMenuBar.hasActiveDropdown())
        {
            if (mx >= leftPanelW && mx < this.w - animRightW && my >= headerOffset && my < contentH)
            {
                if (this.contextMenu.tryOpenAtViewport(mx, my))
                {
                    return true;
                }
            }
        }

        if (btn == 0 && !this.settingsPopup.isVisible() && !this.topMenuBar.hasActiveDropdown())
        {
            if (this.dockResize.tryBeginBorderDrag(this.session, mx, my, this.w, leftPanelW, animRightW, contentH))
            {
                return true;
            }
        }

        if (this.settingsPopup.mouseClicked(mx, my, btn, this.session, this.w, this.h))
        {
            this.showSettingsPopup = this.settingsPopup.isVisible();
            return true;
        }

        if (this.topMenuBar.handleDropdownClick(
            mx,
            my,
            this.session,
            () ->
            {
                this.settingsPopup.open();
                this.showSettingsPopup = true;
            },
            () ->
            {
                this.settingsPopup.openCategory(2);
                this.showSettingsPopup = true;
            },
            this::openPatcherPopup,
            this::onDockLayoutChanged,
            this::rebuildSettings
        ))
        {
            return true;
        }

        if (this.topMenuBar.handleTopTabClick(mx, my))
        {
            return true;
        }

        int outlinerX = this.session.swappedSides ? (this.w - animRightW) : 0;
        int outlinerW = this.session.swappedSides ? animRightW : leftPanelW;
        int inspectorW = this.session.swappedSides ? leftPanelW : animRightW;

        if (inspectorW > 0 && this.activeSettingsPanel != null && this.activeSettingsPanel.mouseClicked(mx, my, btn))
        {
            return true;
        }

        if (outlinerW > 0 && this.outlinerPanel.mouseClicked(mx, my, outlinerX, outlinerW, headerOffset, this.h - EditorStatusBar.HEIGHT))
        {
            this.searchFocused = this.outlinerPanel.isSearchFocused();
            return true;
        }

        this.searchFocused = this.outlinerPanel.isSearchFocused();

        if (this.topMenuBar.handleToolbarClick(mx, my, leftPanelW, this.w - animRightW, this.session, this::onDockLayoutChanged))
        {
            return true;
        }

        return this.gizmoToolbar.mouseClicked(mx, my, btn, leftPanelW, headerOffset, () ->
        {
            this.settingsPopup.openCategory(8);
            this.showSettingsPopup = true;
        });
    }

    @Override
    public boolean mouseReleased(int mx, int my, int btn)
    {
        if (this.showPatcherPopup)
        {
            return true;
        }

        if (this.dockResize.handleBorderRelease(this.session, btn))
        {
            return true;
        }

        if (this.settingsPopup.isVisible())
        {
            return this.settingsPopup.mouseReleased(mx, my, btn);
        }

        this.settingsPopup.mouseReleased(mx, my, btn);

        int animTimelineH = this.dockResize.effectiveTimelineH(this.session, this.session.timelineHeight);
        int animRightW = this.dockResize.effectiveRightW(this.session);
        int contentH = this.h - EditorStatusBar.HEIGHT - animTimelineH;

        if (animTimelineH > 0 && this.timelinePanel != null && mx >= 0 && mx < this.w && my >= contentH && my < this.h - EditorStatusBar.HEIGHT)
        {
            this.timelinePanel.mouseReleased(mx, my, btn);
            return true;
        }

        return animRightW > 0 && this.activeSettingsPanel != null && this.activeSettingsPanel.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy)
    {
        if (this.dockResize.handleBorderDrag(this.session, mx, my, btn, this.w, this.h, this::rebuildSettings))
        {
            return true;
        }

        if (this.showPatcherPopup)
        {
            return true;
        }

        if (this.settingsPopup.isVisible())
        {
            return this.settingsPopup.mouseDragged(mx, my, btn, dx, dy, this.w);
        }

        int animTimelineH = this.dockResize.effectiveTimelineH(this.session, this.session.timelineHeight);
        int animRightW = this.dockResize.effectiveRightW(this.session);
        int contentH = this.h - EditorStatusBar.HEIGHT - animTimelineH;

        if (animTimelineH > 0 && this.timelinePanel != null && mx >= 0 && mx < this.w && my >= contentH && my < this.h - EditorStatusBar.HEIGHT)
        {
            this.timelinePanel.mouseDragged(mx, my, btn, dx, dy);
            return true;
        }

        return animRightW > 0 && this.activeSettingsPanel != null && this.activeSettingsPanel.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (this.showPatcherPopup)
        {
            if (keyCode == CalInputKeys.KEY_ESCAPE)
            {
                this.showPatcherPopup = false;
            }

            return true;
        }

        boolean ctrl = CalPlatform.hasControlDown();

        if (ctrl && keyCode == CalInputKeys.KEY_Z)
        {
            UndoManager.undo();
            return true;
        }

        if (ctrl && keyCode == CalInputKeys.KEY_Y)
        {
            UndoManager.redo();
            return true;
        }

        if (this.settingsPopup.keyPressed(keyCode, this.session))
        {
            this.showSettingsPopup = this.settingsPopup.isVisible();
            return true;
        }

        if (keyCode == CalInputKeys.KEY_F1)
        {
            boolean visible = !this.session.showLeftSidebar || !this.session.showRightSidebar;

            this.session.showLeftSidebar = visible;
            this.session.showRightSidebar = visible;
            this.rebuildSettings();
            return true;
        }

        if (keyCode == CalInputKeys.KEY_F8)
        {
            CalPlatform.closeCurrentScreen();
            return true;
        }

        if (this.session.showLeftSidebar && this.outlinerPanel.keyPressed(keyCode))
        {
            this.searchFocused = this.outlinerPanel.isSearchFocused();
            return true;
        }

        if (this.session.showRightSidebar && this.activeSettingsPanel != null && this.activeSettingsPanel.keyPressed(keyCode, scanCode, modifiers))
        {
            return true;
        }

        if (this.session.showTimeline && this.timelinePanel != null && this.timelinePanel.keyPressed(keyCode, scanCode, modifiers))
        {
            return true;
        }

        if (EditorLightShortcuts.handleLightClipboardKeys(this.session, ctrl, keyCode, this.outlinerPanel.isSearchFocused(), this::rebuildSettings))
        {
            return true;
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers)
    {
        if (this.showPatcherPopup)
        {
            return true;
        }

        if (this.settingsPopup.isVisible())
        {
            return this.settingsPopup.charTyped(chr, modifiers);
        }

        if (this.session.showLeftSidebar && this.outlinerPanel.charTyped(chr))
        {
            return true;
        }

        if (this.session.showRightSidebar && this.activeSettingsPanel != null && this.activeSettingsPanel.charTyped(chr, modifiers))
        {
            return true;
        }

        if (this.session.showTimeline && this.timelinePanel != null && this.timelinePanel.charTyped(chr, modifiers))
        {
            return true;
        }

        return super.charTyped(chr, modifiers);
    }

    public boolean isFullyClosed()
    {
        return this.dockResize.isFullyClosed(this.closing, this.h);
    }

    private void layoutChildren(int px, int py, int pw, int ph, LightInstance selected)
    {
        int leftPanelW = this.session.showLeftSidebar ? this.session.leftSidebarW : 0;
        int rightPanelW = this.session.showRightSidebar ? this.session.rightSidebarW : 0;
        int timelineH = (this.session.showTimeline && selected != null) ? this.session.timelineHeight : 0;
        int headerOffset = EditorTopMenuBar.TOP_MENU_H + EditorTopMenuBar.TABS_H;

        if (this.activeSettingsPanel != null)
        {
            this.activeSettingsPanel.resize(px + pw - rightPanelW, py + headerOffset, rightPanelW, ph - headerOffset - EditorStatusBar.HEIGHT);
        }

        if (this.timelinePanel != null)
        {
            this.timelinePanel.resize(px + leftPanelW, py + ph - EditorStatusBar.HEIGHT - timelineH, pw - leftPanelW - rightPanelW, timelineH);
        }
    }

    private void openPatcherPopup()
    {
        this.showPatcherPopup = true;

        if (this.patcherPanel != null)
        {
            this.patcherPanel.reload();
        }
    }

    private void onDockLayoutChanged()
    {
        this.session.saveDockLayout();
        this.rebuildSettings();
    }

    private void renderRightInspector(UIContext ctx, int panelX, int animRightW, int topY, int headerOffset)
    {
        if (animRightW <= 0)
        {
            return;
        }

        if (this.activeSettingsPanel != null)
        {
            this.activeSettingsPanel.render(ctx);
        }
        else
        {
            int panelTop = topY + headerOffset;
            int panelH = (int) this.dockResize.getCurrentStatusBarY() - panelTop;
            int cx = panelX + animRightW / 2;
            int cy = panelTop + Math.max(40, panelH / 2);

            if (Icons.PROPERTIES != null)
            {
                ctx.batcher.icon(
                    Icons.PROPERTIES,
                    cx - Icons.PROPERTIES.w / 2,
                    cy - 26,
                    UITheme.withAlpha(UITheme.TEXT_ACTIVE, 0.22F)
                );
            }

            String line1 = UIKeys.NO_LIGHT_SELECTED.get();
            String line2 = UIKeys.CLICK_ANY_LIGHT.get();
            String line3 = UIKeys.CLICK_IN_VIEWPORT.get();

            ctx.batcher.text(line1, cx - CalPlatform.textWidth(line1) / 2, cy - 4, UITheme.TEXT_SECONDARY);
            ctx.batcher.text(line2, cx - CalPlatform.textWidth(line2) / 2, cy + 10, UITheme.TEXT_MUTED);
            ctx.batcher.text(line3, cx - CalPlatform.textWidth(line3) / 2, cy + 22, UITheme.TEXT_MUTED);
        }
    }

    private void renderPatcherPopup(UIContext ctx)
    {
        float scale = this.dockResize.getPatcherPopupScale();

        if (scale <= 0.01F)
        {
            return;
        }

        int alpha = (int) (0x90 * scale);

        ctx.batcher.box(0, 0, this.w, this.h, (alpha << 24) | 0x0B0B0E);

        ctx.batcher.pushScaleCentered(this.w / 2F, this.h / 2F, scale);

        int pW = 450;
        int pH = 300;
        int pX = (this.w - pW) / 2;
        int pY = (this.h - pH) / 2;

        if (this.patcherPanel != null)
        {
            this.patcherPanel.resize(pX, pY, pW, pH);
            this.patcherPanel.render(ctx);
        }

        ctx.batcher.popTransform();
    }
}
