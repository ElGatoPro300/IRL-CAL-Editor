package elgatopro300.cal_lights.gizmo;

import elgatopro300.cal_lights.manager.CALUndoManager;
import elgatopro300.cal_lights.manager.LightInstance;
import elgatopro300.cal_lights.manager.LightManager;
import elgatopro300.cal_lights.math.GizmoRayMath;
import elgatopro300.cal_lights.math.LightOrientationMath;
import elgatopro300.cal_lights.ui.CALEditorScreen;
import elgatopro300.cal_lights.ui.CalSettings;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;

import org.joml.Quaternionf;
import org.joml.Vector2d;
import org.joml.Vector3d;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;

/**
 * 3D Gizmo coordinator for CAL Lights.
 * Delegates ray math to {@link GizmoRayMath} and rendering to {@link LightGizmoRenderer}.
 */
public class LightGizmo
{
    public static final LightGizmo INSTANCE = new LightGizmo();

    private final LightGizmoState state = new LightGizmoState();
    private final LightGizmoRenderer renderer = new LightGizmoRenderer();

    public void init()
    {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(this::captureMatrices);
    }

    public boolean isRenderLightIcons()
    {
        return this.state.renderLightIcons;
    }

    public void setRenderLightIcons(boolean renderLightIcons)
    {
        this.state.renderLightIcons = renderLightIcons;
    }

    public boolean isSnapToGrid()
    {
        return this.state.snapToGrid;
    }

    public void setSnapToGrid(boolean snapToGrid)
    {
        this.state.snapToGrid = snapToGrid;
    }

    public void setSelectedLight(LightInstance light)
    {
        this.state.selectedLight = light;

        if (light == null)
        {
            this.state.resetInteraction();
        }
    }

    public LightInstance getSelectedLight()
    {
        return this.state.selectedLight;
    }

    public Mode getMode()
    {
        return this.state.mode;
    }

    public void setMode(Mode mode)
    {
        if (mode != null)
        {
            this.state.mode = mode;
            CalSettings.INSTANCE.gizmoMode = mode.ordinal();
        }
    }

    public int getActiveHandle()
    {
        return this.state.activeHandle;
    }

    public int getHoveredHandle()
    {
        return this.state.hoveredHandle;
    }

    public void renderOverlay()
    {
        this.renderer.renderOverlay(this.state);
    }

    public void updateHover(double mouseX, double mouseY)
    {
        if (this.state.dragging || this.state.selectedLight == null)
        {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null)
        {
            this.state.hoveredHandle = GizmoConstants.STENCIL_NONE;
            return;
        }

        Vec3d camPos = client.gameRenderer.getCamera().getPos();
        Vec3d rayDir = this.getRayDirection(mouseX, mouseY);

        this.state.hoveredHandle = this.pickAxisHandle(
            new Vector3d(camPos.x, camPos.y, camPos.z),
            new Vector3d(rayDir.x, rayDir.y, rayDir.z),
            this.state.selectedLight,
            mouseX,
            mouseY
        );
    }

    public boolean onMouseClicked(double mouseX, double mouseY, int btn)
    {
        if (btn != 0)
        {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null)
        {
            return false;
        }

        Camera camera = client.gameRenderer.getCamera();
        Vec3d rayDirMc = this.getRayDirection(mouseX, mouseY);
        Vec3d rayStartMc = camera.getPos();
        Vector3d rayStart = new Vector3d(rayStartMc.x, rayStartMc.y, rayStartMc.z);
        Vector3d rayDir = new Vector3d(rayDirMc.x, rayDirMc.y, rayDirMc.z);

        if (this.state.selectedLight != null)
        {
            int clickedAxis = this.pickAxisHandle(rayStart, rayDir, this.state.selectedLight, mouseX, mouseY);

            if (clickedAxis != GizmoConstants.STENCIL_NONE)
            {
                this.beginHandleDrag(clickedAxis, camera, rayStart, rayDir, mouseX, mouseY);
                return true;
            }
        }

        LightInstance clicked = this.checkBillboardClickExternal(rayStartMc, rayDirMc);

        if (clicked != null)
        {
            this.setSelectedLight(clicked);
            return true;
        }

        this.setSelectedLight(null);
        return false;
    }

