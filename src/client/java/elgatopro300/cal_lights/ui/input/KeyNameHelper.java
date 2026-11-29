package elgatopro300.cal_lights.ui.input;

import net.minecraft.client.util.InputUtil;

import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Resolves human-readable GLFW key names and formats active key chords for UI display.
 */
public final class KeyNameHelper
{
    private KeyNameHelper()
    {
    }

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
        if (key == GLFW.GLFW_KEY_UNKNOWN)
        {
            return "???";
        }

        try
        {
            InputUtil.Key inputKey = InputUtil.fromKeyCode(key, 0);
            String name = inputKey.getLocalizedText().getString();

            if (name != null && !name.isEmpty() && !name.contains("key.keyboard"))
            {
                return name;
            }
        }
        catch (Throwable ignored)
        {
        }

        return switch (key)
        {
            case GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL -> "Ctrl";
            case GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT -> "Shift";
            case GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT -> "Alt";
            case GLFW.GLFW_KEY_LEFT_SUPER, GLFW.GLFW_KEY_RIGHT_SUPER -> "Win";
            case GLFW.GLFW_KEY_SPACE -> "Space";
            case GLFW.GLFW_KEY_ENTER -> "Enter";
            case GLFW.GLFW_KEY_ESCAPE -> "Esc";
            case GLFW.GLFW_KEY_BACKSPACE -> "Backspace";
            case GLFW.GLFW_KEY_TAB -> "Tab";
            case GLFW.GLFW_KEY_DELETE -> "Delete";
            case GLFW.GLFW_KEY_INSERT -> "Insert";
            case GLFW.GLFW_KEY_HOME -> "Home";
            case GLFW.GLFW_KEY_END -> "End";
            case GLFW.GLFW_KEY_PAGE_UP -> "Page Up";
            case GLFW.GLFW_KEY_PAGE_DOWN -> "Page Down";
            case GLFW.GLFW_KEY_UP -> "Up";
            case GLFW.GLFW_KEY_DOWN -> "Down";
            case GLFW.GLFW_KEY_LEFT -> "Left";
            case GLFW.GLFW_KEY_RIGHT -> "Right";
            case GLFW.GLFW_KEY_CAPS_LOCK -> "Caps Lock";
            case GLFW.GLFW_KEY_SCROLL_LOCK -> "Scroll Lock";
            case GLFW.GLFW_KEY_NUM_LOCK -> "Num Lock";
            case GLFW.GLFW_KEY_PRINT_SCREEN -> "Print Screen";
            case GLFW.GLFW_KEY_PAUSE -> "Pause";
            default ->
            {
                try
                {
                    String glfwName = GLFW.glfwGetKeyName(key, 0);

                    if (glfwName != null)
                    {
                        yield glfwName.toUpperCase();
                    }
                }
                catch (Throwable ignored)
                {
                }

                yield "Key " + key;
            }
        };
    }
}
