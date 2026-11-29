package elgatopro300.cal_lights.gizmo;

/**
 * Pure Domain coordinate frame space for 3D light manipulation.
 */
public enum GizmoSpace
{
    GLOBAL,
    LOCAL;

    /**
     * Resolves a space safely from a persisted ordinal, defaulting to GLOBAL.
     */
    public static GizmoSpace fromOrdinal(int ordinal)
    {
        GizmoSpace[] values = values();

        if (ordinal < 0 || ordinal >= values.length)
        {
            return GLOBAL;
        }

        return values[ordinal];
    }

    /**
     * Toggles between GLOBAL and LOCAL coordinate spaces.
     */
    public GizmoSpace toggled()
    {
        return this == GLOBAL ? LOCAL : GLOBAL;
    }
}
