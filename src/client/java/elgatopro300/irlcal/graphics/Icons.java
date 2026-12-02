package elgatopro300.irlcal.graphics;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Icon registry matching BBS CML 3.0's {@code icons.png} + {@code icons_extra.png}
 * atlases alongside CAL light &amp; flare textures.
 */
public class Icons
{
    public static final Map<String, Icon> ALL_ICONS = new HashMap<>();
    public static final Icon NONE = new Icon(null, "none", 0, 0);

    public static Texture ICONS_TEXTURE;
    public static Texture ICONS_EXTRA_TEXTURE;
    public static Texture FLARE_TEXTURE;
    public static Texture FLARE_GLOW_TEXTURE;
    public static Texture FLARE_RAY_TEXTURE;
    public static Texture POINT_LIGHT_STATIC_TEXTURE;
    public static Texture POINT_LIGHT_TINT_TEXTURE;
    public static Texture SPOT_LIGHT_STATIC_TEXTURE;
    public static Texture SPOT_LIGHT_TINT_TEXTURE;

    /* CAL custom light & gizmo icons */
    public static Icon POINT_LIGHT;
    public static Icon SPOT_LIGHT;
    public static Icon GIZMO;

    /* Row y=0 */
    public static Icon GEAR;
    public static Icon MORE;
    public static Icon SAVED;
    public static Icon SAVE;
    public static Icon ADD;
    public static Icon DUPE;
    public static Icon REMOVE;
    public static Icon POSE;
    public static Icon FILTER;
    public static Icon MOVE_UP;
    public static Icon MOVE_DOWN;
    public static Icon LOCKED;
    public static Icon UNLOCKED;
    public static Icon COPY;
    public static Icon PASTE;
    public static Icon CUT;
    public static Icon REFRESH;

    /* Row y=16 */
    public static Icon DOWNLOAD;
    public static Icon UPLOAD;
    public static Icon SERVER;
    public static Icon FOLDER;
    public static Icon IMAGE;
    public static Icon EDIT;
    public static Icon MATERIAL;
    public static Icon CLOSE;
    public static Icon LIMB;
    public static Icon CODE;
    public static Icon MOVE_LEFT;
    public static Icon MOVE_RIGHT;
    public static Icon HELP;
    public static Icon LEFT_HANDLE;
    public static Icon MAIN_HANDLE;
    public static Icon RIGHT_HANDLE;
    public static Icon REVERSE;
    public static Icon BLOCK;

    /* Row y=32 */
    public static Icon FAVORITE;
    public static Icon VISIBLE;
    public static Icon INVISIBLE;
    public static Icon PLAY;
    public static Icon PAUSE;
    public static Icon MAXIMIZE;
    public static Icon MINIMIZE;
    public static Icon STOP;
    public static Icon FULLSCREEN;
    public static Icon ALL_DIRECTIONS;
    public static Icon SPHERE;
    public static Icon SHIFT_TO;
    public static Icon SHIFT_FORWARD;
    public static Icon SHIFT_BACKWARD;
    public static Icon MOVE_TO;
    public static Icon GRAPH;

    /* Row y=48 */
    public static Icon WRENCH;
    public static Icon EXCLAMATION;
    public static Icon LEFTLOAD;
    public static Icon RIGHTLOAD;
    public static Icon BUBBLE;
    public static Icon FILE;
    public static Icon PROCESSOR;
    public static Icon MAZE;
    public static Icon BOOKMARK;
    public static Icon SOUND;
    public static Icon SEARCH;
    public static Icon CYLINDER;
    public static Icon LINE;
    public static Icon REDO;
    public static Icon UNDO;
    public static Icon CONSOLE;

    /* Row y=64 */
    public static Icon IN;
    public static Icon OUT;
    public static Icon PROPERTIES;
    public static Icon FONT;
    public static Icon FRUSTUM;
    public static Icon FRAME_NEXT;
    public static Icon FRAME_PREV;
    public static Icon FORWARD;
    public static Icon BACKWARD;
    public static Icon PLANE;
    public static Icon HELICOPTER;
    public static Icon ORBIT;
    public static Icon CURVES;
    public static Icon ENVELOPE;
    public static Icon PLAYER;
    public static Icon TRASH;

