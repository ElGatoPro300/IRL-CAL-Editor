package elgatopro300.irlcal.ui.panels.timeline;

import elgatopro300.irlcal.animation.LightAnimation;
import elgatopro300.irlcal.animation.LightAnimationTrack;
import elgatopro300.irlcal.animation.LightKeyframe;
import elgatopro300.irlcal.animation.TimelineTimeFormatter;
import elgatopro300.irlcal.graphics.Batcher2D;
import elgatopro300.irlcal.graphics.Icon;
import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIKeys;
import elgatopro300.irlcal.ui.UITheme;

import java.util.List;
import java.util.Set;

/**
 * Renders the timeline track list column (Col 1), keyframe grid / ruler / playhead (Col 2),
 * and box-selection marquee for {@link elgatopro300.irlcal.ui.panels.AnimationEditorPanel}.
 */
public final class TimelineTrackRenderer
{
    public static final int COL1_W = 150;
    public static final int COL3_W = 180;
    public static final int ROW_H = 18;

    private TimelineTrackRenderer()
    {
    }

    public static void renderTrackColumn(
        UIContext ctx,
        LightAnimation anim,
        int x,
        int y,
        int h,
        int selectedTrack,
        int timelineScrollY,
        boolean curveMode,
        boolean hasSelection
    )
    {
        ctx.batcher.box(x, y, x + COL1_W, y + h, UITheme.isSurfaceBlur() ? 0x2A000000 : UITheme.surfaceDark());
        ctx.batcher.outline(x, y, x + COL1_W, y + h, UITheme.OUTLINE_SUBTLE, 1);
        ctx.batcher.box(x, y, x + COL1_W, y + 16, UITheme.surfaceDarkest());
        UITheme.drawDividerH(ctx, x, y + 16, COL1_W);
        ctx.batcher.icon(Icons.FILM, x + 6, y, UITheme.primaryColor());
        ctx.batcher.text(UIKeys.ANIMATIONS.get(), x + 24, y + 4, UITheme.TEXT_ACTIVE);

        /* Compact BBS CML 3.0 timeline toolbar strip */
        int tbY = y + 18;
        int btnW = 24;
        int playX = x + 6;
        int rewindX = playX + btnW + 3;
        int addX = rewindX + btnW + 3;
        int delX = addX + btnW + 3;
        int curveX = delX + btnW + 3;

        UITheme.drawIconButton(ctx, playX, tbY, btnW, 16, anim.isPlaying ? Icons.PAUSE : Icons.PLAY, anim.isPlaying ? UITheme.TEXT_ACTIVE : UITheme.ACCENT_GREEN, anim.isPlaying, hitRect(ctx.mouseX, ctx.mouseY, playX, tbY, btnW, 16));
        UITheme.drawIconButton(ctx, rewindX, tbY, btnW, 16, Icons.STOP, UITheme.TEXT_SECONDARY, false, hitRect(ctx.mouseX, ctx.mouseY, rewindX, tbY, btnW, 16));
        UITheme.drawIconButton(ctx, addX, tbY, btnW, 16, Icons.ADD, UITheme.primaryColor(), false, hitRect(ctx.mouseX, ctx.mouseY, addX, tbY, btnW, 16));
        UITheme.drawIconButton(ctx, delX, tbY, btnW, 16, Icons.TRASH, hasSelection ? UITheme.ACCENT_RED : UITheme.TEXT_MUTED, false, hitRect(ctx.mouseX, ctx.mouseY, delX, tbY, btnW, 16));
        UITheme.drawIconButton(ctx, curveX, tbY, btnW, 16, Icons.CURVES, curveMode ? UITheme.TEXT_ACTIVE : UITheme.TEXT_SECONDARY, curveMode, hitRect(ctx.mouseX, ctx.mouseY, curveX, tbY, btnW, 16));

        List<LightAnimationTrack> tracks = anim.tracks;
        int listStartY = y + 38;

        ctx.batcher.clip(x + 4, y + 38, COL1_W - 8, h - 40);

        for (int i = 0; i < tracks.size(); i++)
        {
            LightAnimationTrack tr = tracks.get(i);
            int rowY = listStartY + i * ROW_H - timelineScrollY;
            boolean isSel = i == selectedTrack;
            boolean hoverRow = ctx.mouseX >= x + 4 && ctx.mouseX < x + COL1_W - 4
                && ctx.mouseY >= rowY && ctx.mouseY < rowY + ROW_H - 1
                && ctx.mouseY >= y + 38 && ctx.mouseY < y + h;
            int rowBg = UITheme.isSurfaceBlur()
                ? (isSel ? 0x44000000 : (hoverRow ? 0x36000000 : 0x24000000))
                : (isSel ? UITheme.surfaceLight() : (hoverRow ? UITheme.surfaceRaised() : UITheme.surfaceRecessed()));
            Icon tIcon = TimelineTrackCatalog.getTrackIcon(tr.property);
            int tColor = TimelineTrackCatalog.getTrackColor(tr.property);

            ctx.batcher.box(x + 4, rowY, x + COL1_W - 4, rowY + ROW_H - 1, rowBg);
            ctx.batcher.gradientH(
                x + 4,
                rowY,
                x + COL1_W - 4,
                rowY + ROW_H - 1,
                UITheme.withAlpha(tColor, isSel ? 0.28F : 0.14F),
                UITheme.withAlpha(tColor, 0.02F)
            );
            ctx.batcher.box(x + 4, rowY, x + 6, rowY + ROW_H - 1, isSel ? tColor : UITheme.withAlpha(tColor, 0.65F));
            UITheme.drawDividerH(ctx, x + 4, rowY + ROW_H - 1, COL1_W - 8);

            String label = UITheme.trimToWidth(TimelineTrackCatalog.getPropertyLabel(tr.property), COL1_W - 34);

            ctx.batcher.text(label, x + 11, rowY + 4, isSel ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
            ctx.batcher.icon(tIcon, x + COL1_W - 22, rowY, isSel ? UITheme.TEXT_ACTIVE : tColor);
        }

        ctx.batcher.unclip();
    }

    public static void renderGridColumn(
        UIContext ctx,
        LightAnimation anim,
        TimelineCurveGraph curveGraph,
        LightAnimationTrack selectedTrackObj,
        Set<LightKeyframe> selectedKeyframes,
        int xC2,
        int y,
        int col2W,
        int h,
        int selectedTrack,
        int timelineScrollY,
        float timelineLen,
        boolean curveMode,
        float viewZoom,
        float viewPan
    )
    {
        ctx.batcher.box(xC2, y, xC2 + col2W, y + h, UITheme.isSurfaceBlur() ? 0x22000000 : UITheme.surfaceRecessed());
        ctx.batcher.outline(xC2, y, xC2 + col2W, y + h, UITheme.OUTLINE_SUBTLE, 1);
        ctx.batcher.box(xC2, y, xC2 + col2W, y + 16, UITheme.surfaceDarkest());
        UITheme.drawDividerH(ctx, xC2, y + 16, col2W);

        boolean ticksMode = TimelineInspectorColumn.isTicksMode();
        float playheadTime = anim.playbackTimeMs % Math.max(timelineLen, 1F);
        int playheadX = xC2 + 10 + (int) ((playheadTime / timelineLen) * (col2W - 20));

        /* Subtle BBS CML 3.0 active playback range wash */
        if (playheadX > xC2 + 10)
        {
            ctx.batcher.box(xC2 + 10, y + 17, Math.min(xC2 + col2W - 10, playheadX), y + h - 1, UITheme.withAlpha(UITheme.secondaryColor(), 0.08F));
        }

        for (int t = 0; t <= 8; t++)
        {
            float tVal = (timelineLen / 8F) * t;
            int tickX = xC2 + 10 + (int) ((tVal / timelineLen) * (col2W - 20));
            boolean major = (t % 2 == 0);

            ctx.batcher.box(tickX, y + (major ? 9 : 12), tickX + 1, y + 16, major ? UITheme.outlineRaised() : UITheme.OUTLINE_SUBTLE);

            if (major)
            {
                ctx.batcher.text(TimelineTimeFormatter.formatTime(tVal, ticksMode), tickX - 10, y + 3, UITheme.TEXT_SECONDARY);
            }

            if (t > 0 && t < 8)
            {
                ctx.batcher.box(tickX, y + 16, tickX + 1, y + h, major ? 0x1AFFFFFF : 0x0CFFFFFF);
            }
        }

        ctx.batcher.clip(xC2, y + 16, col2W, h - 18);

        int listStartY = y + 38;
        boolean ctrlDown = CalPlatform.hasControlDown();

        if (curveMode)
        {
            float viewSpan = timelineLen / viewZoom;
            float viewStart = viewPan * Math.max(0F, timelineLen - viewSpan);
            LightAnimationTrack selTrack = selectedTrackObj;

            if (selTrack == null && !anim.tracks.isEmpty())
            {
                selTrack = anim.tracks.get(0);
            }

            curveGraph.render(ctx, anim, selTrack, selectedKeyframes, xC2, y, col2W, h, timelineLen, viewStart, viewSpan);
        }
        else
        {
            for (int i = 0; i < anim.tracks.size(); i++)
            {
                LightAnimationTrack tr = anim.tracks.get(i);
                int rowY = listStartY + i * ROW_H - timelineScrollY;
                int yCenter = rowY + (ROW_H - 1) / 2;
                int trackCol = TimelineTrackCatalog.getTrackColor(tr.property);

                if (i == selectedTrack)
                {
                    ctx.batcher.box(xC2 + 2, rowY, xC2 + col2W - 2, rowY + ROW_H - 1, UITheme.withAlpha(trackCol, 0.16F));
                }

                UITheme.drawDividerH(ctx, xC2 + 2, rowY + ROW_H - 1, col2W - 4);
                ctx.batcher.box(xC2 + 6, yCenter, xC2 + col2W - 6, yCenter + 1, UITheme.withAlpha(trackCol, 0.50F));

                for (LightKeyframe kf : tr.keyframes)
                {
                    if (kf.tick > timelineLen)
                    {
                        continue;
                    }

                    int kfX = xC2 + 10 + (int) ((kf.tick / timelineLen) * (col2W - 20));
                    boolean isKfSel = selectedKeyframes.contains(kf);
                    boolean hoverKf = ctx.mouseX >= kfX - 5 && ctx.mouseX <= kfX + 5
                        && ctx.mouseY >= yCenter - 5 && ctx.mouseY <= yCenter + 5
                        && ctx.mouseY >= y + 16 && ctx.mouseY < y + h;
                    int kfCol = hoverKf && ctrlDown ? UITheme.ACCENT_RED : trackCol;

                    drawKeyframeMarker(ctx.batcher, kfX, yCenter, kfCol, isKfSel, hoverKf);
                }
            }

            renderCtrlHoverGhost(ctx, anim, xC2, y, col2W, h, listStartY, timelineScrollY, timelineLen, ctrlDown);
        }

        if (playheadX >= xC2 + 10 && playheadX <= xC2 + col2W - 10)
        {
            ctx.batcher.box(playheadX, y + 16, playheadX + 1, y + h, UITheme.ACCENT_GREEN);
            ctx.batcher.box(playheadX - 3, y + 11, playheadX + 4, y + 16, UITheme.ACCENT_GREEN);

            String badge = TimelineTimeFormatter.formatTime(playheadTime, ticksMode) + "/" + TimelineTimeFormatter.formatTime(timelineLen, ticksMode);
            int badgeW = CalPlatform.textWidth(badge) + 8;
            int badgeX = Math.max(xC2 + 2, Math.min(xC2 + col2W - badgeW - 2, playheadX));
            int badgeY = y + h - 14;

            ctx.batcher.box(badgeX, badgeY, badgeX + badgeW, badgeY + 12, UITheme.ACCENT_GREEN);
            ctx.batcher.text(badge, badgeX + 4, badgeY + 2, 0xFF0E140E);
        }

        ctx.batcher.unclip();
    }

    public static void renderSelectionBox(UIContext ctx, int startX, int startY, int endX, int endY)
    {
        int x1 = Math.min(startX, endX);
        int x2 = Math.max(startX, endX);
        int y1 = Math.min(startY, endY);
        int y2 = Math.max(startY, endY);

        ctx.batcher.box(x1, y1, x2, y2, UITheme.withAlpha(UITheme.ACCENT_PRIMARY, 0.22F));
        ctx.batcher.outline(x1, y1, x2, y2, UITheme.ACCENT_PRIMARY, 1);
    }

    public static float snapTick(float tick, float maxDuration)
    {
        float clamped = Math.max(0F, Math.min(maxDuration, tick));

        return CalPlatform.hasShiftDown() ? clamped : Math.round(clamped / 50F) * 50F;
    }

    public static boolean hitRect(int mx, int my, int x, int y, int w, int h)
    {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void renderCtrlHoverGhost(
        UIContext ctx,
        LightAnimation anim,
        int xC2,
        int y,
        int col2W,
        int h,
        int listStartY,
        int timelineScrollY,
        float timelineLen,
        boolean ctrlDown
    )
    {
        if (!ctrlDown || ctx.mouseX < xC2 + 10 || ctx.mouseX > xC2 + col2W - 10 || ctx.mouseY < y + 16 || ctx.mouseY >= y + h)
        {
            return;
        }

        int hoveredTrackIdx = (ctx.mouseY - listStartY + timelineScrollY) / ROW_H;

        if (hoveredTrackIdx < 0 || hoveredTrackIdx >= anim.tracks.size())
        {
            return;
        }

        float hoverTime = snapTick(((float) (ctx.mouseX - (xC2 + 10)) / (col2W - 20)) * timelineLen, timelineLen);
        LightAnimationTrack tr = anim.tracks.get(hoveredTrackIdx);
        int kfX = xC2 + 10 + (int) ((hoverTime / timelineLen) * (col2W - 20));
        int yCenter = listStartY + hoveredTrackIdx * ROW_H - timelineScrollY + (ROW_H - 2) / 2;

        for (LightKeyframe kf : tr.keyframes)
        {
            int exKfX = xC2 + 10 + (int) ((kf.tick / timelineLen) * (col2W - 20));

            if (Math.abs(ctx.mouseX - exKfX) <= 6 && Math.abs(ctx.mouseY - yCenter) <= 6)
            {
                return;
            }
        }

        float alpha = (float) Math.sin(ctx.tick / 2D) * 0.15F + 0.6F;

        drawDiamond(ctx.batcher, kfX, yCenter, ((int) (alpha * 255F) << 24) | 0xFFFFFF);
    }

    private static void drawKeyframeMarker(Batcher2D batcher, int cx, int cy, int color, boolean selected, boolean hover)
    {
        int outer = selected ? 0xFFFFFFFF : (hover ? UITheme.TEXT_PRIMARY : 0xFF0E1218);
        int inner = selected ? UITheme.TEXT_ACTIVE : color;

        batcher.box(cx - 3, cy - 3, cx + 4, cy + 4, outer);
        batcher.box(cx - 2, cy - 2, cx + 3, cy + 3, 0xFF10141C);
        batcher.box(cx - 1, cy - 1, cx + 2, cy + 2, inner);
    }

    private static void drawDiamond(Batcher2D batcher, int cx, int cy, int color)
    {
        batcher.box(cx - 3, cy, cx + 4, cy + 1, color);
        batcher.box(cx, cy - 3, cx + 1, cy + 4, color);
        batcher.box(cx - 2, cy - 1, cx + 3, cy + 2, color);
        batcher.box(cx - 1, cy - 2, cx + 2, cy + 3, color);
    }
}
