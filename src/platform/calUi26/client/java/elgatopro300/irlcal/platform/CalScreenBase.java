package elgatopro300.irlcal.platform;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Screen lifecycle/input bridge for Minecraft 26.1 / 26.2 / 26.3.
 */
public abstract class CalScreenBase extends Screen
{
    protected CalScreenBase()
    {
        super(Component.empty());
    }

    protected void onScreenInit() {}
    protected void onScreenDisplayed() {}
    protected void onScreenRemoved() {}
    protected void onScreenCloseRequest() { super.onClose(); }
    protected final void closeNativeScreen() { super.onClose(); }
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
    public void added()
    {
        super.added();
        this.onScreenDisplayed();
    }

    @Override
    public void removed()
    {
        this.onScreenRemoved();
        super.removed();
    }

    @Override
    public void onClose()
    {
        this.onScreenCloseRequest();
    }

    @Override
    public void resize(int width, int height)
    {
        super.resize(width, height);
        this.onScreenResize(width, height);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        this.onScreenRender(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {}

    @Override
    public void tick()
    {
        super.tick();
        this.onScreenTick();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled)
    {
        return this.onScreenMouseClicked(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        return this.onScreenMouseReleased(event.x(), event.y(), event.button()) || super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy)
    {
        return this.onScreenMouseDragged(event.x(), event.y(), event.button(), dx, dy) || super.mouseDragged(event, dx, dy);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY)
    {
        this.onScreenMouseMoved(mouseX, mouseY);
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical)
    {
        return this.onScreenMouseScrolled(mouseX, mouseY, horizontal, vertical)
            || super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    @Override
    public boolean keyPressed(KeyEvent event)
    {
        return this.onScreenKeyPressed(event.key(), 0, event.modifiers()) || super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event)
    {
        return this.onScreenKeyReleased(event.key(), 0, event.modifiers()) || super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event)
    {
        return this.onScreenCharTyped((char) event.codepoint(), 0) || super.charTyped(event);
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }
}
