package elgatopro300.irlcal.ui.panels.timeline;

import elgatopro300.irlcal.animation.LightAnimation;
import elgatopro300.irlcal.animation.LightAnimationTrack;
import elgatopro300.irlcal.animation.LightInterpolation;
import elgatopro300.irlcal.animation.LightKeyframe;
import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UITheme;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * BBS CML 3.0-styled Curve Graph editor for the currently selected {@link LightAnimationTrack}.
 * Plots real interpolated curves between keyframes and supports 2D dragging (time X + value Y).
 */
public class TimelineCurveGraph
{
    private LightKeyframe draggingKf;
    private float minVal;
    private float maxVal = 1F;
    private boolean pushedUndo;

    public boolean isDragging()
    {
        return this.draggingKf != null;
    }

    public void render(
        UIContext ctx,
        LightAnimation anim,
        LightAnimationTrack track,
        Set<LightKeyframe> selectedKeyframes,
        int x,
        int y,
        int w,
        int h,
        float timelineLen,
        float viewStart,
        float viewSpan
    )
    {
        int graphTop = y + 18;
        int graphH = Math.max(24, h - 34);
        int graphBot = graphTop + graphH;
        int padX = 12;
        int gw = Math.max(16, w - padX * 2);

        if (track == null)
        {
            return;
        }

        this.computeRange(track);

        /* Horizontal value grid lines */
        for (int i = 0; i <= 4; i++)
        {
            float frac = i / 4F;
            int gy = graphBot - (int) (frac * graphH);
            float val = this.minVal + (this.maxVal - this.minVal) * frac;

            ctx.batcher.box(x + 2, gy, x + w - 2, gy + 1, i == 0 || i == 4 ? 0x1EFFFFFF : 0x10FFFFFF);
            ctx.batcher.text(String.format(Locale.ROOT, "%.1f", val), x + 4, gy - 8, UITheme.TEXT_MUTED);
        }

        int trackCol = TimelineTrackCatalog.getTrackColor(track.property);
        List<LightKeyframe> kfs = track.keyframes;

        /* Draw interpolated curve segments between consecutive keyframes */
        for (int i = 0; i < kfs.size() - 1; i++)
        {
            LightKeyframe a = kfs.get(i);
            LightKeyframe b = kfs.get(i + 1);
            int samples = 24;

            for (int s = 0; s <= samples; s++)
            {
                float t = s / (float) samples;
                float tick = a.tick + (b.tick - a.tick) * t;
                float val;

                if (a.interp == LightInterpolation.STEP)
                {
                    val = t < 1F ? a.value : b.value;
                }
                else
                {
                    double eased = LightAnimationTrack.calculateEasing(a.interp == null ? LightInterpolation.LINEAR : a.interp, t);
                    val = a.value + (b.value - a.value) * (float) eased;
                }

                int px = this.tickToX(tick, x + padX, gw, viewStart, viewSpan);
                int py = this.valToY(val, graphTop, graphH);

                if (px >= x && px < x + w)
                {
                    ctx.batcher.box(px, py - 1, px + 2, py + 1, trackCol);
                }
            }
        }

        /* Draw interactive keyframe handles */
        for (LightKeyframe kf : kfs)
        {
            int px = this.tickToX(kf.tick, x + padX, gw, viewStart, viewSpan);
            int py = this.valToY(kf.value, graphTop, graphH);

            if (px < x || px >= x + w)
            {
                continue;
            }

            boolean sel = selectedKeyframes.contains(kf);
            boolean hov = Math.abs(ctx.mouseX - px) <= 5 && Math.abs(ctx.mouseY - py) <= 5;
            int outer = sel ? UITheme.TEXT_ACTIVE : (hov ? UITheme.primaryColor() : 0xFF0E1218);

            ctx.batcher.box(px - 3, py - 3, px + 4, py + 4, outer);
            ctx.batcher.box(px - 2, py - 2, px + 3, py + 3, 0xFF10141C);
            ctx.batcher.box(px - 1, py - 1, px + 2, py + 2, sel ? UITheme.TEXT_ACTIVE : trackCol);
        }
    }

    public boolean mouseClicked(
        int mx,
        int my,
        LightAnimationTrack track,
        Set<LightKeyframe> selectedKeyframes,
        int x,
        int y,
        int w,
        int h,
        float viewStart,
        float viewSpan
    )
    {
        if (track == null)
        {
            return false;
        }

        this.computeRange(track);
        int graphTop = y + 18;
        int graphH = Math.max(24, h - 34);
        int padX = 12;
        int gw = Math.max(16, w - padX * 2);

        for (LightKeyframe kf : track.keyframes)
        {
            int px = this.tickToX(kf.tick, x + padX, gw, viewStart, viewSpan);
            int py = this.valToY(kf.value, graphTop, graphH);

            if (Math.abs(mx - px) <= 6 && Math.abs(my - py) <= 6)
            {
                selectedKeyframes.clear();
                selectedKeyframes.add(kf);
                this.draggingKf = kf;
                this.pushedUndo = false;
                return true;
            }
        }

        return false;
    }

    public boolean mouseDragged(
        double mx,
        double my,
        LightAnimationTrack track,
        int x,
        int y,
        int w,
        int h,
        float timelineLen,
        float viewStart,
        float viewSpan,
        Runnable onUpdate
    )
    {
        if (this.draggingKf == null || track == null)
        {
            return false;
        }

        if (!this.pushedUndo)
        {
            UndoManager.pushState();
            this.pushedUndo = true;
        }

        int graphTop = y + 18;
        int graphH = Math.max(24, h - 34);
        int padX = 12;
        int gw = Math.max(16, w - padX * 2);

        float normX = (float) ((mx - (x + padX)) / gw);
        float newTick = Math.max(0F, Math.min(timelineLen, viewStart + normX * viewSpan));
        float normY = 1F - (float) ((my - graphTop) / graphH);
        float newVal = this.minVal + (this.maxVal - this.minVal) * normY;

        this.draggingKf.tick = Math.round(newTick / 50F) * 50F;
        this.draggingKf.value = Math.round(newVal * 100F) / 100F;
        onUpdate.run();
        return true;
    }

    public void mouseReleased()
    {
        this.draggingKf = null;
        this.pushedUndo = false;
    }

    private void computeRange(LightAnimationTrack track)
    {
        float lo = Float.MAX_VALUE;
        float hi = -Float.MAX_VALUE;

        for (LightKeyframe kf : track.keyframes)
        {
            if (kf.value < lo) lo = kf.value;
            if (kf.value > hi) hi = kf.value;
        }

        if (lo == Float.MAX_VALUE)
        {
            this.minVal = 0F;
            this.maxVal = 1F;
            return;
        }

        float span = Math.max(1F, hi - lo);

        this.minVal = lo - span * 0.2F;
        this.maxVal = hi + span * 0.2F;
    }

    private int tickToX(float tick, int baseX, int gw, float viewStart, float viewSpan)
    {
        return baseX + (int) (((tick - viewStart) / Math.max(1F, viewSpan)) * gw);
    }

    private int valToY(float val, int graphTop, int graphH)
    {
        float frac = (val - this.minVal) / Math.max(0.001F, this.maxVal - this.minVal);

        return graphTop + graphH - (int) (Math.max(0F, Math.min(1F, frac)) * graphH);
    }
}
