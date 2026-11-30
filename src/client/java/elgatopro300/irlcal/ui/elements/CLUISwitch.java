package elgatopro300.irlcal.ui.elements;

import elgatopro300.irlcal.manager.CALUndoManager;
import elgatopro300.irlcal.ui.CALTheme;
import elgatopro300.irlcal.ui.CLUIContext;
import elgatopro300.irlcal.ui.CLUIElement;
import elgatopro300.irlcal.ui.IKey;

import java.util.function.Consumer;

/**
 * Inspector property toggle switch styled after BBS CML 3.0 {@code UIToggle}.
 */
public class CLUISwitch extends CLUIElement
{
    private boolean value;
    private final Consumer<Boolean> onChange;
    private final IKey label;
    private float currentKnobX = -1F;
    private float hoverAnim = 0F;
    private int activeColor = CALTheme.ACCENT_PRIMARY;

    public CLUISwitch(IKey label, boolean initial, Consumer<Boolean> onChange)
    {
        this.label = label;
        this.value = initial;
        this.onChange = onChange;
    }

    public CLUISwitch setColors(int active, int activeHover, int activeBorder)
    {
        this.activeColor = active;
        return this;
    }

    public void setValue(boolean val)
    {
        this.value = val;
    }

    public boolean getValue()
    {
        return this.value;
    }

    @Override
    public void render(CLUIContext ctx)
    {
        boolean hover = this.isHit(ctx.mouseX, ctx.mouseY);

        this.hoverAnim = CALTheme.animateStep(this.hoverAnim, hover ? 1F : 0F, 0.25F);
        this.currentKnobX = CALTheme.animateStep(this.currentKnobX, this.value ? 1F : 0F, 0.25F);

        int tw = 20;
        int th = 12;
        int tx = this.x + 10;
        int ty = this.y + (this.h - th) / 2;

        CALTheme.drawToggleControl(ctx, tx, ty, tw, th, this.currentKnobX, this.hoverAnim, this.activeColor);
        ctx.batcher.text(
            this.label.get(),
            tx + tw + 8,
            this.y + (this.h - 8) / 2,
            hover ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_PRIMARY
        );
    }

    @Override
    public boolean mouseClicked(int mx, int my, int btn)
    {
        if (btn == 0 && this.isHit(mx, my))
        {
            CALUndoManager.pushState();
            this.value = !this.value;

            if (this.onChange != null)
            {
                this.onChange.accept(this.value);
            }

            return true;
        }

        return false;
    }

    private boolean isHit(int mx, int my)
    {
        return mx >= this.x + 8 && mx < this.x + this.w - 8 && my >= this.y && my < this.y + this.h;
    }
}
