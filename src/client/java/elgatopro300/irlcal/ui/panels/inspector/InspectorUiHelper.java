package elgatopro300.irlcal.ui.panels.inspector;

import elgatopro300.irlcal.graphics.CLIcon;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.CALTheme;
import elgatopro300.irlcal.ui.CLUIContext;
import elgatopro300.irlcal.ui.CalSettings;

/**
 * Shared drawing and layout helpers for collapsible Light Inspector sections.
 */
public final class InspectorUiHelper
{
    public static final int HEADER_H = 18;
    public static final int ELEMENT_H = 16;
    public static final int GAP = 3;

    private InspectorUiHelper()
    {
    }

    public static float animateHeight(float current, float target)
    {
        if (current < 0F || CalSettings.INSTANCE.simplifyAnimations)
        {
            return target;
        }

        return current + (target - current) * 0.25F;
    }

    public static void drawAccordionHeader(
        CLUIContext ctx,
        int x,
        int y,
        int w,
        boolean expanded,
        CLIcon icon,
        int iconColor,
        String title,
        int idleBg,
        int hoverBg
    )
    {
        boolean hover = isHeaderHit(ctx.mouseX, ctx.mouseY, x, y, w);
        int tint = iconColor == 0 ? CALTheme.TEXT_SECONDARY : iconColor;

        CALTheme.drawSectionHeader(
            ctx,
            x + 6,
            y,
            w - 12,
            HEADER_H,
            expanded,
            icon,
            hover ? CALTheme.TEXT_ACTIVE : tint,
            title,
            CALTheme.ACCENT_PRIMARY,
            hover
        );
    }

    public static boolean isHeaderHit(int mx, int my, int x, int y, int w)
    {
        return mx >= x + 6 && mx < x + w - 6 && my >= y && my < y + HEADER_H;
    }

    public static void drawCenteredButton(CLUIContext ctx, int x, int y, int w, String label)
    {
        boolean hover = isRowButtonHit(ctx.mouseX, ctx.mouseY, x, y, w);
        int bx = x + 10;
        int bw = w - 20;

        CALTheme.drawSurfaceButton(ctx, bx, y, bw, ELEMENT_H, CALTheme.ACCENT_PRIMARY, false, hover);

        int textW = CalPlatform.textWidth(label);

        ctx.batcher.text(label, bx + (bw - textW) / 2, y + 4, hover ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_PRIMARY);
    }

    public static boolean isRowButtonHit(int mx, int my, int x, int y, int w)
    {
        return mx >= x + 10 && mx < x + w - 10 && my >= y && my < y + ELEMENT_H;
    }
}
