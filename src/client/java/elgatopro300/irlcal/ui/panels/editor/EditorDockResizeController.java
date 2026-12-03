package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.ui.EditorSettings;
import elgatopro300.irlcal.ui.animation.Easing;
import elgatopro300.irlcal.ui.animation.UIAnimatedValue;
import elgatopro300.irlcal.ui.animation.UIAnimations;
import elgatopro300.irlcal.ui.state.EditorSessionState;

/**
 * Manages animated dock dimensions and interactive border resizing for {@link elgatopro300.irlcal.ui.panels.UIEditorPanel}.
 */
public class EditorDockResizeController
{
    private boolean draggingLeftBorder;
    private boolean draggingRightBorder;
    private boolean draggingTimelineBorder;

    private final UIAnimatedValue leftPanelAnim = new UIAnimatedValue(UIAnimations.DURATION, Easing.EASE_OUT_CUBIC);
    private final UIAnimatedValue rightPanelAnim = new UIAnimatedValue(UIAnimations.DURATION, Easing.EASE_OUT_CUBIC);
    private final UIAnimatedValue timelineAnim = new UIAnimatedValue(UIAnimations.DURATION, Easing.EASE_OUT_CUBIC);
    private final UIAnimatedValue topMenuAnim = new UIAnimatedValue(UIAnimations.DURATION, Easing.EASE_OUT_CUBIC);
    private final UIAnimatedValue statusBarAnim = new UIAnimatedValue(UIAnimations.DURATION, Easing.EASE_OUT_CUBIC);
    private final UIAnimatedValue patcherAnim = new UIAnimatedValue(UIAnimations.DURATION, Easing.EASE_OUT_CUBIC);

    private float currentTopMenuY = -999F;
    private float currentStatusBarY = -999F;
    private float currentTimelineH = -1F;
    private float currentRightPanelW = -1F;
    private float currentLeftPanelW = -1F;
    private float patcherPopupScale;
    private boolean animsInitialized;

    public float getCurrentLeftPanelW()
    {
        return this.currentLeftPanelW;
    }

    public float getCurrentRightPanelW()
    {
        return this.currentRightPanelW;
    }

    public float getCurrentTimelineH()
    {
        return this.currentTimelineH;
    }

    public float getCurrentTopMenuY()
    {
        return this.currentTopMenuY;
    }

    public float getCurrentStatusBarY()
    {
        return this.currentStatusBarY;
    }

    public float getPatcherPopupScale()
    {
        return this.patcherPopupScale;
    }

    public boolean isDraggingLeftBorder()
    {
        return this.draggingLeftBorder;
    }

    public boolean isDraggingRightBorder()
    {
        return this.draggingRightBorder;
    }

    public boolean isDraggingTimelineBorder()
    {
        return this.draggingTimelineBorder;
    }

    public boolean isDraggingAnyBorder()
    {
        return this.draggingLeftBorder || this.draggingRightBorder || this.draggingTimelineBorder;
    }

    public void updateAnimatedDimensions(EditorSessionState session, LightInstance selected, boolean closing, boolean showPatcherPopup, int panelH)
    {
        float targetLeftW = closing ? 0F : (session.showLeftSidebar ? session.leftSidebarW : 0F);
        float targetRightW = closing ? 0F : (session.showRightSidebar ? session.rightSidebarW : 0F);
        float targetTimelineH = closing ? 0F : ((session.showTimeline && selected != null) ? session.timelineHeight : 0F);
        float targetTopY = closing ? -EditorTopMenuBar.TOP_MENU_H : 0F;
        float targetBotY = closing ? panelH : (panelH - EditorStatusBar.HEIGHT);
        float targetPatcherScale = showPatcherPopup ? 1F : 0F;

        if (this.currentLeftPanelW < 0F)
        {
            this.currentLeftPanelW = 0F;
        }

        if (this.currentRightPanelW < 0F)
        {
            this.currentRightPanelW = 0F;
        }

        if (this.currentTimelineH < 0F)
        {
            this.currentTimelineH = 0F;
        }

        if (this.currentTopMenuY < -900F)
        {
            this.currentTopMenuY = -EditorTopMenuBar.TOP_MENU_H;
        }

        if (this.currentStatusBarY < -900F)
        {
            this.currentStatusBarY = panelH;
        }

        if (!this.animsInitialized)
        {
            this.animsInitialized = true;
            this.leftPanelAnim.snap(0F);
            this.rightPanelAnim.snap(0F);
            this.timelineAnim.snap(0F);
            this.topMenuAnim.snap(-EditorTopMenuBar.TOP_MENU_H);
            this.statusBarAnim.snap(panelH);
            this.patcherAnim.snap(0F);
        }

        this.patcherPopupScale = this.patcherAnim.update(targetPatcherScale);
        this.currentLeftPanelW = this.leftPanelAnim.update(targetLeftW);
        this.currentRightPanelW = this.rightPanelAnim.update(targetRightW);
        this.currentTimelineH = this.timelineAnim.update(targetTimelineH);
        this.currentTopMenuY = this.topMenuAnim.update(targetTopY);
        this.currentStatusBarY = this.statusBarAnim.update(targetBotY);
    }

