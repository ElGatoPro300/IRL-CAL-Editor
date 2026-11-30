package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.bbs.platform.RenderApi;
import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.graphics.CLIcon;
import elgatopro300.irlcal.graphics.CalLightsIcons;
import elgatopro300.irlcal.manager.CALUndoManager;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.LightManager;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.CALKeys;
import elgatopro300.irlcal.ui.CALTheme;
import elgatopro300.irlcal.ui.CLUIContext;

import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Left outliner sidebar managing light search filtering, quick creation, visibility, and deletion.
 */
public class LightOutlinerPanel
{
    private final List<LightInstance> cachedLights = new ArrayList<>();
    private final Runnable onSelectionChanged;

    private String searchQuery = "";
    private boolean searchFocused;
    private int scrollY;

    public LightOutlinerPanel(Runnable onSelectionChanged)
    {
        this.onSelectionChanged = onSelectionChanged;
    }

    public boolean isSearchFocused()
    {
        return this.searchFocused;
    }

    public void render(CLUIContext ctx, LightInstance selected, int panelW, int topY, int botY, int headerOffset)
    {
        if (panelW <= 0)
        {
            return;
        }

        int searchY = topY + headerOffset + 6;

        this.renderSearchBox(ctx, panelW, searchY);

        int addY = searchY + 22;

        this.renderQuickAddButtons(ctx, panelW, addY);
        this.rebuildFilteredList();

        int listStartY = addY + 22;
        int itemH = 20;
        int visibleHeight = botY - listStartY - 10;
        int totalListHeight = this.cachedLights.size() * (itemH + 2);
        int maxScroll = Math.min(0, visibleHeight - totalListHeight);

        if (this.scrollY < maxScroll)
        {
            this.scrollY = maxScroll;
        }

        ctx.batcher.clip(2, listStartY, panelW - 4, visibleHeight);

        for (int i = 0; i < this.cachedLights.size(); i++)
        {
            this.renderLightRow(ctx, this.cachedLights.get(i), selected, panelW, listStartY, visibleHeight, itemH, i);
        }

        ctx.batcher.unclip();
        this.renderScrollbar(ctx, panelW, listStartY, visibleHeight, totalListHeight);
    }

    public boolean scroll(int mx, int my, double amount, int panelW, int headerOffset, int contentH)
    {
        if (mx < 0 || mx >= panelW || my < headerOffset)
        {
            return false;
        }

        int listStartY = headerOffset + 6 + 22 + 22;
        int visibleHeight = contentH - listStartY - 10;
        int itemH = 20;

        this.rebuildFilteredList();

        int totalListHeight = this.cachedLights.size() * (itemH + 2);
        int maxScroll = Math.min(0, visibleHeight - totalListHeight);

        this.scrollY = Math.max(maxScroll, Math.min(0, this.scrollY + (int) (amount * 16D)));
        return true;
    }

    public boolean mouseClicked(int mx, int my, int panelW, int headerOffset, int botY)
    {
        int searchY = headerOffset + 6;

        if (mx >= 8 && mx < panelW - 8 && my >= searchY && my < searchY + 16)
        {
            if (!this.searchQuery.isEmpty() && mx >= panelW - 20 && mx < panelW - 8 && my >= searchY + 2 && my < searchY + 14)
            {
                this.searchQuery = "";
                this.scrollY = 0;
                return true;
            }

            this.searchFocused = true;
            return true;
        }

        this.searchFocused = false;

        int addY = searchY + 22;
        int btnW = (panelW - 22) / 2;

        if (mx >= 8 && mx < 8 + btnW && my >= addY && my < addY + 16)
        {
            this.createQuickLight(false);
            return true;
        }

        if (mx >= 8 + btnW + 6 && mx < panelW - 8 && my >= addY && my < addY + 16)
        {
            this.createQuickLight(true);
            return true;
        }

        int listStartY = addY + 22;
        int itemH = 20;
        int visibleHeight = botY - listStartY - 10;

        if (my >= listStartY && my < listStartY + visibleHeight)
        {
            for (int i = 0; i < this.cachedLights.size(); i++)
            {
                LightInstance light = this.cachedLights.get(i);
                int itemY = listStartY + i * (itemH + 2) + this.scrollY;

                if (mx >= panelW - 42 && mx < panelW - 28 && my >= itemY + 3 && my < itemY + 17)
                {
                    light.visible = !light.visible;
                    return true;
                }

                if (mx >= panelW - 24 && mx < panelW - 10 && my >= itemY + 3 && my < itemY + 17)
                {
                    this.deleteLight(light);
                    return true;
                }

                if (mx >= 8 && mx < panelW - 8 && my >= itemY && my < itemY + itemH)
                {
                    LightGizmo.INSTANCE.setSelectedLight(light);
                    this.onSelectionChanged.run();
                    return true;
                }
            }
        }

        return false;
    }

