package elgatopro300.cal_lights.gizmo;

/**
 * Pure Domain handle and rotation-ring geometry layout for the 3D transform gizmo.
 * Follows BBS CML 3.0 proportions and Style 1/2/3 combined layouts.
 */
public final class GizmoHandleLayout
{
    public static final float RING_THICKNESS_FACTOR = 0.02F;
    public static final float TRACKBALL_RADIUS_FACTOR = 1.85F * 0.5F;
    public static final float NESTED_TRACKBALL_RADIUS_FACTOR = 1.85F * 0.34F;

    private static final float RING_RADIUS = 0.22F;
    private static final float SOLO_ROTATE_RING = 0.30F;
    private static final float COMBINED_MOVE_SCALE = 0.85F;
    private static final float COMBINED_ROTATE_SCALE = 1.55F;
    private static final float SOLO_AXIS_LENGTH_FACTOR = 0.56F;
    private static final float STYLE1_AXIS_LENGTH_FACTOR = 0.94F;
    private static final float STYLE2_AXIS_LENGTH_FACTOR = 0.98F;
    private static final float STYLE3_AXIS_LENGTH_FACTOR = 1.04F;
    private static final float AXIS_OFFSET_BASE = 0.0075F;
    private static final float SCALE_CUBE_HALF_BASE = 0.016F;
    private static final float SCREEN_CUBE_HALF = 0.03F;
    private static final float MOVE_TIP_LENGTH = 0.35F;
    private static final float MOVE_TIP_LENGTH_WITH_SCALE = 0.18F;
    private static final float MOVE_TIP_RADIUS_FACTOR = 2.4F;
    private static final float TIP_CUBE_GAP_FACTOR = 1.35F;
    private static final int MOVE_TIP_SEGMENTS = 10;

    private GizmoHandleLayout()
    {
    }

    /**
     * Builds an immutable handle layout descriptor for the given mode, active handle, and flip signs.
     */
    public static Layout layout(
        GizmoMode mode,
        GizmoHandle active,
        GizmoHandle hovered,
        GizmoSettingsSnapshot settings,
        float innerScale,
        float sx,
        float sy,
        float sz,
        boolean hitboxPass
    )
    {
        return new Layout(mode, active, hovered, settings, innerScale, sx, sy, sz, hitboxPass);
    }

    /**
     * Computes the idle center cube half-extent matching CML 3.0.
     */
    public static float idleCentreHalf(Layout layout)
    {
        return layout.showsBoxes() || layout.showRotate
            ? layout.axisOffset
            : SCREEN_CUBE_HALF * layout.scale * layout.thickness;
    }

    /**
     * Computes the trackball sphere local radius (TOP full-size vs nested rotate/combined size).
     */
    public static float trackballRadius(GizmoMode mode, Layout layout, GizmoSettingsSnapshot settings)
    {
        boolean top = mode == GizmoMode.TOP;
        float base = top ? RING_RADIUS * layout.scale : layout.ringRadius;
        float factor = top ? TRACKBALL_RADIUS_FACTOR : NESTED_TRACKBALL_RADIUS_FACTOR;

        return base * factor * settings.trackballScale;
    }

    /**
     * Emits all visible rotation rings and the camera-facing view ring for the given layout.
     */
    public static void collectRings(Layout layout, RingSink sink)
    {
        GizmoHandle active = layout.active;

        if (layout.showRings)
        {
            float radius = layout.ringRadius;
            float ringThickness = RING_THICKNESS_FACTOR * layout.scale * layout.thickness;

            if (active == null || active == GizmoHandle.ROTATE_Z)
            {
                sink.ring(GizmoHandle.ROTATE_Z, GizmoAxis.Z, radius, ringThickness, GizmoConstants.COLOR_BLUE);
            }

            if (active == null || active == GizmoHandle.ROTATE_X)
            {
                sink.ring(GizmoHandle.ROTATE_X, GizmoAxis.X, radius, ringThickness, GizmoConstants.COLOR_RED);
            }

            if (active == null || active == GizmoHandle.ROTATE_Y)
            {
                sink.ring(GizmoHandle.ROTATE_Y, GizmoAxis.Y, radius, ringThickness, GizmoConstants.COLOR_GREEN);
            }
        }

        if (layout.showViewRing)
        {
            sink.viewRing(GizmoHandle.VIEW, GizmoConstants.COLOR_LIGHTEST_GRAY);
        }
    }

