package elgatopro300.cal_lights.ui.state;

import elgatopro300.cal_lights.manager.LightInstanceDto;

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
    public int leftSidebarW = 180;
    public int rightSidebarW = 200;
    public int timelineHeight = 140;
    public int activeRebindingKeyIndex = -1;
    public int cameraSpeedIndex = 20;
    public double lastScrollX;
    public double lastScrollY = 1D;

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