    public boolean keyPressed(int keyCode)
    {
        if (!this.searchFocused)
        {
            return false;
        }

        if (keyCode == CalInputKeys.KEY_BACKSPACE)
        {
            if (!this.searchQuery.isEmpty())
            {
                this.searchQuery = this.searchQuery.substring(0, this.searchQuery.length() - 1);
            }

            return true;
        }

        if (keyCode == CalInputKeys.KEY_ENTER || keyCode == CalInputKeys.KEY_ESCAPE)
        {
            this.searchFocused = false;
            return true;
        }

        return false;
    }

    public boolean charTyped(char chr)
    {
        if (!this.searchFocused)
        {
            return false;
        }

        if (chr >= 32 && chr < 127)
        {
            this.searchQuery += chr;
        }

        return true;
    }

    private void renderSearchBox(CLUIContext ctx, int panelW, int searchY)
    {
        int searchBg = CALTheme.SURFACE_RECESSED;
        int searchOutline = this.searchFocused ? CALTheme.ACCENT_PRIMARY : CALTheme.OUTLINE_CONTROL;

        ctx.batcher.box(8, searchY, panelW - 8, searchY + 16, searchBg);
        ctx.batcher.outline(8, searchY, panelW - 8, searchY + 16, searchOutline, 1);

        if (CalLightsIcons.SEARCH != null)
        {
            ctx.batcher.icon(
                CalLightsIcons.SEARCH,
                10,
                searchY,
                this.searchFocused ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_MUTED
            );
        }

        int textX = 27;

        if (this.searchQuery.isEmpty())
        {
            ctx.batcher.text(CALKeys.SEARCH.get(), textX, searchY + 4, CALTheme.TEXT_MUTED);
        }
        else
        {
            ctx.batcher.text(this.searchQuery, textX, searchY + 4, CALTheme.TEXT_ACTIVE);
            boolean hoverClear = ctx.mouseX >= panelW - 22 && ctx.mouseX < panelW - 8 && ctx.mouseY >= searchY + 2 && ctx.mouseY < searchY + 14;
            ctx.batcher.text("x", panelW - 18, searchY + 3, hoverClear ? CALTheme.ACCENT_RED : CALTheme.TEXT_SECONDARY);
        }
    }

    private void renderQuickAddButtons(CLUIContext ctx, int panelW, int addY)
    {
        int btnW = (panelW - 22) / 2;

        this.renderQuickAddButton(
            ctx,
            8,
            addY,
            btnW,
            CalLightsIcons.POINT_LIGHT,
            CALKeys.ADD_POINT_SHORT.get()
        );
        this.renderQuickAddButton(
            ctx,
            8 + btnW + 6,
            addY,
            panelW - 8 - (8 + btnW + 6),
            CalLightsIcons.SPOT_LIGHT,
            CALKeys.ADD_SPOT_SHORT.get()
        );
    }

    private void renderQuickAddButton(CLUIContext ctx, int bx, int by, int bw, CLIcon icon, String label)
    {
        boolean hover = ctx.mouseX >= bx && ctx.mouseX < bx + bw && ctx.mouseY >= by && ctx.mouseY < by + 16;

        CALTheme.drawSurfaceButton(ctx, bx, by, bw, 16, CALTheme.ACCENT_PRIMARY, false, hover);

        int iconW = icon != null ? 14 : 0;
        int labelW = CalPlatform.textWidth(label);
        int contentW = iconW + labelW;
        int startX = bx + Math.max(4, (bw - contentW) / 2);

        if (icon != null && bw >= labelW + 20)
        {
            ctx.batcher.icon(icon, startX - 2, by, hover ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_PRIMARY);
            ctx.batcher.text(label, startX + iconW, by + 4, hover ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_PRIMARY);
        }
        else
        {
            ctx.batcher.text(label, bx + Math.max(2, (bw - labelW) / 2), by + 4, hover ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_PRIMARY);
        }
    }

