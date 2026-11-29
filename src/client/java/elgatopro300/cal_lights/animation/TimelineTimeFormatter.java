package elgatopro300.cal_lights.animation;

import java.util.Locale;

/**
 * Pure time-formatting and unit-conversion utilities for timeline ticks/seconds display.
 */
public final class TimelineTimeFormatter
{
    private TimelineTimeFormatter()
    {
    }

    public static String formatTime(float ms, boolean ticksMode)
    {
        if (ticksMode)
        {
            return String.format(Locale.ROOT, "%.1ft", ms / 50F);
        }

        return String.format(Locale.ROOT, "%.2fs", ms / 1000F);
    }

    public static float parseTimeToMs(float visualValue, boolean ticksMode)
    {
        return ticksMode ? visualValue * 50F : visualValue * 1000F;
    }

    public static float msToVisual(float ms, boolean ticksMode)
    {
        return ticksMode ? ms / 50F : ms / 1000F;
    }
}