    /* Row y=80 */
    public static Icon YOUTUBE;
    public static Icon TWITTER;
    public static Icon CHICKEN;
    public static Icon SPRAY;
    public static Icon BUCKET;
    public static Icon TREE;
    public static Icon CROPS;
    public static Icon SLAB;
    public static Icon STAIR;
    public static Icon GLOBE;
    public static Icon BULLET;
    public static Icon PARTICLE;
    public static Icon SCENE;
    public static Icon EDITOR;
    public static Icon LOOKING;
    public static Icon EXTERNAL;

    /* Row y=96 */
    public static Icon FILM;
    public static Icon OUTLINE;
    public static Icon BRICKS;
    public static Icon CONVERT;
    public static Icon JOYSTICK;
    public static Icon CUP;
    public static Icon CHECKMARK;
    public static Icon STRUCTURE;
    public static Icon ARC;
    public static Icon LIST;
    public static Icon SETTINGS;
    public static Icon GALLERY;
    public static Icon EXCHANGE;
    public static Icon ARROW_UP;
    public static Icon ARROW_DOWN;
    public static Icon ARROW_RIGHT;

    /* Row y=112 */
    public static Icon ARROW_LEFT;
    public static Icon HEART;
    public static Icon SHARD;
    public static Icon POINTER;
    public static Icon SNOWFLAKE;
    public static Icon OUTLINE_SPHERE;
    public static Icon CAMERA;
    public static Icon FADING;
    public static Icon TIME;
    public static Icon LIGHT;
    public static Icon KEY_CAP;
    public static Icon LEFT_STICK;
    public static Icon RIGHT_STICK;
    public static Icon TRIGGER;
    public static Icon KEY;
    public static Icon VOICE;

    /* Row y=128 */
    public static Icon TWITCH;
    public static Icon BILIBILI;
    public static Icon TIKTOK;
    public static Icon LINK;
    public static Icon USER;
    public static Icon MORPH;
    public static Icon SCALE;
    public static Icon X;
    public static Icon Y;
    public static Icon Z;
    public static Icon VIDEO_CAMERA;
    public static Icon COLOR;
    public static Icon CLIP_HANLDE_LEFT;
    public static Icon CLIP_HANLDE_RIGHT;
    public static Icon ACTION;
    public static Icon DROP;
    public static Icon ONION_SKIN;

    /* Row y=144 */
    public static Icon SUN;
    public static Icon STOPWATCH;
    public static Icon HEART_ALT;
    public static Icon SKULL;
    public static Icon SHAPES;
    public static Icon SQUARE;
    public static Icon TRIANGLE;
    public static Icon DIAMOND;
    public static Icon CIRCLE;
    public static Icon TRI_STAR;
    public static Icon FOUR_STAR;
    public static Icon FIVE_STAR;
    public static Icon SIX_STAR;
    public static Icon LIKE;
    public static Icon DISLIKE;
    public static Icon LAYOUT;

    /* Row y=160 */
    public static Icon HORIZONTAL;
    public static Icon VERTICAL;
    public static Icon IK;
    public static Icon PHYSICS;
    public static Icon EYEDROPPER;
    public static Icon MODEL_EDITOR;
    public static Icon GEOMETRY_EDITOR;
    public static Icon WARNING;
    public static Icon HORIZONTAL_ARROW;
    public static Icon VERTICAL_ARROW;
    public static Icon INVENTORY;
    public static Icon SPACE_GLOBAL;
    public static Icon SPACE_LOCAL;
    public static Icon SPACE_VIEW;
    public static Icon SPACE_PARENT;
    public static Icon BRUSH;
    public static Icon ERASER;

    /* Row y=176 */
    public static Icon DROPPER;
    public static Icon DEGRADED;
    public static Icon HELMET;
    public static Icon CHESTPLATE;
    public static Icon LEGINGS;
    public static Icon BOOTS;
    public static Icon NEWSPAPER;
    public static Icon PICKAXE;
    public static Icon SWORD;
    public static Icon DISCORD;
    public static Icon IMAGEN;
    public static Icon MOON;

