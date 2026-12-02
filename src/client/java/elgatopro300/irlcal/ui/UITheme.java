package elgatopro300.irlcal.ui;

import elgatopro300.irlcal.graphics.Icon;
import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.theme.AuroraSurfacePainter;
import elgatopro300.irlcal.ui.theme.UIThemePalette;

import java.util.Locale;

/**
 * Centralized BBS CML 3.0 slate &amp; Aurora glass surface palette and shared UI primitive renderers.
 * Supports dynamic primary/secondary accents, colored UI tinting, and Surface Blur from {@link EditorSettings}.
 */
public final class UITheme
{
    private static final AuroraSurfacePainter AURORA = new AuroraSurfacePainter();

    public static final int CONTROL_BAR = 0xFF101217;
    public static final int SURFACE_RECESSED = 0xFF12151B;
    public static final int SURFACE_DARK = 0xFF151921;
    public static final int SURFACE_BASE = 0xFF181D26;
    public static final int SURFACE_RAISED = 0xFF1F2531;
    public static final int SURFACE_LIGHT = 0xFF262D3B;
    public static final int SURFACE_HOVER = 0xFF2E3647;

    public static final int ACCENT_PRIMARY = 0xFF0088FF;
    public static final int ACCENT_BLUE = 0xFF4073FF;
    public static final int ACCENT_GREEN = 0xFF59D940;
    public static final int ACCENT_RED = 0xFFFF4059;
    public static final int ACCENT_AMBER = 0xFFFFAA00;

    public static final int OUTLINE_SUBTLE = 0x1AFFFFFF;
    public static final int OUTLINE_CONTROL = 0xFF2B3240;
    public static final int OUTLINE_RAISED = 0xFF384254;

    public static final int TEXT_PRIMARY = 0xFFEAECEF;
    public static final int TEXT_SECONDARY = 0xFFB0B7C3;
    public static final int TEXT_MUTED = 0xFF727B8A;
    public static final int TEXT_ACTIVE = 0xFFFFFFFF;

    public static final int AXIS_X = 0xFFE53935;
    public static final int AXIS_Y = 0xFF43A047;
    public static final int AXIS_Z = 0xFF1E88E5;

    private UITheme()
    {
    }

    public static boolean isSurfaceBlur()
    {
        return EditorSettings.INSTANCE.surfaceBlur;
    }

    public static int glassOutline()
    {
        return 0x2CFFFFFF;
    }

    public static int primaryColor()
    {
        return UIThemePalette.opaque(EditorSettings.INSTANCE.primaryColor);
    }

    public static int secondaryColor()
    {
        return UIThemePalette.opaque(EditorSettings.INSTANCE.secondaryColor);
    }

    public static int surfaceDarkest()
    {
        return UIThemePalette.surfaceTone(UIThemePalette.NEUTRAL_DARKEST, EditorSettings.INSTANCE.primaryColor, EditorSettings.INSTANCE.coloredUI, 0.04F);
    }

    public static int surfaceRecessed()
    {
        return UIThemePalette.surfaceTone(UIThemePalette.NEUTRAL_RECESSED, EditorSettings.INSTANCE.primaryColor, EditorSettings.INSTANCE.coloredUI, 0.05F);
    }

    public static int surfaceDark()
    {
        return UIThemePalette.surfaceTone(UIThemePalette.NEUTRAL_DARK, EditorSettings.INSTANCE.primaryColor, EditorSettings.INSTANCE.coloredUI, 0.07F);
    }

    public static int surfaceBase()
    {
        return UIThemePalette.surfaceTone(UIThemePalette.NEUTRAL_BASE, EditorSettings.INSTANCE.primaryColor, EditorSettings.INSTANCE.coloredUI, 0.08F);
    }

    public static int surfaceRaised()
    {
        return UIThemePalette.surfaceTone(UIThemePalette.NEUTRAL_RAISED, EditorSettings.INSTANCE.primaryColor, EditorSettings.INSTANCE.coloredUI, 0.10F);
    }