    public boolean onMouseReleased(double mouseX, double mouseY, int btn)
    {
        if (btn == 0 && this.state.dragging)
        {
            this.state.dragging = false;
            this.state.activeHandle = GizmoConstants.STENCIL_NONE;
            this.state.arcActive = false;
            this.state.dragProgressActive = false;
            return true;
        }

        return false;
    }

    public boolean onMouseDragged(double mouseX, double mouseY, int btn, double dx, double dy)
    {
        if (btn != 0 || !this.state.dragging || this.state.selectedLight == null || this.state.activeHandle == GizmoConstants.STENCIL_NONE)
        {
            return false;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        Camera camera = client.gameRenderer.getCamera();
        Vec3d rayDirMc = this.getRayDirection(mouseX, mouseY);
        Vec3d rayStartMc = camera.getPos();
        Vector3d rayStart = new Vector3d(rayStartMc.x, rayStartMc.y, rayStartMc.z);
        Vector3d rayDir = new Vector3d(rayDirMc.x, rayDirMc.y, rayDirMc.z);

        if (GizmoConstants.isTranslateHandle(this.state.activeHandle))
        {
            this.dragTranslate(camera, rayStart, rayDir);
        }
        else if (GizmoConstants.isRotateHandle(this.state.activeHandle))
        {
            this.dragRotate(camera, rayStart, rayDir, mouseX, mouseY, dx, dy);
        }
        else if (GizmoConstants.isScaleHandle(this.state.activeHandle))
        {
            this.dragScale(rayStart, rayDir);
        }

        return true;
    }

    public Vec3d getRayDirection(double mouseX, double mouseY)
    {
        MinecraftClient client = MinecraftClient.getInstance();
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        Vector3d dir = GizmoRayMath.computeRayDirection(
            mouseX,
            mouseY,
            width,
            height,
            this.state.lastProjectionMatrix,
            this.state.capturedModelView
        );

        return new Vec3d(dir.x, dir.y, dir.z);
    }

    public LightInstance checkBillboardClickExternal(Vec3d rayStart, Vec3d rayDir)
    {
        return GizmoRayMath.pickBillboard(
            new Vector3d(rayStart.x, rayStart.y, rayStart.z),
            new Vector3d(rayDir.x, rayDir.y, rayDir.z),
            LightManager.INSTANCE.getPointLights(),
            LightManager.INSTANCE.getSpotLights()
        );
    }

    private void captureMatrices(WorldRenderContext context)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null || !(client.currentScreen instanceof CALEditorScreen))
        {
            return;
        }