    /* Easing & interpolation rows y=208, 224, 240 */
    public static Icon INTERP_LINEAR;
    public static Icon INTERP_CONST;
    public static Icon INTERP_STEP;
    public static Icon INTERP_QUAD_INOUT;
    public static Icon INTERP_CUBIC_INOUT;
    public static Icon INTERP_QUART_INOUT;
    public static Icon INTERP_QUINT_INOUT;
    public static Icon INTERP_EXP_INOUT;
    public static Icon INTERP_BACK_INOUT;
    public static Icon INTERP_ELASTIC_INOUT;
    public static Icon INTERP_BOUNCE_INOUT;
    public static Icon INTERP_SINE_INOUT;
    public static Icon INTERP_CIRCLE_INOUT;
    public static Icon INTERP_BEZIER;
    public static Icon INTERP_AKIMA;
    public static Icon INTERP_MAKIMA;

    public static Icon INTERP_CUBIC;
    public static Icon INTERP_HERMITE;
    public static Icon INTERP_TCB;
    public static Icon INTERP_QUAD_OUT;
    public static Icon INTERP_CUBIC_OUT;
    public static Icon INTERP_QUART_OUT;
    public static Icon INTERP_QUINT_OUT;
    public static Icon INTERP_EXP_OUT;
    public static Icon INTERP_BACK_OUT;
    public static Icon INTERP_ELASTIC_OUT;
    public static Icon INTERP_BOUNCE_OUT;
    public static Icon INTERP_SINE_OUT;
    public static Icon INTERP_CIRCLE_OUT;
    public static Icon INTERP_BSPLINE;
    public static Icon INTERP_MONOTONE;

    public static Icon INTERP_NURBS;
    public static Icon INTERP_SMOOTHSTEP;
    public static Icon INTERP_SMOOTHERSTEP;
    public static Icon INTERP_QUAD_IN;
    public static Icon INTERP_CUBIC_IN;
    public static Icon INTERP_QUART_IN;
    public static Icon INTERP_QUINT_IN;
    public static Icon INTERP_EXP_IN;
    public static Icon INTERP_BACK_IN;
    public static Icon INTERP_ELASTIC_IN;
    public static Icon INTERP_BOUNCE_IN;
    public static Icon INTERP_SINE_IN;
    public static Icon INTERP_CIRCLE_IN;

    /* Extra 64x64 atlas (icons_extra.png) */
    public static Icon CHECKBOARD;
    public static Icon DISABLED;
    public static Icon CURSOR;
    public static Icon KEY_CAP_LEFT;
    public static Icon KEY_CAP_REPEATABLE;
    public static Icon KEY_CAP_RIGHT;
    public static Icon MOUSE_LMB;
    public static Icon MOUSE_RMB;
    public static Icon MOUSE_BODY;

    public static void init()
    {
        ALL_ICONS.clear();
        initTextures();
        initCustomIcons();
        initPrimaryIcons();
        initExtendedIcons();
        initInterpIcons();
        initExtraIcons();
    }

    private static void initTextures()
    {
        ICONS_TEXTURE = loadTexture("icons.png", true, true);
        ICONS_EXTRA_TEXTURE = loadTexture("icons_extra.png", true, true);
        FLARE_TEXTURE = loadTexture("flare.png", false, false);
        FLARE_GLOW_TEXTURE = loadTexture("flare_glow.png", false, false);
        FLARE_RAY_TEXTURE = loadTexture("flare_ray.png", false, false);
        POINT_LIGHT_STATIC_TEXTURE = loadTexture("point_texture_static.png", true, true);
        POINT_LIGHT_TINT_TEXTURE = loadTexture("point_texture_tint.png", true, true);
        SPOT_LIGHT_STATIC_TEXTURE = loadTexture("spot_texture_static.png", true, true);
        SPOT_LIGHT_TINT_TEXTURE = loadTexture("spot_texture_tint.png", true, true);
    }

    private static Texture loadTexture(String fileName, boolean nearest, boolean required)
    {
        InputStream stream = Icons.class.getResourceAsStream("/assets/cal/assets/textures/" + fileName);

        if (stream == null)
        {
            stream = Icons.class.getResourceAsStream("/assets/cal/textures/" + fileName);
        }

        if (stream == null)
        {
            if (required)
            {
                throw new RuntimeException("Could not find " + fileName + " resource in classpath!");
            }

            return null;
        }

        return new Texture(stream, nearest);
    }

