package elgatopro300.cal_lights.ui.panels.inspector;

import elgatopro300.cal_lights.graphics.CalLightsIcons;
import elgatopro300.cal_lights.manager.CALUndoManager;
import elgatopro300.cal_lights.manager.LightInstance;
import elgatopro300.cal_lights.math.LightOrientationMath;
import elgatopro300.cal_lights.ui.CALKeys;
import elgatopro300.cal_lights.ui.CLUIContext;
import elgatopro300.cal_lights.ui.elements.CLUITrackpad;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

/**
 * Collapsible point-specific (radius) or spot-specific (rotation, cone, distance, aim look) inspector section.
 */
public class SpotDetailsInspectorSection
{
    private final LightInstance light;
    private final Runnable onUpdate;
    private final CLUITrackpad trackRX;
    private final CLUITrackpad trackRY;
    private final CLUITrackpad trackRZ;
    private final CLUITrackpad trackRadius;
    private final CLUITrackpad trackAngle;
    private final CLUITrackpad trackSoft;
    private final CLUITrackpad trackDistance;

    private boolean expanded = true;
    private float animHeight = -1F;

    public SpotDetailsInspectorSection(LightInstance light, Runnable onUpdate)
    {
        this.light = light;
        this.onUpdate = onUpdate;

        this.trackRX = new CLUITrackpad("RX", light.rx, -360000F, 360000F, val ->
        {
            this.light.rx = val;
            this.syncDirectionFromEuler();
        });
        this.trackRY = new CLUITrackpad("RY", light.ry, -360000F, 360000F, val ->
        {
            this.light.ry = val;
            this.syncDirectionFromEuler();
        });
        this.trackRZ = new CLUITrackpad("RZ", light.rz, -360000F, 360000F, val ->
        {
            this.light.rz = val;
            this.syncDirectionFromEuler();
        });

        this.trackRadius = new CLUITrackpad(CALKeys.PROP_RADIUS, light.radius, 0.1F, 64F, val ->
        {
            this.light.radius = val;
            this.notifyUpdate();
        }).setArrowStep(0.5F);

        this.trackAngle = new CLUITrackpad(CALKeys.PROP_OUTER_ANGLE, light.angle, 1F, 179F, val ->
        {
            this.light.angle = val;
            this.notifyUpdate();
        }).setArrowStep(1F);

        this.trackSoft = new CLUITrackpad(CALKeys.PROP_SOFT, light.soft, 0F, 60F, val ->
        {
            this.light.soft = val;
            this.notifyUpdate();
        }).setArrowStep(1F);

        this.trackDistance = new CLUITrackpad(CALKeys.PROP_DISTANCE, light.distance, 0.1F, 128F, val ->
        {
            this.light.distance = val;
            this.notifyUpdate();
        }).setArrowStep(1F);
    }

    public int render(CLUIContext ctx, int x, int currentY, int w)
    {
        int rowStep = InspectorUiHelper.ELEMENT_H + InspectorUiHelper.GAP;
        float targetH = this.expanded ? (!this.light.isSpot ? rowStep : rowStep * 6) : 0F;

        this.animHeight = InspectorUiHelper.animateHeight(this.animHeight, targetH);

        int lightCol = 0xFF000000 | ((int) (this.light.r * 255) << 16) | ((int) (this.light.g * 255) << 8) | (int) (this.light.b * 255);
        String specTitle = this.light.isSpot ? CALKeys.PANEL_SPOT_SETTINGS.get() : CALKeys.PANEL_POINT_SETTINGS.get();

        InspectorUiHelper.drawAccordionHeader(
            ctx,
            x,
            currentY,
            w,
            this.expanded,
            this.light.isSpot ? CalLightsIcons.SPOT_LIGHT : CalLightsIcons.POINT_LIGHT,
            lightCol,
            specTitle,
            0xFFEF6C00,
            0xFFE65100
        );
        currentY += InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;

        int animH = (int) this.animHeight;

        if (animH > 0)
        {
            ctx.batcher.clip(x + 2, currentY, w - 4, animH);
            this.renderBody(ctx, x, currentY, w, rowStep);
            ctx.batcher.unclip();
            currentY += animH;
        }

        return currentY;
    }

    public boolean mouseClicked(int mx, int my, int relativeMy, int btn, int x, int currentY, int w)
    {
        if (InspectorUiHelper.isHeaderHit(mx, relativeMy, x, currentY, w))
        {
            this.expanded = !this.expanded;
            return true;
        }

        if (!this.expanded)
        {
            return false;
        }

        int drawY = currentY + InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;
        int rowStep = InspectorUiHelper.ELEMENT_H + InspectorUiHelper.GAP;

        if (!this.light.isSpot)
        {
            return this.trackRadius.mouseClicked(mx, my, btn);
        }

        if (this.trackRX.mouseClicked(mx, my, btn)
            || this.trackRY.mouseClicked(mx, my, btn)
            || this.trackRZ.mouseClicked(mx, my, btn)
            || this.trackAngle.mouseClicked(mx, my, btn)
            || this.trackSoft.mouseClicked(mx, my, btn)
            || this.trackDistance.mouseClicked(mx, my, btn))
        {
            return true;
        }

        drawY += rowStep * 5;

        if (InspectorUiHelper.isRowButtonHit(mx, relativeMy, x, drawY, w))
        {
            this.aimAlongCameraLook();
            return true;
        }

        return false;
    }