    public boolean isFullyClosed(boolean closing, int panelH)
    {
        if (!closing)
        {
            return false;
        }

        if (!EditorSettings.INSTANCE.simplifyAnimations)
        {
            return this.currentLeftPanelW <= 1F
                && this.currentRightPanelW <= 1F
                && this.currentTimelineH <= 1F
                && this.currentTopMenuY <= -EditorTopMenuBar.TOP_MENU_H + 1F
                && this.currentStatusBarY >= panelH - 1F;
        }

        return true;
    }

    public boolean tryBeginBorderDrag(EditorSessionState session, int mx, int my, int panelW, int leftPanelW, int animRightW, int contentH)
    {
        if (this.isHoverLeftBorder(session, mx, my, leftPanelW, EditorTopMenuBar.TOP_MENU_H, contentH))
        {
            this.draggingLeftBorder = true;
            return true;
        }

        if (this.isHoverRightBorder(session, mx, my, panelW, animRightW, EditorTopMenuBar.TOP_MENU_H, contentH))
        {
            this.draggingRightBorder = true;
            return true;
        }

        if (this.isHoverTimelineBorder(session, mx, my, LightGizmo.INSTANCE.getSelectedLight(), panelW, leftPanelW, animRightW, contentH))
        {
            this.draggingTimelineBorder = true;
            return true;
        }

        return false;
    }

    public boolean handleBorderDrag(EditorSessionState session, double mx, double my, int btn, int panelW, int panelH, Runnable onResized)
    {
        if (btn != 0 || !this.isDraggingAnyBorder())
        {
            return false;
        }

        if (this.draggingLeftBorder)
        {
            session.leftSidebarW = Math.max(80, Math.min(panelW / 3, (int) mx));
        }

        if (this.draggingRightBorder)
        {
            session.rightSidebarW = Math.max(100, Math.min(panelW / 3, (int) (panelW - mx)));
        }

        if (this.draggingTimelineBorder)
        {
            session.timelineHeight = Math.max(60, Math.min(panelH / 2, panelH - EditorStatusBar.HEIGHT - (int) my));
        }

        onResized.run();
        return true;
    }

    public boolean handleBorderRelease(EditorSessionState session, int btn)
    {
        if (btn == 0 && this.isDraggingAnyBorder())
        {
            this.draggingLeftBorder = false;
            this.draggingRightBorder = false;
            this.draggingTimelineBorder = false;
            session.saveDockLayout();
            return true;
        }

        return false;
    }

    public boolean isHoverLeftBorder(EditorSessionState session, int mx, int my, int leftW, int minY, int maxY)
    {
        return session.showLeftSidebar && mx >= leftW - 3 && mx <= leftW + 3 && my >= minY && my < maxY;
    }

    public boolean isHoverRightBorder(EditorSessionState session, int mx, int my, int panelW, int rightW, int minY, int maxY)
    {
        return session.showRightSidebar && mx >= panelW - rightW - 3 && mx <= panelW - rightW + 3 && my >= minY && my < maxY;
    }

    public boolean isHoverTimelineBorder(EditorSessionState session, int mx, int my, LightInstance selected, int panelW, int leftW, int rightW, int contentH)
    {
        return session.showTimeline && selected != null
            && mx >= leftW && mx <= panelW - rightW
            && my >= contentH - 3 && my <= contentH + 3;
    }

    public int effectiveLeftW(EditorSessionState session)
    {
        float target = session.showLeftSidebar ? session.leftSidebarW : 0F;

        return (int) (EditorSettings.INSTANCE.simplifyAnimations ? target : (this.currentLeftPanelW < 0F ? target : this.currentLeftPanelW));
    }

    public int effectiveRightW(EditorSessionState session)
    {
        float target = session.showRightSidebar ? session.rightSidebarW : 0F;

        return (int) (EditorSettings.INSTANCE.simplifyAnimations ? target : (this.currentRightPanelW < 0F ? target : this.currentRightPanelW));
    }

    public int effectiveTimelineH(EditorSessionState session, int baseHeight)
    {
        float target = (session.showTimeline && LightGizmo.INSTANCE.getSelectedLight() != null) ? baseHeight : 0F;

        return (int) (EditorSettings.INSTANCE.simplifyAnimations ? target : (this.currentTimelineH < 0F ? target : this.currentTimelineH));
    }
}
