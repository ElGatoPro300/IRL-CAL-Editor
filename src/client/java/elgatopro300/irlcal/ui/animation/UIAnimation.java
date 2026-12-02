package elgatopro300.irlcal.ui.animation;

import java.util.function.Consumer;

/**
 * Controller for framerate-independent UI transitions and tween animations
 * (ported from BBS CML 3.0).
 */
public class UIAnimation
{
    private float duration = UIAnimations.DURATION;
    private Easing easing = Easing.HERMITE;

    private float progress = 0F;
    private boolean forward = false;
    private long lastTime = 0L;

    private Consumer<Float> updateCallback;
    private Consumer<Boolean> finishCallback;

    public UIAnimation()
    {
    }

    public UIAnimation(float durationMs)
    {
        this.duration(durationMs);
    }

    public UIAnimation(float durationMs, Easing easing)
    {
        this.duration(durationMs);
        this.easing = easing == null ? Easing.LINEAR : easing;
    }

    public UIAnimation(float durationMs, Easing easing, float initialProgress)
    {
        this(durationMs, easing);
        this.set(initialProgress);
    }

    public UIAnimation duration(float durationMs)
    {
        this.duration = Math.max(1F, durationMs);
        return this;
    }

    public UIAnimation easing(Easing easing)
    {
        this.easing = easing == null ? Easing.LINEAR : easing;
        return this;
    }

    public UIAnimation onUpdate(Consumer<Float> callback)
    {
        this.updateCallback = callback;
        return this;
    }

    public UIAnimation onFinish(Consumer<Boolean> callback)
    {
        this.finishCallback = callback;
        return this;
    }

    public UIAnimation set(float value)
    {
        this.progress = Math.max(0F, Math.min(1F, value));
        this.forward = this.progress > 0F;
        this.lastTime = 0L;
        return this;
    }

    public void forward()
    {
        this.setForward(true);
    }

    public void backward()
    {
        this.setForward(false);
    }

    public void toggle()
    {
        this.setForward(!this.forward);
    }

    public void setForward(boolean forward)
    {
        if (this.forward != forward)
        {
            this.forward = forward;
            this.lastTime = System.nanoTime();
        }
    }

    public float update()
    {
        long now = System.nanoTime();
        float dt = this.lastTime == 0L ? 0F : Math.max(0F, (now - this.lastTime) / (this.duration * 1_000_000F));

        this.lastTime = now;

        boolean wasAnimating = this.forward ? this.progress < 1F : this.progress > 0F;

        if (!UIAnimations.isEnabled())
        {
            this.progress = this.forward ? 1F : 0F;
        }
        else if (this.forward)
        {
            if (this.progress < 1F)
            {
                this.progress = Math.min(1F, this.progress + dt);
            }
        }
        else
        {
            if (this.progress > 0F)
            {
                this.progress = Math.max(0F, this.progress - dt);
            }
        }

        float value = this.getValue();

        if (this.updateCallback != null && wasAnimating)
        {
            this.updateCallback.accept(value);
        }

        if (wasAnimating && this.isFinished() && this.finishCallback != null)
        {
            this.finishCallback.accept(this.forward);
        }

        return value;
    }

    public float getValue()
    {
        return this.easing.ease(this.getProgress());
    }

    public float getProgress()
    {
        return UIAnimations.isEnabled() ? this.progress : (this.forward ? 1F : 0F);
    }

    public boolean isForward()
    {
        return this.forward;
    }

    public boolean isAnimating()
    {
        return UIAnimations.isEnabled() && (this.forward ? this.progress < 1F : this.progress > 0F);
    }

    public boolean isFinished()
    {
        return !this.isAnimating();
    }

    public boolean isOpened()
    {
        return this.getProgress() >= 1F;
    }

    public boolean isClosed()
    {
        return this.getProgress() <= 0F;
    }
}
