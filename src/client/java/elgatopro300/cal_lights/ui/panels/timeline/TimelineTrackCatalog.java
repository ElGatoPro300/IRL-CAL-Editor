package elgatopro300.cal_lights.ui.panels.timeline;

import elgatopro300.cal_lights.animation.LightInterpolation;
import elgatopro300.cal_lights.graphics.CLIcon;
import elgatopro300.cal_lights.graphics.CalLightsIcons;
import elgatopro300.cal_lights.ui.CALKeys;

/**
 * Icon, color, label, and scalar range metadata for animation tracks and easing curves.
 */
public final class TimelineTrackCatalog
{
    private TimelineTrackCatalog()
    {
    }

    public static CLIcon getInterpIcon(LightInterpolation interp)
    {
        if (interp == null)
        {
            return CalLightsIcons.INTERP_LINEAR;
        }

        return switch (interp)
        {
            case STEP -> CalLightsIcons.INTERP_STEP;
            case LINEAR -> CalLightsIcons.INTERP_LINEAR;
            case CONSTANT -> CalLightsIcons.INTERP_CONST;
            case SINE_IN -> CalLightsIcons.INTERP_SINE_IN;
            case SINE_OUT -> CalLightsIcons.INTERP_SINE_OUT;
            case SINE_INOUT -> CalLightsIcons.INTERP_SINE_INOUT;
            case CIRCLE_IN -> CalLightsIcons.INTERP_CIRCLE_IN;
            case CIRCLE_OUT -> CalLightsIcons.INTERP_CIRCLE_OUT;
            case CIRCLE_INOUT -> CalLightsIcons.INTERP_CIRCLE_INOUT;
            case QUAD_IN -> CalLightsIcons.INTERP_QUAD_IN;
            case QUAD_OUT -> CalLightsIcons.INTERP_QUAD_OUT;
            case QUAD_INOUT -> CalLightsIcons.INTERP_QUAD_INOUT;
            case CUBIC_IN -> CalLightsIcons.INTERP_CUBIC_IN;
            case CUBIC_OUT -> CalLightsIcons.INTERP_CUBIC_OUT;
            case CUBIC_INOUT -> CalLightsIcons.INTERP_CUBIC_INOUT;
            case QUART_IN -> CalLightsIcons.INTERP_QUART_IN;
            case QUART_OUT -> CalLightsIcons.INTERP_QUART_OUT;
            case QUART_INOUT -> CalLightsIcons.INTERP_QUART_INOUT;
            case QUINT_IN -> CalLightsIcons.INTERP_QUINT_IN;
            case QUINT_OUT -> CalLightsIcons.INTERP_QUINT_OUT;
            case QUINT_INOUT -> CalLightsIcons.INTERP_QUINT_INOUT;
            case EXP_IN -> CalLightsIcons.INTERP_EXP_IN;
            case EXP_OUT -> CalLightsIcons.INTERP_EXP_OUT;
            case EXP_INOUT -> CalLightsIcons.INTERP_EXP_INOUT;
            case BACK_IN -> CalLightsIcons.INTERP_BACK_IN;
            case BACK_OUT -> CalLightsIcons.INTERP_BACK_OUT;
            case BACK_INOUT -> CalLightsIcons.INTERP_BACK_INOUT;
            case ELASTIC_IN -> CalLightsIcons.INTERP_ELASTIC_IN;
            case ELASTIC_OUT -> CalLightsIcons.INTERP_ELASTIC_OUT;
            case ELASTIC_INOUT -> CalLightsIcons.INTERP_ELASTIC_INOUT;
            case BOUNCE_IN -> CalLightsIcons.INTERP_BOUNCE_IN;
            case BOUNCE_OUT -> CalLightsIcons.INTERP_BOUNCE_OUT;
            case BOUNCE_INOUT -> CalLightsIcons.INTERP_BOUNCE_INOUT;
        };
    }

    public static CLIcon getTrackIcon(String property)
    {
        if (property == null)
        {
            return CalLightsIcons.HELP;
        }

        return switch (property)
        {
            case "transform" -> CalLightsIcons.MOVE_TO;
            case "rotation" -> CalLightsIcons.ORBIT;
            case "color" -> CalLightsIcons.COLOR;
            case "intensity" -> CalLightsIcons.LIGHT;
            case "radius" -> CalLightsIcons.SPHERE;
            case "angle", "soft" -> CalLightsIcons.ARC;
            case "distance" -> CalLightsIcons.LINE;
            case "fogEnabled", "beamStrength", "vlDensity", "anisotropy", "shadowEnabled", "bulbSize",
                 "profVlIntensity", "profVlMaxDist", "profVlTipBoost", "profVlTipRadius",
                 "profOutStrength", "profOutFresnel", "profOutBack", "profOutFront", "profOutGlow" -> CalLightsIcons.FADING;
            default -> CalLightsIcons.HELP;
        };
    }

