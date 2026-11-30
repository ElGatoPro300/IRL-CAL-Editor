package elgatopro300.irlcal.graphics;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Icon registry matching BBS CML 3.0's {@code icons.png} + {@code icons_extra.png}
 * atlases alongside CAL light &amp; flare textures.
 */
public class CalLightsIcons
{
    public static final Map<String, CLIcon> ALL_ICONS = new HashMap<>();
    public static final CLIcon NONE = new CLIcon(null, "none", 0, 0);

    public static CLTexture ICONS_TEXTURE;
    public static CLTexture ICONS_EXTRA_TEXTURE;
    public static CLTexture FLARE_TEXTURE;
    public static CLTexture FLARE_GLOW_TEXTURE;
    public static CLTexture FLARE_RAY_TEXTURE;
    public static CLTexture POINT_LIGHT_STATIC_TEXTURE;
    public static CLTexture POINT_LIGHT_TINT_TEXTURE;
    public static CLTexture SPOT_LIGHT_STATIC_TEXTURE;
    public static CLTexture SPOT_LIGHT_TINT_TEXTURE;

    /* CAL custom light & gizmo icons */
    public static CLIcon POINT_LIGHT;
    public static CLIcon SPOT_LIGHT;
    public static CLIcon GIZMO;

    /* Row y=0 */
    public static CLIcon GEAR;
    public static CLIcon MORE;
    public static CLIcon SAVED;
    public static CLIcon SAVE;
    public static CLIcon ADD;
    public static CLIcon DUPE;
    public static CLIcon REMOVE;
    public static CLIcon POSE;
    public static CLIcon FILTER;
    public static CLIcon MOVE_UP;
    public static CLIcon MOVE_DOWN;
    public static CLIcon LOCKED;
    public static CLIcon UNLOCKED;
    public static CLIcon COPY;
    public static CLIcon PASTE;
    public static CLIcon CUT;
    public static CLIcon REFRESH;

    /* Row y=16 */
    public static CLIcon DOWNLOAD;
    public static CLIcon UPLOAD;
    public static CLIcon SERVER;
    public static CLIcon FOLDER;
    public static CLIcon IMAGE;
    public static CLIcon EDIT;
    public static CLIcon MATERIAL;
    public static CLIcon CLOSE;
    public static CLIcon LIMB;
    public static CLIcon CODE;
    public static CLIcon MOVE_LEFT;
    public static CLIcon MOVE_RIGHT;
    public static CLIcon HELP;
    public static CLIcon LEFT_HANDLE;
    public static CLIcon MAIN_HANDLE;
    public static CLIcon RIGHT_HANDLE;
    public static CLIcon REVERSE;
    public static CLIcon BLOCK;

    /* Row y=32 */
    public static CLIcon FAVORITE;
    public static CLIcon VISIBLE;
    public static CLIcon INVISIBLE;
    public static CLIcon PLAY;
    public static CLIcon PAUSE;
    public static CLIcon MAXIMIZE;
    public static CLIcon MINIMIZE;
    public static CLIcon STOP;
    public static CLIcon FULLSCREEN;
    public static CLIcon ALL_DIRECTIONS;
    public static CLIcon SPHERE;
    public static CLIcon SHIFT_TO;
    public static CLIcon SHIFT_FORWARD;
    public static CLIcon SHIFT_BACKWARD;
    public static CLIcon MOVE_TO;
    public static CLIcon GRAPH;

    /* Row y=48 */
    public static CLIcon WRENCH;
    public static CLIcon EXCLAMATION;
    public static CLIcon LEFTLOAD;
    public static CLIcon RIGHTLOAD;
    public static CLIcon BUBBLE;
    public static CLIcon FILE;
    public static CLIcon PROCESSOR;
    public static CLIcon MAZE;
    public static CLIcon BOOKMARK;
    public static CLIcon SOUND;
    public static CLIcon SEARCH;
    public static CLIcon CYLINDER;
    public static CLIcon LINE;
    public static CLIcon REDO;
    public static CLIcon UNDO;
    public static CLIcon CONSOLE;

    /* Row y=64 */
    public static CLIcon IN;
    public static CLIcon OUT;
    public static CLIcon PROPERTIES;
    public static CLIcon FONT;
    public static CLIcon FRUSTUM;
    public static CLIcon FRAME_NEXT;
    public static CLIcon FRAME_PREV;
    public static CLIcon FORWARD;
    public static CLIcon BACKWARD;
    public static CLIcon PLANE;
    public static CLIcon HELICOPTER;
    public static CLIcon ORBIT;
    public static CLIcon CURVES;
    public static CLIcon ENVELOPE;
    public static CLIcon PLAYER;
    public static CLIcon TRASH;

    /* Row y=80 */
    public static CLIcon YOUTUBE;
    public static CLIcon TWITTER;
    public static CLIcon CHICKEN;
    public static CLIcon SPRAY;
    public static CLIcon BUCKET;
    public static CLIcon TREE;
    public static CLIcon CROPS;
    public static CLIcon SLAB;
    public static CLIcon STAIR;
    public static CLIcon GLOBE;
    public static CLIcon BULLET;
    public static CLIcon PARTICLE;
    public static CLIcon SCENE;
    public static CLIcon EDITOR;
    public static CLIcon LOOKING;
    public static CLIcon EXTERNAL;

