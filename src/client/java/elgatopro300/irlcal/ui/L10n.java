package elgatopro300.irlcal.ui;

import net.minecraft.client.MinecraftClient;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class L10n
{
    private static final Map<String, String> strings = new HashMap<>();
    private static String currentLang = null;

    public static void init()
    {
        String lang = resolveLanguage();

        if (lang.equals(currentLang))
        {
            return;
        }

        strings.clear();
        loadLang("en_us"); /* Fallback */

        if (!"en_us".equals(lang))
        {
            loadLang(lang);
        }

        currentLang = lang;
    }

    public static String resolveLanguage()
    {
        EditorSettings.INSTANCE.ensureLoaded();
        String configured = EditorSettings.INSTANCE.language;

        if (configured != null && !configured.isEmpty())
        {
            return configured.toLowerCase(Locale.ROOT);
        }

        try
        {
            MinecraftClient mc = MinecraftClient.getInstance();

            if (mc != null)
            {
                if (mc.getLanguageManager() != null && mc.getLanguageManager().getLanguage() != null)
                {
                    return mc.getLanguageManager().getLanguage().toLowerCase(Locale.ROOT);
                }

                if (mc.options != null && mc.options.language != null)
                {
                    return mc.options.language.toLowerCase(Locale.ROOT);
                }
            }
        }
        catch (Throwable ignored)
        {
            /* Keep en_us fallback when client state is unavailable */
        }

        return "en_us";
    }

    private static void loadLang(String lang)
    {
        String path = "/assets/cal/assets/strings/" + lang + ".json";

        try (InputStream is = L10n.class.getResourceAsStream(path))
        {
            if (is != null)
            {
                JsonObject json = new Gson().fromJson(new InputStreamReader(is, StandardCharsets.UTF_8), JsonObject.class);

                for (String key : json.keySet())
                {
                    strings.put(key, json.get(key).getAsString());
                }
            }
        }
        catch (Throwable ignored)
        {
        }
    }

    public static String get(String key)
    {
        init();
        return strings.getOrDefault(key, key);
    }
}
