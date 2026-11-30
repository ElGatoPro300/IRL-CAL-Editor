package elgatopro300.irlcal.ui;

import elgatopro300.irlcal.graphics.CLIcon;
import elgatopro300.irlcal.graphics.CalLightsIcons;
import elgatopro300.irlcal.platform.CalPlatform;

/**
 * Centralized BBS CML 3.0 slate surface palette and shared UI primitive renderers.
 */
public final class CALTheme
{
    public static final int CONTROL_BAR = 0xFF141417;
    public static final int SURFACE_RECESSED = 0xFF101318;
    public static final int SURFACE_DARK = 0xFF13171E;
    public static final int SURFACE_BASE = 0xFF171B22;
    public static final int SURFACE_RAISED = 0xFF1E232D;
    public static final int SURFACE_LIGHT = 0xFF252B37;
    public static final int SURFACE_HOVER = 0xFF2C3442;

    public static final int ACCENT_PRIMARY = 0xFF0088FF;
    public static final int ACCENT_BLUE = 0xFF4073FF;
    public static final int ACCENT_GREEN = 0xFF59D940;
    public static final int ACCENT_RED = 0xFFFF4059;
    public static final int ACCENT_AMBER = 0xFFFFAA00;

    public static final int OUTLINE_SUBTLE = 0x18FFFFFF;
    public static final int OUTLINE_CONTROL = 0xFF2B323F;
    public static final int OUTLINE_RAISED = 0xFF353E4E;

    public static final int TEXT_PRIMARY = 0xFFEAECEF;
    public static final int TEXT_SECONDARY = 0xFFB0B7C3;
    public static final int TEXT_MUTED = 0xFF727B8A;
    public static final int TEXT_ACTIVE = 0xFFFFFFFF;

    public static final int AXIS_X = 0xFFE53935;
    public static final int AXIS_Y = 0xFF43A047;
    public static final int AXIS_Z = 0xFF1E88E5;

    private CALTheme()
    {
    }

