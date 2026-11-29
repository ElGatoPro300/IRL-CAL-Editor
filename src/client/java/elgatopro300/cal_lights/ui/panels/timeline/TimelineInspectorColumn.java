package elgatopro300.cal_lights.ui.panels.timeline;

import elgatopro300.cal_lights.animation.LightAnimationTrack;
import elgatopro300.cal_lights.animation.LightKeyframe;
import elgatopro300.cal_lights.animation.TimelineTimeFormatter;
import elgatopro300.cal_lights.graphics.CLIcon;
import elgatopro300.cal_lights.graphics.CalLightsIcons;
import elgatopro300.cal_lights.manager.CALUndoManager;
import elgatopro300.cal_lights.ui.CALKeys;
import elgatopro300.cal_lights.ui.CLUIContext;
import elgatopro300.cal_lights.ui.CalSettings;
import elgatopro300.cal_lights.ui.elements.CLUIColorPicker;
import elgatopro300.cal_lights.ui.elements.CLUITrackpad;

import java.util.function.Supplier;

/**
 * Column 3 inspector for the Animation Timeline: edits selected keyframes or track duration/looping.
 */
public class TimelineInspectorColumn
{
    public final CLUITrackpad kfTickPad;
    public final CLUITrackpad kfValuePad;
    public final CLUITrackpad kfValueYPad;
    public final CLUITrackpad kfValueZPad;
    public final CLUITrackpad trackDurationPad;
    public CLUIColorPicker kfColorPicker;

    private final Runnable onUpdate;

    public TimelineInspectorColumn(
        Supplier<LightKeyframe> selectedKfSupplier,
        Supplier<LightAnimationTrack> selectedTrackSupplier,
        Runnable onSortSelectedTrack,
        Runnable onUpdate
    )
    {
        this.onUpdate = onUpdate;

        this.kfTickPad = new CLUITrackpad(CALKeys.TIME_LABEL, 0F, 0F, 60000F, val ->
        {
            LightKeyframe kf = selectedKfSupplier.get();

            if (kf != null)
            {
                kf.tick = TimelineTimeFormatter.parseTimeToMs(val, isTicksMode());
                onSortSelectedTrack.run();
                this.notifyUpdate();
            }
        });

        this.kfValuePad = new CLUITrackpad("X", 0F, -1000F, 1000F, val ->
        {
            LightKeyframe kf = selectedKfSupplier.get();

            if (kf != null)
            {
                kf.value = val;
                this.notifyUpdate();
            }
        });

        this.kfValueYPad = new CLUITrackpad("Y", 0F, -1000F, 1000F, val ->
        {
            LightKeyframe kf = selectedKfSupplier.get();

            if (kf != null)
            {
                kf.vecY = val;
                this.notifyUpdate();
            }
        });

        this.kfValueZPad = new CLUITrackpad("Z", 0F, -1000F, 1000F, val ->
        {
            LightKeyframe kf = selectedKfSupplier.get();

            if (kf != null)
            {
                kf.vecZ = val;
                this.notifyUpdate();
            }
        });

        this.trackDurationPad = new CLUITrackpad(CALKeys.DURATION_LABEL, 2000F, 100F, 60000F, val ->
        {
            LightAnimationTrack tr = selectedTrackSupplier.get();

            if (tr != null)
            {
                tr.duration = TimelineTimeFormatter.parseTimeToMs(val, isTicksMode());
                this.notifyUpdate();
            }
        });

        this.kfColorPicker = new CLUIColorPicker(1F, 1F, 1F, () ->
        {
            LightKeyframe kf = selectedKfSupplier.get();

            if (kf != null)
            {
                kf.value = this.kfColorPicker.getR();
                kf.vecY = this.kfColorPicker.getG();
                kf.vecZ = this.kfColorPicker.getB();
                this.notifyUpdate();
            }
        });
    }

    public static boolean isTicksMode()
    {
        return CalSettings.INSTANCE.durationMode == null || CalSettings.INSTANCE.durationMode.equals("ticks");
    }