        this.state.lastProjectionMatrix.set(context.projectionMatrix());
        this.state.capturedModelView.set(RenderSystem.getModelViewMatrix());
        this.state.captured = true;
    }

    private void beginHandleDrag(
        int clickedAxis,
        Camera camera,
        Vector3d rayStart,
        Vector3d rayDir,
        double mouseX,
        double mouseY
    )
    {
        LightInstance selected = this.state.selectedLight;

        this.state.activeHandle = clickedAxis;
        CALUndoManager.pushState();
        this.state.dragging = true;
        this.state.dragStartLightPos = new Vector3d(selected.x, selected.y, selected.z);
        this.state.dragStartRadius = selected.radius;
        this.state.dragStartDistance = selected.distance;

        if (GizmoConstants.isTranslateHandle(clickedAxis))
        {
            this.state.dragStartMousePos = this.projectForTranslateHandle(clickedAxis, camera, rayStart, rayDir);
        }
        else if (GizmoConstants.isRotateHandle(clickedAxis))
        {
            this.state.arcActive = true;
            this.state.arcSweep = 0F;

            if (clickedAxis == GizmoConstants.STENCIL_ROTATE_X) { this.state.arcAxis = Axis.X; this.state.arcView = false; }
            else if (clickedAxis == GizmoConstants.STENCIL_ROTATE_Y) { this.state.arcAxis = Axis.Y; this.state.arcView = false; }
            else if (clickedAxis == GizmoConstants.STENCIL_ROTATE_Z) { this.state.arcAxis = Axis.Z; this.state.arcView = false; }
            else if (clickedAxis == GizmoConstants.STENCIL_VIEW) { this.state.arcAxis = Axis.Y; this.state.arcView = true; }

            if (clickedAxis == GizmoConstants.STENCIL_VIEW || clickedAxis == GizmoConstants.STENCIL_TRACKBALL)
            {
                this.state.dragStartMouseAngle = this.getMouseAngleAroundLight(mouseX, mouseY, selected);
            }
            else
            {
                this.state.dragStart3DAngle = GizmoRayMath.compute3DRingAngle(
                    rayStart,
                    rayDir,
                    this.state.dragStartLightPos,
                    this.state.arcAxis
                );
                this.state.arcStartU = (float) this.state.dragStart3DAngle;
            }
        }
        else if (GizmoConstants.isScaleHandle(clickedAxis))
        {
            int axisIdx = clickedAxis == GizmoConstants.STENCIL_SCALE_X ? 0 : clickedAxis == GizmoConstants.STENCIL_SCALE_Y ? 1 : 2;

            this.state.dragStartMousePos = GizmoRayMath.projectMouseOnAxis(rayStart, rayDir, this.state.dragStartLightPos, axisIdx);
            this.state.dragProgressActive = true;
            this.state.dragProgressStart.set(0F, 0F, 0F);
            this.state.dragProgressEnd.set(0F, 0F, 0F);
        }
    }

    private Vector3d projectForTranslateHandle(int handle, Camera camera, Vector3d rayStart, Vector3d rayDir)
    {
        if (handle == GizmoConstants.STENCIL_X || handle == GizmoConstants.STENCIL_Y || handle == GizmoConstants.STENCIL_Z)
        {
            int axisIdx = handle == GizmoConstants.STENCIL_X ? 0 : handle == GizmoConstants.STENCIL_Y ? 1 : 2;

            return GizmoRayMath.projectMouseOnAxis(rayStart, rayDir, this.state.dragStartLightPos, axisIdx);
        }

        if (handle == GizmoConstants.STENCIL_XZ || handle == GizmoConstants.STENCIL_XY || handle == GizmoConstants.STENCIL_ZY)
        {
            int planeIdx = handle == GizmoConstants.STENCIL_XZ ? 3 : handle == GizmoConstants.STENCIL_XY ? 4 : 5;

            return GizmoRayMath.projectMouseOnPlane(rayStart, rayDir, this.state.dragStartLightPos, planeIdx);
        }

        Vec3d camDir = Vec3d.fromPolar(camera.getPitch(), camera.getYaw());

        return GizmoRayMath.projectMouseFree(rayStart, rayDir, this.state.dragStartLightPos, new Vector3d(camDir.x, camDir.y, camDir.z));
    }

    private void dragTranslate(Camera camera, Vector3d rayStart, Vector3d rayDir)
    {
        Vector3d currentProj = this.projectForTranslateHandle(this.state.activeHandle, camera, rayStart, rayDir);

        if (currentProj == null || this.state.dragStartMousePos == null)
        {
            return;
        }

        Vector3d delta = new Vector3d(currentProj).sub(this.state.dragStartMousePos);
        double nx = this.state.dragStartLightPos.x + delta.x;
        double ny = this.state.dragStartLightPos.y + delta.y;
        double nz = this.state.dragStartLightPos.z + delta.z;

        if (this.state.snapToGrid)
        {
            nx = Math.round(nx * 2D) / 2D;
            ny = Math.round(ny * 2D) / 2D;
            nz = Math.round(nz * 2D) / 2D;
        }

        LightInstance light = this.state.selectedLight;
        int handle = this.state.activeHandle;

        if (handle == GizmoConstants.STENCIL_X) { light.x = nx; }
        else if (handle == GizmoConstants.STENCIL_Y) { light.y = ny; }
        else if (handle == GizmoConstants.STENCIL_Z) { light.z = nz; }
        else if (handle == GizmoConstants.STENCIL_XZ) { light.x = nx; light.z = nz; }
        else if (handle == GizmoConstants.STENCIL_XY) { light.x = nx; light.y = ny; }
        else if (handle == GizmoConstants.STENCIL_ZY) { light.z = nz; light.y = ny; }
        else if (handle == GizmoConstants.STENCIL_FREE) { light.x = nx; light.y = ny; light.z = nz; }
    }

    private void dragRotate(Camera camera, Vector3d rayStart, Vector3d rayDir, double mouseX, double mouseY, double dx, double dy)
    {
        LightInstance light = this.state.selectedLight;
        int handle = this.state.activeHandle;

        if (handle == GizmoConstants.STENCIL_VIEW)
        {
            double currentAngle = this.getMouseAngleAroundLight(mouseX, mouseY, light);
            double deltaDeg = GizmoRayMath.normalizeAngleDelta(currentAngle - this.state.dragStartMouseAngle);

            this.state.dragStartMouseAngle = currentAngle;
            this.state.arcSweep += (float) deltaDeg;

            Quaternionf rot = new Quaternionf().rotationAxis(
                (float) Math.toRadians(deltaDeg),
                -this.state.lastCamDir.x,
                -this.state.lastCamDir.y,
                -this.state.lastCamDir.z
            );
            Vector3f d = new Vector3f(light.dx, light.dy, light.dz).rotate(rot);

            light.dx = d.x;
            light.dy = d.y;
            light.dz = d.z;
            LightOrientationMath.updateEulerFromDirection(light, false, false, false);
        }
        else if (handle == GizmoConstants.STENCIL_TRACKBALL)
        {
            float yawRad = (float) Math.toRadians(camera.getYaw());
            float pitchRad = (float) Math.toRadians(camera.getPitch());
            Vector3f camRight = new Vector3f((float) -Math.cos(yawRad), 0F, (float) -Math.sin(yawRad));
            Vector3f camUp = new Vector3f(
                (float) (-Math.sin(pitchRad) * Math.sin(yawRad)),
                (float) Math.cos(pitchRad),
                (float) (Math.sin(pitchRad) * Math.cos(yawRad))
            );
            Quaternionf qY = new Quaternionf().rotationAxis((float) Math.toRadians(dx * 0.4D), camUp.x, camUp.y, camUp.z);
            Quaternionf qX = new Quaternionf().rotationAxis((float) Math.toRadians(dy * 0.4D), camRight.x, camRight.y, camRight.z);
            Vector3f d = new Vector3f(light.dx, light.dy, light.dz).rotate(qY).rotate(qX);

            light.dx = d.x;
            light.dy = d.y;
            light.dz = d.z;
            LightOrientationMath.updateEulerFromDirection(light, false, false, false);
        }
        else
        {
            double currentAngle = GizmoRayMath.compute3DRingAngle(
                rayStart,
                rayDir,
                new Vector3d(light.x, light.y, light.z),
                this.state.arcAxis
            );
            double deltaDeg = GizmoRayMath.normalizeAngleDelta(currentAngle - this.state.dragStart3DAngle);

            this.state.dragStart3DAngle = currentAngle;
            this.state.arcSweep += (float) deltaDeg;

            if (handle == GizmoConstants.STENCIL_ROTATE_X) { light.rx += (float) deltaDeg; }
            else if (handle == GizmoConstants.STENCIL_ROTATE_Y) { light.ry += (float) deltaDeg; }
            else if (handle == GizmoConstants.STENCIL_ROTATE_Z) { light.rz += (float) deltaDeg; }

            LightOrientationMath.applyEulerToSpotDirection(light);
        }
    }

    private void dragScale(Vector3d rayStart, Vector3d rayDir)
    {
        int axisIdx = this.state.activeHandle == GizmoConstants.STENCIL_SCALE_X ? 0 : this.state.activeHandle == GizmoConstants.STENCIL_SCALE_Y ? 1 : 2;
        Vector3d currentProj = GizmoRayMath.projectMouseOnAxis(rayStart, rayDir, this.state.dragStartLightPos, axisIdx);

        if (currentProj == null || this.state.dragStartMousePos == null)
        {
            return;
        }

        Vector3d delta = new Vector3d(currentProj).sub(this.state.dragStartMousePos);
        double distDelta = delta.x + delta.y + delta.z;
        LightInstance light = this.state.selectedLight;

        if (!light.isSpot)
        {
            light.radius = (float) Math.max(0.1D, this.state.dragStartRadius + distDelta * 2D);
        }
        else
        {
            light.distance = (float) Math.max(0.5D, this.state.dragStartDistance + distDelta * 3D);
        }

        float scale = 0.3F;

        if (axisIdx == 0) { this.state.dragProgressEnd.set((float) delta.x * scale, 0F, 0F); }
        else if (axisIdx == 1) { this.state.dragProgressEnd.set(0F, (float) delta.y * scale, 0F); }
        else { this.state.dragProgressEnd.set(0F, 0F, (float) delta.z * scale); }
    }

    private int pickAxisHandle(Vector3d rayStart, Vector3d rayDir, LightInstance light, double mouseX, double mouseY)
    {
        MinecraftClient client = MinecraftClient.getInstance();
        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPosMc = camera.getPos();
        Vector3d camPos = new Vector3d(camPosMc.x, camPosMc.y, camPosMc.z);
        Vector3d lightPos = new Vector3d(light.x, light.y, light.z);
        double dist = rayStart.distance(lightPos);
        double scale = 1.4D * Math.max(0.5D, dist * 0.12D) * (CalSettings.INSTANCE.gizmoSize / 10D);

        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        Vector2d center2D = GizmoRayMath.projectToScreen(
            lightPos,
            camPos,
            this.state.capturedModelView,
            this.state.lastProjectionMatrix,
            width,
            height
        );

        Vector2d edge2D = null;

        if (center2D != null)
        {
            float yawRad = (float) Math.toRadians(camera.getYaw());
            double viewRingWorldR = 0.22D * GizmoConstants.COMBINED_ROTATE_SCALE * GizmoConstants.VIEW_RING_SCALE * scale;
            Vector3d edgeWorld = new Vector3d(lightPos).add(-Math.cos(yawRad) * viewRingWorldR, 0D, -Math.sin(yawRad) * viewRingWorldR);

            edge2D = GizmoRayMath.projectToScreen(
                edgeWorld,
                camPos,
                this.state.capturedModelView,
                this.state.lastProjectionMatrix,
                width,
                height
            );
        }

        return GizmoRayMath.pickAxisHandle(
            rayStart,
            rayDir,
            lightPos,
            scale,
            this.state.mode,
            this.state.lastSx,
            this.state.lastSy,
            this.state.lastSz,
            this.state.lastCamDir,
            center2D,
            edge2D,
            mouseX,
            mouseY
        );
    }

    private double getMouseAngleAroundLight(double mouseX, double mouseY, LightInstance light)
    {
        if (light == null)
        {
            return 0D;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        Vec3d camPosMc = client.gameRenderer.getCamera().getPos();
        Vector2d center = GizmoRayMath.projectToScreen(
            new Vector3d(light.x, light.y, light.z),
            new Vector3d(camPosMc.x, camPosMc.y, camPosMc.z),
            this.state.capturedModelView,
            this.state.lastProjectionMatrix,
            client.getWindow().getScaledWidth(),
            client.getWindow().getScaledHeight()
        );

        if (center == null)
        {
            return 0D;
        }

        return Math.toDegrees(Math.atan2(mouseY - center.y, mouseX - center.x));
    }

    public enum Mode
    {
        TRANSLATE, ROTATE, COMBINED, TOP
    }

    public enum Axis
    {
        X, Y, Z
    }
}
