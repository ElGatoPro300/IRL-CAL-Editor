package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.bbs.platform.RenderApi;
import elgatopro300.irlcal.gizmo.LightGizmo;
import elgatopro300.irlcal.graphics.Icon;
import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.manager.LightInstance;
import elgatopro300.irlcal.manager.LightManager;
import elgatopro300.irlcal.manager.UndoManager;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIKeys;
import elgatopro300.irlcal.ui.UITheme;

import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/**
 * BBS CML 3.0-styled outliner sidebar managing light search, type filtering (All/Point/Spot),
 * quick creation with crisp atlas icons, color badges, visibility, and deletion.
 * Supports docking on either the left or right sidebar slot via {@code panelX}.
 */
public class LightOutlinerPanel
{
    private static final int FILTER_ALL = 0;
    private static final int FILTER_POINT = 1;
    private static final int FILTER_SPOT = 2;

    private static final int SEARCH_H = 18;
    private static final int ADD_BTN_H = 18;
    private static final int FILTER_H = 16;
    private static final int ITEM_H = 22;

    private final List<LightInstance> cachedLights = new ArrayList<>();
    private final Runnable onSelectionChanged;

    private String searchQuery = "";
    private boolean searchFocused;
    private int filterMode = FILTER_ALL;
    private int scrollY;

    public LightOutlinerPanel(Runnable onSelectionChanged)
    {
        this.onSelectionChanged = onSelectionChanged;
    }

    public boolean isSearchFocused()
    {
        return this.searchFocused;
    }

    public void render(UIContext ctx, LightInstance selected, int panelX, int panelW, int topY, int botY, int headerOffset)
    {
        if (panelW <= 0)
        {
            return;
        }

        int searchY = topY + headerOffset + 6;

        this.renderSearchBox(ctx, panelX, panelW, searchY);

        int addY = searchY + SEARCH_H + 5;

        this.renderQuickAddButtons(ctx, panelX, panelW, addY);

        int filterY = addY + ADD_BTN_H + 5;

        this.renderFilterTabs(ctx, panelX, panelW, filterY);
        this.rebuildFilteredList();

        int listStartY = filterY + FILTER_H + 6;
        int visibleHeight = Math.max(0, botY - listStartY - 8);
        int totalListHeight = this.cachedLights.size() * (ITEM_H + 2);
        int maxScroll = Math.min(0, visibleHeight - totalListHeight);

        if (this.scrollY < maxScroll)
        {
            this.scrollY = maxScroll;
        }

        ctx.batcher.clip(panelX + 2, listStartY, Math.max(0, panelW - 4), visibleHeight);

        for (int i = 0; i < this.cachedLights.size(); i++)
        {
            this.renderLightRow(ctx, this.cachedLights.get(i), selected, panelX, panelW, listStartY, visibleHeight, i);
        }

        ctx.batcher.unclip();
        this.renderScrollbar(ctx, panelX, panelW, listStartY, visibleHeight, totalListHeight);
    }

    public boolean scroll(int mx, int my, double amount, int panelX, int panelW, int headerOffset, int contentH)
    {
        if (mx < panelX || mx >= panelX + panelW || my < headerOffset)
        {
            return false;
        }

        int listStartY = headerOffset + 6 + SEARCH_H + 5 + ADD_BTN_H + 5 + FILTER_H + 6;
        int visibleHeight = Math.max(0, contentH - listStartY - 8);

        this.rebuildFilteredList();

        int totalListHeight = this.cachedLights.size() * (ITEM_H + 2);
        int maxScroll = Math.min(0, visibleHeight - totalListHeight);

        this.scrollY = Math.max(maxScroll, Math.min(0, this.scrollY + (int) (amount * 16D)));
        return true;
    }

