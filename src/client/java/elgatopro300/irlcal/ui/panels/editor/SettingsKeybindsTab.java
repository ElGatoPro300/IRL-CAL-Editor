package elgatopro300.irlcal.ui.panels.editor;

import elgatopro300.irlcal.graphics.Icons;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;
import elgatopro300.irlcal.ui.UIContext;
import elgatopro300.irlcal.ui.UIKeys;
import elgatopro300.irlcal.ui.UITheme;
import elgatopro300.irlcal.ui.input.KeyNameHelper;
import elgatopro300.irlcal.ui.keys.KeyCombo;
import elgatopro300.irlcal.ui.keys.KeybindRegistry;

import java.util.List;

/**
 * BBS CML 3.0-styled Keybinds settings tab with collapsible category cards
 * (Editor, Timeline, Interpolations), combo recording ({@code Ctrl/Shift/Alt + Key}),
 * and per-key / global reset controls.
 */
public class SettingsKeybindsTab
{
    private static final int CARD_H = 20;
    private static final int ROW_H = 21;
    private static final int BTN_W = 104;

    private final boolean[] expanded = { true, true, false };
    private String recordingId;

    public boolean isRecording()
    {
        return this.recordingId != null;
    }

    public void cancelRecording()
    {
        this.recordingId = null;
    }

    public void render(UIContext ctx, int x, int y, int w)
    {
        int curY = y;
        String[] titles = {
            UIKeys.KEYBIND_CAT_EDITOR.get(),
            UIKeys.KEYBIND_CAT_TIMELINE.get(),
            UIKeys.KEYBIND_CAT_INTERP.get()
        };
        int[] accents = {
            UITheme.primaryColor(),
            0xFF00C896,
            UITheme.secondaryColor()
        };

        for (int cat = 0; cat < 3; cat++)
        {
            List<KeybindRegistry.Entry> entries = KeybindRegistry.byCategory(cat);
            boolean hoverHeader = this.hit(ctx.mouseX, ctx.mouseY, x, curY, w, CARD_H);

            UITheme.drawCardHeader(ctx, x, curY, w, CARD_H, titles[cat], entries.size(), this.expanded[cat], accents[cat], hoverHeader);
            curY += CARD_H + 5;

            if (!this.expanded[cat])
            {
                curY += 4;
                continue;
            }

            for (KeybindRegistry.Entry entry : entries)
            {
                boolean isRec = entry.id.equals(this.recordingId);
                int resetX = x + w - 22;
                int btnX = resetX - BTN_W - 4;
                boolean hoverBtn = this.hit(ctx.mouseX, ctx.mouseY, btnX, curY, BTN_W, 17);
                boolean hoverReset = entry.isModified() && this.hit(ctx.mouseX, ctx.mouseY, resetX, curY, 18, 17);

                ctx.batcher.text(entry.label.get(), x + 6, curY + 4, UITheme.TEXT_PRIMARY);
                UITheme.drawSurfaceButton(ctx, btnX, curY, BTN_W, 17, isRec ? UITheme.ACCENT_RED : UITheme.ACCENT_PRIMARY, isRec, hoverBtn);

                String label = isRec ? "..." : entry.current.format(KeyNameHelper::getKeyName);
                String clipped = UITheme.trimToWidth(label, BTN_W - 8);
                int tw = CalPlatform.textWidth(clipped);

                ctx.batcher.text(clipped, btnX + (BTN_W - tw) / 2, curY + 4, UITheme.TEXT_ACTIVE);

                if (entry.isModified())
                {
                    UITheme.drawIconButton(ctx, resetX, curY, 18, 17, Icons.REFRESH, hoverReset ? UITheme.TEXT_ACTIVE : UITheme.TEXT_SECONDARY, false, hoverReset);
                }

                curY += ROW_H;
            }

            curY += 6;
        }

        /* Reset All button at bottom */
        int resetAllW = 136;
        boolean hoverResetAll = this.hit(ctx.mouseX, ctx.mouseY, x, curY, resetAllW, 18);

        UITheme.drawSurfaceButton(ctx, x, curY, resetAllW, 18, UITheme.ACCENT_RED, false, hoverResetAll);
        String resetLabel = UIKeys.KEYBIND_RESET_ALL.get();
        ctx.batcher.text(resetLabel, x + (resetAllW - CalPlatform.textWidth(resetLabel)) / 2, curY + 5, hoverResetAll ? UITheme.TEXT_ACTIVE : UITheme.TEXT_PRIMARY);
    }

    public boolean mouseClicked(int mx, int my, int x, int y, int w)
    {
        int curY = y;

        for (int cat = 0; cat < 3; cat++)
        {
            List<KeybindRegistry.Entry> entries = KeybindRegistry.byCategory(cat);

            if (this.hit(mx, my, x, curY, w, CARD_H))
            {
                this.expanded[cat] = !this.expanded[cat];
                return true;
            }

            curY += CARD_H + 5;

            if (!this.expanded[cat])
            {
                curY += 4;
                continue;
            }

            for (KeybindRegistry.Entry entry : entries)
            {
                int resetX = x + w - 22;
                int btnX = resetX - BTN_W - 4;

                if (this.hit(mx, my, btnX, curY, BTN_W, 17))
                {
                    this.recordingId = entry.id;
                    return true;
                }

                if (entry.isModified() && this.hit(mx, my, resetX, curY, 18, 17))
                {
                    KeybindRegistry.reset(entry.id);
                    return true;
                }

                curY += ROW_H;
            }

            curY += 6;
        }

        if (this.hit(mx, my, x, curY, 136, 18))
        {
            KeybindRegistry.resetAll();
            return true;
        }

        this.recordingId = null;
        return false;
    }

    public boolean keyPressed(int keyCode, boolean altDown)
    {
        if (this.recordingId == null)
        {
            return false;
        }

        if (keyCode == CalInputKeys.KEY_ESCAPE)
        {
            this.recordingId = null;
            return true;
        }

        /* Ignore standalone modifier presses until the actual key is pressed */
        if (keyCode == CalInputKeys.KEY_LEFT_CONTROL || keyCode == CalInputKeys.KEY_RIGHT_CONTROL
            || keyCode == CalInputKeys.KEY_LEFT_SHIFT || keyCode == CalInputKeys.KEY_RIGHT_SHIFT
            || keyCode == CalInputKeys.KEY_LEFT_ALT || keyCode == CalInputKeys.KEY_RIGHT_ALT)
        {
            return true;
        }

        KeyCombo combo = new KeyCombo(
            keyCode,
            CalPlatform.hasControlDown(),
            CalPlatform.hasShiftDown(),
            altDown
        );

        KeybindRegistry.set(this.recordingId, combo);
        this.recordingId = null;
        return true;
    }

    private boolean hit(int mx, int my, int x, int y, int w, int h)
    {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