    private static void initCustomIcons()
    {
        POINT_LIGHT = register("point_light", new Icon(POINT_LIGHT_STATIC_TEXTURE, POINT_LIGHT_TINT_TEXTURE, 0, 0, 16, 16));
        SPOT_LIGHT = register("spot_light", new Icon(SPOT_LIGHT_STATIC_TEXTURE, SPOT_LIGHT_TINT_TEXTURE, 0, 0, 16, 16));
        GIZMO = register("gizmo", new Icon(ICONS_TEXTURE, "gizmo", 0, 32));
    }

    private static void initPrimaryIcons()
    {
        GEAR = reg("gear", 0, 0);
        MORE = reg("more", 16, 0);
        SAVED = reg("saved", 32, 0);
        SAVE = reg("save", 48, 0);
        ADD = reg("add", 64, 0);
        DUPE = reg("dupe", 80, 0);
        REMOVE = reg("remove", 96, 0);
        POSE = reg("pose", 112, 0);
        FILTER = reg("filter", 128, 0);
        MOVE_UP = reg("move_up", 144, 0, 16, 8);
        MOVE_DOWN = reg("move_down", 144, 8, 16, 8);
        LOCKED = reg("locked", 160, 0);
        UNLOCKED = reg("unlocked", 176, 0);
        COPY = reg("copy", 192, 0);
        PASTE = reg("paste", 208, 0);
        CUT = reg("cut", 224, 0);
        REFRESH = reg("refresh", 240, 0);

        DOWNLOAD = reg("download", 0, 16);
        UPLOAD = reg("upload", 16, 16);
        SERVER = reg("server", 32, 16);
        FOLDER = reg("folder", 48, 16);
        IMAGE = reg("image", 64, 16);
        EDIT = reg("edit", 80, 16);
        MATERIAL = reg("material", 96, 16);
        CLOSE = reg("close", 112, 16);
        LIMB = reg("limb", 128, 16);
        CODE = reg("code", 144, 16);
        MOVE_LEFT = reg("move_left", 146, 16, 6, 16);
        MOVE_RIGHT = reg("move_right", 152, 16, 6, 16);
        HELP = reg("help", 160, 16);
        LEFT_HANDLE = reg("left_handle", 176, 16);
        MAIN_HANDLE = reg("main_handle", 192, 16);
        RIGHT_HANDLE = reg("right_handle", 208, 16);
        REVERSE = reg("reverse", 224, 16);
        BLOCK = reg("block", 240, 16);

        FAVORITE = reg("favorite", 0, 32);
        VISIBLE = reg("visible", 16, 32);
        INVISIBLE = reg("invisible", 32, 32);
        PLAY = reg("play", 48, 32);
        PAUSE = reg("pause", 64, 32);
        MAXIMIZE = reg("maximize", 80, 32);
        MINIMIZE = reg("minimize", 96, 32);
        STOP = reg("stop", 112, 32);
        FULLSCREEN = reg("fullscreen", 128, 32);
        ALL_DIRECTIONS = reg("all_directions", 144, 32);
        SPHERE = reg("sphere", 160, 32);
        SHIFT_TO = reg("shift_to", 176, 32);
        SHIFT_FORWARD = reg("shift_forward", 192, 32);
        SHIFT_BACKWARD = reg("shift_backward", 208, 32);
        MOVE_TO = reg("move_to", 224, 32);
        GRAPH = reg("graph", 240, 32);

        WRENCH = reg("wrench", 0, 48);
        EXCLAMATION = reg("exclamation", 16, 48);
        LEFTLOAD = reg("leftload", 32, 48);
        RIGHTLOAD = reg("rightload", 48, 48);
        BUBBLE = reg("bubble", 64, 48);
        FILE = reg("file", 80, 48);
        PROCESSOR = reg("processor", 96, 48);
        MAZE = reg("maze", 112, 48);
        BOOKMARK = reg("bookmark", 128, 48);
        SOUND = reg("sound", 144, 48);
        SEARCH = reg("search", 160, 48);
        CYLINDER = reg("cylinder", 176, 48);
        LINE = reg("line", 192, 48);
        REDO = reg("redo", 208, 48);
        UNDO = reg("undo", 224, 48);
        CONSOLE = reg("console", 240, 48);

        IN = reg("in", 0, 64);
        OUT = reg("out", 16, 64);
        PROPERTIES = reg("properties", 32, 64);
        FONT = reg("font", 48, 64);
        FRUSTUM = reg("frustum", 64, 64);
        FRAME_NEXT = reg("frame_next", 80, 64);
        FRAME_PREV = reg("frame_prev", 96, 64);
        FORWARD = reg("forward", 112, 64);
        BACKWARD = reg("backward", 128, 64);
        PLANE = reg("plane", 144, 64);
        HELICOPTER = reg("helicopter", 160, 64);
        ORBIT = reg("orbit", 176, 64);
        CURVES = reg("curves", 192, 64);
        ENVELOPE = reg("envelope", 208, 64);
        PLAYER = reg("player", 224, 64);
        TRASH = reg("trash", 240, 64);

        YOUTUBE = reg("youtube", 0, 80);
        TWITTER = reg("twitter", 16, 80);
        CHICKEN = reg("chicken", 32, 80);
        SPRAY = reg("spray", 48, 80);
        BUCKET = reg("bucket", 64, 80);
        TREE = reg("tree", 80, 80);
        CROPS = reg("crops", 96, 80);
        SLAB = reg("slab", 112, 80);
        STAIR = reg("stair", 128, 80);
        GLOBE = reg("globe", 144, 80);
        BULLET = reg("bullet", 160, 80);
        PARTICLE = reg("particle", 176, 80);
        SCENE = reg("scene", 192, 80);
        EDITOR = reg("editor", 208, 80);
        LOOKING = reg("looking", 224, 80);
        EXTERNAL = reg("external", 240, 80);

        FILM = reg("film", 0, 96);
        OUTLINE = reg("outline", 16, 96);
        BRICKS = reg("bricks", 32, 96);
        CONVERT = reg("convert", 48, 96);
        JOYSTICK = reg("joystick", 64, 96);
        CUP = reg("cup", 80, 96);
        CHECKMARK = reg("checkmark", 96, 96);
        STRUCTURE = reg("structure", 112, 96);
        ARC = reg("arc", 128, 96);
        LIST = reg("list", 144, 96);
        SETTINGS = reg("settings", 160, 96);
        GALLERY = reg("gallery", 176, 96);
        EXCHANGE = reg("exchange", 192, 96);
        ARROW_UP = reg("arrow_up", 208, 96);
        ARROW_DOWN = reg("arrow_down", 224, 96);
        ARROW_RIGHT = reg("arrow_right", 240, 96);

        ARROW_LEFT = reg("arrow_left", 0, 112);
        HEART = reg("heart", 16, 112);
        SHARD = reg("shard", 32, 112);
        POINTER = reg("pointer", 48, 112);
        SNOWFLAKE = reg("snowflake", 64, 112);
        OUTLINE_SPHERE = reg("outline_sphere", 80, 112);
        CAMERA = reg("camera", 96, 112);
        FADING = reg("fading", 112, 112);
        TIME = reg("time", 128, 112);
        LIGHT = reg("light", 144, 112);
        KEY_CAP = reg("key_cap", 160, 112);
        LEFT_STICK = reg("left_stick", 176, 112);
        RIGHT_STICK = reg("right_stick", 192, 112);
        TRIGGER = reg("trigger", 208, 112);
        KEY = reg("key", 224, 112);
        VOICE = reg("voice", 240, 112);
    }

