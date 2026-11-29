package elgatopro300.cal_lights.ui.panels.inspector;

import elgatopro300.cal_lights.graphics.CLIcon;
import elgatopro300.cal_lights.graphics.CalLightsIcons;
import elgatopro300.cal_lights.ui.CLUIContext;
import elgatopro300.cal_lights.ui.CalSettings;

import net.minecraft.client.MinecraftClient;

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

        ctx.batcher.box(x + 8, y, x + w - 8, y + HEADER_H, hover ? hoverBg : idleBg);
        ctx.batcher.icon(expanded ? CalLightsIcons.ARROW_DOWN : CalLightsIcons.ARROW_RIGHT, x + 12, y + 1, 0xFFFFFFFF);

        if (icon != null)
        {
            ctx.batcher.icon(icon, x + 28, y + 1, iconColor);
            ctx.batcher.text(title, x + 46, y + 5, 0xFFFFFFFF);
        }
        else
        {
            ctx.batcher.text(title, x + 28, y + 5, 0xFFFFFFFF);
        }
    }

    public static boolean isHeaderHit(int mx, int my, int x, int y, int w)
    {
        return mx >= x + 8 && mx < x + w - 8 && my >= y && my < y + HEADER_H;
    }

    public static void drawCenteredButton(CLUIContext ctx, int x, int y, int w, String label)
    {
        boolean hover = isRowButtonHit(ctx.mouseX, ctx.mouseY, x, y, w);

        ctx.batcher.box(x + 10, y, x + w - 10, y + ELEMENT_H, hover ? 0xFF2A2A35 : 0xFF1C1C22);
        ctx.batcher.outline(x + 10, y, x + w - 10, y + ELEMENT_H, hover ? 0xFFFFAA00 : 0xFF2D2D38, 1);

        int textW = MinecraftClient.getInstance().textRenderer.getWidth(label);

        ctx.batcher.text(label, x + 10 + (w - 20 - textW) / 2, y + 4, 0xFFFFFFFF);
    }

    public static boolean isRowButtonHit(int mx, int my, int x, int y, int w)
    {
        return mx >= x + 10 && mx < x + w - 10 && my >= y && my < y + ELEMENT_H;
    }
}