    /**
     * Emits all translation, plane, screen/uniform center, and scale handles for the given layout.
     */
    public static void collectHandles(Layout layout, HandleSink sink)
    {
        GizmoHandle active = layout.active;
        boolean showMove = layout.showMove;
        boolean showScale = layout.showScale;
        boolean combined = layout.combined;
        float axisSize = layout.axisSize;
        float axisOffset = layout.axisOffset;
        float planeSize = layout.planeSize;
        float cubeHalf = layout.cubeHalf;
        float sx = layout.sx;
        float sy = layout.sy;
        float sz = layout.sz;
        int style = layout.style;
        boolean style3 = combined && style == 2;

        GizmoHandle barX = showMove ? GizmoHandle.MOVE_X : GizmoHandle.SCALE_X;
        GizmoHandle barY = showMove ? GizmoHandle.MOVE_Y : GizmoHandle.SCALE_Y;
        GizmoHandle barZ = showMove ? GizmoHandle.MOVE_Z : GizmoHandle.SCALE_Z;
        GizmoHandle planeXZ = showMove ? GizmoHandle.MOVE_XZ : GizmoHandle.SCALE_XZ;
        GizmoHandle planeXY = showMove ? GizmoHandle.MOVE_XY : GizmoHandle.SCALE_XY;
        GizmoHandle planeZY = showMove ? GizmoHandle.MOVE_ZY : GizmoHandle.SCALE_ZY;

        float tipLength = Math.abs(axisSize) * (combined ? MOVE_TIP_LENGTH_WITH_SCALE : MOVE_TIP_LENGTH);
        float tipRadius = axisOffset * MOVE_TIP_RADIUS_FACTOR;
        float tipCubeGap = cubeHalf * TIP_CUBE_GAP_FACTOR;

        float endX = axisSize * sx;
        float endY = axisSize * sy;
        float endZ = axisSize * sz;

        if (active == null || active == barX)
        {
            sink.box(barX, Math.min(0F, endX), -axisOffset, -axisOffset, Math.max(0F, endX), axisOffset, axisOffset, GizmoConstants.COLOR_RED);

            if (showMove && !style3)
            {
                sink.cone(barX, endX + tipLength * sx, 0F, 0F, endX, 0F, 0F, tipRadius, MOVE_TIP_SEGMENTS, GizmoConstants.COLOR_RED);
            }
        }

        if (active == null || active == barY)
        {
            sink.box(barY, -axisOffset, Math.min(0F, endY), -axisOffset, axisOffset, Math.max(0F, endY), axisOffset, GizmoConstants.COLOR_GREEN);

            if (showMove && !style3)
            {
                sink.cone(barY, 0F, endY + tipLength * sy, 0F, 0F, endY, 0F, tipRadius, MOVE_TIP_SEGMENTS, GizmoConstants.COLOR_GREEN);
            }
        }

        if (active == null || active == barZ)
        {
            sink.box(barZ, -axisOffset, -axisOffset, Math.min(0F, endZ), axisOffset, axisOffset, Math.max(0F, endZ), GizmoConstants.COLOR_BLUE);

            if (showMove && !style3)
            {
                sink.cone(barZ, 0F, 0F, endZ + tipLength * sz, 0F, 0F, endZ, tipRadius, MOVE_TIP_SEGMENTS, GizmoConstants.COLOR_BLUE);
            }
        }

        if (showMove && (active == null || active == GizmoHandle.SCREEN))
        {
            float screenHalf = SCREEN_CUBE_HALF * layout.scale * layout.thickness;

            sink.box(GizmoHandle.SCREEN, -screenHalf, -screenHalf, -screenHalf, screenHalf, screenHalf, screenHalf, GizmoConstants.COLOR_WHITE);
        }

        if (showScale && !showMove && (active == null || active == GizmoHandle.SCALE_ALL))
        {
            float scaleAllHalf = SCREEN_CUBE_HALF * layout.scale * layout.thickness;

            sink.box(GizmoHandle.SCALE_ALL, -scaleAllHalf, -scaleAllHalf, -scaleAllHalf, scaleAllHalf, scaleAllHalf, scaleAllHalf, GizmoConstants.COLOR_WHITE);
        }

        float planeStart = Math.abs(axisSize) * 0.2F;
        float planeEnd = planeStart + Math.abs(axisSize) * 0.2F * planeSize;
        float planeThickness = axisOffset * 0.5F;
        float psx = planeStart * sx;
        float psy = planeStart * sy;
        float psz = planeStart * sz;
        float pex = planeEnd * sx;
        float pey = planeEnd * sy;
        float pez = planeEnd * sz;

        if (active == null || active == planeXZ)
        {
            sink.box(planeXZ, Math.min(psx, pex), -planeThickness, Math.min(psz, pez), Math.max(psx, pex), planeThickness, Math.max(psz, pez), GizmoConstants.COLOR_PLANE_XZ);
        }

        if (active == null || active == planeXY)
        {
            sink.box(planeXY, Math.min(psx, pex), Math.min(psy, pey), -planeThickness, Math.max(psx, pex), Math.max(psy, pey), planeThickness, GizmoConstants.COLOR_PLANE_XY);
        }

        if (active == null || active == planeZY)
        {
            sink.box(planeZY, -planeThickness, Math.min(psy, pey), Math.min(psz, pez), planeThickness, Math.max(psy, pey), Math.max(psz, pez), GizmoConstants.COLOR_PLANE_ZY);
        }

        if (showScale)
        {
            float cubeX = cubeCenter(combined, style, Math.abs(endX), tipLength, tipCubeGap, cubeHalf, layout.ringRadius) * sx;
            float cubeY = cubeCenter(combined, style, Math.abs(endY), tipLength, tipCubeGap, cubeHalf, layout.ringRadius) * sy;
            float cubeZ = cubeCenter(combined, style, Math.abs(endZ), tipLength, tipCubeGap, cubeHalf, layout.ringRadius) * sz;

            if (active == null || active == GizmoHandle.SCALE_X)
            {
                sink.box(GizmoHandle.SCALE_X, cubeX - cubeHalf, -cubeHalf, -cubeHalf, cubeX + cubeHalf, cubeHalf, cubeHalf, GizmoConstants.COLOR_RED);
            }

            if (active == null || active == GizmoHandle.SCALE_Y)
            {
                sink.box(GizmoHandle.SCALE_Y, -cubeHalf, cubeY - cubeHalf, -cubeHalf, cubeHalf, cubeY + cubeHalf, cubeHalf, GizmoConstants.COLOR_GREEN);
            }

            if (active == null || active == GizmoHandle.SCALE_Z)
            {
                sink.box(GizmoHandle.SCALE_Z, -cubeHalf, -cubeHalf, cubeZ - cubeHalf, cubeHalf, cubeHalf, cubeZ + cubeHalf, GizmoConstants.COLOR_BLUE);
            }
        }
    }

