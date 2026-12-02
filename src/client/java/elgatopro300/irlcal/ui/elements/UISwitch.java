package elgatopro300.irlcal.ui.elements;

import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.ui.IKey;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIElement;
import elgatopro300.irlcal.ui.UITheme;

import java.util.function.Consumer;

/**
 * Inspector property toggle switch styled after BBS CML 3.0 {@code UIToggle}.
 */
public class UISwitch extends UIElement
{
    private boolean value;
    private final Consumer<Boolean> onChange;
    private final IKey label;
    private float currentKnobX = -1F;
    private float hoverAnim = 0F;
    private int activeColor = UITheme.ACCENT_PRIMARY;

    public UISwitch(IKey label, boolean initial, Consumer<Boolean> onChange)
    {
        this.label = label;
        this.value = initial;
        this.onChange = onChange;
    }

    public UISwitch setColors(int active, int activeHover, int activeBorder)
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
    public void render(UIContext ctx)
    {
        boolean hover = this.isHit(ctx.mouseX, ctx.mouseY);

        this.hoverAnim = UITheme.animateStep(this.hoverAnim, hover ? 1F : 0F, 0.25F);
        this.currentKnobX = UITheme.animateStep(this.currentKnobX, this.value ? 1F : 0F, 0.25F);

        int tw = 20;
        int th = 12;
        int tx = this.x + 10;
        int ty = this.y + (this.h - th) / 2;

        UITheme.drawToggleControl(ctx, tx, ty, tw, th, this.currentKnobX, this.hoverAnim, this.activeColor);
        ctx.batcher.text(
            this.label.get(),
            tx + tw + 8,
            this.y + (this.h - 8) / 2,
            hover ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY
        );
    }

    @Override
    public boolean mouseClicked(int mx, int my, int btn)
    {
        if (btn == 0 && this.isHit(mx, my))
        {
            UndoManager.pushState();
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