    public static int interpolateColor(int c1, int c2, float t)
    {
        float clamped = Math.max(0F, Math.min(1F, t));
        int a1 = (c1 >> 24) & 0xFF;
        int r1 = (c1 >> 16) & 0xFF;
        int g1 = (c1 >> 8) & 0xFF;
        int b1 = c1 & 0xFF;

        int a2 = (c2 >> 24) & 0xFF;
        int r2 = (c2 >> 16) & 0xFF;
        int g2 = (c2 >> 8) & 0xFF;
        int b2 = c2 & 0xFF;

        int a = (int) (a1 + (a2 - a1) * clamped);
        int r = (int) (r1 + (r2 - r1) * clamped);
        int g = (int) (g1 + (g2 - g1) * clamped);
        int b = (int) (b1 + (b2 - b1) * clamped);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int withAlpha(int color, float alpha)
    {
        int a = Math.max(0, Math.min(255, (int) (alpha * 255F)));

        return (a << 24) | (color & 0x00FFFFFF);
    }

    public static float animateStep(float current, float target, float speed)
    {
        if (current < 0F || CalSettings.INSTANCE.simplifyAnimations)
        {
            return target;
        }

        return current + (target - current) * speed;
    }

    public static void drawDividerH(CLUIContext ctx, int x, int y, int w)
    {
        ctx.batcher.box(x, y, x + w, y + 1, OUTLINE_SUBTLE);
    }

    public static void drawDividerV(CLUIContext ctx, int x, int y, int h)
    {
        ctx.batcher.box(x, y, x + 1, y + h, OUTLINE_SUBTLE);
    }

    public static void drawSurfaceButton(
        CLUIContext ctx,
        int x,
        int y,
        int w,
        int h,
        int accent,
        boolean active,
        boolean hover
    )
    {
        int baseBg = active ? SURFACE_LIGHT : (hover ? SURFACE_LIGHT : SURFACE_RAISED);
        float leftA = active ? 0.34F : (hover ? 0.24F : 0.08F);
        float rightA = active ? 0.16F : (hover ? 0.12F : 0.03F);
        int border = active
            ? interpolateColor(OUTLINE_RAISED, accent | 0xFF000000, 0.85F)
            : interpolateColor(OUTLINE_CONTROL, accent | 0xFF000000, hover ? 0.55F : 0.12F);

        ctx.batcher.box(x, y, x + w, y + h, baseBg);
        ctx.batcher.gradientH(x, y, x + w, y + h, withAlpha(accent, leftA), withAlpha(accent, rightA));
        ctx.batcher.outline(x, y, x + w, y + h, border, 1);
    }

    public static void drawIconButton(
        CLUIContext ctx,
        int x,
        int y,
        int w,
        int h,
        CLIcon icon,
        int iconColor,
        boolean active,
        boolean hover
    )
    {
        if (active)
        {
            ctx.batcher.gradientH(
                x,
                y,
                x + w,
                y + h,
                withAlpha(ACCENT_PRIMARY, hover ? 0.44F : 0.34F),
                withAlpha(ACCENT_PRIMARY, hover ? 0.24F : 0.16F)
            );
            ctx.batcher.outline(x, y, x + w, y + h, interpolateColor(OUTLINE_CONTROL, ACCENT_PRIMARY, 0.65F), 1);
        }
        else if (hover)
        {
            ctx.batcher.box(x, y, x + w, y + h, SURFACE_LIGHT);
            ctx.batcher.outline(x, y, x + w, y + h, OUTLINE_RAISED, 1);
        }

        if (icon != null)
        {
            int ix = x + (w - icon.w) / 2;
            int iy = y + (h - icon.h) / 2;

            ctx.batcher.icon(icon, ix, iy, iconColor);
        }
    }

    public static void drawTabHeader(
        CLUIContext ctx,
        int x,
        int y,
        int w,
        int h,
        CLIcon icon,
        String title,
        boolean active
    )
    {
        ctx.batcher.box(x, y, x + w, y + h, SURFACE_DARK);
        drawDividerH(ctx, x, y + h - 1, w);

        int textX = x + 8;

        if (icon != null)
        {
            int tint = active ? TEXT_ACTIVE : TEXT_SECONDARY;

            ctx.batcher.icon(icon, x + 6, y + (h - icon.h) / 2, tint);
            textX = x + 24;
        }

        ctx.batcher.text(title, textX, y + (h - 8) / 2, active ? TEXT_PRIMARY : TEXT_SECONDARY);

        if (active)
        {
            ctx.batcher.box(x, y + h - 2, x + w, y + h, ACCENT_PRIMARY);
        }
    }

    public static void drawSectionHeader(
        CLUIContext ctx,
        int x,
        int y,
        int w,
        int h,
        boolean expanded,
        CLIcon icon,
        int iconColor,
        String title,
        int accent,
        boolean hover
    )
    {
        int headerBg = hover ? SURFACE_RAISED : SURFACE_DARK;
        int washColor = accent == 0 ? ACCENT_PRIMARY : accent;
        float leftA = expanded ? (hover ? 0.22F : 0.14F) : (hover ? 0.16F : 0.08F);
        float rightA = hover ? 0.05F : 0.02F;

        ctx.batcher.box(x, y, x + w, y + h, headerBg);
        ctx.batcher.gradientH(x, y, x + w, y + h, withAlpha(washColor, leftA), withAlpha(washColor, rightA));
        ctx.batcher.box(x, y, x + 2, y + h, expanded ? withAlpha(washColor, 0.85F) : OUTLINE_CONTROL);

        CLIcon chevron = expanded ? CalLightsIcons.VERTICAL_ARROW : CalLightsIcons.HORIZONTAL_ARROW;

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
        CLUIContext ctx,
        int trackX,
        int trackY,
        int trackW,
        int trackH,
        float slide,
        float hover,
        int activeAccent
    )
    {
        int accent = activeAccent == 0 ? ACCENT_PRIMARY : activeAccent;

        ctx.batcher.box(trackX, trackY, trackX + trackW, trackY + trackH, SURFACE_RECESSED);

        if (slide > 0.01F)
        {
            float alpha = slide * (0.52F - 0.08F * hover);

            ctx.batcher.gradientH(
                trackX,
                trackY,
                trackX + trackW,
                trackY + trackH,
                withAlpha(accent, alpha),
                withAlpha(SURFACE_BASE, alpha)
            );
        }

        int outline = interpolateColor(
            OUTLINE_CONTROL,
            accent | 0xFF000000,
            Math.min(1F, slide * 0.75F + hover * 0.25F)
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

    public static void drawTooltip(CLUIContext ctx, String text, int screenW, int screenH)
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

        ctx.batcher.box(tx + 1, ty + 1, tx + boxW + 1, ty + boxH + 1, 0x66000000);
        ctx.batcher.box(tx, ty, tx + boxW, ty + boxH, SURFACE_RECESSED);
        ctx.batcher.outline(tx, ty, tx + boxW, ty + boxH, OUTLINE_RAISED, 1);
        ctx.batcher.text(text, tx + padX, ty + 4, TEXT_PRIMARY);
    }
}
