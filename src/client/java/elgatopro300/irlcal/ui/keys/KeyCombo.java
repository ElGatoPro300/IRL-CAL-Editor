package elgatopro300.irlcal.ui.keys;

import java.util.function.IntFunction;

/**
 * Pure Domain keyboard combination (key code + Ctrl/Shift/Alt modifiers) modeled after BBS CML 3.0 {@code KeyCombo}.
 */
public final class KeyCombo
{
    public final int keyCode;
    public final boolean ctrl;
    public final boolean shift;
    public final boolean alt;

    public KeyCombo(int keyCode)
    {
        this(keyCode, false, false, false);
    }

    public KeyCombo(int keyCode, boolean ctrl, boolean shift, boolean alt)
    {
        this.keyCode = keyCode;
        this.ctrl = ctrl;
        this.shift = shift;
        this.alt = alt;
    }

    public boolean matches(int code, boolean ctrlDown, boolean shiftDown, boolean altDown)
    {
        return this.keyCode == code
            && this.ctrl == ctrlDown
            && this.shift == shiftDown
            && this.alt == altDown;
    }

    public String format(IntFunction<String> keyNameFn)
    {
        StringBuilder sb = new StringBuilder();

        if (this.ctrl)
        {
            sb.append("Ctrl+");
        }

        if (this.shift)
        {
            sb.append("Shift+");
        }

        if (this.alt)
        {
            sb.append("Alt+");
        }

        sb.append(keyNameFn.apply(this.keyCode));
        return sb.toString();
    }

    public String serialize()
    {
        return this.keyCode + ":" + (this.ctrl ? "1" : "0") + (this.shift ? "1" : "0") + (this.alt ? "1" : "0");
    }

    public static KeyCombo deserialize(String raw)
    {
        if (raw == null || raw.isEmpty())
        {
            return null;
        }

        String[] parts = raw.split(":");

        if (parts.length < 2 || parts[1].length() < 3)
        {
            return null;
        }

        try
        {
            int code = Integer.parseInt(parts[0]);
            boolean ctrl = parts[1].charAt(0) == '1';
            boolean shift = parts[1].charAt(1) == '1';
            boolean alt = parts[1].charAt(2) == '1';

            return new KeyCombo(code, ctrl, shift, alt);
        }
        catch (NumberFormatException ignored)
        {
            return null;
        }
    }

    @Override
    public boolean equals(Object o)
    {
        if (!(o instanceof KeyCombo other))
        {
            return false;
        }

        return this.keyCode == other.keyCode
            && this.ctrl == other.ctrl
            && this.shift == other.shift
            && this.alt == other.alt;
    }

    @Override
    public int hashCode()
    {
        int h = this.keyCode * 31;

        h = h * 31 + (this.ctrl ? 1 : 0);
        h = h * 31 + (this.shift ? 1 : 0);
        h = h * 31 + (this.alt ? 1 : 0);
        return h;
    }
}
