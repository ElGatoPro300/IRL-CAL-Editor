package elgatopro300.cal_lights.gizmo;

/**
 * Shared constants for 3D light gizmo handles, colors, and proportions.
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
    public static final int STENCIL_FREE = 7;

    public static final int STENCIL_SCALE_X = 8;
    public static final int STENCIL_SCALE_Y = 9;
    public static final int STENCIL_SCALE_Z = 10;
    public static final int STENCIL_ROTATE_X = 11;
    public static final int STENCIL_ROTATE_Y = 12;
    public static final int STENCIL_ROTATE_Z = 13;

    public static final int STENCIL_TRACKBALL = 14;
    public static final int STENCIL_VIEW = 16;

    public static final float[] COLOR_ACTIVE = { 1F, 1F, 1F };
    public static final float[] COLOR_X_IDLE = { 0.80F, 0.28F, 0.28F };
    public static final float[] COLOR_X_HOVER = { 1F, 0.35F, 0.35F };
    public static final float[] COLOR_Y_IDLE = { 0.30F, 0.75F, 0.35F };
    public static final float[] COLOR_Y_HOVER = { 0.40F, 1F, 0.45F };
    public static final float[] COLOR_Z_IDLE = { 0.28F, 0.50F, 0.95F };
    public static final float[] COLOR_Z_HOVER = { 0.35F, 0.62F, 1F };

    public static final float[] COLOR_XZ_IDLE = { 0.85F, 0.25F, 0.85F };
    public static final float[] COLOR_XZ_HOVER = { 1F, 0.35F, 1F };
    public static final float[] COLOR_XY_IDLE = { 0.85F, 0.80F, 0.20F };
    public static final float[] COLOR_XY_HOVER = { 1F, 0.95F, 0.25F };
    public static final float[] COLOR_ZY_IDLE = { 0.20F, 0.75F, 0.80F };
    public static final float[] COLOR_ZY_HOVER = { 0.30F, 0.90F, 0.95F };

    public static final float[] COLOR_FREE_IDLE = { 1F, 1F, 1F };
    public static final float[] COLOR_VIEW_IDLE = { 0.80F, 0.80F, 0.80F };
    public static final float[] COLOR_VIEW_HOVER = { 1F, 1F, 1F };

    public static final float PLANE_ALPHA_IDLE = 0.55F;
    public static final float PLANE_ALPHA_HOVER = 0.80F;
    public static final float PLANE_ALPHA_ACTIVE = 0.95F;

    public static final float COMBINED_MOVE_SCALE = 0.85F;
    public static final float COMBINED_ROTATE_SCALE = 1.55F;
    public static final float VIEW_RING_SCALE = 1.12F;

    private GizmoConstants()
    {
    }

    public static boolean isTranslateHandle(int handle)
    {
        return handle == STENCIL_X
            || handle == STENCIL_Y
            || handle == STENCIL_Z
            || handle == STENCIL_XZ
            || handle == STENCIL_XY
            || handle == STENCIL_ZY
            || handle == STENCIL_FREE;
    }

    public static boolean isRotateHandle(int handle)
    {
        return handle == STENCIL_ROTATE_X
            || handle == STENCIL_ROTATE_Y
            || handle == STENCIL_ROTATE_Z
            || handle == STENCIL_TRACKBALL
            || handle == STENCIL_VIEW;
    }

    public static boolean isScaleHandle(int handle)
    {
        return handle == STENCIL_SCALE_X || handle == STENCIL_SCALE_Y || handle == STENCIL_SCALE_Z;
    }
}