    private void renderLightRow(
        CLUIContext ctx,
        LightInstance light,
        LightInstance selected,
        int panelW,
        int listStartY,
        int visibleHeight,
        int itemH,
        int idx
    )
    {
        int itemY = listStartY + idx * (itemH + 2) + this.scrollY;
        boolean isCurrent = light == selected;
        boolean insideList = ctx.mouseY >= listStartY && ctx.mouseY < listStartY + visibleHeight;
        boolean hoverItem = insideList && ctx.mouseX >= 8 && ctx.mouseX < panelW - 8 && ctx.mouseY >= itemY && ctx.mouseY < itemY + itemH;
        int bg = isCurrent ? CALTheme.SURFACE_LIGHT : (hoverItem ? CALTheme.SURFACE_RAISED : CALTheme.SURFACE_DARK);

        ctx.batcher.box(8, itemY, panelW - 8, itemY + itemH, bg);

        if (isCurrent)
        {
            ctx.batcher.gradientH(
                8,
                itemY,
                panelW - 8,
                itemY + itemH,
                CALTheme.withAlpha(CALTheme.ACCENT_PRIMARY, 0.22F),
                CALTheme.withAlpha(CALTheme.ACCENT_PRIMARY, 0.04F)
            );
            ctx.batcher.outline(8, itemY, panelW - 8, itemY + itemH, CALTheme.OUTLINE_RAISED, 1);
            ctx.batcher.box(8, itemY + 1, 10, itemY + itemH - 1, CALTheme.ACCENT_PRIMARY);
        }
        else
        {
            ctx.batcher.outline(8, itemY, panelW - 8, itemY + itemH, hoverItem ? CALTheme.OUTLINE_RAISED : CALTheme.OUTLINE_CONTROL, 1);
        }

        int lightCol = 0xFF000000 | ((int) (light.r * 255) << 16) | ((int) (light.g * 255) << 8) | (int) (light.b * 255);

        ctx.batcher.icon(light.isSpot ? CalLightsIcons.SPOT_LIGHT : CalLightsIcons.POINT_LIGHT, 13, itemY + 2, lightCol);

        String label = (light.name == null || light.name.isEmpty()) ? String.valueOf(light.id) : light.name;

        ctx.batcher.text(label, 33, itemY + 6, isCurrent ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_PRIMARY);

        boolean hoverEye = insideList && ctx.mouseX >= panelW - 42 && ctx.mouseX < panelW - 28 && ctx.mouseY >= itemY + 3 && ctx.mouseY < itemY + 17;
        int eyeCol = light.visible ? (hoverEye ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_SECONDARY) : CALTheme.TEXT_MUTED;

        ctx.batcher.icon(light.visible ? CalLightsIcons.VISIBLE : CalLightsIcons.INVISIBLE, panelW - 42, itemY + 2, eyeCol);

        boolean hoverTrash = insideList && ctx.mouseX >= panelW - 24 && ctx.mouseX < panelW - 10 && ctx.mouseY >= itemY + 3 && ctx.mouseY < itemY + 17;
        int trashCol = hoverTrash ? CALTheme.ACCENT_RED : CALTheme.TEXT_MUTED;

        ctx.batcher.icon(CalLightsIcons.TRASH, panelW - 24, itemY + 2, trashCol);
    }

    private void renderScrollbar(CLUIContext ctx, int panelW, int listStartY, int visibleHeight, int totalListHeight)
    {
        if (totalListHeight <= visibleHeight)
        {
            return;
        }

        int scrollbarX = panelW - 6;
        float ratio = (float) visibleHeight / totalListHeight;
        int thumbH = Math.max(15, (int) (visibleHeight * ratio));
        float scrollPercent = (float) -this.scrollY / (totalListHeight - visibleHeight);
        int thumbY = listStartY + (int) (scrollPercent * (visibleHeight - thumbH));

        ctx.batcher.box(scrollbarX, listStartY, scrollbarX + 3, listStartY + visibleHeight, CALTheme.OUTLINE_SUBTLE);

        boolean hoverThumb = ctx.mouseX >= scrollbarX - 2 && ctx.mouseX < scrollbarX + 5 && ctx.mouseY >= thumbY && ctx.mouseY < thumbY + thumbH;

        ctx.batcher.box(scrollbarX, thumbY, scrollbarX + 3, thumbY + thumbH, hoverThumb ? CALTheme.ACCENT_PRIMARY : 0x66FFFFFF);
    }

    private void rebuildFilteredList()
    {
        this.cachedLights.clear();
        this.appendMatching(LightManager.INSTANCE.getPointLights());
        this.appendMatching(LightManager.INSTANCE.getSpotLights());
    }

    private void appendMatching(Collection<LightInstance> lights)
    {
        String queryLower = this.searchQuery.toLowerCase(Locale.ROOT);

        for (LightInstance light : lights)
        {
            boolean matches = this.searchQuery.isEmpty()
                || String.valueOf(light.id).contains(this.searchQuery)
                || (light.name != null && light.name.toLowerCase(Locale.ROOT).contains(queryLower));

            if (matches)
            {
                this.cachedLights.add(light);
            }
        }
    }

    private void createQuickLight(boolean spot)
    {
        CALUndoManager.pushState();
        Vec3d p = RenderApi.cameraPosition(RenderApi.camera());
        int id = ThreadLocalRandom.current().nextInt(100000, 999999);
        LightInstance light = spot
            ? LightManager.INSTANCE.updateSpot(id, (float) p.x, (float) p.y, (float) p.z, 0F, -1F, 0F, 1F, 1F, 1F, 1F, 35F, 10F, 12F)
            : LightManager.INSTANCE.updatePoint(id, (float) p.x, (float) p.y, (float) p.z, 1F, 1F, 1F, 1F, 6F);

        light.persistent = true;
        LightGizmo.INSTANCE.setSelectedLight(light);
        this.onSelectionChanged.run();
    }

    private void deleteLight(LightInstance light)
    {
        CALUndoManager.pushState();

        if (light.isSpot)
        {
            LightManager.INSTANCE.removeSpot(light.id);
        }
        else
        {
            LightManager.INSTANCE.removePoint(light.id);
        }

        if (LightGizmo.INSTANCE.getSelectedLight() == light)
        {
            LightGizmo.INSTANCE.setSelectedLight(null);
            this.onSelectionChanged.run();
        }
    }
}