    /* Row y=96 */
    public static CLIcon FILM;
    public static CLIcon OUTLINE;
    public static CLIcon BRICKS;
    public static CLIcon CONVERT;
    public static CLIcon JOYSTICK;
    public static CLIcon CUP;
    public static CLIcon CHECKMARK;
    public static CLIcon STRUCTURE;
    public static CLIcon ARC;
    public static CLIcon LIST;
    public static CLIcon SETTINGS;
    public static CLIcon GALLERY;
    public static CLIcon EXCHANGE;
    public static CLIcon ARROW_UP;
    public static CLIcon ARROW_DOWN;
    public static CLIcon ARROW_RIGHT;

    /* Row y=112 */
    public static CLIcon ARROW_LEFT;
    public static CLIcon HEART;
    public static CLIcon SHARD;
    public static CLIcon POINTER;
    public static CLIcon SNOWFLAKE;
    public static CLIcon OUTLINE_SPHERE;
    public static CLIcon CAMERA;
    public static CLIcon FADING;
    public static CLIcon TIME;
    public static CLIcon LIGHT;
    public static CLIcon KEY_CAP;
    public static CLIcon LEFT_STICK;
    public static CLIcon RIGHT_STICK;
    public static CLIcon TRIGGER;
    public static CLIcon KEY;
    public static CLIcon VOICE;

    /* Row y=128 */
    public static CLIcon TWITCH;
    public static CLIcon BILIBILI;
    public static CLIcon TIKTOK;
    public static CLIcon LINK;
    public static CLIcon USER;
    public static CLIcon MORPH;
    public static CLIcon SCALE;
    public static CLIcon X;
    public static CLIcon Y;
    public static CLIcon Z;
    public static CLIcon VIDEO_CAMERA;
    public static CLIcon COLOR;
    public static CLIcon CLIP_HANLDE_LEFT;
    public static CLIcon CLIP_HANLDE_RIGHT;
    public static CLIcon ACTION;
    public static CLIcon DROP;
    public static CLIcon ONION_SKIN;

    /* Row y=144 */
    public static CLIcon SUN;
    public static CLIcon STOPWATCH;
    public static CLIcon HEART_ALT;
    public static CLIcon SKULL;
    public static CLIcon SHAPES;
    public static CLIcon SQUARE;
    public static CLIcon TRIANGLE;
    public static CLIcon DIAMOND;
    public static CLIcon CIRCLE;
    public static CLIcon TRI_STAR;
    public static CLIcon FOUR_STAR;
    public static CLIcon FIVE_STAR;
    public static CLIcon SIX_STAR;
    public static CLIcon LIKE;
    public static CLIcon DISLIKE;
    public static CLIcon LAYOUT;

    /* Row y=160 */
    public static CLIcon HORIZONTAL;
    public static CLIcon VERTICAL;
    public static CLIcon IK;
    public static CLIcon PHYSICS;
    public static CLIcon EYEDROPPER;
    public static CLIcon MODEL_EDITOR;
    public static CLIcon GEOMETRY_EDITOR;
    public static CLIcon WARNING;
    public static CLIcon HORIZONTAL_ARROW;
    public static CLIcon VERTICAL_ARROW;
    public static CLIcon INVENTORY;
    public static CLIcon SPACE_GLOBAL;
    public static CLIcon SPACE_LOCAL;
    public static CLIcon SPACE_VIEW;
    public static CLIcon SPACE_PARENT;
    public static CLIcon BRUSH;
    public static CLIcon ERASER;

    /* Row y=176 */
    public static CLIcon DROPPER;
    public static CLIcon DEGRADED;
    public static CLIcon HELMET;
    public static CLIcon CHESTPLATE;
    public static CLIcon LEGINGS;
    public static CLIcon BOOTS;
    public static CLIcon NEWSPAPER;
    public static CLIcon PICKAXE;
    public static CLIcon SWORD;
    public static CLIcon DISCORD;
    public static CLIcon IMAGEN;
    public static CLIcon MOON;

    /* Easing & interpolation rows y=208, 224, 240 */
    public static CLIcon INTERP_LINEAR;
    public static CLIcon INTERP_CONST;
    public static CLIcon INTERP_STEP;
    public static CLIcon INTERP_QUAD_INOUT;
    public static CLIcon INTERP_CUBIC_INOUT;
    public static CLIcon INTERP_QUART_INOUT;
    public static CLIcon INTERP_QUINT_INOUT;
    public static CLIcon INTERP_EXP_INOUT;
    public static CLIcon INTERP_BACK_INOUT;
    public static CLIcon INTERP_ELASTIC_INOUT;
    public static CLIcon INTERP_BOUNCE_INOUT;
    public static CLIcon INTERP_SINE_INOUT;
    public static CLIcon INTERP_CIRCLE_INOUT;
    public static CLIcon INTERP_BEZIER;
    public static CLIcon INTERP_AKIMA;
    public static CLIcon INTERP_MAKIMA;

