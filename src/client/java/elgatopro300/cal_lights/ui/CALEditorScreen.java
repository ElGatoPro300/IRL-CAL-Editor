package elgatopro300.cal_lights.ui;

import elgatopro300.cal_lights.gizmo.LightGizmo;
import elgatopro300.cal_lights.ui.elements.CLUITrackpad;
import elgatopro300.cal_lights.ui.panels.CALEditorPanel;
import elgatopro300.cal_lights.ui.state.EditorSessionState;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.Vec3d;

import org.lwjgl.glfw.GLFW;

/**
 * Full-screen editor host handling camera flight, input routing, and 3D gizmo overlay rendering.
 */
public class CALEditorScreen extends CLUIScreen
{
    private final EditorSessionState sessionState;

    private int lastGuiScale;
    private boolean originalNoClip;
    private boolean originalHudHidden;
    private Perspective originalPerspective;
    private double originalX;
    private double originalY;
    private double originalZ;
    private float originalYaw;
    private float originalPitch;
    private double lastMouseX;
    private double lastMouseY;

    public CALEditorScreen()
    {
        this(new EditorSessionState());
    }

    public CALEditorScreen(EditorSessionState sessionState)
    {
        super(new CALEditorPanel(sessionState));
        this.sessionState = sessionState;
    }

    @Override
    public void onDisplayed()
    {
        CalSettings.INSTANCE.load();
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player != null)
        {
            this.originalNoClip = mc.player.noClip;
            this.originalX = mc.player.getX();
            this.originalY = mc.player.getY();
            this.originalZ = mc.player.getZ();
            this.originalYaw = mc.player.getYaw();
            this.originalPitch = mc.player.getPitch();
        }

