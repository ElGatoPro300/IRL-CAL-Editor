package elgatopro300.irlcal.ui;

import elgatopro300.irlcal.gizmo.GizmoSettingsSnapshot;
import elgatopro300.irlcal.platform.CalInputKeys;
import elgatopro300.irlcal.ui.keys.KeybindRegistry;

import net.minecraft.client.MinecraftClient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class EditorSettings {
    public static final EditorSettings INSTANCE = new EditorSettings();

    private boolean loaded;

    public int guiScale = 2;
    public boolean englishSelected = true; // false = Español, true = English
    public String language = "en_us";
    public float gizmoSize = 10.0F; // 10.0F -> 1.0F axesScale (0.0F..20.0F)
    public int gizmoMode = 3; // 0: TRANSLATE, 1: SCALE, 2: ROTATE, 3: COMBINED, 4: TOP
    public int gizmoSpace = 0; // 0: GLOBAL, 1: LOCAL
    public float gizmoThickness = 1.0F;
    public float gizmoOpacity = 1.0F;
    public int gizmoStyle = 0; // 0: Style 1, 1: Style 2, 2: Style 3
    public float gizmoPlaneSize = 2.0F;
    public boolean gizmoKeepScreenSize = true;
    public float gizmoKeepScreenSizeMin = 0.5F;
    public boolean gizmoFlipAxes = true;
    public boolean gizmoFullRotationRings = false;
    public int gizmoTrackballScale = 1;
    public boolean gizmoHideInactiveHandles = true;
    public float gizmoHitbox = 1.0F;
    public float gizmoGuideLength = 2.0F;
    public float gizmoGuideThickness = 2.0F;
    public float gizmoGuideOpacity = 0.35F;
    public boolean simplifyAnimations = false; // true = simple/no animation, false = premium visual slide transitions
    public int primaryColor = 0x0088FF;
    public int secondaryColor = 0x7209B7;
    public boolean coloredUI = false;
    public boolean surfaceBlur = true;
    public boolean showDebugCoords = false;
    public String dockLayoutJson = "";
    public String keybindsData = "";
    
    // Premium BBS-style Timeline preferences
    public String durationMode = "ticks"; // "ticks" or "seconds"
    
    // Remappable hotkeys (stored as GLFW key codes)
    public int keyPlayPause = CalInputKeys.KEY_SPACE;       // Space
    public int keyAddKeyframe = CalInputKeys.KEY_V;         // V
    public int keyDeleteKeyframe = CalInputKeys.KEY_DELETE; // Delete
    
    // Easing curves remappable hotkeys
    public int keyInterpLinear = CalInputKeys.KEY_L;
    public int keyInterpStep = CalInputKeys.KEY_P;
    public int keyInterpConstant = CalInputKeys.KEY_T;
    public int keyInterpSine = CalInputKeys.KEY_I;
    public int keyInterpQuad = CalInputKeys.KEY_Q;
    public int keyInterpCubic = CalInputKeys.KEY_C;
    public int keyInterpExp = CalInputKeys.KEY_E;
    public int keyInterpCircle = CalInputKeys.KEY_R;
    public int keyInterpBack = CalInputKeys.KEY_B;
    public int keyInterpElastic = CalInputKeys.KEY_S;
    public int keyInterpBounce = CalInputKeys.KEY_O;

    /**
     * Creates an immutable Domain settings snapshot for the gizmo layout and math pipeline.
     */
    public GizmoSettingsSnapshot toGizmoSnapshot()
    {
        return new GizmoSettingsSnapshot(
            Math.max(0.2F, this.gizmoSize / 10F),
            this.gizmoThickness,
            this.gizmoOpacity,
            this.gizmoPlaneSize,
            this.gizmoStyle,
            this.gizmoTrackballScale,
            this.gizmoHitbox,
            this.gizmoKeepScreenSize,
            this.gizmoKeepScreenSizeMin,
            this.gizmoFlipAxes,
            this.gizmoFullRotationRings,
            this.gizmoHideInactiveHandles,
            this.gizmoGuideLength,
            this.gizmoGuideThickness,
            this.gizmoGuideOpacity,
            true,
            true,
            true,
            true,
            true
        );
    }

    private File getConfigFile()
    {
        return new File(MinecraftClient.getInstance().runDirectory, "config/irlcal/settings.json");
    }

    private File getLegacyConfigFile()
    {
        return new File(MinecraftClient.getInstance().runDirectory, "config/cal_lights_settings.json");
    }

    public void ensureLoaded()
    {
        if (!this.loaded)
        {
            this.load();
        }
    }

    public void load()
    {
        File file = this.getConfigFile();
        boolean migrated = false;

        if (!file.exists())
        {
            File legacy = this.getLegacyConfigFile();

            if (legacy.exists())
            {
                file = legacy;
                migrated = true;
            }
            else
            {
                this.loaded = true;
                this.save();
                return;
            }
        }

        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            JsonObject json = new Gson().fromJson(reader, JsonObject.class);
            if (json != null) {
                if (json.has("guiScale")) {
                    this.guiScale = json.get("guiScale").getAsInt();
                }
                if (json.has("language")) {
                    String loaded = json.get("language").getAsString();
                    this.language = loaded == null ? "" : loaded.toLowerCase(Locale.ROOT);
                    this.englishSelected = this.language.equals("en_us");
                } else if (json.has("englishSelected")) {
                    this.englishSelected = json.get("englishSelected").getAsBoolean();
                    this.language = this.englishSelected ? "en_us" : "es_es";
                }
                if (json.has("gizmoSize")) {
                    this.gizmoSize = json.get("gizmoSize").getAsFloat();
                }
                if (json.has("gizmoMode")) {
                    this.gizmoMode = json.get("gizmoMode").getAsInt();
                }
                if (json.has("gizmoSpace")) {
                    this.gizmoSpace = json.get("gizmoSpace").getAsInt();
                }
                if (json.has("gizmoThickness")) {
                    this.gizmoThickness = json.get("gizmoThickness").getAsFloat();
                }
                if (json.has("gizmoOpacity")) {
                    this.gizmoOpacity = json.get("gizmoOpacity").getAsFloat();
                }
                if (json.has("gizmoStyle")) {
                    this.gizmoStyle = json.get("gizmoStyle").getAsInt();
                }
                if (json.has("gizmoPlaneSize")) {
                    this.gizmoPlaneSize = json.get("gizmoPlaneSize").getAsFloat();
                }
                if (json.has("gizmoKeepScreenSize")) {
                    this.gizmoKeepScreenSize = json.get("gizmoKeepScreenSize").getAsBoolean();
                }
                if (json.has("gizmoKeepScreenSizeMin")) {
                    this.gizmoKeepScreenSizeMin = json.get("gizmoKeepScreenSizeMin").getAsFloat();
                }
                if (json.has("gizmoFlipAxes")) {
                    this.gizmoFlipAxes = json.get("gizmoFlipAxes").getAsBoolean();
                }
                if (json.has("gizmoFullRotationRings")) {
                    this.gizmoFullRotationRings = json.get("gizmoFullRotationRings").getAsBoolean();
                }
                if (json.has("gizmoTrackballScale")) {
                    this.gizmoTrackballScale = json.get("gizmoTrackballScale").getAsInt();
                }
                if (json.has("gizmoHideInactiveHandles")) {
                    this.gizmoHideInactiveHandles = json.get("gizmoHideInactiveHandles").getAsBoolean();
                }
                if (json.has("gizmoHitbox")) {
                    this.gizmoHitbox = json.get("gizmoHitbox").getAsFloat();
                }
                if (json.has("gizmoGuideLength")) {
                    this.gizmoGuideLength = json.get("gizmoGuideLength").getAsFloat();
                }
                if (json.has("gizmoGuideThickness")) {
                    this.gizmoGuideThickness = json.get("gizmoGuideThickness").getAsFloat();
                }
                if (json.has("gizmoGuideOpacity")) {
                    this.gizmoGuideOpacity = json.get("gizmoGuideOpacity").getAsFloat();
                }
                if (json.has("durationMode")) {
                    this.durationMode = json.get("durationMode").getAsString();
                }
                if (json.has("simplifyAnimations")) {
                    this.simplifyAnimations = json.get("simplifyAnimations").getAsBoolean();
                }
                if (json.has("primaryColor")) {
                    this.primaryColor = json.get("primaryColor").getAsInt() & 0x00FFFFFF;
                }
                if (json.has("secondaryColor")) {
                    this.secondaryColor = json.get("secondaryColor").getAsInt() & 0x00FFFFFF;
                }
                if (json.has("coloredUI")) {
                    this.coloredUI = json.get("coloredUI").getAsBoolean();
                }
                if (json.has("surfaceBlur")) {
                    this.surfaceBlur = json.get("surfaceBlur").getAsBoolean();
                }
                if (json.has("showDebugCoords")) {
                    this.showDebugCoords = json.get("showDebugCoords").getAsBoolean();
                }
                if (json.has("dockLayoutJson")) {
                    this.dockLayoutJson = json.get("dockLayoutJson").getAsString();
                }
                if (json.has("keybindsData")) {
                    this.keybindsData = json.get("keybindsData").getAsString();
                    KeybindRegistry.deserialize(this.keybindsData);
                }
                if (json.has("keyPlayPause")) this.keyPlayPause = json.get("keyPlayPause").getAsInt();
                if (json.has("keyAddKeyframe")) this.keyAddKeyframe = json.get("keyAddKeyframe").getAsInt();
                if (json.has("keyDeleteKeyframe")) this.keyDeleteKeyframe = json.get("keyDeleteKeyframe").getAsInt();
                if (json.has("keyInterpLinear")) this.keyInterpLinear = json.get("keyInterpLinear").getAsInt();
                if (json.has("keyInterpStep")) this.keyInterpStep = json.get("keyInterpStep").getAsInt();
                if (json.has("keyInterpConstant")) this.keyInterpConstant = json.get("keyInterpConstant").getAsInt();
                if (json.has("keyInterpSine")) this.keyInterpSine = json.get("keyInterpSine").getAsInt();
                if (json.has("keyInterpQuad")) this.keyInterpQuad = json.get("keyInterpQuad").getAsInt();
                if (json.has("keyInterpCubic")) this.keyInterpCubic = json.get("keyInterpCubic").getAsInt();
                if (json.has("keyInterpExp")) this.keyInterpExp = json.get("keyInterpExp").getAsInt();
                if (json.has("keyInterpCircle")) this.keyInterpCircle = json.get("keyInterpCircle").getAsInt();
                if (json.has("keyInterpBack")) this.keyInterpBack = json.get("keyInterpBack").getAsInt();
                if (json.has("keyInterpElastic")) this.keyInterpElastic = json.get("keyInterpElastic").getAsInt();
                if (json.has("keyInterpBounce")) this.keyInterpBounce = json.get("keyInterpBounce").getAsInt();
            }

            this.loaded = true;

            if (migrated)
            {
                this.save();
            }
        } catch (Throwable t) {
            this.loaded = true;
            t.printStackTrace();
        }
    }

    public void save() {
        File file = getConfigFile();

        /* Never overwrite an existing settings file with uninitialized in-memory defaults. */
        if (!this.loaded && file.exists())
        {
            this.load();
        }

        this.loaded = true;
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            JsonObject json = new JsonObject();
            json.addProperty("guiScale", this.guiScale);
            json.addProperty("englishSelected", this.englishSelected);
            json.addProperty("language", this.language);
            json.addProperty("gizmoSize", this.gizmoSize);
            json.addProperty("gizmoMode", this.gizmoMode);
            json.addProperty("gizmoSpace", this.gizmoSpace);
            json.addProperty("gizmoThickness", this.gizmoThickness);
            json.addProperty("gizmoOpacity", this.gizmoOpacity);
            json.addProperty("gizmoStyle", this.gizmoStyle);
            json.addProperty("gizmoPlaneSize", this.gizmoPlaneSize);
            json.addProperty("gizmoKeepScreenSize", this.gizmoKeepScreenSize);
            json.addProperty("gizmoKeepScreenSizeMin", this.gizmoKeepScreenSizeMin);
            json.addProperty("gizmoFlipAxes", this.gizmoFlipAxes);
            json.addProperty("gizmoFullRotationRings", this.gizmoFullRotationRings);
            json.addProperty("gizmoTrackballScale", this.gizmoTrackballScale);
            json.addProperty("gizmoHideInactiveHandles", this.gizmoHideInactiveHandles);
            json.addProperty("gizmoHitbox", this.gizmoHitbox);
            json.addProperty("gizmoGuideLength", this.gizmoGuideLength);
            json.addProperty("gizmoGuideThickness", this.gizmoGuideThickness);
            json.addProperty("gizmoGuideOpacity", this.gizmoGuideOpacity);
            json.addProperty("durationMode", this.durationMode);
            json.addProperty("simplifyAnimations", this.simplifyAnimations);
            json.addProperty("primaryColor", this.primaryColor & 0x00FFFFFF);
            json.addProperty("secondaryColor", this.secondaryColor & 0x00FFFFFF);
            json.addProperty("coloredUI", this.coloredUI);
            json.addProperty("surfaceBlur", this.surfaceBlur);
            json.addProperty("showDebugCoords", this.showDebugCoords);
            json.addProperty("dockLayoutJson", this.dockLayoutJson == null ? "" : this.dockLayoutJson);
            json.addProperty("keybindsData", this.keybindsData == null ? "" : this.keybindsData);
            
            json.addProperty("keyPlayPause", this.keyPlayPause);
            json.addProperty("keyAddKeyframe", this.keyAddKeyframe);
            json.addProperty("keyDeleteKeyframe", this.keyDeleteKeyframe);
            json.addProperty("keyInterpLinear", this.keyInterpLinear);
            json.addProperty("keyInterpStep", this.keyInterpStep);
            json.addProperty("keyInterpConstant", this.keyInterpConstant);
            json.addProperty("keyInterpSine", this.keyInterpSine);
            json.addProperty("keyInterpQuad", this.keyInterpQuad);
            json.addProperty("keyInterpCubic", this.keyInterpCubic);
            json.addProperty("keyInterpExp", this.keyInterpExp);
            json.addProperty("keyInterpCircle", this.keyInterpCircle);
            json.addProperty("keyInterpBack", this.keyInterpBack);
            json.addProperty("keyInterpElastic", this.keyInterpElastic);
            json.addProperty("keyInterpBounce", this.keyInterpBounce);
            
            new GsonBuilder().setPrettyPrinting().create().toJson(json, writer);
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }
}
