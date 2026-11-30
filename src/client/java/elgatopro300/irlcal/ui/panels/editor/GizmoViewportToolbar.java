package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.gizmo.GizmoMode;
import elgatopro300.irlcal.gizmo.GizmoSpace;
import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.graphics.CLIcon;
import elgatopro300.irlcal.graphics.CalLightsIcons;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.CALKeys;
import elgatopro300.irlcal.ui.CLUIContext;
import elgatopro300.irlcal.ui.IKey;

/**
 * Floating CML 3.0 vertical gizmo toolbar rendered inside the 3D viewport.
 */
public class GizmoViewportToolbar
{
    private static final int BAR_W = 20;
    private static final int BTN_H = 20;
    private static final int MARGIN = 6;
    private static final GizmoMode[] MODES = {
        GizmoMode.TRANSLATE,
        GizmoMode.SCALE,
        GizmoMode.ROTATE,
        GizmoMode.COMBINED,
        GizmoMode.TOP
    };
    private static final IKey[] MODE_LABELS = {
        CALKeys.GIZMO_MODE_MOVE,
        CALKeys.GIZMO_MODE_SCALE,
        CALKeys.GIZMO_MODE_ROTATE,
        CALKeys.GIZMO_MODE_COMBINED,
        CALKeys.GIZMO_MODE_TOP
    };

    private static CLIcon iconForMode(GizmoMode mode)
    {
        return switch (mode)
        {
            case TRANSLATE -> CalLightsIcons.ALL_DIRECTIONS;
            case SCALE -> CalLightsIcons.MAXIMIZE;
            case ROTATE -> CalLightsIcons.ARC;
            case COMBINED -> CalLightsIcons.GIZMO;
            case TOP -> CalLightsIcons.SPHERE;
        };
    }

    /**
     * Renders the vertical 20px gizmo toolbar and active hover tooltip.
     */
    public void render(CLUIContext ctx, int viewportX, int viewportY)
    {
        int x = viewportX + MARGIN;
        int y = viewportY + MARGIN;
        int totalH = (MODES.length + 3) * BTN_H;
        GizmoMode currentMode = LightGizmo.INSTANCE.getMode();
        GizmoSpace currentSpace = LightGizmo.INSTANCE.getSpace();
        boolean snap = LightGizmo.INSTANCE.isSnapToGrid();
        String tooltip = null;
        int tooltipY = y;

        ctx.batcher.box(x, y, x + BAR_W, y + totalH, 0xCC18191C);
        ctx.batcher.outline(x, y, x + BAR_W, y + totalH, 0xFF2D2E36, 1);

        for (int i = 0; i < MODES.length; i++)
        {
            int by = y + i * BTN_H;
            boolean active = currentMode == MODES[i];
            boolean hover = ctx.mouseX >= x && ctx.mouseX < x + BAR_W && ctx.mouseY >= by && ctx.mouseY < by + BTN_H;

            this.drawButton(ctx, x, by, iconForMode(MODES[i]), active, hover, 0xFF1976D2);

            if (hover)
            {
                tooltip = MODE_LABELS[i].get();
                tooltipY = by;
            }
        }

        int spaceY = y + MODES.length * BTN_H;
        boolean hoverSpace = ctx.mouseX >= x && ctx.mouseX < x + BAR_W && ctx.mouseY >= spaceY && ctx.mouseY < spaceY + BTN_H;
        CLIcon spaceIcon = currentSpace == GizmoSpace.LOCAL ? CalLightsIcons.SPACE_LOCAL : CalLightsIcons.SPACE_GLOBAL;

        ctx.batcher.box(x, spaceY, x + BAR_W, spaceY + 1, 0xFF2E303A);
        this.drawButton(ctx, x, spaceY, spaceIcon, currentSpace == GizmoSpace.LOCAL, hoverSpace, 0xFFD97706);

        if (hoverSpace)
        {
            tooltip = (currentSpace == GizmoSpace.LOCAL ? CALKeys.GIZMO_SPACE_LOCAL : CALKeys.GIZMO_SPACE_GLOBAL).get();
            tooltipY = spaceY;
        }

        int snapY = spaceY + BTN_H;
        boolean hoverSnap = ctx.mouseX >= x && ctx.mouseX < x + BAR_W && ctx.mouseY >= snapY && ctx.mouseY < snapY + BTN_H;

        this.drawButton(ctx, x, snapY, CalLightsIcons.CHECKMARK, snap, hoverSnap, 0xFF2E7D32);

        if (hoverSnap)
        {
            tooltip = CALKeys.GIZMO_SNAP.get();
            tooltipY = snapY;
        }

        int gearY = snapY + BTN_H;
        boolean hoverGear = ctx.mouseX >= x && ctx.mouseX < x + BAR_W && ctx.mouseY >= gearY && ctx.mouseY < gearY + BTN_H;

        this.drawButton(ctx, x, gearY, CalLightsIcons.GEAR, false, hoverGear, 0xFF1976D2);

        if (hoverGear)
        {
            tooltip = CALKeys.GIZMO_TAB.get();
            tooltipY = gearY;
        }

        if (tooltip != null)
        {
            int tw = CalPlatform.textWidth(tooltip);
            int tx = x + BAR_W + 4;
            int ty = tooltipY + 3;

            ctx.batcher.box(tx, ty, tx + tw + 8, ty + 14, 0xE6141418);
            ctx.batcher.outline(tx, ty, tx + tw + 8, ty + 14, 0xFFFFAA00, 1);
            ctx.batcher.text(tooltip, tx + 4, ty + 3, 0xFFFFFFFF);
        }
    }

    /**
     * Handles toolbar clicks, returning true when consumed.
     */
    public boolean mouseClicked(int mx, int my, int btn, int viewportX, int viewportY, Runnable onOpenGizmoSettings)
    {
        if (btn != 0)
        {
            return false;
        }

        int x = viewportX + MARGIN;
        int y = viewportY + MARGIN;
        int totalH = (MODES.length + 3) * BTN_H;

        if (mx < x || mx >= x + BAR_W || my < y || my >= y + totalH)
        {
            return false;
        }

        int index = (my - y) / BTN_H;

        if (index >= 0 && index < MODES.length)
        {
            LightGizmo.INSTANCE.setMode(MODES[index]);
            return true;
        }

        if (index == MODES.length)
        {
            LightGizmo.INSTANCE.toggleSpace();
            return true;
        }

        if (index == MODES.length + 1)
        {
            LightGizmo.INSTANCE.setSnapToGrid(!LightGizmo.INSTANCE.isSnapToGrid());
            return true;
        }

        if (index == MODES.length + 2 && onOpenGizmoSettings != null)
        {
            onOpenGizmoSettings.run();
            return true;
        }

        return false;
    }

    private void drawButton(CLUIContext ctx, int x, int y, CLIcon icon, boolean active, boolean hover, int activeColor)
    {
        if (active)
        {
            ctx.batcher.box(x + 1, y + 1, x + BAR_W - 1, y + BTN_H - 1, activeColor);
        }
        else if (hover)
        {
            ctx.batcher.box(x + 1, y + 1, x + BAR_W - 1, y + BTN_H - 1, 0x44FFFFFF);
        }

        if (icon != null)
        {
            ctx.batcher.icon(icon, x + 2, y + 2, active ? 0xFFFFFFFF : (hover ? 0xFFFFAA00 : 0xFFCCCCCC));
        }
    }
}
