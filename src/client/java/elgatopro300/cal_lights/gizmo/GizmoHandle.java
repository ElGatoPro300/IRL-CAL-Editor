package elgatopro300.cal_lights.gizmo;

/**
 * Pure Domain descriptor of every interactive handle in the CML 3.0 3D gizmo.
 */
public enum GizmoHandle
{
    MOVE_X(GizmoConstants.STENCIL_X, Op.MOVE, GizmoAxis.X, null),
    MOVE_Y(GizmoConstants.STENCIL_Y, Op.MOVE, GizmoAxis.Y, null),
    MOVE_Z(GizmoConstants.STENCIL_Z, Op.MOVE, GizmoAxis.Z, null),
    MOVE_XZ(GizmoConstants.STENCIL_XZ, Op.MOVE, GizmoAxis.X, GizmoAxis.Z),
    MOVE_XY(GizmoConstants.STENCIL_XY, Op.MOVE, GizmoAxis.X, GizmoAxis.Y),
    MOVE_ZY(GizmoConstants.STENCIL_ZY, Op.MOVE, GizmoAxis.Z, GizmoAxis.Y),
    SCALE_X(GizmoConstants.STENCIL_SCALE_X, Op.SCALE, GizmoAxis.X, null),
    SCALE_Y(GizmoConstants.STENCIL_SCALE_Y, Op.SCALE, GizmoAxis.Y, null),
    SCALE_Z(GizmoConstants.STENCIL_SCALE_Z, Op.SCALE, GizmoAxis.Z, null),
    SCALE_XZ(GizmoConstants.STENCIL_SCALE_XZ, Op.SCALE, GizmoAxis.X, GizmoAxis.Z),
    SCALE_XY(GizmoConstants.STENCIL_SCALE_XY, Op.SCALE, GizmoAxis.X, GizmoAxis.Y),
    SCALE_ZY(GizmoConstants.STENCIL_SCALE_ZY, Op.SCALE, GizmoAxis.Z, GizmoAxis.Y),
    ROTATE_X(GizmoConstants.STENCIL_ROTATE_X, Op.ROTATE, GizmoAxis.X, null),
    ROTATE_Y(GizmoConstants.STENCIL_ROTATE_Y, Op.ROTATE, GizmoAxis.Y, null),
    ROTATE_Z(GizmoConstants.STENCIL_ROTATE_Z, Op.ROTATE, GizmoAxis.Z, null),
    TRACKBALL(GizmoConstants.STENCIL_TRACKBALL, Op.TRACKBALL, null, null),
    VIEW(GizmoConstants.STENCIL_VIEW, Op.VIEW, null, null),
    SCREEN(GizmoConstants.STENCIL_SCREEN, Op.SCREEN, null, null),
    SCALE_ALL(GizmoConstants.STENCIL_SCALE_ALL, Op.SCALE_ALL, null, null);

    /**
     * Operation family for a handle.
     */
    public enum Op
    {
        MOVE,
        SCALE,
        ROTATE,
        SCREEN,
        SCALE_ALL,
        TRACKBALL,
        VIEW
    }

    public final int index;
    public final Op op;
    public final GizmoAxis axis;
    public final GizmoAxis axis2;

    /**
     * Looks up a handle by its stencil/pick index, or returns null when invalid.
     */
    public static GizmoHandle byIndex(int index)
    {
        for (GizmoHandle handle : values())
        {
            if (handle.index == index)
            {
                return handle;
            }
        }

        return null;
    }

    GizmoHandle(int index, Op op, GizmoAxis axis, GizmoAxis axis2)
    {
        this.index = index;
        this.op = op;
        this.axis = axis;
        this.axis2 = axis2;
    }
}