    /**
     * Computes scale cube radial center distance for solo vs Style 1/2/3 combined modes.
     */
    public static float cubeCenter(boolean combined, int style, float absEnd, float tipLength, float tipCubeGap, float cubeHalf, float ringRadius)
    {
        if (!combined)
        {
            return absEnd;
        }

        if (style == 2)
        {
            return absEnd + cubeHalf;
        }

        float coneApex = absEnd + tipLength;

        if (style == 1 && ringRadius > 0F)
        {
            return ringRadius * GizmoConstants.VIEW_RING_SCALE + tipCubeGap + cubeHalf;
        }

        return coneApex + tipCubeGap + cubeHalf;
    }

    public static float tipLength(Layout layout)
    {
        return Math.abs(layout.axisSize) * (layout.combined ? MOVE_TIP_LENGTH_WITH_SCALE : MOVE_TIP_LENGTH);
    }

    public static float tipRadius(Layout layout)
    {
        return layout.axisOffset * MOVE_TIP_RADIUS_FACTOR;
    }

    public static float tipCubeGap(Layout layout)
    {
        return layout.cubeHalf * TIP_CUBE_GAP_FACTOR;
    }

    public static float centerCubeHalf(Layout layout)
    {
        return SCREEN_CUBE_HALF * layout.scale * layout.thickness;
    }