    public static int surfaceLight()
    {
        return UIThemePalette.surfaceTone(UIThemePalette.NEUTRAL_LIGHT, EditorSettings.INSTANCE.primaryColor, EditorSettings.INSTANCE.coloredUI, 0.12F);
    }

    public static int surfaceHover()
    {
        return UIThemePalette.surfaceTone(UIThemePalette.NEUTRAL_HOVER, EditorSettings.INSTANCE.primaryColor, EditorSettings.INSTANCE.coloredUI, 0.14F);
    }

    public static int outlineFor(int surfaceColor)
    {
        return UIThemePalette.outlineFor(surfaceColor);
    }

    public static int outlineControl()
    {
        return outlineFor(surfaceRaised());
    }

    public static int outlineRaised()
    {
        return outlineFor(surfaceLight());
    }

    public static int interpolateColor(int c1, int c2, float t)
    {
        return UIThemePalette.interpolateColor(c1, c2, t);
    }

    public static int withAlpha(int color, float alpha)
    {
        return UIThemePalette.withAlpha(color, alpha);
    }

    public static float animateStep(float current, float target, float speed)
    {
        if (current < 0F || EditorSettings.INSTANCE.simplifyAnimations)
        {
            return target;
        }

        return current + (target - current) * speed;
    }

    public static void drawDividerH(UIContext ctx, int x, int y, int w)
    {
        ctx.batcher.box(x, y, x + w, y + 1, OUTLINE_SUBTLE);
    }

    public static void drawDividerV(UIContext ctx, int x, int y, int h)
    {
        ctx.batcher.box(x, y, x + 1, y + h, OUTLINE_SUBTLE);
    }

    /**
     * Soft multi-layered drop shadow for floating popups, dropdowns, and tooltips.
     */
    public static void drawDropShadow(UIContext ctx, int x, int y, int w, int h, int radius)
    {
        int layers = Math.max(1, Math.min(4, radius));

        for (int i = layers; i >= 1; i--)
        {
            float alpha = 0.16F * (1F - (float) (i - 1) / (float) (layers + 1));
            int col = withAlpha(0x000000, alpha);

            ctx.batcher.box(x - i + 2, y - i + 2, x + w + i + 2, y + h + i + 2, col);
        }
    }

    /**
     * Renders a top-level panel/window surface: Aurora frosted glass when Surface Blur is ON,
     * or solid slate surface when OFF (matching BBS CML 3.0 {@code UISettingsOverlayPanel}).
     */
    public static void drawSurfacePanel(UIContext ctx, int x, int y, int w, int h)
    {
        if (isSurfaceBlur())
        {
            AURORA.render(ctx, x, y, w, h);
        }
        else
        {
            ctx.batcher.box(x, y, x + w, y + h, surfaceBase());
            ctx.batcher.outline(x, y, x + w, y + h, outlineFor(surfaceBase()), 1);
        }
    }

    /**
     * Renders a recessed inner pane inside a window (e.g. Settings sidebar or options pane).
     */
    public static void drawSurfacePane(UIContext ctx, int x, int y, int w, int h)
    {
        if (isSurfaceBlur())
        {
            ctx.batcher.box(x, y, x + w, y + h, 0x26000000);
            ctx.batcher.outline(x, y, x + w, y + h, glassOutline(), 1);
        }
        else
        {
            int pane = surfaceRecessed();

            ctx.batcher.box(x, y, x + w, y + h, pane);
            ctx.batcher.outline(x, y, x + w, y + h, outlineFor(pane), 1);
        }
    }

