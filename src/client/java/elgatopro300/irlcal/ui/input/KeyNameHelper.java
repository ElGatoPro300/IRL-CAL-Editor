package elgatopro300.irlcal.ui.input;

import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.platform.CalPlatform;

import java.util.List;

/**
 * Resolves human-readable key names and formats active key chords for UI display.
 */
public final class KeyNameHelper
{
    private KeyNameHelper()
    {}

    public static String formatPressedKeys(List<Integer> keys)
    {
        if (keys == null || keys.isEmpty())
        {
            return "None";
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < keys.size(); i++)
        {
            String name = getKeyName(keys.get(i));

            if (name != null)
            {
                if (sb.length() > 0)
                {
                    sb.append(" + ");
                }

                sb.append(name);
            }
        }

        return sb.toString();
    }

    public static String getKeyName(int key)
    {
        if (key == CalInputKeys.KEY_UNKNOWN)
        {
            return "???";
        }

        String localized = CalPlatform.localizedKeyName(key);
        if (localized != null && !localized.isEmpty())
        {
            return localized;
        }

        return switch (key)
        {
            case CalInputKeys.KEY_LEFT_CONTROL, CalInputKeys.KEY_RIGHT_CONTROL -> "Ctrl";
            case CalInputKeys.KEY_LEFT_SHIFT, CalInputKeys.KEY_RIGHT_SHIFT -> "Shift";
            case CalInputKeys.KEY_LEFT_ALT, CalInputKeys.KEY_RIGHT_ALT -> "Alt";
            case CalInputKeys.KEY_LEFT_SUPER, CalInputKeys.KEY_RIGHT_SUPER -> "Win";
            case CalInputKeys.KEY_SPACE -> "Space";
            case CalInputKeys.KEY_ENTER -> "Enter";
            case CalInputKeys.KEY_ESCAPE -> "Esc";
            case CalInputKeys.KEY_BACKSPACE -> "Backspace";
            case CalInputKeys.KEY_TAB -> "Tab";
            case CalInputKeys.KEY_DELETE -> "Delete";
            case CalInputKeys.KEY_INSERT -> "Insert";
            case CalInputKeys.KEY_HOME -> "Home";
            case CalInputKeys.KEY_END -> "End";
            case CalInputKeys.KEY_PAGE_UP -> "Page Up";
            case CalInputKeys.KEY_PAGE_DOWN -> "Page Down";
            case CalInputKeys.KEY_UP -> "Up";
            case CalInputKeys.KEY_DOWN -> "Down";
            case CalInputKeys.KEY_LEFT -> "Left";
            case CalInputKeys.KEY_RIGHT -> "Right";
            case CalInputKeys.KEY_CAPS_LOCK -> "Caps Lock";
            case CalInputKeys.KEY_SCROLL_LOCK -> "Scroll Lock";
            case CalInputKeys.KEY_NUM_LOCK -> "Num Lock";
            case CalInputKeys.KEY_PRINT_SCREEN -> "Print Screen";
            case CalInputKeys.KEY_PAUSE -> "Pause";
            default -> "Key " + key;
        };
    }
}
