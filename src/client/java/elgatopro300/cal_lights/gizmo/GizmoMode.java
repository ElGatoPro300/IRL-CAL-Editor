package elgatopro300.cal_lights.gizmo;

/**
 * Pure Domain gizmo draw modes aligned with BBS CML 3.0 {@code GizmoDrawMode}.
 */
public enum GizmoMode
{
    TRANSLATE,
    SCALE,
    ROTATE,
    COMBINED,
    TOP;

    /**
     * Element families gated by draw modes and user visibility toggles.
     */
    public enum Element
    {
        TRANSLATE,
        SCALE,
        ROTATE,
        VIEW_ROTATE,
        SPHERE
    }

    /**
     * Resolves a draw mode safely from a persisted ordinal, defaulting to COMBINED.
     */
    public static GizmoMode fromOrdinal(int ordinal)
    {
        GizmoMode[] modes = values();

        if (ordinal < 0 || ordinal >= modes.length)
        {
            return COMBINED;
        }

        return modes[ordinal];
    }

    /**
     * Returns whether this draw mode allows rendering and interaction for the given element family.
     */
    public boolean allows(Element element)
    {
        if (element == null)
        {
            return false;
        }

        return switch (this)
        {
            case TRANSLATE -> element == Element.TRANSLATE;
            case SCALE -> element == Element.SCALE;
            case ROTATE -> element == Element.ROTATE
                || element == Element.VIEW_ROTATE
                || element == Element.SPHERE;
            case TOP -> element == Element.SPHERE;
            case COMBINED -> true;
        };
    }
}