    public boolean mouseReleased(int mx, int my, int btn)
    {
        return this.trackRX.mouseReleased(mx, my, btn)
            || this.trackRY.mouseReleased(mx, my, btn)
            || this.trackRZ.mouseReleased(mx, my, btn)
            || this.trackRadius.mouseReleased(mx, my, btn)
            || this.trackAngle.mouseReleased(mx, my, btn)
            || this.trackSoft.mouseReleased(mx, my, btn)
            || this.trackDistance.mouseReleased(mx, my, btn);
    }

    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy)
    {
        return this.trackRX.mouseDragged(mx, my, btn, dx, dy)
            || this.trackRY.mouseDragged(mx, my, btn, dx, dy)
            || this.trackRZ.mouseDragged(mx, my, btn, dx, dy)
            || this.trackRadius.mouseDragged(mx, my, btn, dx, dy)
            || this.trackAngle.mouseDragged(mx, my, btn, dx, dy)
            || this.trackSoft.mouseDragged(mx, my, btn, dx, dy)
            || this.trackDistance.mouseDragged(mx, my, btn, dx, dy);
    }

    private void renderBody(CLUIContext ctx, int x, int currentY, int w, int rowStep)
    {
        if (!this.light.isSpot)
        {
            this.trackRadius.resize(x + 10, currentY, w - 20, InspectorUiHelper.ELEMENT_H);
            this.trackRadius.setValue(this.light.radius);
            this.trackRadius.render(ctx);
            return;
        }

        int iconW = 16;
        int startX = x + 10 + iconW + 4;
        int colW = (w - 20 - iconW - 8) / 3;

        ctx.batcher.icon(CalLightsIcons.REFRESH, x + 10, currentY, 0xFFFFFFFF);
        this.trackRX.resize(startX, currentY, colW, InspectorUiHelper.ELEMENT_H);
        this.trackRX.setValue(this.light.rx);
        this.trackRX.render(ctx);

        this.trackRY.resize(startX + colW + 2, currentY, colW, InspectorUiHelper.ELEMENT_H);
        this.trackRY.setValue(this.light.ry);
        this.trackRY.render(ctx);

        this.trackRZ.resize(startX + (colW + 2) * 2, currentY, colW, InspectorUiHelper.ELEMENT_H);
        this.trackRZ.setValue(this.light.rz);
        this.trackRZ.render(ctx);

        int drawY = currentY + rowStep;

        this.trackAngle.resize(x + 10, drawY, w - 20, InspectorUiHelper.ELEMENT_H);
        this.trackAngle.setValue(this.light.angle);
        this.trackAngle.render(ctx);
        drawY += rowStep;

        this.trackSoft.resize(x + 10, drawY, w - 20, InspectorUiHelper.ELEMENT_H);
        this.trackSoft.setValue(this.light.soft);
        this.trackSoft.render(ctx);
        drawY += rowStep;

        this.trackDistance.resize(x + 10, drawY, w - 20, InspectorUiHelper.ELEMENT_H);
        this.trackDistance.setValue(this.light.distance);
        this.trackDistance.render(ctx);
        drawY += rowStep;

        String dirText = String.format(
            Locale.ROOT,
            CALKeys.PROP_DIRECTION.get(),
            fmt(this.light.dx),
            fmt(this.light.dy),
            fmt(this.light.dz)
        );

        ctx.batcher.text(dirText, x + 10, drawY + 4, 0xFF888888);
        drawY += rowStep;

        InspectorUiHelper.drawCenteredButton(ctx, x, drawY, w, CALKeys.PROP_AIM_LOOK.get());
    }

    private void syncDirectionFromEuler()
    {
        LightOrientationMath.applyEulerToSpotDirection(this.light);
        this.notifyUpdate();
    }

    private void aimAlongCameraLook()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null)
        {
            return;
        }

        CALUndoManager.pushState();
        Vec3d look = mc.player.getRotationVector();

        this.light.dx = (float) look.x;
        this.light.dy = (float) look.y;
        this.light.dz = (float) look.z;
        LightOrientationMath.updateEulerFromDirection(this.light, true, true, true);
        this.notifyUpdate();
    }

    private void notifyUpdate()
    {
        if (this.onUpdate != null)
        {
            this.onUpdate.run();
        }
    }

    private static String fmt(float v)
    {
        return String.format(Locale.ROOT, "%.2f", v);
    }
}
