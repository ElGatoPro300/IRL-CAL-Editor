package elgatopro300.irlcal.ui.panels.timeline;

import elgatopro300.irlcal.animation.LightAnimationTrack;
import elgatopro300.irlcal.animation.LightInterpolation;
import elgatopro300.irlcal.animation.LightKeyframe;
import elgatopro300.irlcal.graphics.Batcher2D;
import elgatopro300.irlcal.graphics.Icon;
import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.animation.UIAnimationRegistry;

import java.util.EnumMap;
import java.util.Map;

/**
 * BBS CML 3.0-styled interpolation picker overlay ({@code UIInterpolationContextMenu}):
 * live animated curve graph preview, copy/paste interpolation buttons, and all 44
 * {@code Icons.INTERP_*} atlas icons in a responsive grid.
 */
public class TimelineEasingOverlay
{
    private static final int COLS = 8;
    private static final int CELL_SIZE = 20;
    private static final int SPACING = 2;
    private static final int GRAPH_H = 54;
    private static final int TITLE_H = 22;
    private static final int DROP_W = COLS * (CELL_SIZE + SPACING) + 16;
    private static final int DROP_H = TITLE_H + GRAPH_H + 6 * (CELL_SIZE + SPACING) + 22;

    private static final Map<LightInterpolation, Icon> ICON_MAP = new EnumMap<>(LightInterpolation.class);
    private static LightInterpolation copiedInterpolation;

    private boolean visible;

    static
    {
        initIconMap();
    }

