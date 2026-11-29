package elgatopro300.cal_lights.ui.panels.editor;

import elgatopro300.cal_lights.ui.CALKeys;
import elgatopro300.cal_lights.ui.CLUIContext;
import elgatopro300.cal_lights.ui.input.KeyNameHelper;
import elgatopro300.cal_lights.ui.state.EditorSessionState;

/**
 * Renders the bottom diagnostic status bar and panel resize border grab handles.
 */
public class EditorStatusBar
{
    public static final int HEIGHT = 16;

    public void renderStatusBar(CLUIContext ctx, EditorSessionState session, int width, int barY)
    {
        ctx.batcher.box(0, barY, width, barY + HEIGHT, 0xFF0E0E12);
        ctx.batcher.outline(0, barY, width, barY + HEIGHT, 0xFF1C1C24, 1);

        ctx.batcher.text(CALKeys.MOUSE_POS.get(ctx.mouseX, ctx.mouseY), 8, barY + 4, 0xFF888899);

        String scrollStr = CALKeys.SCROLL_VALUE.get(session.lastScrollY);

        ctx.batcher.text(scrollStr, (width - 100) / 2, barY + 4, 0xFF888899);

        String keysStr = CALKeys.PRESSED_KEYS.get(KeyNameHelper.formatPressedKeys(session.currentlyPressedKeys));

        ctx.batcher.text(keysStr, width - 180, barY + 4, 0xFF888899);
    }

    public void renderResizeHandles(
        CLUIContext ctx,
        EditorSessionState session,
        boolean hasSelectedLight,
        int width,
        int height,
        int topMenuH,
        int animLeftW,
        int animRightW,
        int animTimelineH,
        int contentH,
        boolean hoverLeft,
        boolean dragLeft,
        boolean hoverRight,
        boolean dragRight,
        boolean hoverTimeline,
        boolean dragTimeline
    )
    {
        if (session.showLeftSidebar && animLeftW > 0)
        {
            this.drawVerticalHandle(ctx, animLeftW, topMenuH, height - HEIGHT, hoverLeft, dragLeft);
        }

        if (session.showRightSidebar && animRightW > 0)
        {
            this.drawVerticalHandle(ctx, width - animRightW, topMenuH, height - HEIGHT, hoverRight, dragRight);
        }

        if (session.showTimeline && hasSelectedLight && animTimelineH > 0)
        {
            if (hoverTimeline || dragTimeline)
            {
                int col = dragTimeline ? 0xFFFFAA00 : 0x88FFAA00;

                ctx.batcher.box(animLeftW, contentH - 1, width - animRightW, contentH + 1, col);
            }

            boolean active = hoverTimeline || dragTimeline;
            int handleBg = active ? 0xFF2B2B36 : 0xFF141418;
            int handleBorder = active ? 0xFFFFAA00 : 0xFF3E3E4D;
            int dotCol = active ? 0xFFFFAA00 : 0xFF777788;
            int cx = animLeftW + (width - animLeftW - animRightW) / 2;

            ctx.batcher.box(cx - 15, contentH - 3, cx + 15, contentH + 3, handleBg);
            ctx.batcher.outline(cx - 15, contentH - 3, cx + 15, contentH + 3, handleBorder, 1);
            ctx.batcher.box(cx - 5, contentH - 1, cx - 3, contentH + 1, dotCol);
            ctx.batcher.box(cx - 1, contentH - 1, cx + 1, contentH + 1, dotCol);
            ctx.batcher.box(cx + 3, contentH - 1, cx + 5, contentH + 1, dotCol);
        }
    }

    private void drawVerticalHandle(CLUIContext ctx, int x, int topY, int botY, boolean hovered, boolean dragging)
    {
        if (hovered || dragging)
        {
            int col = dragging ? 0xFFFFAA00 : 0x88FFAA00;

            ctx.batcher.box(x - 1, topY, x + 1, botY, col);
        }

        boolean active = hovered || dragging;
        int handleBg = active ? 0xFF2B2B36 : 0xFF141418;
        int handleBorder = active ? 0xFFFFAA00 : 0xFF3E3E4D;
        int dotCol = active ? 0xFFFFAA00 : 0xFF777788;
        int cy = topY + (botY - topY) / 2;

        ctx.batcher.box(x - 3, cy - 15, x + 3, cy + 15, handleBg);
        ctx.batcher.outline(x - 3, cy - 15, x + 3, cy + 15, handleBorder, 1);
        ctx.batcher.box(x - 1, cy - 5, x + 1, cy - 3, dotCol);
        ctx.batcher.box(x - 1, cy - 1, x + 1, cy + 1, dotCol);
        ctx.batcher.box(x - 1, cy + 3, x + 1, cy + 5, dotCol);
    }
}