    public static CLIcon INTERP_CUBIC;
    public static CLIcon INTERP_HERMITE;
    public static CLIcon INTERP_TCB;
    public static CLIcon INTERP_QUAD_OUT;
    public static CLIcon INTERP_CUBIC_OUT;
    public static CLIcon INTERP_QUART_OUT;
    public static CLIcon INTERP_QUINT_OUT;
    public static CLIcon INTERP_EXP_OUT;
    public static CLIcon INTERP_BACK_OUT;
    public static CLIcon INTERP_ELASTIC_OUT;
    public static CLIcon INTERP_BOUNCE_OUT;
    public static CLIcon INTERP_SINE_OUT;
    public static CLIcon INTERP_CIRCLE_OUT;
    public static CLIcon INTERP_BSPLINE;
    public static CLIcon INTERP_MONOTONE;

    public static CLIcon INTERP_NURBS;
    public static CLIcon INTERP_SMOOTHSTEP;
    public static CLIcon INTERP_SMOOTHERSTEP;
    public static CLIcon INTERP_QUAD_IN;
    public static CLIcon INTERP_CUBIC_IN;
    public static CLIcon INTERP_QUART_IN;
    public static CLIcon INTERP_QUINT_IN;
    public static CLIcon INTERP_EXP_IN;
    public static CLIcon INTERP_BACK_IN;
    public static CLIcon INTERP_ELASTIC_IN;
    public static CLIcon INTERP_BOUNCE_IN;
    public static CLIcon INTERP_SINE_IN;
    public static CLIcon INTERP_CIRCLE_IN;

    /* Extra 64x64 atlas (icons_extra.png) */
    public static CLIcon CHECKBOARD;
    public static CLIcon DISABLED;
    public static CLIcon CURSOR;
    public static CLIcon KEY_CAP_LEFT;
    public static CLIcon KEY_CAP_REPEATABLE;
    public static CLIcon KEY_CAP_RIGHT;
    public static CLIcon MOUSE_LMB;
    public static CLIcon MOUSE_RMB;
    public static CLIcon MOUSE_BODY;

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

    private static CLTexture loadTexture(String fileName, boolean nearest, boolean required)
    {
        InputStream stream = CalLightsIcons.class.getResourceAsStream("/assets/cal/assets/textures/" + fileName);

        if (stream == null)
        {
            stream = CalLightsIcons.class.getResourceAsStream("/assets/cal/textures/" + fileName);
        }

        if (stream == null)
        {
            if (required)
            {
                throw new RuntimeException("Could not find " + fileName + " resource in classpath!");
            }

            return null;
        }

        return new CLTexture(stream, nearest);
    }

    private static void initCustomIcons()
    {
        POINT_LIGHT = register("point_light", new CLIcon(POINT_LIGHT_STATIC_TEXTURE, POINT_LIGHT_TINT_TEXTURE, 0, 0, 16, 16));
        SPOT_LIGHT = register("spot_light", new CLIcon(SPOT_LIGHT_STATIC_TEXTURE, SPOT_LIGHT_TINT_TEXTURE, 0, 0, 16, 16));
        GIZMO = register("gizmo", new CLIcon(ICONS_TEXTURE, "gizmo", 0, 32));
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

        KEY_CAP_LEFT = new CLIcon(ICONS_EXTRA_TEXTURE, "key_cap", 0, 20, 4, 20);
        KEY_CAP_REPEATABLE = new CLIcon(ICONS_EXTRA_TEXTURE, "key_cap_repeatable", 4, 20, 12, 20);
        KEY_CAP_RIGHT = new CLIcon(ICONS_EXTRA_TEXTURE, "key_cap", 16, 20, 4, 20);

        MOUSE_LMB = new CLIcon(ICONS_EXTRA_TEXTURE, "mouse_lmb", 25, 20, 6, 7);
        MOUSE_RMB = new CLIcon(ICONS_EXTRA_TEXTURE, "mouse_rmb", 31, 20, 6, 7);
        MOUSE_BODY = new CLIcon(ICONS_EXTRA_TEXTURE, "mouse_body", 24, 28, 14, 18);
    }

    private static CLIcon reg(String id, int x, int y)
    {
        return register(id, new CLIcon(ICONS_TEXTURE, id, x, y, 16, 16));
    }

    private static CLIcon reg(String id, int x, int y, int w, int h)
    {
        return register(id, new CLIcon(ICONS_TEXTURE, id, x, y, w, h));
    }

    private static CLIcon regExtra(String id, int x, int y, int w, int h)
    {
        return register(id, new CLIcon(ICONS_EXTRA_TEXTURE, id, x, y, w, h));
    }

    private static CLIcon register(String id, CLIcon icon)
    {
        ALL_ICONS.put(id, icon);
        return icon;
    }
}
