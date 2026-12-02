package elgatopro300.irlcal.ui.panels.timeline;

import elgatopro300.irlcal.animation.LightInterpolation;
import elgatopro300.irlcal.graphics.Icon;
import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.ui.UIKeys;

/**
 * Icon, color, label, and scalar range metadata for animation tracks and easing curves.
 */
public final class TimelineTrackCatalog
{
    private TimelineTrackCatalog()
    {
    }

    public static Icon getInterpIcon(LightInterpolation interp)
    {
        if (interp == null)
        {
            return Icons.INTERP_LINEAR;
        }

        return switch (interp)
        {
            case STEP -> Icons.INTERP_STEP;
            case LINEAR -> Icons.INTERP_LINEAR;
            case CONSTANT -> Icons.INTERP_CONST;
            case SINE_IN -> Icons.INTERP_SINE_IN;
            case SINE_OUT -> Icons.INTERP_SINE_OUT;
            case SINE_INOUT -> Icons.INTERP_SINE_INOUT;
            case CIRCLE_IN -> Icons.INTERP_CIRCLE_IN;
            case CIRCLE_OUT -> Icons.INTERP_CIRCLE_OUT;
            case CIRCLE_INOUT -> Icons.INTERP_CIRCLE_INOUT;
            case QUAD_IN -> Icons.INTERP_QUAD_IN;
            case QUAD_OUT -> Icons.INTERP_QUAD_OUT;
            case QUAD_INOUT -> Icons.INTERP_QUAD_INOUT;
            case CUBIC_IN -> Icons.INTERP_CUBIC_IN;
            case CUBIC_OUT -> Icons.INTERP_CUBIC_OUT;
            case CUBIC_INOUT -> Icons.INTERP_CUBIC_INOUT;
            case QUART_IN -> Icons.INTERP_QUART_IN;
            case QUART_OUT -> Icons.INTERP_QUART_OUT;
            case QUART_INOUT -> Icons.INTERP_QUART_INOUT;
            case QUINT_IN -> Icons.INTERP_QUINT_IN;
            case QUINT_OUT -> Icons.INTERP_QUINT_OUT;
            case QUINT_INOUT -> Icons.INTERP_QUINT_INOUT;
            case EXP_IN -> Icons.INTERP_EXP_IN;
            case EXP_OUT -> Icons.INTERP_EXP_OUT;
            case EXP_INOUT -> Icons.INTERP_EXP_INOUT;
            case BACK_IN -> Icons.INTERP_BACK_IN;
            case BACK_OUT -> Icons.INTERP_BACK_OUT;
            case BACK_INOUT -> Icons.INTERP_BACK_INOUT;
            case ELASTIC_IN -> Icons.INTERP_ELASTIC_IN;
            case ELASTIC_OUT -> Icons.INTERP_ELASTIC_OUT;
            case ELASTIC_INOUT -> Icons.INTERP_ELASTIC_INOUT;
            case BOUNCE_IN -> Icons.INTERP_BOUNCE_IN;
            case BOUNCE_OUT -> Icons.INTERP_BOUNCE_OUT;
            case BOUNCE_INOUT -> Icons.INTERP_BOUNCE_INOUT;
        };
    }

    public static Icon getTrackIcon(String property)
    {
        if (property == null)
        {
            return Icons.HELP;
        }

        return switch (property)
        {
            case "transform" -> Icons.MOVE_TO;
            case "rotation" -> Icons.ORBIT;
            case "color" -> Icons.COLOR;
            case "intensity" -> Icons.LIGHT;
            case "radius" -> Icons.SPHERE;
            case "angle", "soft" -> Icons.ARC;
            case "distance" -> Icons.LINE;
            case "fogEnabled", "beamStrength", "vlDensity", "anisotropy", "shadowEnabled", "bulbSize",
                 "profVlIntensity", "profVlMaxDist", "profVlTipBoost", "profVlTipRadius",
                 "profOutStrength", "profOutFresnel", "profOutBack", "profOutFront", "profOutGlow" -> Icons.FADING;
            default -> Icons.HELP;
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
            case "transform" -> UIKeys.TRANSFORM.get();
            case "rotation" -> UIKeys.DIRECTION.get();
            case "color" -> UIKeys.COLOR.get();
            case "intensity" -> UIKeys.PROP_INTENSITY_LABEL.get();
            case "radius" -> UIKeys.PROP_RADIUS_LABEL.get();
            case "angle" -> UIKeys.PROP_OUTER_ANGLE_LABEL.get();
            case "soft" -> UIKeys.PROP_SOFT.get();
            case "distance" -> UIKeys.PROP_DISTANCE_LABEL.get();
            case "shadowEnabled" -> UIKeys.PANEL_SHADOW_ENABLED.get();
            case "bulbSize" -> UIKeys.PROP_SHADOW_SOFTNESS_LABEL.get();
            case "fogEnabled" -> UIKeys.PANEL_FOG_ENABLED.get();
            case "vlDensity" -> UIKeys.PROP_FOG_DENSITY_LABEL.get();
            case "beamStrength" -> UIKeys.PROP_FOG_DISPERSION_LABEL.get();
            case "anisotropy" -> UIKeys.PROP_FOG_ANISOTROPY_LABEL.get();
            case "profVlIntensity" -> UIKeys.VL_INTENSITY.get();
            case "profVlMaxDist" -> UIKeys.VL_MAX_DIST.get();
            case "profVlTipBoost" -> UIKeys.VL_TIP_BOOST.get();
            case "profVlTipRadius" -> UIKeys.VL_TIP_RADIUS.get();
            case "profOutStrength" -> UIKeys.OUTLINE_STRENGTH.get();
            case "profOutFresnel" -> UIKeys.OUTLINE_FRESNEL_POWER.get();
            case "profOutBack" -> UIKeys.OUTLINE_BACK.get();
            case "profOutFront" -> UIKeys.OUTLINE_FRONT_STRENGTH.get();
            case "profOutGlow" -> UIKeys.OUTLINE_GLOW_STRENGTH.get();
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
