package elgatopro300.irlcal.ui.panels.inspector;

import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.light.cookie.CookieArray;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIKeys;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.elements.UISwitch;
import elgatopro300.irlcal.ui.elements.UITrackpad;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Collapsible Gobo / Cookie projection inspector section for spot lights.
 */
public class GoboInspectorSection
{
    private final LightInstance light;
    private final Runnable onUpdate;
    private final UITrackpad trackGoboRotation;
    private final UITrackpad trackCookieScale;
    private final UISwitch cookieInvertSwitch;

    private boolean expanded;
    private boolean selectorExpanded;
    private float animHeight = -1F;

    public GoboInspectorSection(LightInstance light, Runnable onUpdate)
    {
        this.light = light;
        this.onUpdate = onUpdate;

        this.trackGoboRotation = new UITrackpad(UIKeys.PROP_GOBO_ROTATION_LABEL, light.goboRotation, 0F, 360F, val ->
        {
            this.light.goboRotation = val;

            if (this.onUpdate != null)
            {
                this.onUpdate.run();
            }
        }).setArrowStep(1F);

        this.trackCookieScale = new UITrackpad(UIKeys.PROP_COOKIE_SCALE, light.cookieScale, 0.1F, 4F, val ->
        {
            this.light.cookieScale = val;

            if (this.onUpdate != null)
            {
                this.onUpdate.run();
            }
        }).setArrowStep(0.05F);

        this.cookieInvertSwitch = new UISwitch(UIKeys.PROP_COOKIE_INVERT, light.cookieInvert, val ->
        {
            this.light.cookieInvert = val;

            if (this.onUpdate != null)
            {
                this.onUpdate.run();
            }
        });
    }

    public float getOccupiedHeight()
    {
        if (!this.light.isSpot)
        {
            return 0F;
        }

        return InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP + Math.max(0F, this.animHeight);
    }

    public int render(UIContext ctx, int x, int currentY, int w)
    {
        if (!this.light.isSpot)
        {
            this.animHeight = 0F;
            return currentY;
        }

        int numGobos = 1 + CookieArray.available().size();
        int rowStep = InspectorUiHelper.ELEMENT_H + InspectorUiHelper.GAP;
        float targetH = this.expanded ? (rowStep * (6 + (this.selectorExpanded ? numGobos : 0))) : 0F;

        this.animHeight = InspectorUiHelper.animateHeight(this.animHeight, targetH);
        this.cookieInvertSwitch.setValue(this.light.cookieInvert);

        InspectorUiHelper.drawAccordionHeader(
            ctx,
            x,
            currentY,
            w,
            this.expanded,
            Icons.IMAGE,
            0xFFFFFFFF,
            UIKeys.PANEL_GOBO.get(),
            0xFF004D40,
            0xFF00796B
        );
        currentY += InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;

        int animH = (int) this.animHeight;

        if (animH > 0)
        {
            ctx.batcher.clip(x + 2, currentY, w - 4, animH);
            this.renderBody(ctx, x, currentY, w, rowStep);
            ctx.batcher.unclip();
            currentY += animH;
        }

        return currentY;
    }

    public boolean mouseClicked(int mx, int my, int relativeMy, int btn, int x, int currentY, int w)
    {
        if (!this.light.isSpot)
        {
            return false;
        }

        if (InspectorUiHelper.isHeaderHit(mx, relativeMy, x, currentY, w))
        {
            this.expanded = !this.expanded;
            return true;
        }

        if (!this.expanded)
        {
            return false;
        }

        int drawY = currentY + InspectorUiHelper.HEADER_H + InspectorUiHelper.GAP;
        int rowStep = InspectorUiHelper.ELEMENT_H + InspectorUiHelper.GAP;

        if (InspectorUiHelper.isRowButtonHit(mx, relativeMy, x, drawY, w))
        {
            this.selectorExpanded = !this.selectorExpanded;
            return true;
        }

        drawY += rowStep;

        if (this.selectorExpanded)
        {
            for (String name : this.collectGoboNames())
            {
                if (mx >= x + 12 && mx < x + w - 12 && relativeMy >= drawY && relativeMy < drawY + InspectorUiHelper.ELEMENT_H)
                {
                    this.light.goboName = name;
                    this.selectorExpanded = false;

                    if (this.onUpdate != null)
                    {
                        this.onUpdate.run();
                    }

                    return true;
                }

                drawY += rowStep;
            }
        }

        if (this.trackGoboRotation.mouseClicked(mx, my, btn)
            || this.trackCookieScale.mouseClicked(mx, my, btn)
            || this.cookieInvertSwitch.mouseClicked(mx, my, btn))
        {
            return true;
        }

        drawY += rowStep * 3;

        if (InspectorUiHelper.isRowButtonHit(mx, relativeMy, x, drawY, w))
        {
            CookieArray.reload();

            if (this.onUpdate != null)
            {
                this.onUpdate.run();
            }

            return true;
        }

        drawY += rowStep;

        if (InspectorUiHelper.isRowButtonHit(mx, relativeMy, x, drawY, w))
        {
            this.openGoboFolder();
            return true;
        }

        return false;
    }

