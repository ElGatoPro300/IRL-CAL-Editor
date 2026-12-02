package elgatopro300.irlcal.ui.theme;

/**
 * Pure Domain color and surface derivation math modeled after BBS CML 3.0 {@code BBSSettings}.
 * Zero Minecraft, OpenGL, or UI toolkit dependencies.
 */
public final class CALThemePalette
{
    public static final int DEFAULT_PRIMARY = 0x0088FF;
    public static final int DEFAULT_SECONDARY = 0x00C8FF;

    public static final int NEUTRAL_DARKEST = 0xFF101217;
    public static final int NEUTRAL_RECESSED = 0xFF12151B;
    public static final int NEUTRAL_DARK = 0xFF151921;
    public static final int NEUTRAL_BASE = 0xFF181D26;
    public static final int NEUTRAL_RAISED = 0xFF1F2531;
    public static final int NEUTRAL_LIGHT = 0xFF262D3B;
    public static final int NEUTRAL_HOVER = 0xFF2E3647;
    public static final int NEUTRAL_OUTLINE = 0xFF2B3240;

    public static final int[] PRESET_PRIMARY = {
        0x0088FF,
        0x4073FF,
        0x2ECC71,
        0xFF4059,
        0xFFAA00,
        0x9B59B6
    };

    public static final int[] PRESET_SECONDARY = {
        0x00C8FF,
        0x7B61FF,
        0x00D2B8,
        0xFF7A59,
        0xFF6B00,
        0xE056FD
    };

    private CALThemePalette()
    {
    }

    public static int opaque(int rgb)
    {
        return 0xFF000000 | (rgb & 0x00FFFFFF);
    }

    public static int withAlpha(int color, float alpha)
    {
        int a = Math.max(0, Math.min(255, (int) (alpha * 255F)));

        return (a << 24) | (color & 0x00FFFFFF);
    }

    public static int mulRGB(int color, float factor)
    {
        int a = (color >>> 24) & 0xFF;
        int r = Math.max(0, Math.min(255, (int) (((color >> 16) & 0xFF) * factor)));
        int g = Math.max(0, Math.min(255, (int) (((color >> 8) & 0xFF) * factor)));
        int b = Math.max(0, Math.min(255, (int) ((color & 0xFF) * factor)));

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int interpolateColor(int c1, int c2, float t)
    {
        float clamped = Math.max(0F, Math.min(1F, t));
        int a1 = (c1 >>> 24) & 0xFF;
        int r1 = (c1 >> 16) & 0xFF;
        int g1 = (c1 >> 8) & 0xFF;
        int b1 = c1 & 0xFF;

        int a2 = (c2 >>> 24) & 0xFF;
        int r2 = (c2 >> 16) & 0xFF;
        int g2 = (c2 >> 8) & 0xFF;
        int b2 = c2 & 0xFF;

        int a = (int) (a1 + (a2 - a1) * clamped);
        int r = (int) (r1 + (r2 - r1) * clamped);
        int g = (int) (g1 + (g2 - g1) * clamped);
        int b = (int) (b1 + (b2 - b1) * clamped);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Derives a tinted slate surface tone when colored UI is enabled, blending the neutral
     * surface with a low-intensity wash of the primary accent color (BBS CML 3.0 style).
     */
    public static int surfaceTone(int neutral, int primaryRgb, boolean coloredUI, float tintStrength)
    {
        if (!coloredUI)
        {
            return opaque(neutral);
        }

        return interpolateColor(opaque(neutral), opaque(primaryRgb), tintStrength);
    }

    /**
     * Computes a crisp 1px border tone stepped slightly brighter than its parent surface.
     */
    public static int outlineFor(int surfaceColor)
    {
        int r = (surfaceColor >> 16) & 0xFF;
        int g = (surfaceColor >> 8) & 0xFF;
        int b = surfaceColor & 0xFF;
        int lum = (r * 3 + g * 6 + b) / 10;
        int step = lum < 128 ? 22 : -22;

        int nr = Math.max(0, Math.min(255, r + step));
        int ng = Math.max(0, Math.min(255, g + step));
        int nb = Math.max(0, Math.min(255, b + step));

        return 0xFF000000 | (nr << 16) | (ng << 8) | nb;
    }
}
