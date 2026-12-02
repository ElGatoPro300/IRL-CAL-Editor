package elgatopro300.irlcal.ui.state;

import elgatopro300.irlcal.manager.LightInstanceDto;
import elgatopro300.irlcal.ui.CalSettings;
import elgatopro300.irlcal.ui.dock.CalDockLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Scoped mutable editor session state shared between editor screen, panel, and collaborators.
 * Replaces legacy static mutable fields on {@code CALEditorPanel}.
 */
public class EditorSessionState
{
    public final List<Integer> currentlyPressedKeys = new ArrayList<>();

    public LightInstanceDto copiedLight;
    public boolean showLeftSidebar = true;
    public boolean showRightSidebar = true;
    public boolean showTimeline;
    public boolean swappedSides;
    public int leftSidebarW = CalDockLayout.DEFAULT_LEFT_W;
    public int rightSidebarW = CalDockLayout.DEFAULT_RIGHT_W;
    public int timelineHeight = CalDockLayout.DEFAULT_TIMELINE_H;
    public int activeRebindingKeyIndex = -1;
    public int cameraSpeedIndex = 20;
    public double lastScrollX;
    public double lastScrollY = 1D;

    public void loadDockLayout()
    {
        CalDockLayout layout = new CalDockLayout();

        if (layout.deserialize(CalSettings.INSTANCE.dockLayoutJson))
        {
            this.syncFromLayout(layout);
        }
    }

    public void saveDockLayout()
    {
        CalDockLayout layout = this.toDockLayout();

        layout.clamp();
        CalSettings.INSTANCE.dockLayoutJson = layout.serialize();
        CalSettings.INSTANCE.save();
    }

    public void applyDockPreset(CalDockLayout.Preset preset)
    {
        CalDockLayout layout = this.toDockLayout();

        layout.applyPreset(preset);
        this.syncFromLayout(layout);
        this.saveDockLayout();
    }

    public void resetDockLayout()
    {
        CalDockLayout layout = new CalDockLayout();

        layout.reset();
        this.syncFromLayout(layout);
        this.saveDockLayout();
    }

    private CalDockLayout toDockLayout()
    {
        CalDockLayout layout = new CalDockLayout();

        layout.showLeftSidebar = this.showLeftSidebar;
        layout.showRightSidebar = this.showRightSidebar;
        layout.showTimeline = this.showTimeline;
        layout.swappedSides = this.swappedSides;
        layout.leftSidebarW = this.leftSidebarW;
        layout.rightSidebarW = this.rightSidebarW;
        layout.timelineHeight = this.timelineHeight;
        return layout;
    }

    private void syncFromLayout(CalDockLayout layout)
    {
        this.showLeftSidebar = layout.showLeftSidebar;
        this.showRightSidebar = layout.showRightSidebar;
        this.showTimeline = layout.showTimeline;
        this.swappedSides = layout.swappedSides;
        this.leftSidebarW = layout.leftSidebarW;
        this.rightSidebarW = layout.rightSidebarW;
        this.timelineHeight = layout.timelineHeight;
    }

    /**
     * Computes camera flight speed multiplier from the discrete speed index.
     */
    public double getCameraSpeed()
    {
        if (this.cameraSpeedIndex <= 10)
        {
            return this.cameraSpeedIndex / 100D;
        }
        else if (this.cameraSpeedIndex <= 20)
        {
            return (this.cameraSpeedIndex - 10) / 10D;
        }
        else if (this.cameraSpeedIndex <= 30)
        {
            return (this.cameraSpeedIndex - 20) / 1D;
        }

        return (this.cameraSpeedIndex - 30) * 10D;
    }

    /**
     * Records a pressed key if not already tracked.
     */
    public void addPressedKey(int keyCode)
    {
        if (!this.currentlyPressedKeys.contains(keyCode))
        {
            this.currentlyPressedKeys.add(keyCode);
        }
    }

    /**
     * Removes a released key from the active key list.
     */
    public void removePressedKey(int keyCode)
    {
        this.currentlyPressedKeys.remove(Integer.valueOf(keyCode));
    }

    /**
     * Checks whether a key is currently held down.
     */
    public boolean isKeyPressed(int keyCode)
    {
        return this.currentlyPressedKeys.contains(keyCode);
    }

    /**
     * Clears tracked pressed keys (e.g., when closing the editor screen).
     */
    public void clearPressedKeys()
    {
        this.currentlyPressedKeys.clear();
    }
}