    public static String getPropertyLabel(String property)
    {
        if (property == null)
        {
            return "";
        }

        return switch (property)
        {
            case "transform" -> CALKeys.TRANSFORM.get();
            case "rotation" -> CALKeys.DIRECTION.get();
            case "color" -> CALKeys.COLOR.get();
            case "intensity" -> CALKeys.PROP_INTENSITY_LABEL.get();
            case "radius" -> CALKeys.PROP_RADIUS_LABEL.get();
            case "angle" -> CALKeys.PROP_OUTER_ANGLE_LABEL.get();
            case "soft" -> CALKeys.PROP_SOFT.get();
            case "distance" -> CALKeys.PROP_DISTANCE_LABEL.get();
            case "shadowEnabled" -> CALKeys.PANEL_SHADOW_ENABLED.get();
            case "bulbSize" -> CALKeys.PROP_SHADOW_SOFTNESS_LABEL.get();
            case "fogEnabled" -> CALKeys.PANEL_FOG_ENABLED.get();
            case "vlDensity" -> CALKeys.PROP_FOG_DENSITY_LABEL.get();
            case "beamStrength" -> CALKeys.PROP_FOG_DISPERSION_LABEL.get();
            case "anisotropy" -> CALKeys.PROP_FOG_ANISOTROPY_LABEL.get();
            case "profVlIntensity" -> CALKeys.VL_INTENSITY.get();
            case "profVlMaxDist" -> CALKeys.VL_MAX_DIST.get();
            case "profVlTipBoost" -> CALKeys.VL_TIP_BOOST.get();
            case "profVlTipRadius" -> CALKeys.VL_TIP_RADIUS.get();
            case "profOutStrength" -> CALKeys.OUTLINE_STRENGTH.get();
            case "profOutFresnel" -> CALKeys.OUTLINE_FRESNEL_POWER.get();
            case "profOutBack" -> CALKeys.OUTLINE_BACK.get();
            case "profOutFront" -> CALKeys.OUTLINE_FRONT_STRENGTH.get();
            case "profOutGlow" -> CALKeys.OUTLINE_GLOW_STRENGTH.get();
            default -> property;
        };
    }

    public static int getTrackColor(String property)
    {
        if (property == null)
        {
            return 0xFFFFFFFF;
        }

        if (property.startsWith("shadow"))
        {
            return 0xFF8888FF;
        }

        if (property.startsWith("fog"))
        {
            return 0xFFCCCCCC;
        }

        return switch (property)
        {
            case "transform" -> 0xFF42A5F5;
            case "rotation" -> 0xFFAB47BC;
            case "color" -> 0xFFFFCA28;
            case "intensity" -> 0xFFFF7043;
            default -> 0xFFE0E0E0;
        };
    }

    public static float[] getScalarBounds(String property)
    {
        return switch (property)
        {
            case "intensity" -> new float[] { 0F, 20F };
            case "radius" -> new float[] { 0.1F, 64F };
            case "angle" -> new float[] { 1F, 179F };
            case "soft" -> new float[] { 0F, 60F };
            case "distance" -> new float[] { 0.1F, 128F };
            case "bulbSize" -> new float[] { 0F, 2F };
            case "vlDensity" -> new float[] { 0.005F, 0.5F };
            case "beamStrength" -> new float[] { 0F, 5F };
            case "anisotropy" -> new float[] { -0.95F, 0.95F };
            case "profVlIntensity" -> new float[] { 0F, 5F };
            case "profVlMaxDist" -> new float[] { 1F, 256F };
            case "profVlTipBoost" -> new float[] { 0F, 4F };
            case "profVlTipRadius" -> new float[] { 0.01F, 4F };
            case "profOutStrength" -> new float[] { 0F, 3F };
            case "profOutFresnel" -> new float[] { 1F, 4F };
            case "profOutBack" -> new float[] { 0F, 2F };
            case "profOutFront" -> new float[] { 0F, 1.5F };
            case "profOutGlow" -> new float[] { 0F, 0.75F };
            default -> new float[] { -1000F, 1000F };
        };
    }
}
