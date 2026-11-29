package elgatopro300.cal_lights.gizmo;

import elgatopro300.cal_lights.manager.LightInstance;
import elgatopro300.cal_lights.manager.LightManager;
import elgatopro300.cal_lights.math.GizmoGeometryMath;
import elgatopro300.cal_lights.math.GizmoRayMath;
import elgatopro300.cal_lights.ui.CALEditorScreen;
import elgatopro300.cal_lights.ui.CalSettings;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix3f;
import org.joml.Vector2d;
import org.joml.Vector3d;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;

import org.lwjgl.glfw.GLFW;

/**
 * 3D Gizmo orchestrator for CAL Lights implementing BBS CML 3.0 modes, space toggling,
 * handle picking, drag strategies, and modal keyboard gestures.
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

    public LightGizmoState getState()
    {
        return this.state;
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

    public GizmoMode getMode()
    {
        this.state.mode = GizmoMode.fromOrdinal(CalSettings.INSTANCE.gizmoMode);
        return this.state.mode;
    }

    public void setMode(GizmoMode mode)
    {
        if (mode != null)
        {
            this.state.mode = mode;
            CalSettings.INSTANCE.gizmoMode = mode.ordinal();
            CalSettings.INSTANCE.save();
        }
    }

    public GizmoSpace getSpace()
    {
        this.state.space = GizmoSpace.fromOrdinal(CalSettings.INSTANCE.gizmoSpace);
        return this.state.space;
    }

    public void setSpace(GizmoSpace space)
    {
        if (space != null)
        {
            this.state.space = space;
            CalSettings.INSTANCE.gizmoSpace = space.ordinal();
            CalSettings.INSTANCE.save();
        }
    }

    public void toggleSpace()
    {
        this.setSpace(this.getSpace().toggled());
    }

    public int getActiveHandle()
    {
        return this.state.activeHandle;
    }

    public int getHoveredHandle()
    {
        return this.state.hoveredHandle;
    }

    public boolean isDragging()
    {
        return this.state.dragging;
    }

    public void renderOverlay()
    {
        this.renderer.renderOverlay(this.state);
    }

    /**
     * Updates hover feedback for gizmo handles and forwards live cursor movement to active modal gestures.
     */
    public void updateHover(double mouseX, double mouseY)
    {
        if (this.state.selectedLight == null)
        {
            this.state.hoveredHandle = GizmoConstants.STENCIL_NONE;
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null)
        {
            this.state.hoveredHandle = GizmoConstants.STENCIL_NONE;
            return;
        }

        if (this.state.dragging && this.state.modalGesture)
        {
            this.updateGestureAtCursor(mouseX, mouseY);
            return;
        }

        if (this.state.dragging)
        {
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

    /**
     * Handles mouse button presses for handle drags, billboard picking, or confirming/canceling modal gestures.
     */
    public boolean onMouseClicked(double mouseX, double mouseY, int btn)
    {
        if (this.state.dragging && this.state.modalGesture)
        {
            if (btn == 0)
            {
                GizmoDragController.commitDrag(this.state);
                return true;
            }

            if (btn == 1)
            {
                GizmoDragController.cancelDrag(this.state);
                return true;
            }
        }

        if (btn == 1 && this.state.dragging)
        {
            GizmoDragController.cancelDrag(this.state);
            return true;
        }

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
                Vector3f camForward = cameraForwardVector(camera);
                Vector2d center2D = this.projectLightCenter(this.state.selectedLight);

                GizmoDragController.beginDrag(this.state, clickedAxis, false, rayStart, rayDir, camForward, center2D, mouseX, mouseY);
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
        if (btn == 0 && this.state.dragging && !this.state.modalGesture)
        {
            GizmoDragController.commitDrag(this.state);
            return true;
        }

        return false;
    }

    public boolean onMouseDragged(double mouseX, double mouseY, int btn, double dx, double dy)
    {
        if (!this.state.dragging || this.state.selectedLight == null || this.state.activeHandle == GizmoConstants.STENCIL_NONE)
        {
            return false;
        }

        if (btn != 0 && !this.state.modalGesture)
        {
            return false;
        }

        this.updateGestureAtCursor(mouseX, mouseY);
        return true;
    }

    /**
     * Handles modal Blender/CML 3.0 transform hotkeys (G/R/S, X/Y/Z, Shift+X/Y/Z, Backspace, Enter, Esc)
     * inside the viewport.
     */
    public boolean onKeyPressed(int keyCode, int modifiers, double mouseX, double mouseY)
    {
        if (this.state.selectedLight == null)
        {
            return false;
        }

        boolean shift = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        boolean ctrl = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;

        if (this.state.dragging)
        {
            return this.handleActiveGestureKey(keyCode, shift, ctrl, mouseX, mouseY);
        }

        if (ctrl)
        {
            return false;
        }

        if (keyCode == GLFW.GLFW_KEY_S && shift)
        {
            this.startOrSwitchMode(GizmoMode.SCALE, GizmoConstants.STENCIL_SCALE_ALL, mouseX, mouseY);
            return true;
        }

        if (shift)
        {
            return false;
        }

        if (keyCode == GLFW.GLFW_KEY_G)
        {
            this.startOrSwitchMode(GizmoMode.TRANSLATE, GizmoConstants.STENCIL_SCREEN, mouseX, mouseY);
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_R)
        {
            this.startOrSwitchMode(GizmoMode.ROTATE, GizmoConstants.STENCIL_VIEW, mouseX, mouseY);
            return true;
        }

        return false;
    }

    /**
     * Handles numeric typing (digits, '.', '-') during an active modal transform gesture.
     */
    public boolean onCharTyped(char chr)
    {
        if (!this.state.dragging || !this.state.modalGesture)
        {
            return false;
        }

        if (Character.isDigit(chr) || chr == '.' || chr == '-')
        {
            if (chr == '-' && this.state.numericBuffer.indexOf("-") >= 0)
            {
                if (this.state.numericBuffer.charAt(0) == '-')
                {
                    this.state.numericBuffer.deleteCharAt(0);
                }
            }
            else if (chr == '-')
            {
                this.state.numericBuffer.insert(0, '-');
            }
            else if (chr == '.' && this.state.numericBuffer.indexOf(".") >= 0)
            {
                return true;
            }
            else
            {
                this.state.numericBuffer.append(chr);
            }

            Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();

            GizmoDragController.applyNumericInput(this.state, cameraForwardVector(camera));
            return true;
        }

        return false;
    }

    /**
     * Updates Shift/Ctrl modifier precision flags on key release.
     */
    public void onKeyReleased(int keyCode)
    {
        if (keyCode == GLFW.GLFW_KEY_LEFT_SHIFT || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT)
        {
            this.state.finePrecision = false;
        }

        if (keyCode == GLFW.GLFW_KEY_LEFT_CONTROL || keyCode == GLFW.GLFW_KEY_RIGHT_CONTROL)
        {
            this.state.snapToGrid = false;
        }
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

    private void startOrSwitchMode(GizmoMode mode, int defaultModalHandle, double mouseX, double mouseY)
    {
        if (this.getMode() != mode && this.getMode() != GizmoMode.COMBINED)
        {
            this.setMode(mode);
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null)
        {
            return;
        }

        Camera camera = client.gameRenderer.getCamera();
        Vec3d rayDirMc = this.getRayDirection(mouseX, mouseY);
        Vec3d rayStartMc = camera.getPos();

        GizmoDragController.beginDrag(
            this.state,
            defaultModalHandle,
            true,
            new Vector3d(rayStartMc.x, rayStartMc.y, rayStartMc.z),
            new Vector3d(rayDirMc.x, rayDirMc.y, rayDirMc.z),
            cameraForwardVector(camera),
            this.projectLightCenter(this.state.selectedLight),
            mouseX,
            mouseY
        );
    }

    private boolean handleActiveGestureKey(int keyCode, boolean shift, boolean ctrl, double mouseX, double mouseY)
    {
        this.state.finePrecision = shift;
        this.state.snapToGrid = ctrl;

        if (keyCode == GLFW.GLFW_KEY_ESCAPE)
        {
            GizmoDragController.cancelDrag(this.state);
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER || keyCode == GLFW.GLFW_KEY_SPACE)
        {
            GizmoDragController.commitDrag(this.state);
            return true;
        }

        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && this.state.isNumericActive())
        {
            this.state.numericBuffer.deleteCharAt(this.state.numericBuffer.length() - 1);
            Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();

            GizmoDragController.applyNumericInput(this.state, cameraForwardVector(camera));
            return true;
        }

        int targetHandle = this.resolveConstraintHandle(keyCode, shift);

        if (targetHandle != GizmoConstants.STENCIL_NONE)
        {
            Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
            Vec3d rayDirMc = this.getRayDirection(mouseX, mouseY);
            Vec3d rayStartMc = camera.getPos();

            GizmoDragController.switchModalConstraint(
                this.state,
                targetHandle,
                new Vector3d(rayStartMc.x, rayStartMc.y, rayStartMc.z),
                new Vector3d(rayDirMc.x, rayDirMc.y, rayDirMc.z),
                cameraForwardVector(camera),
                this.projectLightCenter(this.state.selectedLight),
                mouseX,
                mouseY
            );
            return true;
        }

        return false;
    }

    private int resolveConstraintHandle(int keyCode, boolean shift)
    {
        boolean isMove = GizmoConstants.isTranslateHandle(this.state.activeHandle);
        boolean isRotate = GizmoConstants.isRotateHandle(this.state.activeHandle);
        boolean isScale = GizmoConstants.isScaleHandle(this.state.activeHandle);

        if (keyCode == GLFW.GLFW_KEY_G)
        {
            return isMove && this.state.activeHandle == GizmoConstants.STENCIL_SCREEN ? GizmoConstants.STENCIL_X : GizmoConstants.STENCIL_SCREEN;
        }

        if (keyCode == GLFW.GLFW_KEY_R)
        {
            return this.state.activeHandle == GizmoConstants.STENCIL_VIEW ? GizmoConstants.STENCIL_TRACKBALL : GizmoConstants.STENCIL_VIEW;
        }

        if (keyCode == GLFW.GLFW_KEY_S)
        {
            return isScale && this.state.activeHandle == GizmoConstants.STENCIL_SCALE_ALL ? GizmoConstants.STENCIL_SCALE_X : GizmoConstants.STENCIL_SCALE_ALL;
        }

        if (keyCode == GLFW.GLFW_KEY_X)
        {
            if (isRotate) return GizmoConstants.STENCIL_ROTATE_X;
            if (isScale) return shift ? GizmoConstants.STENCIL_SCALE_ZY : GizmoConstants.STENCIL_SCALE_X;
            return shift ? GizmoConstants.STENCIL_ZY : GizmoConstants.STENCIL_X;
        }

        if (keyCode == GLFW.GLFW_KEY_Y)
        {
            if (isRotate) return GizmoConstants.STENCIL_ROTATE_Y;
            if (isScale) return shift ? GizmoConstants.STENCIL_SCALE_XZ : GizmoConstants.STENCIL_SCALE_Y;
            return shift ? GizmoConstants.STENCIL_XZ : GizmoConstants.STENCIL_Y;
        }

        if (keyCode == GLFW.GLFW_KEY_Z)
        {
            if (isRotate) return GizmoConstants.STENCIL_ROTATE_Z;
            if (isScale) return shift ? GizmoConstants.STENCIL_SCALE_XY : GizmoConstants.STENCIL_SCALE_Z;
            return shift ? GizmoConstants.STENCIL_XY : GizmoConstants.STENCIL_Z;
        }

        return GizmoConstants.STENCIL_NONE;
    }

    private void updateGestureAtCursor(double mouseX, double mouseY)
    {
        MinecraftClient client = MinecraftClient.getInstance();
        Camera camera = client.gameRenderer.getCamera();
        Vec3d rayDirMc = this.getRayDirection(mouseX, mouseY);
        Vec3d rayStartMc = camera.getPos();
        Vector3f forward = cameraForwardVector(camera);
        Vector3f right = cameraRightVector(camera);
        Vector3f up = cameraUpVector(camera);

        GizmoDragController.updateDrag(
            this.state,
            new Vector3d(rayStartMc.x, rayStartMc.y, rayStartMc.z),
            new Vector3d(rayDirMc.x, rayDirMc.y, rayDirMc.z),
            forward,
            right,
            up,
            this.projectLightCenter(this.state.selectedLight),
            mouseX,
            mouseY
        );
    }

    private int pickAxisHandle(Vector3d rayStart, Vector3d rayDir, LightInstance light, double mouseX, double mouseY)
    {
        MinecraftClient client = MinecraftClient.getInstance();
        Camera camera = client.gameRenderer.getCamera();
        Vec3d camPosMc = camera.getPos();
        Vector3d camPos = new Vector3d(camPosMc.x, camPosMc.y, camPosMc.z);
        Vector3d lightPos = new Vector3d(light.x, light.y, light.z);
        GizmoSettingsSnapshot settings = CalSettings.INSTANCE.toGizmoSnapshot();
        Matrix3f basis = GizmoGeometryMath.basisForLight(light, this.getSpace());
        double scale = this.state.lastDistanceScale > 1.0E-5F ? this.state.lastDistanceScale : 1.4D * Math.max(0.5D, rayStart.distance(lightPos) * 0.12D) * settings.axesScale;

        GizmoHandleLayout.Layout layout = GizmoHandleLayout.layout(
            this.getMode(),
            null,
            null,
            settings,
            GizmoGeometryMath.innerScale(this.getMode(), settings),
            this.state.lastSx,
            this.state.lastSy,
            this.state.lastSz,
            true
        );

        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        Vector2d center2D = GizmoRayMath.projectToScreen(lightPos, camPos, this.state.capturedModelView, this.state.lastProjectionMatrix, width, height);
        Vector2d edge2D = null;

        if (center2D != null)
        {
            Vector3f camRight = cameraRightVector(camera);
            double viewRingWorldR = layout.ringRadius * GizmoConstants.VIEW_RING_SCALE * scale;
            Vector3d edgeWorld = new Vector3d(lightPos).fma(viewRingWorldR, new Vector3d(camRight.x, camRight.y, camRight.z));

            edge2D = GizmoRayMath.projectToScreen(edgeWorld, camPos, this.state.capturedModelView, this.state.lastProjectionMatrix, width, height);
        }

        Vector3f camDir = new Vector3f((float) (camPos.x - lightPos.x), (float) (camPos.y - lightPos.y), (float) (camPos.z - lightPos.z));

        if (camDir.lengthSquared() > 1.0E-8F)
        {
            camDir.normalize();
        }
        else
        {
            camDir.set(0F, 1F, 0F);
        }

        return GizmoRayMath.pickAxisHandle(
            rayStart,
            rayDir,
            lightPos,
            basis,
            scale,
            layout,
            settings,
            camDir,
            center2D,
            edge2D,
            mouseX,
            mouseY
        );
    }

    private Vector2d projectLightCenter(LightInstance light)
    {
        if (light == null)
        {
            return null;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        Vec3d camPosMc = client.gameRenderer.getCamera().getPos();

        return GizmoRayMath.projectToScreen(
            new Vector3d(light.x, light.y, light.z),
            new Vector3d(camPosMc.x, camPosMc.y, camPosMc.z),
            this.state.capturedModelView,
            this.state.lastProjectionMatrix,
            client.getWindow().getScaledWidth(),
            client.getWindow().getScaledHeight()
        );
    }

    private static Vector3f cameraForwardVector(Camera camera)
    {
        Vec3d dir = Vec3d.fromPolar(camera.getPitch(), camera.getYaw());

        return new Vector3f((float) dir.x, (float) dir.y, (float) dir.z).normalize();
    }

    private static Vector3f cameraRightVector(Camera camera)
    {
        float yawRad = (float) Math.toRadians(camera.getYaw());

        return new Vector3f((float) -Math.cos(yawRad), 0F, (float) -Math.sin(yawRad)).normalize();
    }

    private static Vector3f cameraUpVector(Camera camera)
    {
        float yawRad = (float) Math.toRadians(camera.getYaw());
        float pitchRad = (float) Math.toRadians(camera.getPitch());

        return new Vector3f(
            (float) (-Math.sin(pitchRad) * Math.sin(yawRad)),
            (float) Math.cos(pitchRad),
            (float) (Math.sin(pitchRad) * Math.cos(yawRad))
        ).normalize();
    }
}