    private static void initExtendedIcons()
    {
        TWITCH = reg("twitch", 0, 128);
        BILIBILI = reg("bilibili", 16, 128);
        TIKTOK = reg("tiktok", 32, 128);
        LINK = reg("link", 48, 128);
        USER = reg("user", 64, 128);
        MORPH = reg("morph", 80, 128);
        SCALE = reg("scale", 96, 128);
        X = reg("x", 112, 128);
        Y = reg("y", 128, 128);
        Z = reg("z", 144, 128);
        VIDEO_CAMERA = reg("video_camera", 160, 128);
        COLOR = reg("color", 176, 128);
        CLIP_HANLDE_LEFT = reg("clip_hanlde_left", 192, 128, 8, 16);
        CLIP_HANLDE_RIGHT = reg("clip_hanlde_right", 200, 128, 8, 16);
        ACTION = reg("action", 208, 128);
        DROP = reg("drop", 224, 128);
        ONION_SKIN = reg("onion_skin", 240, 128);

        SUN = reg("sun", 0, 144);
        STOPWATCH = reg("stopwatch", 16, 144);
        HEART_ALT = reg("heart_alt", 32, 144);
        SKULL = reg("skull", 48, 144);
        SHAPES = reg("shapes", 64, 144);
        SQUARE = reg("square", 80, 144);
        TRIANGLE = reg("triangle", 96, 144);
        DIAMOND = reg("diamond", 112, 144);
        CIRCLE = reg("circle", 128, 144);
        TRI_STAR = reg("tri_star", 144, 144);
        FOUR_STAR = reg("four_star", 160, 144);
        FIVE_STAR = reg("five_star", 176, 144);
        SIX_STAR = reg("six_star", 192, 144);
        LIKE = reg("like", 208, 144);
        DISLIKE = reg("dislike", 224, 144);
        LAYOUT = reg("layout", 240, 144);

        HORIZONTAL = reg("horizontal", 0, 160);
        VERTICAL = reg("vertical", 16, 160);
        IK = reg("ik", 32, 160);
        PHYSICS = reg("physics", 48, 160);
        EYEDROPPER = reg("eyedropper", 48, 160, 16, 16);
        MODEL_EDITOR = reg("model_editor", 64, 160);
        GEOMETRY_EDITOR = reg("geometry_editor", 80, 160);
        WARNING = reg("warning", 96, 160);
        HORIZONTAL_ARROW = reg("horizontal_arrow", 112, 160);
        VERTICAL_ARROW = reg("vertical_arrow", 128, 160);
        INVENTORY = reg("inventory", 144, 160);
        SPACE_GLOBAL = reg("space_global", 160, 160);
        SPACE_LOCAL = reg("space_local", 176, 160);
        SPACE_VIEW = reg("space_view", 192, 160);
        SPACE_PARENT = reg("space_parent", 208, 160);
        BRUSH = reg("brush", 224, 160);
        ERASER = reg("eraser", 240, 160);

        DROPPER = reg("dropper", 0, 176);
        DEGRADED = reg("degraded", 16, 176);
        HELMET = reg("helmet", 32, 176);
        CHESTPLATE = reg("chestplate", 48, 176);
        LEGINGS = reg("leggings", 64, 176);
        BOOTS = reg("boots", 80, 176);
        NEWSPAPER = reg("newspaper", 96, 176);
        PICKAXE = reg("pickaxe", 112, 176);
        SWORD = reg("sword", 128, 176);
        DISCORD = reg("discord", 144, 176);
        IMAGEN = reg("imagen", 160, 176);
        MOON = reg("moon", 176, 176);
    }

