package elgatopro300.irlcal.ui.dock;

/**
 * Pure Domain dock layout configuration and workspace presets modeled after BBS CML 3.0.
 * Manages sidebar visibility, coexistable Inspector + Timeline splits, side swapping,
 * and compact serialization without any Minecraft or OpenGL dependencies.
 */
public final class CalDockLayout
{
    public enum Preset
    {
        DEFAULT,
        STUDIO,
        TIMELINE,
        MINIMAL
    }

    public static final int DEFAULT_LEFT_W = 190;
    public static final int DEFAULT_RIGHT_W = 220;
    public static final int DEFAULT_TIMELINE_H = 150;
    public static final int MIN_SIDEBAR_W = 140;
    public static final int MAX_SIDEBAR_W = 360;
    public static final int MIN_TIMELINE_H = 110;
    public static final int MAX_TIMELINE_H = 340;

    public boolean showLeftSidebar = true;
    public boolean showRightSidebar = true;
    public boolean showTimeline;
    public boolean swappedSides;
    public int leftSidebarW = DEFAULT_LEFT_W;
    public int rightSidebarW = DEFAULT_RIGHT_W;
    public int timelineHeight = DEFAULT_TIMELINE_H;

    public void applyPreset(Preset preset)
    {
        switch (preset)
        {
            case DEFAULT ->
            {
                this.showLeftSidebar = true;
                this.showRightSidebar = true;
                this.showTimeline = false;
                this.leftSidebarW = DEFAULT_LEFT_W;
                this.rightSidebarW = DEFAULT_RIGHT_W;
                this.timelineHeight = DEFAULT_TIMELINE_H;
            }
            case STUDIO ->
            {
                this.showLeftSidebar = true;
                this.showRightSidebar = true;
                this.showTimeline = true;
                this.leftSidebarW = 185;
                this.rightSidebarW = 220;
                this.timelineHeight = 150;
            }
            case TIMELINE ->
            {
                this.showLeftSidebar = true;
                this.showRightSidebar = false;
                this.showTimeline = true;
                this.leftSidebarW = 175;
                this.timelineHeight = 190;
            }
            case MINIMAL ->
            {
                this.showLeftSidebar = false;
                this.showRightSidebar = false;
                this.showTimeline = false;
            }
        }
    }

    public void reset()
    {
        this.swappedSides = false;
        this.applyPreset(Preset.DEFAULT);
    }

    public void clamp()
    {
        this.leftSidebarW = Math.max(MIN_SIDEBAR_W, Math.min(MAX_SIDEBAR_W, this.leftSidebarW));
        this.rightSidebarW = Math.max(MIN_SIDEBAR_W, Math.min(MAX_SIDEBAR_W, this.rightSidebarW));
        this.timelineHeight = Math.max(MIN_TIMELINE_H, Math.min(MAX_TIMELINE_H, this.timelineHeight));
    }

    public String serialize()
    {
        return (this.showLeftSidebar ? "1" : "0") + ","
            + (this.showRightSidebar ? "1" : "0") + ","
            + (this.showTimeline ? "1" : "0") + ","
            + (this.swappedSides ? "1" : "0") + ","
            + this.leftSidebarW + ","
            + this.rightSidebarW + ","
            + this.timelineHeight;
    }

    public boolean deserialize(String raw)
    {
        if (raw == null || raw.isEmpty())
        {
            return false;
        }

        String[] parts = raw.split(",");

        if (parts.length < 7)
        {
            return false;
        }

        try
        {
            this.showLeftSidebar = parts[0].equals("1");
            this.showRightSidebar = parts[1].equals("1");
            this.showTimeline = parts[2].equals("1");
            this.swappedSides = parts[3].equals("1");
            this.leftSidebarW = Integer.parseInt(parts[4]);
            this.rightSidebarW = Integer.parseInt(parts[5]);
            this.timelineHeight = Integer.parseInt(parts[6]);
            this.clamp();
            return true;
        }
        catch (NumberFormatException ignored)
        {
            return false;
        }
    }
}
