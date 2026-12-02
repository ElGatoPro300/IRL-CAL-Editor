package elgatopro300.irlcal.ui.elements;

import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.ui.IKey;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIElement;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.animation.Easing;
import elgatopro300.irlcal.ui.animation.UIAnimation;

import java.util.function.Consumer;

/**
 * Inspector property toggle switch animated via BBS CML 3.0 {@link UIAnimation}.
 */
public class UISwitch extends UIElement
{
    private boolean value;
    private final Consumer<Boolean> onChange;
    private final IKey label;
    private final UIAnimation slideAnim = new UIAnimation(120F, Easing.EASE_OUT_CUBIC);
    private final UIAnimation hoverAnim = new UIAnimation(120F, Easing.EASE_OUT_CUBIC);
    private int activeColor = UITheme.ACCENT_PRIMARY;

    public UISwitch(IKey label, boolean initial, Consumer<Boolean> onChange)
    {
        this.label = label;
        this.value = initial;
        this.onChange = onChange;
        this.slideAnim.set(initial ? 1F : 0F);
    }

    public UISwitch setColors(int active, int activeHover, int activeBorder)
    {
        this.activeColor = active;
        return this;
    }

    public void setValue(boolean val)
    {
        this.value = val;
        this.slideAnim.setForward(val);
    }

    public boolean getValue()
    {
        return this.value;
    }

    @Override
    public void render(UIContext ctx)
    {
        boolean hover = this.isHit(ctx.mouseX, ctx.mouseY);

        this.hoverAnim.setForward(hover);
        this.slideAnim.setForward(this.value);

        float hVal = this.hoverAnim.update();
        float sVal = this.slideAnim.update();
        int tw = 20;
        int th = 12;
        int tx = this.x + 10;
        int ty = this.y + (this.h - th) / 2;

        UITheme.drawToggleControl(ctx, tx, ty, tw, th, sVal, hVal, this.activeColor);
        ctx.batcher.text(
            this.label.get(),
            tx + tw + 8,
            this.y + (this.h - 8) / 2,
            UITheme.interpolateColor(UITheme.TEXT_PRIMARY, UITheme.TEXT_ACTIVE, hVal)
        );
    }

    @Override
    public boolean mouseClicked(int mx, int my, int btn)
    {
        if (btn == 0 && this.isHit(mx, my))
        {
            UndoManager.pushState();
            this.value = !this.value;
            this.slideAnim.setForward(this.value);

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