    public void render(
        CLUIContext ctx,
        LightKeyframe selectedKf,
        LightAnimationTrack selectedTrack,
        int xC3,
        int y,
        int c3W,
        int h
    )
    {
        ctx.batcher.box(xC3, y, xC3 + c3W, y + h, 0xFF111115);
        ctx.batcher.outline(xC3, y, xC3 + c3W, y + h, 0xFF22222A, 1);
        ctx.batcher.icon(CalLightsIcons.EDITOR, xC3 + 10, y + 4, 0xFFFFAA00);
        ctx.batcher.text(CALKeys.EDITOR.get(), xC3 + 28, y + 6, 0xFFFFAA00);

        boolean ticksMode = isTicksMode();

        if (selectedKf != null && selectedTrack != null)
        {
            this.renderKeyframeEditor(ctx, selectedKf, selectedTrack, xC3, y, c3W, ticksMode);
        }
        else if (selectedTrack != null)
        {
            this.renderTrackEditor(ctx, selectedTrack, xC3, y, c3W, ticksMode);
        }
        else
        {
            ctx.batcher.text(CALKeys.SELECT_TRACK_1.get(), xC3 + 14, y + 36, 0xFF777788);
            ctx.batcher.text(CALKeys.SELECT_TRACK_2.get(), xC3 + 14, y + 48, 0xFF777788);
            ctx.batcher.text(CALKeys.SELECT_TRACK_3.get(), xC3 + 14, y + 60, 0xFF777788);
        }
    }

    public boolean mouseClicked(
        int mx,
        int my,
        int btn,
        LightKeyframe kf,
        LightAnimationTrack tr,
        int xC3,
        int y,
        int c3W,
        TimelineEasingOverlay easingOverlay
    )
    {
        if (kf != null && tr != null)
        {
            if (this.kfTickPad.mouseClicked(mx, my, btn))
            {
                return true;
            }

            boolean compactHeader = tr.property.equals("color") || tr.property.equals("transform") || tr.property.equals("rotation");
            int interpY = compactHeader ? y + 18 : y + 20;
            int interpH = compactHeader ? 14 : 16;

            if (mx >= xC3 + 8 && mx < xC3 + 28 && my >= interpY && my < interpY + interpH)
            {
                easingOverlay.toggle();
                return true;
            }

            if (tr.property.equals("color"))
            {
                return my >= y + 36 && my < y + 104 && this.kfColorPicker.mouseClicked(mx, my, btn);
            }

            if (tr.property.equals("transform") || tr.property.equals("rotation"))
            {
                return this.kfValuePad.mouseClicked(mx, my, btn)
                    || this.kfValueYPad.mouseClicked(mx, my, btn)
                    || this.kfValueZPad.mouseClicked(mx, my, btn);
            }

            if (tr.property.equals("shadowEnabled") || tr.property.equals("fogEnabled"))
            {
                int toggleY = y + 40;

                if (mx >= xC3 + 8 && mx < xC3 + c3W - 8 && my >= toggleY && my < toggleY + 16)
                {
                    CALUndoManager.pushState();
                    kf.value = kf.value >= 0.5F ? 0F : 1F;
                    this.notifyUpdate();
                    return true;
                }

                return false;
            }

            return this.kfValuePad.mouseClicked(mx, my, btn);
        }

        if (tr != null)
        {
            if (this.trackDurationPad.mouseClicked(mx, my, btn))
            {
                return true;
            }

            int loopY = y + 38;

            if (mx >= xC3 + 8 && mx < xC3 + c3W - 8 && my >= loopY && my < loopY + 16)
            {
                CALUndoManager.pushState();
                tr.looping = !tr.looping;
                this.notifyUpdate();
                return true;
            }
        }

        return false;
    }

