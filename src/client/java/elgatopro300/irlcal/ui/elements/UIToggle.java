package elgatopro300.irlcal.ui.elements;

import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIElement;
import elgatopro300.irlcal.ui.UITheme;

import java.util.function.Consumer;

/**
 * Compact settings toggle row styled after BBS CML 3.0 {@code UIToggle}.
 */
public class UIToggle extends UIElement
{
    private boolean value;
    private final Consumer<Boolean> onChange;
    private final String label;
    private float currentKnobX = -1F;
    private float hoverAnim = 0F;

    public UIToggle(String label, boolean initial, Consumer<Boolean> onChange)
    {
        this.label = label;
        this.value = initial;
        this.onChange = onChange;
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
        boolean hover = this.isHovered(ctx.mouseX, ctx.mouseY);

        this.hoverAnim = UITheme.animateStep(this.hoverAnim, hover ? 1F : 0F, 0.25F);
        this.currentKnobX = UITheme.animateStep(this.currentKnobX, this.value ? 1F : 0F, 0.25F);

        int bg = hover ? UITheme.surfaceRaised() : UITheme.surfaceDark();
        int outline = UITheme.interpolateColor(UITheme.outlineControl(), UITheme.outlineRaised(), this.hoverAnim);

        ctx.batcher.box(this.x, this.y, this.x + this.w, this.y + this.h, bg);
        ctx.batcher.outline(this.x, this.y, this.x + this.w, this.y + this.h, outline, 1);

        int trackW = 20;
        int trackH = 12;
        int trackX = this.x + this.w - trackW - 6;
        int trackY = this.y + (this.h - trackH) / 2;

        UITheme.drawToggleControl(
            ctx,
            trackX,
            trackY,
            trackW,
            trackH,
            this.currentKnobX,
            this.hoverAnim,
            UITheme.ACCENT_PRIMARY
        );
        ctx.batcher.text(this.label, this.x + 6, this.y + (this.h - 8) / 2, hover ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
    }

    @Override
    public boolean mouseClicked(int mx, int my, int btn)
    {
        if (btn == 0 && this.isHovered(mx, my))
        {
            this.value = !this.value;

            if (this.onChange != null)
            {
                this.onChange.accept(this.value);
            }

            return true;
        }

        return false;
    }
}