    /**
     * BBS CML 3.0 collapsible settings card header with left accent stripe, horizontal wash,
     * option count, and expand/collapse chevron.
     */
    public static void drawCardHeader(
        UIContext ctx,
        int x,
        int y,
        int w,
        int h,
        String title,
        int count,
        boolean expanded,
        int accent,
        boolean hover
    )
    {
        int washColor = (accent == 0 || accent == ACCENT_PRIMARY) ? primaryColor() : UIThemePalette.opaque(accent);
        int bg = isSurfaceBlur() ? (hover ? 0x3A000000 : 0x28000000) : (hover ? surfaceRaised() : surfaceDark());
        float leftA = expanded ? (hover ? 0.28F : 0.20F) : (hover ? 0.18F : 0.10F);
        float rightA = hover ? 0.08F : 0.03F;

        ctx.batcher.box(x, y, x + w, y + h, bg);
        ctx.batcher.gradientH(x, y, x + w, y + h, withAlpha(washColor, leftA), withAlpha(washColor, rightA));
        ctx.batcher.box(x, y, x + 2, y + h, washColor);
        ctx.batcher.outline(x, y, x + w, y + h, isSurfaceBlur() ? glassOutline() : outlineControl(), 1);
        ctx.batcher.text(title, x + 8, y + (h - 8) / 2, hover ? TEXT_ACTIVE : TEXT_PRIMARY);

        Icon chevron = expanded ? Icons.VERTICAL_ARROW : Icons.HORIZONTAL_ARROW;
        int rightX = x + w - 18;

        if (chevron != null)
        {
            ctx.batcher.icon(chevron, rightX, y + (h - chevron.h) / 2, hover ? TEXT_ACTIVE : TEXT_SECONDARY);
        }

        if (count > 0)
        {
            String countStr = String.valueOf(count);
            int cw = CalPlatform.textWidth(countStr);

            ctx.batcher.text(countStr, rightX - cw - 6, y + (h - 8) / 2, TEXT_MUTED);
        }
    }

    /**
     * BBS CML 3.0 hex color button (e.g. {@code #0088ff} / {@code #7209b7}) with auto-contrasting text.
     */
    public static void drawHexColorButton(UIContext ctx, int x, int y, int w, int h, int rgb, boolean hover)
    {
        int col = UIThemePalette.opaque(rgb);
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        int lum = (r * 3 + g * 6 + b) / 10;
        int textCol = lum > 155 ? 0xFF101318 : 0xFFFFFFFF;
        String hex = String.format(Locale.ROOT, "#%06x", rgb & 0x00FFFFFF);
        int textW = CalPlatform.textWidth(hex);

        ctx.batcher.box(x, y, x + w, y + h, col);
        ctx.batcher.outline(x, y, x + w, y + h, hover ? TEXT_ACTIVE : (isSurfaceBlur() ? glassOutline() : outlineRaised()), 1);
        ctx.batcher.text(hex, x + (w - textW) / 2, y + (h - 8) / 2, textCol);
    }

    /**
     * BBS CML 3.0 horizontal slider with primary-to-secondary gradient fill and crisp white knob.
     */
    public static void drawGradientSlider(UIContext ctx, int x, int y, int w, int h, float t, boolean hover)
    {
        float clamped = Math.max(0F, Math.min(1F, t));
        int trackY = y + h / 2 - 2;
        int fillW = (int) (w * clamped);
        int trackBg = isSurfaceBlur() ? 0x42000000 : surfaceRecessed();

        ctx.batcher.box(x, trackY, x + w, trackY + 4, trackBg);

        if (fillW > 0)
        {
            ctx.batcher.gradientH(x, trackY, x + fillW, trackY + 4, primaryColor(), secondaryColor());
        }

        ctx.batcher.outline(x, trackY, x + w, trackY + 4, isSurfaceBlur() ? glassOutline() : outlineControl(), 1);

        int knobX = x + fillW;

        ctx.batcher.box(knobX - 3, y + 2, knobX + 4, y + h - 2, TEXT_ACTIVE);
        ctx.batcher.outline(knobX - 3, y + 2, knobX + 4, y + h - 2, hover ? primaryColor() : outlineControl(), 1);
    }