    private static void initIconMap()
    {
        ICON_MAP.put(LightInterpolation.LINEAR, Icons.INTERP_LINEAR);
        ICON_MAP.put(LightInterpolation.CONSTANT, Icons.INTERP_CONST);
        ICON_MAP.put(LightInterpolation.STEP, Icons.INTERP_STEP);
        ICON_MAP.put(LightInterpolation.SMOOTHSTEP, Icons.INTERP_SMOOTHSTEP);
        ICON_MAP.put(LightInterpolation.SMOOTHERSTEP, Icons.INTERP_SMOOTHERSTEP);
        ICON_MAP.put(LightInterpolation.QUAD_IN, Icons.INTERP_QUAD_IN);
        ICON_MAP.put(LightInterpolation.QUAD_OUT, Icons.INTERP_QUAD_OUT);
        ICON_MAP.put(LightInterpolation.QUAD_INOUT, Icons.INTERP_QUAD_INOUT);
        ICON_MAP.put(LightInterpolation.CUBIC_IN, Icons.INTERP_CUBIC_IN);
        ICON_MAP.put(LightInterpolation.CUBIC_OUT, Icons.INTERP_CUBIC_OUT);
        ICON_MAP.put(LightInterpolation.CUBIC_INOUT, Icons.INTERP_CUBIC_INOUT);
        ICON_MAP.put(LightInterpolation.QUART_IN, Icons.INTERP_QUART_IN);
        ICON_MAP.put(LightInterpolation.QUART_OUT, Icons.INTERP_QUART_OUT);
        ICON_MAP.put(LightInterpolation.QUART_INOUT, Icons.INTERP_QUART_INOUT);
        ICON_MAP.put(LightInterpolation.QUINT_IN, Icons.INTERP_QUINT_IN);
        ICON_MAP.put(LightInterpolation.QUINT_OUT, Icons.INTERP_QUINT_OUT);
        ICON_MAP.put(LightInterpolation.QUINT_INOUT, Icons.INTERP_QUINT_INOUT);
        ICON_MAP.put(LightInterpolation.EXP_IN, Icons.INTERP_EXP_IN);
        ICON_MAP.put(LightInterpolation.EXP_OUT, Icons.INTERP_EXP_OUT);
        ICON_MAP.put(LightInterpolation.EXP_INOUT, Icons.INTERP_EXP_INOUT);
        ICON_MAP.put(LightInterpolation.SINE_IN, Icons.INTERP_SINE_IN);
        ICON_MAP.put(LightInterpolation.SINE_OUT, Icons.INTERP_SINE_OUT);
        ICON_MAP.put(LightInterpolation.SINE_INOUT, Icons.INTERP_SINE_INOUT);
        ICON_MAP.put(LightInterpolation.CIRCLE_IN, Icons.INTERP_CIRCLE_IN);
        ICON_MAP.put(LightInterpolation.CIRCLE_OUT, Icons.INTERP_CIRCLE_OUT);
        ICON_MAP.put(LightInterpolation.CIRCLE_INOUT, Icons.INTERP_CIRCLE_INOUT);
        ICON_MAP.put(LightInterpolation.BACK_IN, Icons.INTERP_BACK_IN);
        ICON_MAP.put(LightInterpolation.BACK_OUT, Icons.INTERP_BACK_OUT);
        ICON_MAP.put(LightInterpolation.BACK_INOUT, Icons.INTERP_BACK_INOUT);
        ICON_MAP.put(LightInterpolation.ELASTIC_IN, Icons.INTERP_ELASTIC_IN);
        ICON_MAP.put(LightInterpolation.ELASTIC_OUT, Icons.INTERP_ELASTIC_OUT);
        ICON_MAP.put(LightInterpolation.ELASTIC_INOUT, Icons.INTERP_ELASTIC_INOUT);
        ICON_MAP.put(LightInterpolation.BOUNCE_IN, Icons.INTERP_BOUNCE_IN);
        ICON_MAP.put(LightInterpolation.BOUNCE_OUT, Icons.INTERP_BOUNCE_OUT);
        ICON_MAP.put(LightInterpolation.BOUNCE_INOUT, Icons.INTERP_BOUNCE_INOUT);
        ICON_MAP.put(LightInterpolation.CUBIC, Icons.INTERP_CUBIC);
        ICON_MAP.put(LightInterpolation.HERMITE, Icons.INTERP_HERMITE);
        ICON_MAP.put(LightInterpolation.BEZIER, Icons.INTERP_BEZIER);
        ICON_MAP.put(LightInterpolation.BSPLINE, Icons.INTERP_BSPLINE);
        ICON_MAP.put(LightInterpolation.AKIMA, Icons.INTERP_AKIMA);
        ICON_MAP.put(LightInterpolation.MAKIMA, Icons.INTERP_MAKIMA);
        ICON_MAP.put(LightInterpolation.TCB, Icons.INTERP_TCB);
        ICON_MAP.put(LightInterpolation.MONOTONE, Icons.INTERP_MONOTONE);
        ICON_MAP.put(LightInterpolation.NURBS, Icons.INTERP_NURBS);
    }

    public static Icon iconFor(LightInterpolation interp)
    {
        if (ICON_MAP.isEmpty() || ICON_MAP.get(LightInterpolation.LINEAR) == null)
        {
            initIconMap();
        }

        Icon icon = ICON_MAP.get(interp);

        return icon != null ? icon : Icons.INTERP_LINEAR;
    }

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

