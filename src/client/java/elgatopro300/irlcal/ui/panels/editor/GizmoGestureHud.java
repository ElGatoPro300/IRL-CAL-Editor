package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.gizmo.GizmoAxis;
import elgatopro300.irlcal.gizmo.GizmoConstants;
import elgatopro300.irlcal.gizmo.GizmoHandle;
import elgatopro300.irlcal.gizmo.GizmoSpace;
import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.gizmo.LightGizmoState;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.CALKeys;
import elgatopro300.irlcal.ui.CALTheme;
import elgatopro300.irlcal.ui.CLUIContext;

import java.util.Locale;

/**
 * On-screen HUD readout for active gizmo drags and modal keyboard gestures
 * (ported from CML 3.0 {@code TransformGestureHud}).
 */
public final class GizmoGestureHud
{
    private GizmoGestureHud()
    {
    }

    /**
     * Renders viewport gesture status cards (operation, axis target, space, live delta/numeric input).
     */
    public static void render(CLUIContext ctx, int viewX, int viewY, int viewW, int viewH)
    {
        LightGizmoState state = LightGizmo.INSTANCE.getState();

        if (!state.dragging || state.selectedLight == null || state.activeHandle == GizmoConstants.STENCIL_NONE)
        {
            return;
        }

        GizmoHandle handle = GizmoHandle.byIndex(state.activeHandle);

        if (handle == null)
        {
            return;
        }

        String opLabel = resolveOpLabel(handle);
        String targetLabel = resolveTargetLabel(handle);
        int targetColor = resolveTargetColor(handle);
        String spaceLabel = (state.space == GizmoSpace.LOCAL ? CALKeys.GIZMO_SPACE_LOCAL : CALKeys.GIZMO_SPACE_GLOBAL).get();

        int gap = 3;
        int opW = CalPlatform.textWidth(opLabel) + 8;
        int tgtW = CalPlatform.textWidth(targetLabel) + 8;
        int spW = CalPlatform.textWidth(spaceLabel) + 8;
        int totalW = opW + gap + tgtW + gap + spW;
        int cardX = viewX + (viewW - totalW) / 2;
        int cardY = viewY + viewH - 28;

        drawCard(ctx, cardX, cardY, opW, opLabel, CALTheme.TEXT_ACTIVE, CALTheme.withAlpha(CALTheme.ACCENT_PRIMARY, 0.85F));
        drawCard(ctx, cardX + opW + gap, cardY, tgtW, targetLabel, targetColor, CALTheme.withAlpha(CALTheme.CONTROL_BAR, 0.88F));
        drawCard(ctx, cardX + opW + gap + tgtW + gap, cardY, spW, spaceLabel, CALTheme.TEXT_SECONDARY, CALTheme.withAlpha(CALTheme.CONTROL_BAR, 0.88F));

        String readout = buildCursorReadout(state, handle);

        if (readout != null)
        {
            int rw = CalPlatform.textWidth(readout) + 8;

            drawCard(ctx, ctx.mouseX + 12, ctx.mouseY + 12, rw, readout, CALTheme.TEXT_ACTIVE, CALTheme.withAlpha(CALTheme.SURFACE_RECESSED, 0.90F));

            if (state.isNumericActive())
            {
                int nx = viewX + (viewW - rw) / 2;

                drawCard(ctx, nx, cardY + 15, rw, readout, CALTheme.TEXT_ACTIVE, CALTheme.withAlpha(CALTheme.ACCENT_PRIMARY, 0.85F));
            }
        }
    }

    private static void drawCard(CLUIContext ctx, int x, int y, int w, String text, int textColor, int bg)
    {
        ctx.batcher.box(x, y, x + w, y + 13, bg);
        ctx.batcher.outline(x, y, x + w, y + 13, CALTheme.OUTLINE_RAISED, 1);
        ctx.batcher.text(text, x + 4, y + 3, textColor);
    }

    private static String resolveOpLabel(GizmoHandle handle)
    {
        if (handle.op == GizmoHandle.Op.ROTATE || handle.op == GizmoHandle.Op.TRACKBALL || handle.op == GizmoHandle.Op.VIEW)
        {
            return CALKeys.GIZMO_OP_ROTATE.get();
        }

        if (handle.op == GizmoHandle.Op.SCALE || handle.op == GizmoHandle.Op.SCALE_ALL)
        {
            return CALKeys.GIZMO_OP_SCALE.get();
        }

        return CALKeys.GIZMO_OP_TRANSLATE.get();
    }

    private static String resolveTargetLabel(GizmoHandle handle)
    {
        return switch (handle)
        {
            case SCREEN -> CALKeys.GIZMO_TARGET_FREE.get();
            case TRACKBALL -> CALKeys.GIZMO_TARGET_TRACKBALL.get();
            case VIEW -> CALKeys.GIZMO_TARGET_VIEW.get();
            case SCALE_ALL -> CALKeys.GIZMO_TARGET_ALL.get();
            default -> handle.axis2 == null ? handle.axis.name() : handle.axis.name() + handle.axis2.name();
        };
    }

    private static int resolveTargetColor(GizmoHandle handle)
    {
        if (handle.axis != null && handle.axis2 == null)
        {
            return switch (handle.axis)
            {
                case X -> GizmoConstants.COLOR_RED;
                case Y -> GizmoConstants.COLOR_GREEN;
                case Z -> GizmoConstants.COLOR_BLUE;
            };
        }

        return 0xFFFFFFFF;
    }

    private static String buildCursorReadout(LightGizmoState state, GizmoHandle handle)
    {
        LightInstance light = state.selectedLight;
        String liveText;

        if (GizmoConstants.isRotateHandle(handle.index))
        {
            liveText = handle == GizmoHandle.TRACKBALL
                ? String.format(Locale.US, "%.1f, %.1f, %.1f°", light.rx, light.ry, light.rz)
                : String.format(Locale.US, "%.1f°", state.arcSweep);
        }
        else if (GizmoConstants.isScaleHandle(handle.index))
        {
            float range = light.isSpot ? light.distance : light.radius;

            liveText = String.format(Locale.US, "%.2f", range);
        }
        else if (handle.op == GizmoHandle.Op.SCREEN)
        {
            liveText = String.format(Locale.US, "%.2f, %.2f, %.2f", light.x, light.y, light.z);
        }
        else if (handle.axis != null)
        {
            double v1 = axisCoord(light, handle.axis);

            if (handle.axis2 != null)
            {
                double v2 = axisCoord(light, handle.axis2);

                liveText = String.format(Locale.US, "%.2f, %.2f", v1, v2);
            }
            else
            {
                liveText = String.format(Locale.US, "%.2f", v1);
            }
        }
        else
        {
            return null;
        }

        return state.isNumericActive() ? state.numericBuffer + "_ (" + liveText + ")" : liveText;
    }

    private static double axisCoord(LightInstance light, GizmoAxis axis)
    {
        return switch (axis)
        {
            case X -> light.x;
            case Y -> light.y;
            case Z -> light.z;
        };
    }
}