    public boolean mouseClicked(int mx, int my, int panelX, int panelW, int headerOffset, int botY)
    {
        int searchY = headerOffset + 6;

        if (mx >= panelX + 8 && mx < panelX + panelW - 8 && my >= searchY && my < searchY + SEARCH_H)
        {
            if (!this.searchQuery.isEmpty() && mx >= panelX + panelW - 22 && mx < panelX + panelW - 8)
            {
                this.searchQuery = "";
                this.scrollY = 0;
                return true;
            }

            this.searchFocused = true;
            return true;
        }

        this.searchFocused = false;

        int addY = searchY + SEARCH_H + 5;
        int btnW = (panelW - 22) / 2;

        if (my >= addY && my < addY + ADD_BTN_H)
        {
            if (mx >= panelX + 8 && mx < panelX + 8 + btnW)
            {
                this.createQuickLight(false);
                return true;
            }

            if (mx >= panelX + 8 + btnW + 6 && mx < panelX + panelW - 8)
            {
                this.createQuickLight(true);
                return true;
            }
        }

        int filterY = addY + ADD_BTN_H + 5;

        if (SettingsEngineTabs.handleSegmentedClick(mx, my, panelX + 8, filterY, panelW - 16, FILTER_H, 3, idx ->
        {
            this.filterMode = idx;
            this.scrollY = 0;
        }))
        {
            return true;
        }

        int listStartY = filterY + FILTER_H + 6;

        if (mx >= panelX + 6 && mx < panelX + panelW - 6 && my >= listStartY && my < botY - 8)
        {
            this.rebuildFilteredList();

            int clickedIdx = (my - listStartY - this.scrollY) / (ITEM_H + 2);

            if (clickedIdx >= 0 && clickedIdx < this.cachedLights.size())
            {
                LightInstance light = this.cachedLights.get(clickedIdx);

                if (mx >= panelX + panelW - 24 && mx < panelX + panelW - 8)
                {
                    this.deleteLight(light);
                    return true;
                }

                if (mx >= panelX + panelW - 42 && mx < panelX + panelW - 26)
                {
                    UndoManager.pushState();
                    light.visible = !light.visible;
                    return true;
                }

                LightGizmo.INSTANCE.setSelectedLight(light);
                this.onSelectionChanged.run();
                return true;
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

        if (keyCode == CalInputKeys.KEY_ESCAPE || keyCode == CalInputKeys.KEY_ENTER)
        {
            this.searchFocused = false;
            return true;
        }

        if (keyCode == CalInputKeys.KEY_BACKSPACE && !this.searchQuery.isEmpty())
        {
            this.searchQuery = this.searchQuery.substring(0, this.searchQuery.length() - 1);
            this.scrollY = 0;
            return true;
        }

        return true;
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
            this.scrollY = 0;
            return true;
        }

        return false;
    }

    private void renderSearchBox(UIContext ctx, int panelX, int panelW, int searchY)
    {
        int x = panelX + 8;
        int w = panelW - 16;
        boolean hover = ctx.mouseX >= x && ctx.mouseX < x + w && ctx.mouseY >= searchY && ctx.mouseY < searchY + SEARCH_H;

        UITheme.drawInputBox(ctx, x, searchY, w, SEARCH_H, this.searchFocused, hover);

        if (Icons.SEARCH != null)
        {
            ctx.batcher.icon(
                Icons.SEARCH,
                x + 2,
                searchY + 1,
                this.searchFocused ? UITheme.primaryColor() : UITheme.TEXT_MUTED
            );
        }

        int textX = x + 20;
        int maxTextW = Math.max(12, w - 34);

        if (this.searchQuery.isEmpty())
        {
            ctx.batcher.text(UITheme.trimToWidth(UIKeys.SEARCH.get(), maxTextW), textX, searchY + 5, UITheme.TEXT_MUTED);
        }
        else
        {
            ctx.batcher.text(UITheme.trimToWidth(this.searchQuery, maxTextW), textX, searchY + 5, UITheme.TEXT_ACTIVE);

            boolean hoverClear = ctx.mouseX >= x + w - 16 && ctx.mouseX < x + w && ctx.mouseY >= searchY && ctx.mouseY < searchY + SEARCH_H;

            if (Icons.CLOSE != null)
            {
                ctx.batcher.icon(Icons.CLOSE, x + w - 16, searchY + 1, hoverClear ? UITheme.ACCENT_RED : UITheme.TEXT_MUTED);
            }
        }
    }

    private void renderQuickAddButtons(UIContext ctx, int panelX, int panelW, int addY)
    {
        int btnW = (panelW - 22) / 2;

        this.renderQuickAddButton(
            ctx,
            panelX + 8,
            addY,
            btnW,
            Icons.LIGHT,
            UIKeys.ADD_POINT_SHORT.get()
        );
        this.renderQuickAddButton(
            ctx,
            panelX + 8 + btnW + 6,
            addY,
            panelW - 16 - btnW - 6,
            Icons.FRUSTUM,
            UIKeys.ADD_SPOT_SHORT.get()
        );
    }

    private void renderQuickAddButton(UIContext ctx, int bx, int by, int bw, Icon icon, String label)
    {
        boolean hover = ctx.mouseX >= bx && ctx.mouseX < bx + bw && ctx.mouseY >= by && ctx.mouseY < by + ADD_BTN_H;

        UITheme.drawSurfaceButton(ctx, bx, by, bw, ADD_BTN_H, UITheme.ACCENT_PRIMARY, false, hover);

        int iconW = icon != null ? 16 : 0;
        int labelW = CalPlatform.textWidth(label);
        int gap = icon != null ? 2 : 0;
        int contentW = iconW + gap + labelW;

        if (icon != null && bw >= contentW + 6)
        {
            int startX = bx + (bw - contentW) / 2;

            ctx.batcher.icon(icon, startX, by + 1, hover ? UITheme.TEXT_ACTIVE : UITheme.primaryColor());
            ctx.batcher.text(label, startX + iconW + gap, by + 5, hover ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
        }
        else
        {
            String clipped = UITheme.trimToWidth(label, Math.max(8, bw - 6));

            ctx.batcher.text(clipped, bx + (bw - CalPlatform.textWidth(clipped)) / 2, by + 5, hover ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
        }
    }

    private void renderFilterTabs(UIContext ctx, int panelX, int panelW, int filterY)
    {
        String[] labels = {
            UIKeys.FILTER_ALL.get(),
            UIKeys.FILTER_POINT.get(),
            UIKeys.FILTER_SPOT.get()
        };

        SettingsEngineTabs.drawSegmentedBar(ctx, panelX + 8, filterY, panelW - 16, FILTER_H, labels, this.filterMode);
    }

    private void renderLightRow(
        UIContext ctx,
        LightInstance light,
        LightInstance selected,
        int panelX,
        int panelW,
        int listStartY,
        int visibleHeight,
        int idx
    )
    {
        int rowX = panelX + 8;
        int rowW = panelW - 16;
        int itemY = listStartY + idx * (ITEM_H + 2) + this.scrollY;
        boolean isCurrent = light == selected;
        boolean insideList = ctx.mouseY >= listStartY && ctx.mouseY < listStartY + visibleHeight;
        boolean hoverItem = insideList && ctx.mouseX >= rowX && ctx.mouseX < rowX + rowW && ctx.mouseY >= itemY && ctx.mouseY < itemY + ITEM_H;
        int bg = UITheme.isSurfaceBlur()
            ? (isCurrent ? 0x46000000 : (hoverItem ? 0x38000000 : 0x26000000))
            : (isCurrent ? UITheme.surfaceLight() : (hoverItem ? UITheme.surfaceRaised() : UITheme.surfaceDark()));

        ctx.batcher.box(rowX, itemY, rowX + rowW, itemY + ITEM_H, bg);

        if (isCurrent)
        {
            ctx.batcher.gradientH(
                rowX,
                itemY,
                rowX + rowW,
                itemY + ITEM_H,
                UITheme.withAlpha(UITheme.primaryColor(), 0.24F),
                UITheme.withAlpha(UITheme.secondaryColor(), 0.06F)
            );
            ctx.batcher.outline(rowX, itemY, rowX + rowW, itemY + ITEM_H, UITheme.interpolateColor(UITheme.outlineRaised(), UITheme.primaryColor(), 0.55F), 1);
            ctx.batcher.box(rowX, itemY + 1, rowX + 2, itemY + ITEM_H - 1, UITheme.primaryColor());
        }
        else
        {
            ctx.batcher.outline(rowX, itemY, rowX + rowW, itemY + ITEM_H, hoverItem ? UITheme.outlineRaised() : UITheme.outlineControl(), 1);
        }

        int lightCol = 0xFF000000 | ((int) (light.r * 255F) << 16) | ((int) (light.g * 255F) << 8) | (int) (light.b * 255F);
        Icon typeIcon = light.isSpot ? Icons.FRUSTUM : Icons.LIGHT;

        /* Crisp color indicator dot + vector BBS atlas icon (world billboards keep their own sprites) */
        ctx.batcher.box(rowX + 5, itemY + 7, rowX + 9, itemY + 15, lightCol);
        ctx.batcher.outline(rowX + 4, itemY + 6, rowX + 10, itemY + 16, UITheme.outlineControl(), 1);

        if (typeIcon != null)
        {
            int iconTint = light.visible ? lightCol : UITheme.TEXT_MUTED;

            ctx.batcher.icon(typeIcon, rowX + 12, itemY + 3, iconTint);
        }

        String rawLabel = (light.name == null || light.name.isEmpty()) ? ("#" + light.id) : light.name;
        int maxLabelW = Math.max(20, rowW - 72);
        String label = UITheme.trimToWidth(rawLabel, maxLabelW);
        int textCol = !light.visible ? UITheme.TEXT_MUTED : (isCurrent ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);

        ctx.batcher.text(label, rowX + 31, itemY + 7, textCol);

        int eyeX = panelX + panelW - 42;
        boolean hoverEye = insideList && ctx.mouseX >= eyeX && ctx.mouseX < eyeX + 16 && ctx.mouseY >= itemY + 2 && ctx.mouseY < itemY + ITEM_H - 2;
        int eyeCol = light.visible ? (hoverEye ? UITheme.TEXT_ACTIVE : UITheme.TEXT_SECONDARY) : UITheme.TEXT_MUTED;

        ctx.batcher.icon(light.visible ? Icons.VISIBLE : Icons.INVISIBLE, eyeX, itemY + 3, eyeCol);

        int trashX = panelX + panelW - 24;
        boolean hoverTrash = insideList && ctx.mouseX >= trashX && ctx.mouseX < trashX + 16 && ctx.mouseY >= itemY + 2 && ctx.mouseY < itemY + ITEM_H - 2;
        int trashCol = hoverTrash ? UITheme.ACCENT_RED : UITheme.TEXT_MUTED;

        ctx.batcher.icon(Icons.TRASH, trashX, itemY + 3, trashCol);
    }

    private void renderScrollbar(UIContext ctx, int panelX, int panelW, int listStartY, int visibleHeight, int totalListHeight)
    {
        if (totalListHeight <= visibleHeight || visibleHeight <= 0)
        {
            return;
        }

        int scrollbarX = panelX + panelW - 5;
        float ratio = (float) visibleHeight / totalListHeight;
        int thumbH = Math.max(16, (int) (visibleHeight * ratio));
        float scrollPercent = (float) -this.scrollY / (totalListHeight - visibleHeight);
        int thumbY = listStartY + (int) (scrollPercent * (visibleHeight - thumbH));

        ctx.batcher.box(scrollbarX, listStartY, scrollbarX + 3, listStartY + visibleHeight, UITheme.OUTLINE_SUBTLE);

        boolean hoverThumb = ctx.mouseX >= scrollbarX - 2 && ctx.mouseX < scrollbarX + 5 && ctx.mouseY >= thumbY && ctx.mouseY < thumbY + thumbH;

        ctx.batcher.box(scrollbarX, thumbY, scrollbarX + 3, thumbY + thumbH, hoverThumb ? UITheme.primaryColor() : 0x66FFFFFF);
    }

    private void rebuildFilteredList()
    {
        this.cachedLights.clear();

        if (this.filterMode == FILTER_ALL || this.filterMode == FILTER_POINT)
        {
            this.appendMatching(LightManager.INSTANCE.getPointLights());
        }

        if (this.filterMode == FILTER_ALL || this.filterMode == FILTER_SPOT)
        {
            this.appendMatching(LightManager.INSTANCE.getSpotLights());
        }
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
        UndoManager.pushState();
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
        UndoManager.pushState();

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