    public boolean mouseReleased(int mx, int my, int btn)
    {
        return this.trackGoboRotation.mouseReleased(mx, my, btn) || this.trackCookieScale.mouseReleased(mx, my, btn);
    }

    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy)
    {
        return this.trackGoboRotation.mouseDragged(mx, my, btn, dx, dy) || this.trackCookieScale.mouseDragged(mx, my, btn, dx, dy);
    }

    private void renderBody(UIContext ctx, int x, int currentY, int w, int rowStep)
    {
        int drawY = currentY;
        boolean hoverSelect = InspectorUiHelper.isRowButtonHit(ctx.mouseX, ctx.mouseY, x, drawY, w);

        ctx.batcher.box(x + 10, drawY, x + w - 10, drawY + InspectorUiHelper.ELEMENT_H, hoverSelect ? UITheme.SURFACE_LIGHT : UITheme.SURFACE_RAISED);
        ctx.batcher.outline(x + 10, drawY, x + w - 10, drawY + InspectorUiHelper.ELEMENT_H, this.selectorExpanded ? UITheme.ACCENT_PRIMARY : UITheme.OUTLINE_CONTROL, 1);
        ctx.batcher.text(UIKeys.PROP_GOBO_NAME.get() + ": " + this.light.goboName, x + 16, drawY + 4, UITheme.TEXT_PRIMARY);
        ctx.batcher.icon(this.selectorExpanded ? Icons.VERTICAL_ARROW : Icons.HORIZONTAL_ARROW, x + w - 26, drawY, UITheme.TEXT_SECONDARY);
        drawY += rowStep;

        if (this.selectorExpanded)
        {
            for (String name : this.collectGoboNames())
            {
                boolean hoverItem = ctx.mouseX >= x + 12 && ctx.mouseX < x + w - 12 && ctx.mouseY >= drawY && ctx.mouseY < drawY + InspectorUiHelper.ELEMENT_H;
                boolean isCurrent = name.equals(this.light.goboName);

                UITheme.drawSurfaceButton(ctx, x + 12, drawY, w - 24, InspectorUiHelper.ELEMENT_H, UITheme.ACCENT_PRIMARY, isCurrent, hoverItem);
                ctx.batcher.text(name, x + 18, drawY + 4, (isCurrent || hoverItem) ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
                drawY += rowStep;
            }
        }

        this.trackGoboRotation.resize(x + 10, drawY, w - 20, InspectorUiHelper.ELEMENT_H);
        this.trackGoboRotation.setValue(this.light.goboRotation);
        this.trackGoboRotation.render(ctx);
        drawY += rowStep;

        this.trackCookieScale.resize(x + 10, drawY, w - 20, InspectorUiHelper.ELEMENT_H);
        this.trackCookieScale.setValue(this.light.cookieScale);
        this.trackCookieScale.render(ctx);
        drawY += rowStep;

        this.cookieInvertSwitch.resize(x, drawY, w, InspectorUiHelper.ELEMENT_H);
        this.cookieInvertSwitch.render(ctx);
        drawY += rowStep;

        InspectorUiHelper.drawCenteredButton(ctx, x, drawY, w, UIKeys.PROP_GOBO_REFRESH.get());
        drawY += rowStep;

        InspectorUiHelper.drawCenteredButton(ctx, x, drawY, w, UIKeys.PROP_GOBO_FOLDER.get());
    }

    private List<String> collectGoboNames()
    {
        List<String> names = new ArrayList<>();

        names.add("None");
        names.addAll(CookieArray.available());
        return names;
    }

    private void openGoboFolder()
    {
        try
        {
            Path gobosDir = CookieArray.dir();

            if (!Files.exists(gobosDir))
            {
                Files.createDirectories(gobosDir);
            }

            CalPlatform.openFile(gobosDir.toFile());
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }
}
