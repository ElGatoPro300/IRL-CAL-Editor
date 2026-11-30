package elgatopro300.irlcal.platform;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Screen lifecycle/input bridge for Minecraft 1.20.4 (4-arg mouseScrolled, 4-arg renderBackground). */
public abstract class CalScreenBase extends Screen
{
    protected CalScreenBase()
    {
        super(Text.empty());
        this.client = MinecraftClient.getInstance();
    }

    protected void onScreenInit() {}
    protected void onScreenDisplayed() {}
    protected void onScreenRemoved() {}
    protected void onScreenCloseRequest() { super.close(); }
    protected final void closeNativeScreen() { super.close(); }
    protected void onScreenResize(int width, int height) {}
    protected void onScreenRender(Object ctx, int mouseX, int mouseY, float delta) {}
    protected void onScreenTick() {}
    protected boolean onScreenMouseClicked(double mouseX, double mouseY, int button) { return false; }
    protected boolean onScreenMouseReleased(double mouseX, double mouseY, int button) { return false; }
    protected boolean onScreenMouseDragged(double mouseX, double mouseY, int button, double dx, double dy) { return false; }
    protected void onScreenMouseMoved(double mouseX, double mouseY) {}
    protected boolean onScreenMouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) { return false; }
    protected boolean onScreenKeyPressed(int keyCode, int scanCode, int modifiers) { return false; }
    protected boolean onScreenKeyReleased(int keyCode, int scanCode, int modifiers) { return false; }
    protected boolean onScreenCharTyped(char chr, int modifiers) { return false; }

    @Override
    protected void init()
    {
        super.init();
        this.onScreenInit();
    }

    @Override
    public void onDisplayed()
    {
        super.onDisplayed();
        this.onScreenDisplayed();
    }

    @Override
    public void removed()
    {
        this.onScreenRemoved();
        super.removed();
    }

    @Override
    public void close()
    {
        this.onScreenCloseRequest();
    }

    @Override
    public void resize(MinecraftClient client, int width, int height)
    {
        super.resize(client, width, height);
        this.onScreenResize(width, height);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta)
    {
        super.render(context, mouseX, mouseY, delta);
        this.onScreenRender(context, mouseX, mouseY, delta);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta)
    {}

    @Override
    public void tick()
    {
        super.tick();
        this.onScreenTick();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        return this.onScreenMouseClicked(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button)
    {
        return this.onScreenMouseReleased(mouseX, mouseY, button) || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY)
    {
        return this.onScreenMouseDragged(mouseX, mouseY, button, deltaX, deltaY) || super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY)
    {
        this.onScreenMouseMoved(mouseX, mouseY);
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
        return this.onScreenMouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)
            || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        return this.onScreenKeyPressed(keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers)
    {
        return this.onScreenKeyReleased(keyCode, scanCode, modifiers) || super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers)
    {
        return this.onScreenCharTyped(chr, modifiers) || super.charTyped(chr, modifiers);
    }

    @Override
    public boolean shouldPause()
    {
        return false;
    }
}
