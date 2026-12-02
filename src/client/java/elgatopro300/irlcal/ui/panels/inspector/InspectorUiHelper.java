package elgatopro300.irlcal.ui.panels.inspector;

import elgatopro300.irlcal.graphics.Icon;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.EditorSettings;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UITheme;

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
        if (current < 0F || EditorSettings.INSTANCE.simplifyAnimations)
        {
            return target;
        }

        return current + (target - current) * 0.25F;
    }

    public static void drawAccordionHeader(
        UIContext ctx,
        int x,
        int y,
        int w,
        boolean expanded,
        Icon icon,
        int iconColor,
        String title,
        int idleBg,
        int hoverBg
    )
    {
        boolean hover = isHeaderHit(ctx.mouseX, ctx.mouseY, x, y, w);
        int tint = iconColor == 0 ? UITheme.TEXT_SECONDARY : iconColor;

        UITheme.drawSectionHeader(
            ctx,
            x + 6,
            y,
            w - 12,
            HEADER_H,
            expanded,
            icon,
            hover ? UITheme.TEXT_ACTIVE : tint,
            title,
            UITheme.ACCENT_PRIMARY,
            hover
        );
    }

    public static boolean isHeaderHit(int mx, int my, int x, int y, int w)
    {
        return mx >= x + 6 && mx < x + w - 6 && my >= y && my < y + HEADER_H;
    }

    public static void drawCenteredButton(UIContext ctx, int x, int y, int w, String label)
    {
        boolean hover = isRowButtonHit(ctx.mouseX, ctx.mouseY, x, y, w);
        int bx = x + 10;
        int bw = w - 20;

        UITheme.drawSurfaceButton(ctx, bx, y, bw, ELEMENT_H, UITheme.ACCENT_PRIMARY, false, hover);

        int textW = CalPlatform.textWidth(label);

        ctx.batcher.text(label, bx + (bw - textW) / 2, y + 4, hover ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
    }

    public static boolean isRowButtonHit(int mx, int my, int x, int y, int w)
    {
        return mx >= x + 10 && mx < x + w - 10 && my >= y && my < y + ELEMENT_H;
    }
}
