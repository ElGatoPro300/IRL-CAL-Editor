package elgatopro300.irlcal.ui.elements;

import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIElement;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.animation.Easing;
import elgatopro300.irlcal.ui.animation.UIAnimation;

import java.util.function.Consumer;

/**
 * Compact settings toggle row animated via BBS CML 3.0 {@link UIAnimation}.
 */
public class UIToggle extends UIElement
{
    private boolean value;
    private final Consumer<Boolean> onChange;
    private final String label;
    private final UIAnimation slideAnim = new UIAnimation(120F, Easing.EASE_OUT_CUBIC);
    private final UIAnimation hoverAnim = new UIAnimation(120F, Easing.EASE_OUT_CUBIC);

    public UIToggle(String label, boolean initial, Consumer<Boolean> onChange)
    {
        this.label = label;
        this.value = initial;
        this.onChange = onChange;
        this.slideAnim.set(initial ? 1F : 0F);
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
        boolean hover = this.isHovered(ctx.mouseX, ctx.mouseY);

        this.hoverAnim.setForward(hover);
        this.slideAnim.setForward(this.value);

        float hVal = this.hoverAnim.update();
        float sVal = this.slideAnim.update();
        int bg = UITheme.interpolateColor(UITheme.surfaceDark(), UITheme.surfaceRaised(), hVal);
        int outline = UITheme.interpolateColor(UITheme.outlineControl(), UITheme.outlineRaised(), hVal);

        ctx.batcher.box(this.x, this.y, this.x + this.w, this.y + this.h, bg);
        ctx.batcher.outline(this.x, this.y, this.x + this.w, this.y + this.h, outline, 1);

        int trackW = 20;
        int trackH = 12;
        int trackX = this.x + this.w - trackW - 6;
        int trackY = this.y + (this.h - trackH) / 2;

        UITheme.drawToggleControl(ctx, trackX, trackY, trackW, trackH, sVal, hVal, UITheme.ACCENT_PRIMARY);
        ctx.batcher.text(
            this.label,
            this.x + 6,
            this.y + (this.h - 8) / 2,
            UITheme.interpolateColor(UITheme.TEXT_PRIMARY, UITheme.TEXT_ACTIVE, hVal)
        );
    }

    @Override
    public boolean mouseClicked(int mx, int my, int btn)
    {
        if (btn == 0 && this.isHovered(mx, my))
        {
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
}
