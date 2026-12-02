package elgatopro300.irlcal.ui.elements;

import elgatopro300.irlcal.ui.CALTheme;
import elgatopro300.irlcal.ui.CLUIContext;
import elgatopro300.irlcal.ui.CLUIElement;

import java.util.function.Consumer;

/**
 * Compact settings toggle row styled after BBS CML 3.0 {@code UIToggle}.
 */
public class CLUIToggle extends CLUIElement
{
    private boolean value;
    private final Consumer<Boolean> onChange;
    private final String label;
    private float currentKnobX = -1F;
    private float hoverAnim = 0F;

    public CLUIToggle(String label, boolean initial, Consumer<Boolean> onChange)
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
    public void render(CLUIContext ctx)
    {
        boolean hover = this.isHovered(ctx.mouseX, ctx.mouseY);

        this.hoverAnim = CALTheme.animateStep(this.hoverAnim, hover ? 1F : 0F, 0.25F);
        this.currentKnobX = CALTheme.animateStep(this.currentKnobX, this.value ? 1F : 0F, 0.25F);

        int bg = hover ? CALTheme.surfaceRaised() : CALTheme.surfaceDark();
        int outline = CALTheme.interpolateColor(CALTheme.outlineControl(), CALTheme.outlineRaised(), this.hoverAnim);

        ctx.batcher.box(this.x, this.y, this.x + this.w, this.y + this.h, bg);
        ctx.batcher.outline(this.x, this.y, this.x + this.w, this.y + this.h, outline, 1);

        int trackW = 20;
        int trackH = 12;
        int trackX = this.x + this.w - trackW - 6;
        int trackY = this.y + (this.h - trackH) / 2;

        CALTheme.drawToggleControl(
            ctx,
            trackX,
            trackY,
            trackW,
            trackH,
            this.currentKnobX,
            this.hoverAnim,
            CALTheme.ACCENT_PRIMARY
        );
        ctx.batcher.text(this.label, this.x + 6, this.y + (this.h - 8) / 2, hover ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_PRIMARY);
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