    private static void initInterpIcons()
    {
        INTERP_LINEAR = reg("interp_linear", 0, 208);
        INTERP_CONST = reg("interp_const", 16, 208);
        INTERP_STEP = reg("interp_step", 32, 208);
        INTERP_QUAD_INOUT = reg("interp_quad_inout", 48, 208);
        INTERP_CUBIC_INOUT = reg("interp_cubic_inout", 64, 208);
        INTERP_QUART_INOUT = reg("interp_quart_inout", 80, 208);
        INTERP_QUINT_INOUT = reg("interp_quint_inout", 96, 208);
        INTERP_EXP_INOUT = reg("interp_exp_inout", 112, 208);
        INTERP_BACK_INOUT = reg("interp_back_inout", 128, 208);
        INTERP_ELASTIC_INOUT = reg("interp_elastic_inout", 144, 208);
        INTERP_BOUNCE_INOUT = reg("interp_bounce_inout", 160, 208);
        INTERP_SINE_INOUT = reg("interp_sine_inout", 176, 208);
        INTERP_CIRCLE_INOUT = reg("interp_circle_inout", 192, 208);
        INTERP_BEZIER = reg("interp_bezier", 208, 208);
        INTERP_AKIMA = reg("interp_akima", 224, 208);
        INTERP_MAKIMA = reg("interp_makima", 240, 208);

        INTERP_CUBIC = reg("interp_cubic", 0, 224);
        INTERP_HERMITE = reg("interp_hermite", 16, 224);
        INTERP_TCB = reg("interp_tcb", 32, 224);
        INTERP_QUAD_OUT = reg("interp_quad_out", 48, 224);
        INTERP_CUBIC_OUT = reg("interp_cubic_out", 64, 224);
        INTERP_QUART_OUT = reg("interp_quart_out", 80, 224);
        INTERP_QUINT_OUT = reg("interp_quint_out", 96, 224);
        INTERP_EXP_OUT = reg("interp_exp_out", 112, 224);
        INTERP_BACK_OUT = reg("interp_back_out", 128, 224);
        INTERP_ELASTIC_OUT = reg("interp_elastic_out", 144, 224);
        INTERP_BOUNCE_OUT = reg("interp_bounce_out", 160, 224);
        INTERP_SINE_OUT = reg("interp_sine_out", 176, 224);
        INTERP_CIRCLE_OUT = reg("interp_circle_out", 192, 224);
        INTERP_BSPLINE = reg("interp_bspline", 208, 224);
        INTERP_MONOTONE = reg("interp_monotone", 240, 224);

        INTERP_NURBS = reg("interp_nurbs", 0, 240);
        INTERP_SMOOTHSTEP = reg("interp_smoothstep", 16, 240);
        INTERP_SMOOTHERSTEP = reg("interp_smootherstep", 32, 240);
        INTERP_QUAD_IN = reg("interp_quad_in", 48, 240);
        INTERP_CUBIC_IN = reg("interp_cubic_in", 64, 240);
        INTERP_QUART_IN = reg("interp_quart_in", 80, 240);
        INTERP_QUINT_IN = reg("interp_quint_in", 96, 240);
        INTERP_EXP_IN = reg("interp_exp_in", 112, 240);
        INTERP_BACK_IN = reg("interp_back_in", 128, 240);
        INTERP_ELASTIC_IN = reg("interp_elastic_in", 144, 240);
        INTERP_BOUNCE_IN = reg("interp_bounce_in", 160, 240);
        INTERP_SINE_IN = reg("interp_sine_in", 176, 240);
        INTERP_CIRCLE_IN = reg("interp_circle_in", 192, 240);
    }

