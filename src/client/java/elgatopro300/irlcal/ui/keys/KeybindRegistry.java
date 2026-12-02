package elgatopro300.irlcal.ui.keys;

import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.ui.EditorSettings;
import elgatopro300.irlcal.ui.IKey;
import elgatopro300.irlcal.ui.UIKeys;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Centralized BBS CML 3.0-styled keybind registry supporting modifier combos,
 * categories (Editor, Timeline, Interpolations), conflict checks, and JSON persistence.
 */
public final class KeybindRegistry
{
    public static final int CAT_EDITOR = 0;
    public static final int CAT_TIMELINE = 1;
    public static final int CAT_INTERP = 2;

    public static final String PLAY_PAUSE = "play_pause";
    public static final String ADD_KEYFRAME = "add_keyframe";
    public static final String DELETE_KEYFRAME = "delete_keyframe";
    public static final String TOGGLE_CURVE_MODE = "toggle_curve_mode";
    public static final String UNDO = "undo";
    public static final String REDO = "redo";
    public static final String COPY = "copy";
    public static final String PASTE = "paste";
    public static final String SELECT_ALL = "select_all";
    public static final String TOGGLE_PANELS = "toggle_panels";
    public static final String SAVE_LIGHTS = "save_lights";
    public static final String INTERP_LINEAR = "interp_linear";
    public static final String INTERP_STEP = "interp_step";
    public static final String INTERP_CONSTANT = "interp_constant";
    public static final String INTERP_CUBIC = "interp_cubic";
    public static final String INTERP_QUAD = "interp_quad";
    public static final String INTERP_SINE = "interp_sine";
    public static final String INTERP_BOUNCE = "interp_bounce";

    private static final Map<String, Entry> ENTRIES = new LinkedHashMap<>();

    static
    {
        register(UNDO, CAT_EDITOR, UIKeys.KEY_UNDO, new KeyCombo(CalInputKeys.KEY_Z, true, false, false));
        register(REDO, CAT_EDITOR, UIKeys.KEY_REDO, new KeyCombo(CalInputKeys.KEY_Y, true, false, false));
        register(COPY, CAT_EDITOR, UIKeys.KEY_COPY, new KeyCombo(CalInputKeys.KEY_C, true, false, false));
        register(PASTE, CAT_EDITOR, UIKeys.KEY_PASTE, new KeyCombo(CalInputKeys.KEY_V, true, false, false));
        register(SELECT_ALL, CAT_EDITOR, UIKeys.KEY_SELECT_ALL, new KeyCombo(CalInputKeys.KEY_A, true, false, false));
        register(TOGGLE_PANELS, CAT_EDITOR, UIKeys.KEY_TOGGLE_PANELS, new KeyCombo(72 /* H */));
        register(SAVE_LIGHTS, CAT_EDITOR, UIKeys.SAVE, new KeyCombo(CalInputKeys.KEY_S, true, false, false));

        register(PLAY_PAUSE, CAT_TIMELINE, UIKeys.KEY_PLAY_PAUSE, new KeyCombo(CalInputKeys.KEY_SPACE));
        register(ADD_KEYFRAME, CAT_TIMELINE, UIKeys.KEY_ADD_KEYFRAME, new KeyCombo(CalInputKeys.KEY_V));
        register(DELETE_KEYFRAME, CAT_TIMELINE, UIKeys.KEY_DELETE_KEYFRAME, new KeyCombo(CalInputKeys.KEY_DELETE));
        register(TOGGLE_CURVE_MODE, CAT_TIMELINE, UIKeys.TIMELINE_CURVE_MODE, new KeyCombo(CalInputKeys.KEY_G));

        register(INTERP_LINEAR, CAT_INTERP, UIKeys.INTERP_LINEAR_KEY, new KeyCombo(CalInputKeys.KEY_L));
        register(INTERP_STEP, CAT_INTERP, UIKeys.INTERP_STEP_KEY, new KeyCombo(CalInputKeys.KEY_P));
        register(INTERP_CONSTANT, CAT_INTERP, UIKeys.INTERP_CONST_KEY, new KeyCombo(CalInputKeys.KEY_T));
        register(INTERP_CUBIC, CAT_INTERP, UIKeys.INTERP_CUBIC_KEY, new KeyCombo(CalInputKeys.KEY_C));
        register(INTERP_QUAD, CAT_INTERP, UIKeys.INTERP_QUAD_KEY, new KeyCombo(CalInputKeys.KEY_Q));
        register(INTERP_SINE, CAT_INTERP, UIKeys.INTERP_SINE_KEY, new KeyCombo(CalInputKeys.KEY_I));
        register(INTERP_BOUNCE, CAT_INTERP, UIKeys.INTERP_BOUNCE_KEY, new KeyCombo(CalInputKeys.KEY_O));
    }

