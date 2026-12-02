package elgatopro300.irlcal.ui.animation;

/**
 * Retargetable scalar transition; starts each new move at the currently drawn value
 * (ported from BBS CML 3.0).
 */
public final class UIAnimatedValue
{
    private final UIAnimation animation;
    private boolean initialized;
    private float from;
    private float target;
    private float current;

    public UIAnimatedValue()
    {
        this(UIAnimations.DURATION, Easing.EASE_OUT_CUBIC);
    }

    public UIAnimatedValue(float durationMs, Easing easing)
    {
        this.animation = new UIAnimation(durationMs, easing);
    }

    public void snap(float value)
    {
        this.initialized = true;
        this.from = value;
        this.target = value;
        this.current = value;
        this.animation.set(1F);
    }

    public float update(float target)
    {
        if (!this.initialized || !UIAnimations.isEnabled())
        {
            this.snap(target);
            return target;
        }

        if (Math.abs(target - this.target) > 0.001F)
        {
            this.from = this.current;
            this.target = target;
            this.animation.set(0F).forward();
        }

        if (this.current != this.target)
        {
            this.current = this.from + (this.target - this.from) * this.animation.update();
        }

        return this.current;
    }

    public float getCurrent()
    {
        return this.current;
    }
}
