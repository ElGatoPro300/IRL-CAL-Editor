package elgatopro300.irlcal.ui.animation;

/**
 * Standard easing functions for UI animations and transitions (ported from BBS CML 3.0).
 */
@FunctionalInterface
public interface Easing
{
    public static final Easing LINEAR = (t) -> t;

    /** Smooth Hermite S-curve (3t^2 - 2t^3). Ideal for drawers, accordions, and sliding panels. */
    public static final Easing HERMITE = (t) -> t * t * (3F - 2F * t);

    public static final Easing EASE_IN_CUBIC = (t) -> t * t * t;

    /** Ease-out cubic (1 - (1-t)^3). Ideal for buttons, toggles, and popups. */
    public static final Easing EASE_OUT_CUBIC = (t) -> 1F - (1F - t) * (1F - t) * (1F - t);

    public static final Easing EASE_IN_OUT_CUBIC = (t) -> t < 0.5F
        ? 4F * t * t * t
        : 1F - (float) Math.pow(-2F * t + 2F, 3) / 2F;

    public static final Easing EASE_IN_QUAD = (t) -> t * t;

    public static final Easing EASE_OUT_QUAD = (t) -> 1F - (1F - t) * (1F - t);

    public static final Easing EASE_IN_OUT_QUAD = (t) -> t < 0.5F
        ? 2F * t * t
        : 1F - (float) Math.pow(-2F * t + 2F, 2) / 2F;

    public float ease(float t);
}
