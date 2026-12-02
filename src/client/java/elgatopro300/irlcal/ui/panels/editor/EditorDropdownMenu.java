package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.graphics.CLIcon;
import elgatopro300.irlcal.graphics.CalLightsIcons;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.CALTheme;
import elgatopro300.irlcal.ui.CLUIContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable BBS CML 3.0-styled dropdown menu with 16x16 icons, checkmarks,
 * dividers, right-aligned keyboard shortcut hints, and danger highlighting.
 */
public class EditorDropdownMenu
{
    public static final int ITEM_H = 18;
    public static final int SEP_H = 5;
    private static final int MIN_W = 148;
    private static final int PAD_X = 6;

    private final List<Entry> entries = new ArrayList<>();

    public EditorDropdownMenu clear()
    {
        this.entries.clear();
        return this;
    }

    public EditorDropdownMenu action(CLIcon icon, String label, String shortcut, boolean danger, Runnable onClick)
    {
        this.entries.add(new Entry(false, icon, label, shortcut, false, false, danger, onClick));
        return this;
    }

    public EditorDropdownMenu toggle(String label, boolean checked, String shortcut, Runnable onClick)
    {
        this.entries.add(new Entry(false, null, label, shortcut, true, checked, false, onClick));
        return this;
    }

    public EditorDropdownMenu separator()
    {
        this.entries.add(new Entry(true, null, "", "", false, false, false, null));
        return this;
    }

    public boolean isEmpty()
    {
        return this.entries.isEmpty();
    }

    public int computeWidth()
    {
        int width = MIN_W;

        for (Entry entry : this.entries)
        {
            if (entry.separator)
            {
                continue;
            }

            int rowW = 26 + CalPlatform.textWidth(entry.label) + 12;

            if (entry.shortcut != null && !entry.shortcut.isEmpty())
            {
                rowW += CalPlatform.textWidth(entry.shortcut) + 14;
            }

            if (rowW > width)
            {
                width = rowW;
            }
        }

        return width;
    }

    public int computeHeight()
    {
        int h = 4;

        for (Entry entry : this.entries)
        {
            h += entry.separator ? SEP_H : ITEM_H;
        }

        return h;
    }

    public void render(CLUIContext ctx, int x, int y)
    {
        if (this.entries.isEmpty())
        {
            return;
        }

        int w = this.computeWidth();
        int h = this.computeHeight();

        CALTheme.drawContextMenuPanel(ctx, x, y, w, h);

        int curY = y + 2;

        for (Entry entry : this.entries)
        {
            if (entry.separator)
            {
                CALTheme.drawDividerH(ctx, x + 6, curY + 2, w - 12);
                curY += SEP_H;
                continue;
            }

            boolean hover = ctx.mouseX >= x + 1 && ctx.mouseX < x + w - 1
                && ctx.mouseY >= curY && ctx.mouseY < curY + ITEM_H;

            if (hover)
            {
                int barCol = entry.danger ? CALTheme.ACCENT_RED : CALTheme.primaryColor();

                ctx.batcher.box(x + 2, curY, x + w - 2, curY + ITEM_H, CALTheme.surfaceLight());
                ctx.batcher.gradientH(
                    x + 2,
                    curY,
                    x + w - 2,
                    curY + ITEM_H,
                    CALTheme.withAlpha(barCol, 0.22F),
                    CALTheme.withAlpha(barCol, 0.04F)
                );
                ctx.batcher.box(x + 2, curY + 1, x + 4, curY + ITEM_H - 1, barCol);
            }

            CLIcon drawIcon = entry.toggle
                ? (entry.checked ? CalLightsIcons.CHECKMARK : null)
                : entry.icon;

            if (drawIcon != null)
            {
                int iconTint = entry.danger
                    ? (hover ? CALTheme.ACCENT_RED : CALTheme.TEXT_SECONDARY)
                    : (entry.toggle && entry.checked ? CALTheme.primaryColor() : (hover ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_SECONDARY));

                ctx.batcher.icon(drawIcon, x + PAD_X, curY + (ITEM_H - drawIcon.h) / 2, iconTint);
            }

            int textColor = entry.danger
                ? (hover ? CALTheme.ACCENT_RED : CALTheme.TEXT_PRIMARY)
                : (hover ? CALTheme.TEXT_ACTIVE : CALTheme.TEXT_PRIMARY);

            ctx.batcher.text(entry.label, x + 26, curY + 5, textColor);

            if (entry.shortcut != null && !entry.shortcut.isEmpty())
            {
                int sw = CalPlatform.textWidth(entry.shortcut);

                ctx.batcher.text(entry.shortcut, x + w - sw - 8, curY + 5, CALTheme.TEXT_MUTED);
            }

            curY += ITEM_H;
        }
    }

    public boolean mouseClicked(int mx, int my, int x, int y)
    {
        if (this.entries.isEmpty())
        {
            return false;
        }

        int w = this.computeWidth();
        int h = this.computeHeight();

        if (mx < x || mx >= x + w || my < y || my >= y + h)
        {
            return false;
        }

        int curY = y + 2;

        for (Entry entry : this.entries)
        {
            int step = entry.separator ? SEP_H : ITEM_H;

            if (!entry.separator && my >= curY && my < curY + ITEM_H)
            {
                if (entry.onClick != null)
                {
                    entry.onClick.run();
                }

                return true;
            }

            curY += step;
        }

        return true;
    }

    private record Entry(
        boolean separator,
        CLIcon icon,
        String label,
        String shortcut,
        boolean toggle,
        boolean checked,
        boolean danger,
        Runnable onClick
    )
    {
    }
}