    private static void initExtraIcons()
    {
        CHECKBOARD = regExtra("checkboard", 0, 0, 16, 16);
        DISABLED = regExtra("disabled", 16, 0, 16, 16);
        CURSOR = regExtra("cursor", 32, 0, 16, 16);

        KEY_CAP_LEFT = new Icon(ICONS_EXTRA_TEXTURE, "key_cap", 0, 20, 4, 20);
        KEY_CAP_REPEATABLE = new Icon(ICONS_EXTRA_TEXTURE, "key_cap_repeatable", 4, 20, 12, 20);
        KEY_CAP_RIGHT = new Icon(ICONS_EXTRA_TEXTURE, "key_cap", 16, 20, 4, 20);

        MOUSE_LMB = new Icon(ICONS_EXTRA_TEXTURE, "mouse_lmb", 25, 20, 6, 7);
        MOUSE_RMB = new Icon(ICONS_EXTRA_TEXTURE, "mouse_rmb", 31, 20, 6, 7);
        MOUSE_BODY = new Icon(ICONS_EXTRA_TEXTURE, "mouse_body", 24, 28, 14, 18);
    }

    private static Icon reg(String id, int x, int y)
    {
        return register(id, new Icon(ICONS_TEXTURE, id, x, y, 16, 16));
    }

    private static Icon reg(String id, int x, int y, int w, int h)
    {
        return register(id, new Icon(ICONS_TEXTURE, id, x, y, w, h));
    }

    private static Icon regExtra(String id, int x, int y, int w, int h)
    {
        return register(id, new Icon(ICONS_EXTRA_TEXTURE, id, x, y, w, h));
    }

    private static Icon register(String id, Icon icon)
    {
        ALL_ICONS.put(id, icon);
        return icon;
    }
}
