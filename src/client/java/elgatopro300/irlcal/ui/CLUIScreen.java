package elgatopro300.irlcal.ui;

import elgatopro300.irlcal.graphics.CLBatcher;
import elgatopro300.irlcal.platform.CalScreenBase;

/**
 * Version-independent base screen delegating native events through {@link CalScreenBase}.
 */
public class CLUIScreen extends CalScreenBase
{
    protected final CLUIElement root;
    private long tickCount = 0L;

    public CLUIScreen(CLUIElement root)
    {
        super();
        this.root = root;
    }

    public CLUIElement getRoot()
    {
        return this.root;
    }

    @Override
    protected void onScreenInit()
    {
        if (this.root != null)
        {
            this.root.resize(0, 0, this.width, this.height);
        }
    }

    @Override
    protected void onScreenResize(int width, int height)
    {
        if (this.root != null)
        {
            this.root.resize(0, 0, width, height);
        }
    }

    @Override
    protected void onScreenRender(Object ctx, int mouseX, int mouseY, float delta)
    {
        CLUIContext uiCtx = new CLUIContext();
        uiCtx.batcher = new CLBatcher(ctx);
        uiCtx.mouseX = mouseX;
        uiCtx.mouseY = mouseY;
        uiCtx.screenW = this.width;
        uiCtx.screenH = this.height;
        uiCtx.tick = this.tickCount;

        if (this.root != null)
        {
            this.root.render(uiCtx);
        }
    }

    @Override
    protected void onScreenTick()
    {
        this.tickCount++;
    }

    @Override
    protected boolean onScreenMouseClicked(double mouseX, double mouseY, int button)
    {
        return this.root != null && this.root.mouseClicked((int) mouseX, (int) mouseY, button);
    }

    @Override
    protected boolean onScreenMouseReleased(double mouseX, double mouseY, int button)
    {
        return this.root != null && this.root.mouseReleased((int) mouseX, (int) mouseY, button);
    }

    @Override
    protected boolean onScreenMouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY)
    {
        return this.root != null && this.root.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    protected boolean onScreenKeyPressed(int keyCode, int scanCode, int modifiers)
    {
        return this.root != null && this.root.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected boolean onScreenCharTyped(char chr, int modifiers)
    {
        return this.root != null && this.root.charTyped(chr, modifiers);
    }

    @Override
    protected boolean onScreenMouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
        return this.root != null && this.root.scroll((int) mouseX, (int) mouseY, verticalAmount);
    }
}