    public void render(UIContext ctx, LightKeyframe selectedKf, int xC3, int y, int c3W)
    {
        if (!this.visible || selectedKf == null)
        {
            return;
        }

        LightInterpolation[] allInterps = LightInterpolation.values();
        int dropX = Math.max(4, xC3 + c3W - DROP_W - 6);
        int dropY = Math.max(24, y - DROP_H - 4);
        int graphX = dropX + 8;
        int graphY = dropY + TITLE_H + 6;
        int graphW = DROP_W - 16;
        int gridStartX = dropX + 8;
        int gridStartY = graphY + GRAPH_H + 6;

        LightInterpolation activeInterp = selectedKf.interp == null ? LightInterpolation.LINEAR : selectedKf.interp;
        int hoveredCellIdx = -1;

        for (int i = 0; i < allInterps.length; i++)
        {
            int cellX = gridStartX + (i % COLS) * (CELL_SIZE + SPACING);
            int cellY = gridStartY + (i / COLS) * (CELL_SIZE + SPACING);

            if (ctx.mouseX >= cellX && ctx.mouseX < cellX + CELL_SIZE && ctx.mouseY >= cellY && ctx.mouseY < cellY + CELL_SIZE)
            {
                hoveredCellIdx = i;
                break;
            }
        }

        LightInterpolation displayInterp = hoveredCellIdx != -1 ? allInterps[hoveredCellIdx] : activeInterp;

        UITheme.drawOverlayShell(ctx, dropX, dropY, DROP_W, DROP_H, TITLE_H, displayInterp.name());

        /* Copy / Paste interpolation buttons in title bar left */
        int copyX = dropX + 4;
        int pasteX = dropX + 24;
        boolean hoverCopy = ctx.mouseX >= copyX && ctx.mouseX < copyX + 18 && ctx.mouseY >= dropY + 2 && ctx.mouseY < dropY + 20;
        boolean hoverPaste = ctx.mouseX >= pasteX && ctx.mouseX < pasteX + 18 && ctx.mouseY >= dropY + 2 && ctx.mouseY < dropY + 20;

        UITheme.drawIconButton(ctx, copyX, dropY + 3, 18, 16, Icons.COPY, hoverCopy ? UITheme.TEXT_ACTIVE : UITheme.TEXT_SECONDARY, false, hoverCopy);
        UITheme.drawIconButton(ctx, pasteX, dropY + 3, 18, 16, Icons.PASTE, copiedInterpolation != null ? (hoverPaste ? UITheme.TEXT_ACTIVE : UITheme.primaryColor()) : UITheme.TEXT_MUTED, false, hoverPaste);

        /* Live animated curve preview graph */
        renderCurveGraph(ctx.batcher, graphX, graphY, graphW, GRAPH_H, displayInterp);

        /* 44-icon interpolation grid */
        UITheme.drawSurfacePane(ctx, gridStartX - 2, gridStartY - 2, COLS * (CELL_SIZE + SPACING) + 2, 6 * (CELL_SIZE + SPACING) + 2);

        for (int i = 0; i < allInterps.length; i++)
        {
            int cellX = gridStartX + (i % COLS) * (CELL_SIZE + SPACING);
            int cellY = gridStartY + (i / COLS) * (CELL_SIZE + SPACING);
            boolean isSel = allInterps[i] == activeInterp;
            boolean isHov = i == hoveredCellIdx;
            float hAnim = UIAnimationRegistry.hover(cellX, cellY, CELL_SIZE, CELL_SIZE, 30 + i, isHov);

            if (isSel)
            {
                ctx.batcher.gradientH(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, UITheme.withAlpha(UITheme.primaryColor(), 0.55F), UITheme.withAlpha(UITheme.secondaryColor(), 0.25F));
                ctx.batcher.outline(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, UITheme.primaryColor(), 1);
            }
            else if (hAnim > 0.01F)
            {
                ctx.batcher.box(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, UITheme.withAlpha(0xFFFFFF, 0.14F * hAnim));
                ctx.batcher.outline(cellX, cellY, cellX + CELL_SIZE, cellY + CELL_SIZE, UITheme.withAlpha(UITheme.primaryColor(), 0.65F * hAnim), 1);
            }

            Icon icon = iconFor(allInterps[i]);

            if (icon != null)
            {
                int tint = isSel ? UITheme.TEXT_ACTIVE : UITheme.interpolateColor(UITheme.TEXT_SECONDARY, UITheme.TEXT_ACTIVE, hAnim);

                ctx.batcher.icon(icon, cellX + (CELL_SIZE - icon.w) / 2, cellY + (CELL_SIZE - icon.h) / 2, tint);
            }
        }
    }

