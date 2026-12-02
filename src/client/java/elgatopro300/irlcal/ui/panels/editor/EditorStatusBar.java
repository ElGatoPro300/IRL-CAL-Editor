package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.graphics.CalLightsIcons;
import elgatopro300.irlcal.manager.LightManager;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.CALKeys;
import elgatopro300.irlcal.ui.CALTheme;
import elgatopro300.irlcal.ui.CLUIContext;
import elgatopro300.irlcal.ui.CalSettings;
import elgatopro300.irlcal.ui.input.KeyNameHelper;
import elgatopro300.irlcal.ui.state.EditorSessionState;

/**
 * Renders the bottom BBS CML 3.0-styled status HUD (light counts, camera speed,
 * crisp keycap badges for pressed keys, optional debug coordinates) and panel resize handles.
 */
public class EditorStatusBar
{
    public static final int HEIGHT = 20;

    public void renderStatusBar(CLUIContext ctx, EditorSessionState session, int width, int barY)
    {
        ctx.batcher.box(0, barY, width, barY + HEIGHT, CALTheme.surfaceDarkest());
        CALTheme.drawDividerH(ctx, 0, barY, width);

        int pointCount = LightManager.INSTANCE.getPointLights().size();
        int spotCount = LightManager.INSTANCE.getSpotLights().size();
        int totalLights = pointCount + spotCount;
        int leftX = 8;

        if (CalLightsIcons.LIGHT != null)
        {
            ctx.batcher.icon(CalLightsIcons.LIGHT, leftX, barY + 2, CALTheme.primaryColor());
            leftX += 18;
        }

        String lightsLabel = CALKeys.STATUS_LIGHTS_COUNT.get(totalLights, pointCount, spotCount);

        ctx.batcher.text(lightsLabel, leftX, barY + 6, CALTheme.TEXT_SECONDARY);
        leftX += CalPlatform.textWidth(lightsLabel) + 12;

        if (CalSettings.INSTANCE.showDebugCoords)
        {
            CALTheme.drawDividerV(ctx, leftX - 6, barY + 4, HEIGHT - 8);
            ctx.batcher.text(CALKeys.MOUSE_POS.get(ctx.mouseX, ctx.mouseY), leftX, barY + 6, CALTheme.TEXT_MUTED);
        }

        String scrollStr = CALKeys.SCROLL_VALUE.get(session.lastScrollY);
        int scrollW = CalPlatform.textWidth(scrollStr);
        int centerX = (width - scrollW) / 2;

        if (CalLightsIcons.CAMERA != null)
        {
            ctx.batcher.icon(CalLightsIcons.CAMERA, centerX - 18, barY + 2, CALTheme.TEXT_MUTED);
        }

        ctx.batcher.text(scrollStr, centerX, barY + 6, CALTheme.TEXT_SECONDARY);

        this.renderPressedKeyCaps(ctx, session, width, barY);
    }

    private void renderPressedKeyCaps(CLUIContext ctx, EditorSessionState session, int width, int barY)
    {
        if (session.currentlyPressedKeys.isEmpty())
        {
            return;
        }

        String formatted = KeyNameHelper.formatPressedKeys(session.currentlyPressedKeys);

        if (formatted == null || formatted.isEmpty() || formatted.equals("-"))
        {
            return;
        }

        String[] parts = formatted.split("\\+");
        int rightX = width - 8;

        for (int i = parts.length - 1; i >= 0; i--)
        {
            String key = parts[i].trim();

            if (key.isEmpty())
            {
                continue;
            }

            int capW = Math.max(18, CalPlatform.textWidth(key) + 10);

            rightX -= capW;
            CALTheme.drawKeyCap(ctx, key, rightX, barY + 3);
            rightX -= 4;
        }
    }

    public void renderResizeHandles(
        CLUIContext ctx,
        EditorSessionState session,
        boolean hasSelectedLight,
        int width,
        int height,
        int topMenuH,
        int animLeftW,
        int animRightW,
        int animTimelineH,
        int contentH,
        boolean hoverLeft,
        boolean dragLeft,
        boolean hoverRight,
        boolean dragRight,
        boolean hoverTimeline,
        boolean dragTimeline
    )
    {
        if (session.showLeftSidebar && animLeftW > 0)
        {
            this.drawVerticalHandle(ctx, animLeftW, topMenuH, height - HEIGHT, hoverLeft, dragLeft);
        }

        if (session.showRightSidebar && animRightW > 0)
        {
            this.drawVerticalHandle(ctx, width - animRightW, topMenuH, height - HEIGHT, hoverRight, dragRight);
        }

        if (session.showTimeline && hasSelectedLight && animTimelineH > 0)
        {
            if (hoverTimeline || dragTimeline)
            {
                int col = dragTimeline ? CALTheme.primaryColor() : CALTheme.withAlpha(CALTheme.primaryColor(), 0.55F);

                ctx.batcher.box(animLeftW, contentH - 1, width - animRightW, contentH + 1, col);
            }

            boolean active = hoverTimeline || dragTimeline;
            int handleBg = active ? CALTheme.surfaceLight() : CALTheme.surfaceRaised();
            int handleBorder = active ? CALTheme.primaryColor() : CALTheme.outlineControl();
            int dotCol = active ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_MUTED;
            int cx = animLeftW + (width - animLeftW - animRightW) / 2;

            ctx.batcher.box(cx - 16, contentH - 3, cx + 16, contentH + 3, handleBg);
            ctx.batcher.outline(cx - 16, contentH - 3, cx + 16, contentH + 3, handleBorder, 1);
            ctx.batcher.box(cx - 5, contentH - 1, cx - 3, contentH + 1, dotCol);
            ctx.batcher.box(cx - 1, contentH - 1, cx + 1, contentH + 1, dotCol);
            ctx.batcher.box(cx + 3, contentH - 1, cx + 5, contentH + 1, dotCol);
        }
    }

    private void drawVerticalHandle(CLUIContext ctx, int x, int topY, int botY, boolean hovered, boolean dragging)
    {
        if (hovered || dragging)
        {
            int col = dragging ? CALTheme.primaryColor() : CALTheme.withAlpha(CALTheme.primaryColor(), 0.55F);

            ctx.batcher.box(x - 1, topY, x + 1, botY, col);
        }
    }
}