    /**
     * Recessed input box styled after BBS CML 3.0 {@code UISurfaceControl.renderInput}.
     */
    public static void drawInputBox(
        UIContext ctx,
        int x,
        int y,
        int w,
        int h,
        boolean focused,
        boolean hover
    )
    {
        int surface = isSurfaceBlur() ? 0x36000000 : surfaceRecessed();
        int baseOutline = isSurfaceBlur() ? glassOutline() : outlineFor(surface);
        int border = focused
            ? primaryColor()
            : (hover ? interpolateColor(baseOutline, primaryColor(), 0.45F) : baseOutline);

        ctx.batcher.box(x, y, x + w, y + h, surface);
        ctx.batcher.outline(x, y, x + w, y + h, border, 1);
    }

    /**
     * Elevated context/dropdown menu container with drop shadow and Aurora glass / crisp border.
     */
    public static void drawContextMenuPanel(UIContext ctx, int x, int y, int w, int h)
    {
        drawDropShadow(ctx, x, y, w, h, 3);

        if (isSurfaceBlur())
        {
            AURORA.render(ctx, x, y, w, h);
        }
        else
        {
            ctx.batcher.box(x, y, x + w, y + h, surfaceDark());
            ctx.batcher.outline(x, y, x + w, y + h, outlineRaised(), 1);
        }
    }

    public static void drawSurfaceButton(
        UIContext ctx,
        int x,
        int y,
        int w,
        int h,
        int accent,
        boolean active,
        boolean hover
    )
    {
        int leftAccent = accent == 0 || accent == ACCENT_PRIMARY ? primaryColor() : UIThemePalette.opaque(accent);
        int rightAccent = accent == 0 || accent == ACCENT_PRIMARY ? secondaryColor() : leftAccent;
        int baseBg = isSurfaceBlur()
            ? (active ? 0x4C000000 : (hover ? 0x42000000 : 0x34000000))
            : (active ? surfaceLight() : (hover ? surfaceLight() : surfaceRaised()));
        float leftA = active ? 0.40F : (hover ? 0.28F : 0.12F);
        float rightA = active ? 0.24F : (hover ? 0.16F : 0.06F);
        int baseOutline = isSurfaceBlur() ? glassOutline() : outlineFor(baseBg);
        int border = active
            ? interpolateColor(baseOutline, leftAccent, 0.85F)
            : interpolateColor(baseOutline, leftAccent, hover ? 0.60F : 0.18F);

        ctx.batcher.box(x, y, x + w, y + h, baseBg);
        ctx.batcher.gradientH(x, y, x + w, y + h, withAlpha(leftAccent, leftA), withAlpha(rightAccent, rightA));
        ctx.batcher.outline(x, y, x + w, y + h, border, 1);
    }

    public static void drawIconButton(
        UIContext ctx,
        int x,
        int y,
        int w,
        int h,
        Icon icon,
        int iconColor,
        boolean active,
        boolean hover
    )
    {
        int primary = primaryColor();
        int secondary = secondaryColor();

        if (active)
        {
            ctx.batcher.gradientH(
                x,
                y,
                x + w,
                y + h,
                withAlpha(primary, hover ? 0.46F : 0.34F),
                withAlpha(secondary, hover ? 0.28F : 0.18F)
            );
            ctx.batcher.outline(x, y, x + w, y + h, interpolateColor(outlineControl(), primary, 0.65F), 1);
        }
        else if (hover)
        {
            ctx.batcher.box(x, y, x + w, y + h, surfaceLight());
            ctx.batcher.outline(x, y, x + w, y + h, outlineRaised(), 1);
        }

        if (icon != null)
        {
            int ix = x + (w - icon.w) / 2;
            int iy = y + (h - icon.h) / 2;

            ctx.batcher.icon(icon, ix, iy, iconColor);
        }
    }

    /**
     * BBS CML 3.0 folder-style dock tab header inside a dark tab strip.
     */
    public static void drawTabHeader(
        UIContext ctx,
        int x,
        int y,
        int w,
        int h,
        Icon icon,
        String title,
        boolean active
    )
    {
        ctx.batcher.box(x, y, x + w, y + h, surfaceDarkest());
        drawDividerH(ctx, x, y + h - 1, w);

        int titleW = CalPlatform.textWidth(title);
        int tabW = Math.min(w, Math.max(68, titleW + (icon != null ? 30 : 18)));

        drawDockTab(ctx, x, y, tabW, h, icon, title, active, false);
    }

