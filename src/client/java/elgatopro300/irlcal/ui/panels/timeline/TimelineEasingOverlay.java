package elgatopro300.irlcal.ui.panels.timeline;

import elgatopro300.irlcal.animation.LightAnimationTrack;
import elgatopro300.irlcal.animation.LightInterpolation;
import elgatopro300.irlcal.animation.LightKeyframe;
import elgatopro300.irlcal.graphics.CLBatcher;
import elgatopro300.irlcal.graphics.CLIcon;
import elgatopro300.irlcal.manager.CALUndoManager;
import elgatopro300.irlcal.ui.CALTheme;
import elgatopro300.irlcal.ui.CLUIContext;

/**
 * Floating upward easing selector grid and live curve preview card for animation keyframes.
 */
public class TimelineEasingOverlay
{
    private static final int DROP_H = 220;
    private static final int CELL_SIZE = 22;
    private static final int SPACING = 3;

    private boolean visible;

    public boolean isVisible()
    {
        return this.visible;
    }

    public void setVisible(boolean visible)
    {
        this.visible = visible;
    }

    public void toggle()
    {
        this.visible = !this.visible;
    }

    public void render(CLUIContext ctx, LightKeyframe selectedKf, int xC3, int y, int c3W)
    {
        if (!this.visible || selectedKf == null)
        {
            return;
        }

        LightInterpolation[] allInterps = LightInterpolation.values();
        int dropW = c3W - 16;
        int dropX = xC3 + 8;
        int dropY = y - DROP_H - 4;
        int gridStartX = dropX + 8;
        int gridStartY = dropY + 28;

        ctx.batcher.box(dropX + 2, dropY + 2, dropX + dropW + 2, dropY + DROP_H + 2, 0x66000000);
        ctx.batcher.box(dropX, dropY, dropX + dropW, dropY + DROP_H, CALTheme.SURFACE_BASE);
        ctx.batcher.outline(dropX, dropY, dropX + dropW, dropY + DROP_H, CALTheme.OUTLINE_RAISED, 1);

        int hoveredCellIdx = -1;

        for (int i = 0; i < allInterps.length; i++)
        {
            int cellX = gridStartX + (i % 6) * (CELL_SIZE + SPACING);
            int cellY = gridStartY + (i / 6) * (CELL_SIZE + SPACING);

            if (ctx.mouseX >= cellX && ctx.mouseX < cellX + CELL_SIZE && ctx.mouseY >= cellY && ctx.mouseY < cellY + CELL_SIZE)
            {
                hoveredCellIdx = i;
                break;
            }
        }

        LightInterpolation activeInterp = selectedKf.interp == null ? LightInterpolation.LINEAR : selectedKf.interp;
        LightInterpolation displayInterp = hoveredCellIdx != -1 ? allInterps[hoveredCellIdx] : activeInterp;

        ctx.batcher.text(displayInterp.name(), dropX + 10, dropY + 8, CALTheme.TEXT_PRIMARY);

        for (int i = 0; i < allInterps.length; i++)
        {
            int cellX = gridStartX + (i % 6) * (CELL_SIZE + SPACING);
            int cellY = gridStartY + (i / 6) * (CELL_SIZE + SPACING);
            LightInterpolation interp = allInterps[i];
            boolean isCurrent = activeInterp == interp;
            boolean isHovered = hoveredCellIdx == i;
            int color = isCurrent ? CALTheme.TEXT_ACTIVE : (isHovered ? CALTheme.ACCENT_PRIMARY : CALTheme.TEXT_SECONDARY);

            this.drawMiniCurve(ctx.batcher, cellX, cellY, CELL_SIZE, interp, color, isCurrent);
        }

        this.drawCurvePreview(ctx.batcher, dropX - 110, dropY + 8, 100, 100, displayInterp);
    }

    public boolean mouseClicked(int mx, int my, LightKeyframe selectedKf, int xC3, int y, int c3W, Runnable onUpdate)
    {
        if (!this.visible || selectedKf == null)
        {
            return false;
        }

        LightInterpolation[] allInterps = LightInterpolation.values();
        int dropW = c3W - 16;
        int dropX = xC3 + 8;
        int dropY = y - DROP_H - 4;
        int gridStartX = dropX + 8;
        int gridStartY = dropY + 28;

        if (mx >= dropX && mx < dropX + dropW && my >= dropY && my < dropY + DROP_H)
        {
            for (int i = 0; i < allInterps.length; i++)
            {
                int cellX = gridStartX + (i % 6) * (CELL_SIZE + SPACING);
                int cellY = gridStartY + (i / 6) * (CELL_SIZE + SPACING);

                if (mx >= cellX && mx < cellX + CELL_SIZE && my >= cellY && my < cellY + CELL_SIZE)
                {
                    CALUndoManager.pushState();
                    selectedKf.interp = allInterps[i];
                    this.visible = false;

                    if (onUpdate != null)
                    {
                        onUpdate.run();
                    }

                    break;
                }
            }

            return true;
        }

        this.visible = false;
        return true;
    }

    private void drawMiniCurve(CLBatcher batcher, int cx, int cy, int size, LightInterpolation interp, int color, boolean isSelected)
    {
        batcher.box(cx, cy, cx + size, cy + size, isSelected ? CALTheme.SURFACE_LIGHT : CALTheme.SURFACE_RECESSED);
        batcher.outline(cx, cy, cx + size, cy + size, isSelected ? CALTheme.ACCENT_PRIMARY : CALTheme.OUTLINE_CONTROL, 1);

        CLIcon icon = TimelineTrackCatalog.getInterpIcon(interp);

        if (icon != null)
        {
            batcher.icon(icon, cx + (size - 16) / 2, cy + (size - 16) / 2, color);
        }
    }

    private void drawCurvePreview(CLBatcher batcher, int px, int py, int pw, int ph, LightInterpolation interp)
    {
        batcher.box(px, py, px + pw, py + ph, CALTheme.SURFACE_RECESSED);
        batcher.outline(px, py, px + pw, py + ph, CALTheme.OUTLINE_RAISED, 1);
        batcher.box(px + pw / 2, py, px + pw / 2 + 1, py + ph, CALTheme.OUTLINE_SUBTLE);
        batcher.box(px, py + ph / 2, px + pw, py + ph / 2 + 1, CALTheme.OUTLINE_SUBTLE);

        int prevX = -1;
        int prevY = -1;
        int steps = 30;
        int padding = 6;

        for (int i = 0; i <= steps; i++)
        {
            float factor = (float) i / steps;
            float val = (float) LightAnimationTrack.calculateEasing(interp, factor);
            int ptX = px + padding + (int) (factor * (pw - padding * 2));
            int ptY = py + ph - padding - (int) (val * (ph - padding * 2));

            if (prevX != -1)
            {
                batcher.box(prevX, Math.min(prevY, ptY), ptX + 1, Math.max(prevY, ptY) + 1, CALTheme.ACCENT_PRIMARY);
            }

            prevX = ptX;
            prevY = ptY;
        }
    }
}