        this.originalPerspective = mc.options.getPerspective();
        mc.options.setPerspective(Perspective.FIRST_PERSON);
        this.originalHudHidden = mc.options.hudHidden;
        mc.options.hudHidden = true;
        this.lastGuiScale = mc.options.getGuiScale().getValue();
        mc.options.getGuiScale().setValue(CalSettings.INSTANCE.guiScale);
        mc.onResolutionChanged();
        super.onDisplayed();
    }

    @Override
    public void removed()
    {
        this.sessionState.clearPressedKeys();
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player != null)
        {
            mc.player.noClip = this.originalNoClip;
            mc.player.setYaw(this.originalYaw);
            mc.player.setPitch(this.originalPitch);
            mc.player.headYaw = this.originalYaw;
            mc.player.bodyYaw = this.originalYaw;
            mc.player.setPosition(this.originalX, this.originalY, this.originalZ);
            mc.player.setVelocity(0D, 0D, 0D);
        }

        mc.options.hudHidden = this.originalHudHidden;

        if (this.originalPerspective != null)
        {
            mc.options.setPerspective(this.originalPerspective);
        }

        CalSettings.INSTANCE.guiScale = mc.options.getGuiScale().getValue();
        CalSettings.INSTANCE.save();
        mc.options.getGuiScale().setValue(this.lastGuiScale);
        mc.onResolutionChanged();
        super.removed();
    }

    @Override
    public void close()
    {
        if (this.root instanceof CALEditorPanel panel)
        {
            if (!panel.closing)
            {
                panel.closing = true;
                return;
            }
        }

        super.close();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (LightGizmo.INSTANCE.isDragging() && LightGizmo.INSTANCE.onKeyPressed(keyCode, modifiers, this.lastMouseX, this.lastMouseY))
        {
            return true;
        }

        this.sessionState.addPressedKey(keyCode);

        if (super.keyPressed(keyCode, scanCode, modifiers))
        {
            return true;
        }

        if (this.root instanceof CALEditorPanel panel
            && !panel.showSettingsPopup
            && !panel.showPatcherPopup
            && !panel.searchFocused
            && CLUITrackpad.activeEditingTrackpad == null
            && LightGizmo.INSTANCE.onKeyPressed(keyCode, modifiers, this.lastMouseX, this.lastMouseY))
        {
            return true;
        }

        return false;
    }

    @Override
    public boolean charTyped(char chr, int modifiers)
    {
        if (LightGizmo.INSTANCE.onCharTyped(chr))
        {
            return true;
        }

        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers)
    {
        this.sessionState.removePressedKey(keyCode);
        LightGizmo.INSTANCE.onKeyReleased(keyCode);
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
        this.sessionState.lastScrollX = horizontalAmount;

        if (this.root != null && this.root.scroll((int) mouseX, (int) mouseY, verticalAmount))
        {
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;

        if (LightGizmo.INSTANCE.isDragging() && LightGizmo.INSTANCE.getState().modalGesture)
        {
            if (LightGizmo.INSTANCE.onMouseClicked(mouseX, mouseY, button))
            {
                return true;
            }
        }

        if (this.root != null && this.root.mouseClicked((int) mouseX, (int) mouseY, button))
        {
            return true;
        }

        if (this.isInsideViewport(mouseX, mouseY))
        {
            if (LightGizmo.INSTANCE.onMouseClicked(mouseX, mouseY, button))
            {
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button)
    {
        if (this.root != null && this.root.mouseReleased((int) mouseX, (int) mouseY, button))
        {
            return true;
        }

        if (LightGizmo.INSTANCE.onMouseReleased(mouseX, mouseY, button))
        {
            return true;
        }

        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY)
    {
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;

        if (this.root != null && this.root.mouseDragged(mouseX, mouseY, button, deltaX, deltaY))
        {
            return true;
        }

        if (LightGizmo.INSTANCE.onMouseDragged(mouseX, mouseY, button, deltaX, deltaY))
        {
            return true;
        }

        if (this.isInsideViewport(mouseX, mouseY) && (button == 0 || button == 1))
        {
            MinecraftClient mc = MinecraftClient.getInstance();

            if (mc.player != null)
            {
                mc.player.setYaw(mc.player.getYaw() + (float) deltaX * 0.15F);
                mc.player.setPitch(Math.max(-90F, Math.min(90F, mc.player.getPitch() + (float) deltaY * 0.15F)));
                return true;
            }
        }

        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY)
    {
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;
        LightGizmo.INSTANCE.updateHover(mouseX, mouseY);
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta)
    {
        LightGizmo.INSTANCE.updateHover(mouseX, mouseY);
        this.updateCameraFlight();

        /*
         * Draw the 3D gizmo/billboards in the GUI phase (over the composited
         * world, under the UI panels) so they survive Iris shader pipelines.
         */
        LightGizmo.INSTANCE.renderOverlay();

        super.render(context, mouseX, mouseY, delta);

        if (this.root instanceof CALEditorPanel panel && panel.closing && panel.isFullyClosed())
        {
            this.close();
        }
    }

    private boolean isInsideViewport(double mouseX, double mouseY)
    {
        int leftPanelW = this.sessionState.showLeftSidebar ? this.sessionState.leftSidebarW : 0;
        int rightPanelW = this.sessionState.showRightSidebar ? this.sessionState.rightSidebarW : 0;
        int topBarH = 40;

        return mouseX >= leftPanelW && mouseX <= this.width - rightPanelW && mouseY >= topBarH && mouseY <= this.height;
    }

    private void updateCameraFlight()
    {
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null)
        {
            return;
        }

        mc.player.setVelocity(0D, 0D, 0D);
        mc.player.noClip = true;

        boolean settingsOpen = false;
        boolean searchFocused = false;

        if (this.root instanceof CALEditorPanel panel)
        {
            settingsOpen = panel.showSettingsPopup;
            searchFocused = panel.searchFocused;
        }

        if (settingsOpen || searchFocused || LightGizmo.INSTANCE.isDragging())
        {
            return;
        }

        Vec3d move = Vec3d.ZERO;
        float yawRad = (float) Math.toRadians(mc.player.getYaw());
        Vec3d fwd = mc.player.getRotationVec(1F);
        Vec3d rgt = new Vec3d(-Math.cos(yawRad), 0D, -Math.sin(yawRad));

        if (this.sessionState.isKeyPressed(GLFW.GLFW_KEY_W)) move = move.add(fwd);
        if (this.sessionState.isKeyPressed(GLFW.GLFW_KEY_S)) move = move.subtract(fwd);
        if (this.sessionState.isKeyPressed(GLFW.GLFW_KEY_D)) move = move.add(rgt);
        if (this.sessionState.isKeyPressed(GLFW.GLFW_KEY_A)) move = move.subtract(rgt);
        if (this.sessionState.isKeyPressed(GLFW.GLFW_KEY_SPACE)) move = move.add(0D, 1D, 0D);
        if (this.sessionState.isKeyPressed(GLFW.GLFW_KEY_LEFT_SHIFT)) move = move.add(0D, -1D, 0D);

        if (move.lengthSquared() > 0D)
        {
            move = move.normalize();
            double speed = 0.15D * this.sessionState.getCameraSpeed() * mc.getRenderTickCounter().getLastFrameDuration();

            if (this.sessionState.isKeyPressed(GLFW.GLFW_KEY_LEFT_CONTROL) || this.sessionState.isKeyPressed(GLFW.GLFW_KEY_RIGHT_CONTROL))
            {
                speed *= 3D;
            }

            if (this.sessionState.isKeyPressed(GLFW.GLFW_KEY_LEFT_ALT) || this.sessionState.isKeyPressed(GLFW.GLFW_KEY_RIGHT_ALT))
            {
                speed *= 0.25D;
            }

            Vec3d vel = move.multiply(speed);

            mc.player.setPosition(mc.player.getX() + vel.x, mc.player.getY() + vel.y, mc.player.getZ() + vel.z);
        }
    }
}