    public interface HandleSink
    {
        void box(GizmoHandle handle, float x1, float y1, float z1, float x2, float y2, float z2, int color);

        default void cone(GizmoHandle handle, float apexX, float apexY, float apexZ, float baseX, float baseY, float baseZ, float radius, int segments, int color)
        {
        }
    }

    public interface RingSink
    {
        void ring(GizmoHandle handle, GizmoAxis axis, float radius, float thickness, int color);

        void viewRing(GizmoHandle handle, int color);
    }

    /**
     * Resolved dimensions and visibility flags for one gizmo pass.
     */
    public static final class Layout
    {
        public final GizmoHandle active;
        public final GizmoHandle hovered;
        public final GizmoMode mode;

        public final boolean showRings;
        public final boolean showViewRing;
        public final boolean showMove;
        public final boolean showScale;
        public final boolean showRotate;
        public final boolean showSphere;
        public final boolean combined;

        public final float scale;
        public final float thickness;
        public final float planeSize;
        public final float ringRadius;
        public final float axisSize;
        public final float axisOffset;
        public final float cubeHalf;
        public final float sx;
        public final float sy;
        public final float sz;
        public final int style;

        private Layout(
            GizmoMode mode,
            GizmoHandle active,
            GizmoHandle hovered,
            GizmoSettingsSnapshot settings,
            float innerScale,
            float sx,
            float sy,
            float sz,
            boolean hitboxPass
        )
        {
            this.mode = mode;
            this.active = settings.hideInactiveHandles ? active : null;
            this.hovered = hovered;
            this.sx = sx;
            this.sy = sy;
            this.sz = sz;

            this.showRings = settings.isVisible(mode, GizmoMode.Element.ROTATE) && (this.active == null || this.active.op == GizmoHandle.Op.ROTATE);
            this.showViewRing = settings.isVisible(mode, GizmoMode.Element.VIEW_ROTATE) && (this.active == null || this.active.op == GizmoHandle.Op.VIEW);
            this.showMove = settings.isVisible(mode, GizmoMode.Element.TRANSLATE) && (this.active == null || this.active.op == GizmoHandle.Op.MOVE || this.active.op == GizmoHandle.Op.SCREEN);
            this.showScale = settings.isVisible(mode, GizmoMode.Element.SCALE) && (this.active == null || this.active.op == GizmoHandle.Op.SCALE || this.active.op == GizmoHandle.Op.SCALE_ALL);
            this.showRotate = this.showRings || this.showViewRing;
            this.showSphere = settings.isVisible(mode, GizmoMode.Element.SPHERE) && (this.active == null || this.active.op == GizmoHandle.Op.TRACKBALL);
            this.combined = this.showMove && (this.showScale || this.showRotate);

            this.scale = settings.axesScale;
            this.thickness = settings.axesThickness * (hitboxPass ? settings.hitbox : 1F);
            this.planeSize = settings.planeSize;
            this.style = settings.style;

            boolean rotateOnly = this.showRotate && !this.showMove && !this.showScale;
            float cage = RING_RADIUS * this.scale * COMBINED_ROTATE_SCALE;
            float lengthFactor = SOLO_AXIS_LENGTH_FACTOR;

            if (this.combined)
            {
                lengthFactor = this.style == 1 ? STYLE2_AXIS_LENGTH_FACTOR : (this.style == 2 ? STYLE3_AXIS_LENGTH_FACTOR : STYLE1_AXIS_LENGTH_FACTOR);
            }

            this.ringRadius = rotateOnly ? SOLO_ROTATE_RING * this.scale : cage;

            if (this.combined && this.style == 2)
            {
                float tip = cage * STYLE3_AXIS_LENGTH_FACTOR;
                float half = SCALE_CUBE_HALF_BASE * this.scale;

                this.axisSize = Math.max(tip - 2F * half, tip * 0.5F) * innerScale;
            }
            else
            {
                this.axisSize = cage * lengthFactor * innerScale;
            }

            this.axisOffset = AXIS_OFFSET_BASE * this.scale * COMBINED_MOVE_SCALE * this.thickness;
            this.cubeHalf = SCALE_CUBE_HALF_BASE * this.scale;
        }

        public boolean showsBoxes()
        {
            return this.showMove || this.showScale;
        }
    }
}
