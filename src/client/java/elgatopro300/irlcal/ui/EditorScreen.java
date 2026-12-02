package elgatopro300.irlcal.ui;

import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.elements.UITrackpad;
import elgatopro300.irlcal.ui.panels.UIEditorPanel;
import elgatopro300.irlcal.ui.state.EditorSessionState;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

/**
 * Full-screen editor host handling camera flight, input routing, and 3D gizmo overlay rendering.
 */
public class EditorScreen extends UIScreen
{
    private final EditorSessionState sessionState;

    private CalPlatform.EditorSessionBackup sessionBackup;
    private double lastMouseX;
    private double lastMouseY;

    public EditorScreen()
    {
        this(new EditorSessionState());
    }

    public EditorScreen(EditorSessionState sessionState)
    {
        super(new UIEditorPanel(sessionState));
        this.sessionState = sessionState;
    }

    @Override
    protected void onScreenDisplayed()
    {
        EditorSettings.INSTANCE.load();
        this.sessionBackup = CalPlatform.enterEditorSession(EditorSettings.INSTANCE.guiScale);
    }

    @Override
    protected void onScreenRemoved()
    {
        this.sessionState.clearPressedKeys();

        if (this.sessionBackup != null)
        {
            EditorSettings.INSTANCE.guiScale = CalPlatform.leaveEditorSession(this.sessionBackup);
            EditorSettings.INSTANCE.save();
            this.sessionBackup = null;
        }
    }

    @Override
    protected void onScreenCloseRequest()
    {
        if (this.root instanceof UIEditorPanel panel)
        {
            if (!panel.closing)
            {
                panel.closing = true;
                return;
            }
        }

        this.closeNativeScreen();
    }

    @Override
    protected boolean onScreenKeyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (LightGizmo.INSTANCE.isDragging() && LightGizmo.INSTANCE.onKeyPressed(keyCode, modifiers, this.lastMouseX, this.lastMouseY))
        {
            return true;
        }

        this.sessionState.addPressedKey(keyCode);

        if (super.onScreenKeyPressed(keyCode, scanCode, modifiers))
        {
            return true;
        }

        if (this.root instanceof UIEditorPanel panel
            && !panel.showSettingsPopup
            && !panel.showPatcherPopup
            && !panel.searchFocused
            && UITrackpad.activeEditingTrackpad == null
            && LightGizmo.INSTANCE.onKeyPressed(keyCode, modifiers, this.lastMouseX, this.lastMouseY))
        {
            return true;
        }

        return false;
    }

    @Override
    protected boolean onScreenCharTyped(char chr, int modifiers)
    {
        if (LightGizmo.INSTANCE.onCharTyped(chr))
        {
            return true;
        }

        return super.onScreenCharTyped(chr, modifiers);
    }

    @Override
    protected boolean onScreenKeyReleased(int keyCode, int scanCode, int modifiers)
    {
        this.sessionState.removePressedKey(keyCode);
        LightGizmo.INSTANCE.onKeyReleased(keyCode);
        return false;
    }

    @Override
    protected boolean onScreenMouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
        this.sessionState.lastScrollX = horizontalAmount;
        return super.onScreenMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    protected boolean onScreenMouseClicked(double mouseX, double mouseY, int button)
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

        if (super.onScreenMouseClicked(mouseX, mouseY, button))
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

        return false;
    }

    @Override
    protected boolean onScreenMouseReleased(double mouseX, double mouseY, int button)
    {
        if (super.onScreenMouseReleased(mouseX, mouseY, button))
        {
            return true;
        }

        return LightGizmo.INSTANCE.onMouseReleased(mouseX, mouseY, button);
    }

    @Override
    protected boolean onScreenMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY)
    {
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;

        if (super.onScreenMouseDragged(mouseX, mouseY, button, deltaX, deltaY))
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

        return false;
    }

    @Override
    protected void onScreenMouseMoved(double mouseX, double mouseY)
    {
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;
        LightGizmo.INSTANCE.updateHover(mouseX, mouseY);
    }

    @Override
    protected void onScreenTick()
    {
        super.onScreenTick();

        if (this.root instanceof UIEditorPanel panel && panel.closing && panel.isFullyClosed())
        {
            this.closeNativeScreen();
        }
    }

    @Override
    protected void onScreenRender(Object ctx, int mouseX, int mouseY, float delta)
    {
        LightGizmo.INSTANCE.updateHover(mouseX, mouseY);
        this.updateCameraFlight();

        /*
         * Draw the 3D gizmo/billboards directly via GlDraw in the GUI phase
         * (over the composited world, under the UI panels) so they survive Iris shader pipelines.
         */
        LightGizmo.INSTANCE.renderOverlay();

        super.onScreenRender(ctx, mouseX, mouseY, delta);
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

        if (this.root instanceof UIEditorPanel panel)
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

        if (this.sessionState.isKeyPressed(CalInputKeys.KEY_W)) move = move.add(fwd);
        if (this.sessionState.isKeyPressed(CalInputKeys.KEY_S)) move = move.subtract(fwd);
        if (this.sessionState.isKeyPressed(CalInputKeys.KEY_D)) move = move.add(rgt);
        if (this.sessionState.isKeyPressed(CalInputKeys.KEY_A)) move = move.subtract(rgt);
        if (this.sessionState.isKeyPressed(CalInputKeys.KEY_SPACE)) move = move.add(0D, 1D, 0D);
        if (this.sessionState.isKeyPressed(CalInputKeys.KEY_LEFT_SHIFT)) move = move.add(0D, -1D, 0D);

        if (move.lengthSquared() > 0D)
        {
            move = move.normalize();
            double speed = 0.15D * this.sessionState.getCameraSpeed() * CalPlatform.lastFrameDuration();

            if (this.sessionState.isKeyPressed(CalInputKeys.KEY_LEFT_CONTROL) || this.sessionState.isKeyPressed(CalInputKeys.KEY_RIGHT_CONTROL))
            {
                speed *= 3D;
            }

            if (this.sessionState.isKeyPressed(CalInputKeys.KEY_LEFT_ALT) || this.sessionState.isKeyPressed(CalInputKeys.KEY_RIGHT_ALT))
            {
                speed *= 0.25D;
            }

            Vec3d vel = move.multiply(speed);

            mc.player.setPosition(mc.player.getX() + vel.x, mc.player.getY() + vel.y, mc.player.getZ() + vel.z);
        }
    }
}