    public static void drawDockTab(
        UIContext ctx,
        int x,
        int y,
        int w,
        int h,
        Icon icon,
        String title,
        boolean active,
        boolean hover
    )
    {
        int bg = active ? surfaceBase() : (hover ? surfaceRaised() : surfaceDark());

        ctx.batcher.box(x, y + 1, x + w, y + h, bg);

        if (active)
        {
            ctx.batcher.gradientH(
                x,
                y + 1,
                x + w,
                y + h,
                withAlpha(primaryColor(), 0.14F),
                withAlpha(secondaryColor(), 0.04F)
            );
            ctx.batcher.box(x, y, x + w, y + 1, outlineRaised());
            ctx.batcher.box(x, y, x + 1, y + h, outlineControl());
            ctx.batcher.box(x + w - 1, y, x + w, y + h, outlineControl());
            ctx.batcher.box(x, y + h - 2, x + w, y + h, primaryColor());
        }
        else
        {
            ctx.batcher.box(x + w - 1, y + 3, x + w, y + h - 3, OUTLINE_SUBTLE);
        }

        int textX = x + 7;

        if (icon != null)
        {
            int tint = active ? TEXT_ACTIVE : (hover ? TEXT_PRIMARY : TEXT_SECONDARY);

            ctx.batcher.icon(icon, x + 5, y + (h - icon.h) / 2, tint);
            textX = x + 23;
        }

        int maxTextW = Math.max(8, (x + w - 5) - textX);
        String clipped = trimToWidth(title, maxTextW);

        ctx.batcher.text(clipped, textX, y + (h - 8) / 2, active ? TEXT_ACTIVE : (hover ? TEXT_PRIMARY : TEXT_SECONDARY));
    }

    public static String trimToWidth(String text, int maxWidth)
    {
        if (text == null || text.isEmpty() || CalPlatform.textWidth(text) <= maxWidth)
        {
            return text == null ? "" : text;
        }

        String ellipsis = "...";
        int ellipsisW = CalPlatform.textWidth(ellipsis);

        if (maxWidth <= ellipsisW)
        {
            return "";
        }

        int len = text.length();

        while (len > 0 && CalPlatform.textWidth(text.substring(0, len)) + ellipsisW > maxWidth)
        {
            len--;
        }

        return text.substring(0, len) + ellipsis;
    }

    /**
     * Renders a crisp BBS CML 3.0 keycap badge (e.g. {@code R.Alt}, {@code Ctrl+Z}) using {@code icons_extra.png}.
     */
    public static int drawKeyCap(UIContext ctx, String label, int x, int y)
    {
        if (label == null || label.isEmpty())
        {
            return 0;
        }

        int textW = CalPlatform.textWidth(label);
        int capW = Math.max(18, textW + 10);
        int capH = 14;

        ctx.batcher.box(x, y + 1, x + capW, y + capH + 1, 0x55000000);
        ctx.batcher.box(x, y, x + capW, y + capH, 0xFFEAECEF);
        ctx.batcher.box(x, y + capH - 2, x + capW, y + capH, 0xFFC5CBD4);
        ctx.batcher.outline(x, y, x + capW, y + capH, 0xFF151921, 1);
        ctx.batcher.text(label, x + (capW - textW) / 2, y + 3, 0xFF141820);

        return capW;
    }

