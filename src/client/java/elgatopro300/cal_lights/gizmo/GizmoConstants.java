package elgatopro300.cal_lights.gizmo;

/**
 * Shared constants, CML 3.0 handle IDs, and ARGB colors for the 3D light gizmo.
 */
public final class GizmoConstants
{
    public static final int STENCIL_NONE = -1;
    public static final int STENCIL_X = 1;
    public static final int STENCIL_Y = 2;
    public static final int STENCIL_Z = 3;
    public static final int STENCIL_XZ = 4;
    public static final int STENCIL_XY = 5;
    public static final int STENCIL_ZY = 6;

    public static final int STENCIL_SCALE_X = 7;
    public static final int STENCIL_SCALE_Y = 8;
    public static final int STENCIL_SCALE_Z = 9;
    public static final int STENCIL_SCALE_XZ = 10;
    public static final int STENCIL_SCALE_XY = 11;
    public static final int STENCIL_SCALE_ZY = 12;

    public static final int STENCIL_ROTATE_X = 13;
    public static final int STENCIL_ROTATE_Y = 14;
    public static final int STENCIL_ROTATE_Z = 15;
    public static final int STENCIL_TRACKBALL = 16;
    public static final int STENCIL_VIEW = 17;
    public static final int STENCIL_SCREEN = 18;
    public static final int STENCIL_SCALE_ALL = 19;
    public static final int STENCIL_MAX = STENCIL_SCALE_ALL;

    public static final int COLOR_WHITE = 0xFFFFFFFF;
    public static final int COLOR_LIGHTEST_GRAY = 0xFFCCCCCC;
    public static final int COLOR_RED = 0xFFFF4059;
    public static final int COLOR_GREEN = 0xFF59D940;
    public static final int COLOR_BLUE = 0xFF4073FF;
    public static final int COLOR_PLANE_XZ = 0xFFD940D9;
    public static final int COLOR_PLANE_XY = 0xFF40A6D9;
    public static final int COLOR_PLANE_ZY = 0xFFD9D940;

    public static final float INNER_SCALE = 0.6F;
    public static final float VIEW_RING_SCALE = 1.18F;
    public static final float RING_RADIUS_BASE = 0.22F;
    public static final float COMBINED_ROTATE_SCALE = 1.55F;

    private GizmoConstants()
    {
    }

    /**
     * Returns whether the given handle index performs translation.
     */
    public static boolean isTranslateHandle(int handle)
    {
        GizmoHandle h = GizmoHandle.byIndex(handle);

        return h != null && (h.op == GizmoHandle.Op.MOVE || h.op == GizmoHandle.Op.SCREEN);
    }

    /**
     * Returns whether the given handle index performs rotation.
     */
    public static boolean isRotateHandle(int handle)
    {
        GizmoHandle h = GizmoHandle.byIndex(handle);

        return h != null && (h.op == GizmoHandle.Op.ROTATE || h.op == GizmoHandle.Op.TRACKBALL || h.op == GizmoHandle.Op.VIEW);
    }

    /**
     * Returns whether the given handle index performs scaling/range adjustment.
     */
    public static boolean isScaleHandle(int handle)
    {
        GizmoHandle h = GizmoHandle.byIndex(handle);

        return h != null && (h.op == GizmoHandle.Op.SCALE || h.op == GizmoHandle.Op.SCALE_ALL);
    }

    /**
     * Extracts normalized red channel (0..1) from an ARGB color.
     */
    public static float colorR(int argb)
    {
        return ((argb >> 16) & 0xFF) / 255F;
    }

    /**
     * Extracts normalized green channel (0..1) from an ARGB color.
     */
    public static float colorG(int argb)
    {
        return ((argb >> 8) & 0xFF) / 255F;
    }

    /**
     * Extracts normalized blue channel (0..1) from an ARGB color.
     */
    public static float colorB(int argb)
    {
        return (argb & 0xFF) / 255F;
    }

    /**
     * Extracts normalized alpha channel (0..1) from an ARGB color.
     */
    public static float colorA(int argb)
    {
        return ((argb >> 24) & 0xFF) / 255F;
    }

    /**
     * Replaces the alpha byte of an ARGB color with a normalized opacity (0..1).
     */
    public static int withAlpha(int argb, float alpha)
    {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255F)));

        return (a << 24) | (argb & 0x00FFFFFF);
    }
}