    public boolean mouseClicked(int mx, int my, LightKeyframe selectedKf, int xC3, int y, int c3W, Runnable onUpdate)
    {
        if (!this.visible || selectedKf == null)
        {
            return false;
        }

        int dropX = Math.max(4, xC3 + c3W - DROP_W - 6);
        int dropY = Math.max(24, y - DROP_H - 4);

        /* Close X button */
        if (mx >= dropX + DROP_W - 22 && mx < dropX + DROP_W - 2 && my >= dropY + 2 && my < dropY + TITLE_H)
        {
            this.visible = false;
            return true;
        }

        /* Copy / Paste buttons */
        if (mx >= dropX + 4 && mx < dropX + 22 && my >= dropY + 2 && my < dropY + 20)
        {
            copiedInterpolation = selectedKf.interp == null ? LightInterpolation.LINEAR : selectedKf.interp;
            return true;
        }

        if (mx >= dropX + 24 && mx < dropX + 42 && my >= dropY + 2 && my < dropY + 20)
        {
            if (copiedInterpolation != null)
            {
                UndoManager.pushState();
                selectedKf.interp = copiedInterpolation;
                onUpdate.run();
            }

            return true;
        }

        if (mx < dropX || mx >= dropX + DROP_W || my < dropY || my >= dropY + DROP_H)
        {
            this.visible = false;
            return true;
        }

        LightInterpolation[] allInterps = LightInterpolation.values();
        int gridStartX = dropX + 8;
        int gridStartY = dropY + TITLE_H + 6 + GRAPH_H + 6;

        for (int i = 0; i < allInterps.length; i++)
        {
            int cellX = gridStartX + (i % COLS) * (CELL_SIZE + SPACING);
            int cellY = gridStartY + (i / COLS) * (CELL_SIZE + SPACING);

            if (mx >= cellX && mx < cellX + CELL_SIZE && my >= cellY && my < cellY + CELL_SIZE)
            {
                UndoManager.pushState();
                selectedKf.interp = allInterps[i];
                this.visible = false;
                onUpdate.run();
                return true;
            }
        }

        return true;
    }

    public static void renderCurveGraph(Batcher2D batcher, int x, int y, int w, int h, LightInterpolation interp)
    {
        batcher.box(x, y, x + w, y + h, UITheme.isSurfaceBlur() ? 0x36000000 : UITheme.surfaceRecessed());
        batcher.outline(x, y, x + w, y + h, UITheme.isSurfaceBlur() ? UITheme.glassOutline() : UITheme.outlineControl(), 1);

        int pad = 8;
        int gw = w - pad * 2;
        int gh = h - pad * 2;
        int gx = x + pad;
        int gy = y + pad;

        /* Baseline and top guide lines */
        batcher.box(gx, gy, gx + gw, gy + 1, 0x1EFFFFFF);
        batcher.box(gx, gy + gh / 2, gx + gw, gy + gh / 2 + 1, 0x12FFFFFF);
        batcher.box(gx, gy + gh, gx + gw, gy + gh + 1, 0x1EFFFFFF);

        int steps = Math.max(24, gw / 2);

        for (int s = 0; s <= steps; s++)
        {
            float t = (float) s / (float) steps;
            double v = Math.max(-0.25D, Math.min(1.25D, LightAnimationTrack.calculateEasing(interp, t)));
            int px = gx + (int) (t * gw);
            int py = gy + gh - (int) (v * gh);
            int col = UITheme.interpolateColor(UITheme.primaryColor(), UITheme.secondaryColor(), t);

            batcher.box(px, py - 1, px + 2, py + 1, col);
        }

        /* Animated live preview dot traveling along the curve */
        float liveT = (float) ((System.currentTimeMillis() % 1800L) / 1800D);
        double liveV = Math.max(-0.25D, Math.min(1.25D, LightAnimationTrack.calculateEasing(interp, liveT)));
        int dotX = gx + (int) (liveT * gw);
        int dotY = gy + gh - (int) (liveV * gh);

        batcher.box(dotX - 2, dotY - 2, dotX + 3, dotY + 3, UITheme.TEXT_ACTIVE);
    }
}