    public static void drawSectionHeader(
        UIContext ctx,
        int x,
        int y,
        int w,
        int h,
        boolean expanded,
        Icon icon,
        int iconColor,
        String title,
        int accent,
        boolean hover
    )
    {
        int headerBg = hover ? surfaceRaised() : surfaceDark();
        int washColor = (accent == 0 || accent == ACCENT_PRIMARY) ? primaryColor() : UIThemePalette.opaque(accent);
        float leftA = expanded ? (hover ? 0.22F : 0.14F) : (hover ? 0.15F : 0.06F);
        float rightA = hover ? 0.05F : 0.02F;

        ctx.batcher.box(x, y, x + w, y + h, headerBg);
        ctx.batcher.gradientH(x, y, x + w, y + h, withAlpha(washColor, leftA), withAlpha(washColor, rightA));
        ctx.batcher.box(x, y, x + 2, y + h, expanded ? withAlpha(washColor, 0.90F) : outlineControl());

        Icon chevron = expanded ? Icons.VERTICAL_ARROW : Icons.HORIZONTAL_ARROW;

        if (chevron != null)
        {
            ctx.batcher.icon(chevron, x + 5, y + (h - chevron.h) / 2, hover ? TEXT_ACTIVE : TEXT_SECONDARY);
        }

        int textX = x + 22;

        if (icon != null)
        {
            ctx.batcher.icon(icon, x + 22, y + (h - icon.h) / 2, iconColor);
            textX = x + 40;
        }

        ctx.batcher.text(title, textX, y + (h - 8) / 2, hover ? TEXT_ACTIVE : TEXT_PRIMARY);
        drawDividerH(ctx, x, y + h - 1, w);
    }

    public static void drawToggleControl(
        UIContext ctx,
        int trackX,
        int trackY,
        int trackW,
        int trackH,
        float slide,
        float hover,
        int activeAccent
    )
    {
        int accent = (activeAccent == 0 || activeAccent == ACCENT_PRIMARY) ? primaryColor() : UIThemePalette.opaque(activeAccent);
        int second = (activeAccent == 0 || activeAccent == ACCENT_PRIMARY) ? secondaryColor() : accent;
        int recessed = surfaceRecessed();

        ctx.batcher.box(trackX, trackY, trackX + trackW, trackY + trackH, recessed);

        if (slide > 0.01F)
        {
            float alpha = slide * (0.56F - 0.08F * hover);

            ctx.batcher.gradientH(
                trackX,
                trackY,
                trackX + trackW,
                trackY + trackH,
                withAlpha(accent, alpha),
                withAlpha(second, alpha * 0.72F)
            );
        }

        int outline = interpolateColor(
            outlineFor(recessed),
            accent,
            Math.min(1F, slide * 0.78F + hover * 0.25F)
        );

        ctx.batcher.outline(trackX, trackY, trackX + trackW, trackY + trackH, outline, 1);

        int knobSize = Math.max(6, trackH - 4);
        int pad = (trackH - knobSize) / 2;
        int knobX = trackX + pad + (int) (slide * (trackW - knobSize - pad * 2));
        int knobY = trackY + pad;

        ctx.batcher.box(knobX, knobY + 1, knobX + knobSize, knobY + knobSize + 1, 0x66000000);
        ctx.batcher.box(knobX, knobY, knobX + knobSize, knobY + knobSize, TEXT_ACTIVE);
        ctx.batcher.box(knobX, knobY + knobSize - 2, knobX + knobSize, knobY + knobSize, 0xFFD2D2D6);
    }

    public static void drawTooltip(UIContext ctx, String text, int screenW, int screenH)
    {
        if (text == null || text.isEmpty())
        {
            return;
        }

        int padX = 6;
        int boxW = CalPlatform.textWidth(text) + padX * 2;
        int boxH = 16;
        int tx = Math.min(screenW - boxW - 4, ctx.mouseX + 10);
        int ty = Math.min(screenH - boxH - 4, ctx.mouseY + 12);

        tx = Math.max(4, tx);
        ty = Math.max(4, ty);

        drawDropShadow(ctx, tx, ty, boxW, boxH, 2);
        ctx.batcher.box(tx, ty, tx + boxW, ty + boxH, surfaceRecessed());
        ctx.batcher.outline(tx, ty, tx + boxW, ty + boxH, outlineRaised(), 1);
        ctx.batcher.text(text, tx + padX, ty + 4, TEXT_PRIMARY);
    }
}
