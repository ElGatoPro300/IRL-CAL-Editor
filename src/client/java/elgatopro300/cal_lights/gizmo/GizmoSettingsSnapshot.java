package elgatopro300.cal_lights.gizmo;

/**
 * Pure Domain immutable snapshot of CML 3.0 gizmo appearance and interaction settings.
 */
public final class GizmoSettingsSnapshot
{
    public final float axesScale;
    public final float axesThickness;
    public final float opacity;
    public final float planeSize;
    public final int style;
    public final int trackballScale;
    public final float hitbox;
    public final boolean keepScreenSize;
    public final float keepScreenSizeMin;
    public final boolean flipAxes;
    public final boolean fullRotationRings;
    public final boolean hideInactiveHandles;
    public final float guideLength;
    public final float guideThickness;
    public final float guideOpacity;
    public final boolean showTranslate;
    public final boolean showScale;
    public final boolean showRotate;
    public final boolean showViewRotate;
    public final boolean showSphere;

    public GizmoSettingsSnapshot(
        float axesScale,
        float axesThickness,
        float opacity,
        float planeSize,
        int style,
        int trackballScale,
        float hitbox,
        boolean keepScreenSize,
        float keepScreenSizeMin,
        boolean flipAxes,
        boolean fullRotationRings,
        boolean hideInactiveHandles,
        float guideLength,
        float guideThickness,
        float guideOpacity,
        boolean showTranslate,
        boolean showScale,
        boolean showRotate,
        boolean showViewRotate,
        boolean showSphere
    )
    {
        this.axesScale = Math.max(0.1F, axesScale);
        this.axesThickness = Math.max(0.2F, axesThickness);
        this.opacity = Math.max(0.05F, Math.min(1F, opacity));
        this.planeSize = Math.max(0.25F, Math.min(3F, planeSize));
        this.style = Math.max(0, Math.min(2, style));
        this.trackballScale = Math.max(1, Math.min(5, trackballScale));
        this.hitbox = Math.max(0.5F, Math.min(2.5F, hitbox));
        this.keepScreenSize = keepScreenSize;
        this.keepScreenSizeMin = Math.max(0F, keepScreenSizeMin);
        this.flipAxes = flipAxes;
        this.fullRotationRings = fullRotationRings;
        this.hideInactiveHandles = hideInactiveHandles;
        this.guideLength = Math.max(0.1F, guideLength);
        this.guideThickness = Math.max(0.1F, guideThickness);
        this.guideOpacity = Math.max(0.05F, Math.min(1F, guideOpacity));
        this.showTranslate = showTranslate;
        this.showScale = showScale;
        this.showRotate = showRotate;
        this.showViewRotate = showViewRotate;
        this.showSphere = showSphere;
    }

    /**
     * Checks whether the given element family is enabled by both user toggles and draw mode.
     */
    public boolean isVisible(GizmoMode mode, GizmoMode.Element element)
    {
        if (mode == null || !mode.allows(element))
        {
            return false;
        }

        return switch (element)
        {
            case TRANSLATE -> this.showTranslate;
            case SCALE -> this.showScale;
            case ROTATE -> this.showRotate;
            case VIEW_ROTATE -> this.showViewRotate;
            case SPHERE -> this.showSphere;
        };
    }
}