    private KeybindRegistry()
    {
    }

    private static void register(String id, int category, IKey label, KeyCombo defaultCombo)
    {
        ENTRIES.put(id, new Entry(id, category, label, defaultCombo));
    }

    public static List<Entry> byCategory(int category)
    {
        List<Entry> list = new ArrayList<>();

        for (Entry e : ENTRIES.values())
        {
            if (e.category == category)
            {
                list.add(e);
            }
        }

        return list;
    }

    public static KeyCombo get(String id)
    {
        Entry e = ENTRIES.get(id);

        return e != null ? e.current : null;
    }

    public static boolean matches(String id, int keyCode, boolean ctrl, boolean shift, boolean alt)
    {
        KeyCombo combo = get(id);

        return combo != null && combo.matches(keyCode, ctrl, shift, alt);
    }

    public static void set(String id, KeyCombo combo)
    {
        Entry e = ENTRIES.get(id);

        if (e == null || combo == null)
        {
            return;
        }

        e.current = combo;
        syncToLegacySettings(id, combo);
        EditorSettings.INSTANCE.keybindsData = serialize();
        EditorSettings.INSTANCE.save();
    }

    public static void reset(String id)
    {
        Entry e = ENTRIES.get(id);

        if (e != null)
        {
            set(id, e.defaultCombo);
        }
    }

    public static void resetAll()
    {
        for (Entry e : ENTRIES.values())
        {
            e.current = e.defaultCombo;
            syncToLegacySettings(e.id, e.defaultCombo);
        }

        EditorSettings.INSTANCE.keybindsData = serialize();
        EditorSettings.INSTANCE.save();
    }

    public static String serialize()
    {
        StringBuilder sb = new StringBuilder();

        for (Entry e : ENTRIES.values())
        {
            if (sb.length() > 0)
            {
                sb.append(";");
            }

            sb.append(e.id).append("=").append(e.current.serialize());
        }

        return sb.toString();
    }

    public static void deserialize(String raw)
    {
        if (raw == null || raw.isEmpty())
        {
            return;
        }

        for (String pair : raw.split(";"))
        {
            int eq = pair.indexOf('=');

            if (eq <= 0)
            {
                continue;
            }

            String id = pair.substring(0, eq);
            KeyCombo combo = KeyCombo.deserialize(pair.substring(eq + 1));
            Entry e = ENTRIES.get(id);

            if (e != null && combo != null)
            {
                e.current = combo;
                syncToLegacySettings(id, combo);
            }
        }
    }

    private static void syncToLegacySettings(String id, KeyCombo combo)
    {
        switch (id)
        {
            case PLAY_PAUSE -> EditorSettings.INSTANCE.keyPlayPause = combo.keyCode;
            case ADD_KEYFRAME -> EditorSettings.INSTANCE.keyAddKeyframe = combo.keyCode;
            case DELETE_KEYFRAME -> EditorSettings.INSTANCE.keyDeleteKeyframe = combo.keyCode;
            case INTERP_LINEAR -> EditorSettings.INSTANCE.keyInterpLinear = combo.keyCode;
            case INTERP_STEP -> EditorSettings.INSTANCE.keyInterpStep = combo.keyCode;
            case INTERP_CONSTANT -> EditorSettings.INSTANCE.keyInterpConstant = combo.keyCode;
            case INTERP_CUBIC -> EditorSettings.INSTANCE.keyInterpCubic = combo.keyCode;
            case INTERP_QUAD -> EditorSettings.INSTANCE.keyInterpQuad = combo.keyCode;
            case INTERP_SINE -> EditorSettings.INSTANCE.keyInterpSine = combo.keyCode;
            case INTERP_BOUNCE -> EditorSettings.INSTANCE.keyInterpBounce = combo.keyCode;
            default -> {}
        }
    }

    public static final class Entry
    {
        public final String id;
        public final int category;
        public final IKey label;
        public final KeyCombo defaultCombo;
        public KeyCombo current;

        Entry(String id, int category, IKey label, KeyCombo defaultCombo)
        {
            this.id = id;
            this.category = category;
            this.label = label;
            this.defaultCombo = defaultCombo;
            this.current = defaultCombo;
        }

        public boolean isModified()
        {
            return !this.current.equals(this.defaultCombo);
        }
    }
}
