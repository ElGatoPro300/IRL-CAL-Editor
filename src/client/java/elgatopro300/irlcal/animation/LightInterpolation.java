package elgatopro300.irlcal.animation;

/**
 * Full BBS CML 3.0 interpolation modes for light animation keyframes (44 modes).
 * Existing enum names are preserved for backwards-compatible JSON deserialization.
 */
public enum LightInterpolation
{
    LINEAR,
    CONSTANT,
    STEP,
    SMOOTHSTEP,
    SMOOTHERSTEP,
    QUAD_IN,
    QUAD_OUT,
    QUAD_INOUT,
    CUBIC_IN,
    CUBIC_OUT,
    CUBIC_INOUT,
    QUART_IN,
    QUART_OUT,
    QUART_INOUT,
    QUINT_IN,
    QUINT_OUT,
    QUINT_INOUT,
    EXP_IN,
    EXP_OUT,
    EXP_INOUT,
    SINE_IN,
    SINE_OUT,
    SINE_INOUT,
    CIRCLE_IN,
    CIRCLE_OUT,
    CIRCLE_INOUT,
    BACK_IN,
    BACK_OUT,
    BACK_INOUT,
    ELASTIC_IN,
    ELASTIC_OUT,
    ELASTIC_INOUT,
    BOUNCE_IN,
    BOUNCE_OUT,
    BOUNCE_INOUT,
    CUBIC,
    HERMITE,
    BEZIER,
    BSPLINE,
    AKIMA,
    MAKIMA,
    TCB,
    MONOTONE,
    NURBS
}