    public boolean mouseReleased(int mx, int my, int btn, LightKeyframe kf, LightAnimationTrack tr)
    {
        if (kf != null && tr != null && tr.property.equals("color"))
        {
            this.kfColorPicker.mouseReleased(mx, my, btn);
        }

        return this.kfTickPad.mouseReleased(mx, my, btn)
            || this.kfValuePad.mouseReleased(mx, my, btn)
            || this.kfValueYPad.mouseReleased(mx, my, btn)
            || this.kfValueZPad.mouseReleased(mx, my, btn)
            || this.trackDurationPad.mouseReleased(mx, my, btn);
    }

    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy, LightKeyframe kf, LightAnimationTrack tr)
    {
        if (kf != null && tr != null && tr.property.equals("color") && this.kfColorPicker.mouseDragged(mx, my, btn, dx, dy))
        {
            return true;
        }

        return this.kfTickPad.mouseDragged(mx, my, btn, dx, dy)
            || this.kfValuePad.mouseDragged(mx, my, btn, dx, dy)
            || this.kfValueYPad.mouseDragged(mx, my, btn, dx, dy)
            || this.kfValueZPad.mouseDragged(mx, my, btn, dx, dy)
            || this.trackDurationPad.mouseDragged(mx, my, btn, dx, dy);
    }

    private void renderKeyframeEditor(
        CLUIContext ctx,
        LightKeyframe kf,
        LightAnimationTrack tr,
        int xC3,
        int y,
        int c3W,
        boolean ticksMode
    )
    {
        boolean compact = tr.property.equals("color") || tr.property.equals("transform") || tr.property.equals("rotation");
        int rowY = compact ? y + 18 : y + 20;
        int rowH = compact ? 14 : 16;

        this.renderEasingAndTimeRow(ctx, kf, tr, xC3, rowY, rowH, c3W, ticksMode);

        if (tr.property.equals("color"))
        {
            this.kfColorPicker.resize(xC3 + 8, y + 36, c3W - 16, 68);
            this.kfColorPicker.setColors(kf.value, kf.vecY != null ? kf.vecY : 1F, kf.vecZ != null ? kf.vecZ : 1F);
            this.kfColorPicker.render(ctx);
        }
        else if (tr.property.equals("transform") || tr.property.equals("rotation"))
        {
            boolean isRot = tr.property.equals("rotation");
            float minV = isRot ? -360F : -1000F;
            float maxV = isRot ? 360F : 1000F;

            this.kfValuePad.updateConfig(isRot ? "RX" : "X", minV, maxV);
            this.kfValuePad.setValue(kf.value);
            this.kfValuePad.resize(xC3 + 8, y + 34, c3W - 16, 14);
            this.kfValuePad.render(ctx);

            this.kfValueYPad.updateConfig(isRot ? "RY" : "Y", minV, maxV);
            this.kfValueYPad.setValue(kf.vecY != null ? kf.vecY : 0F);
            this.kfValueYPad.resize(xC3 + 8, y + 50, c3W - 16, 14);
            this.kfValueYPad.render(ctx);

            this.kfValueZPad.updateConfig(isRot ? "RZ" : "Z", minV, maxV);
            this.kfValueZPad.setValue(kf.vecZ != null ? kf.vecZ : 0F);
            this.kfValueZPad.resize(xC3 + 8, y + 66, c3W - 16, 14);
            this.kfValueZPad.render(ctx);
        }
        else if (tr.property.equals("shadowEnabled") || tr.property.equals("fogEnabled"))
        {
            int toggleY = y + 40;
            boolean isEnabled = kf.value >= 0.5F;
            boolean hoverToggle = ctx.mouseX >= xC3 + 8 && ctx.mouseX < xC3 + c3W - 8 && ctx.mouseY >= toggleY && ctx.mouseY < toggleY + 16;

            ctx.batcher.box(xC3 + 8, toggleY, xC3 + c3W - 8, toggleY + 16, isEnabled ? 0xFF1B5E20 : (hoverToggle ? 0xFF3A3A4A : 0xFF212126));
            ctx.batcher.outline(xC3 + 8, toggleY, xC3 + c3W - 8, toggleY + 16, isEnabled ? 0xFF81C784 : 0xFF3E3E4D, 1);
            ctx.batcher.icon(isEnabled ? CalLightsIcons.VISIBLE : CalLightsIcons.INVISIBLE, xC3 + 12, toggleY, 0xFFFFFFFF);
            ctx.batcher.text(isEnabled ? CALKeys.STATUS_ACTIVE.get() : CALKeys.STATUS_INACTIVE.get(), xC3 + 32, toggleY + 4, 0xFFFFFFFF);
        }
        else
        {
            float[] bounds = TimelineTrackCatalog.getScalarBounds(tr.property);

            this.kfValuePad.updateConfig(TimelineTrackCatalog.getPropertyLabel(tr.property), bounds[0], bounds[1]);
            this.kfValuePad.setValue(kf.value);
            this.kfValuePad.resize(xC3 + 8, y + 38, c3W - 16, 16);
            this.kfValuePad.render(ctx);
        }
    }

    private void renderEasingAndTimeRow(
        CLUIContext ctx,
        LightKeyframe kf,
        LightAnimationTrack tr,
        int xC3,
        int rowY,
        int rowH,
        int c3W,
        boolean ticksMode
    )
    {
        int interpBtnX = xC3 + 8;
        int interpBtnW = 20;
        boolean hoverInterp = ctx.mouseX >= interpBtnX && ctx.mouseX < interpBtnX + interpBtnW && ctx.mouseY >= rowY && ctx.mouseY < rowY + rowH;

        ctx.batcher.box(interpBtnX, rowY, interpBtnX + interpBtnW, rowY + rowH, hoverInterp ? 0xFF2A2A35 : 0xFF1E1E24);
        ctx.batcher.outline(interpBtnX, rowY, interpBtnX + interpBtnW, rowY + rowH, 0xFF3E3E4D, 1);

        CLIcon icon = TimelineTrackCatalog.getInterpIcon(kf.interp);

        if (icon != null)
        {
            ctx.batcher.icon(icon, interpBtnX + (interpBtnW - 16) / 2, rowY + (rowH - 16) / 2, 0xFFFFAA00);
        }

        this.kfTickPad.updateConfig("", 0F, TimelineTimeFormatter.msToVisual(tr.duration, ticksMode));
        this.kfTickPad.setValue(TimelineTimeFormatter.msToVisual(kf.tick, ticksMode));
        this.kfTickPad.resize(xC3 + 32, rowY, c3W - 40, rowH);
        this.kfTickPad.render(ctx);
    }

    private void renderTrackEditor(CLUIContext ctx, LightAnimationTrack tr, int xC3, int y, int c3W, boolean ticksMode)
    {
        String durationLabel = ticksMode ? CALKeys.DURATION_TICKS.get() : CALKeys.DURATION_SECS.get();

        this.trackDurationPad.updateConfig(
            durationLabel,
            TimelineTimeFormatter.msToVisual(100F, ticksMode),
            TimelineTimeFormatter.msToVisual(60000F, ticksMode)
        );
        this.trackDurationPad.setValue(TimelineTimeFormatter.msToVisual(tr.duration, ticksMode));
        this.trackDurationPad.resize(xC3 + 8, y + 20, c3W - 16, 16);
        this.trackDurationPad.render(ctx);

        int loopY = y + 38;
        boolean hoverLoop = ctx.mouseX >= xC3 + 8 && ctx.mouseX < xC3 + c3W - 8 && ctx.mouseY >= loopY && ctx.mouseY < loopY + 16;

        ctx.batcher.box(xC3 + 8, loopY, xC3 + c3W - 8, loopY + 16, tr.looping ? 0xFF00796B : (hoverLoop ? 0xFF3A3A4A : 0xFF212126));
        ctx.batcher.outline(xC3 + 8, loopY, xC3 + c3W - 8, loopY + 16, tr.looping ? 0xFF00F0FF : 0xFF3E3E4D, 1);
        ctx.batcher.icon(CalLightsIcons.REFRESH, xC3 + 12, loopY, 0xFFFFFFFF);
        ctx.batcher.text(tr.looping ? CALKeys.LOOP_ACTIVE.get() : CALKeys.LOOP_DISABLED.get(), xC3 + 32, loopY + 4, 0xFFFFFFFF);

        ctx.batcher.text(CALKeys.CTRL_CLICK_TIMELINE_1.get(), xC3 + 14, y + 66, 0xFF777788);
        ctx.batcher.text(CALKeys.CTRL_CLICK_TIMELINE_2.get(), xC3 + 14, y + 78, 0xFF777788);
        ctx.batcher.text(CALKeys.CTRL_CLICK_TIMELINE_3.get(), xC3 + 14, y + 90, 0xFF777788);
    }

    private void notifyUpdate()
    {
        if (this.onUpdate != null)
        {
            this.onUpdate.run();
        }
    }
}
