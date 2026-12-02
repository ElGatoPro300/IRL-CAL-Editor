package elgatopro300.irlcal.bbs.client;

import elgatopro300.irlcal.bbs.IrliteConfig;
import elgatopro300.irlcal.bbs.config.ConfigValues;
import elgatopro300.irlcal.light.LightConfig;
import elgatopro300.irlcal.ui.EditorSettings;

import mchorse.bbs_mod.BBSMod;
import mchorse.bbs_mod.settings.values.numeric.ValueBoolean;
import mchorse.bbs_mod.settings.values.numeric.ValueFloat;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;

import java.io.File;

/**
 * Bidirectional live synchronizer between CAL's {@link LightConfig} and BBS's
 * {@link IrliteConfig#values()}. Whichever side edits a setting (CAL F8 panel or BBS
 * settings overlay) propagates to the other immediately on the next frame.
 */
public final class IrliteConfigSync
{
    private static final Snapshot LAST_BBS = new Snapshot();
    private static final Snapshot LAST_CAL = new Snapshot();
    private static boolean initialized;

    private IrliteConfigSync()
    {}

    /** Seeds initial config parity cleanly using whichever mod config already exists. */
    public static void init()
    {
        ConfigValues values = IrliteConfig.values();
        if (values == null || values.shadowQuality == null)
        {
            return;
        }

        File bbsFile = new File(BBSMod.getSettingsFolder(), "irlights.json");
        if (bbsFile.exists())
        {
            Snapshot currentBbs = captureBbs(values);
            applyToCal(currentBbs);
            EditorSettings.INSTANCE.save();
        }
        else
        {
            Snapshot currentCal = captureCal();
            applyToBbs(values, currentCal);
        }

        LAST_BBS.copyFrom(captureBbs(values));
        LAST_CAL.copyFrom(captureCal());
        initialized = true;
    }

    /** Reconciles frame-by-frame changes between BBS settings and CAL settings. */
    public static void sync()
    {
        ConfigValues values = IrliteConfig.values();
        if (values == null || values.shadowQuality == null)
        {
            return;
        }
        if (!initialized)
        {
            init();
            return;
        }

        Snapshot nowBbs = captureBbs(values);
        Snapshot nowCal = captureCal();

        if (!nowBbs.equalsValues(LAST_BBS))
        {
            applyToCal(nowBbs);
            EditorSettings.INSTANCE.save();
            LAST_BBS.copyFrom(nowBbs);
            LAST_CAL.copyFrom(nowBbs);
        }
        else if (!nowCal.equalsValues(LAST_CAL))
        {
            applyToBbs(values, nowCal);
            LAST_CAL.copyFrom(nowCal);
            LAST_BBS.copyFrom(nowCal);
        }
    }

    private static Snapshot captureBbs(ConfigValues v)
    {
        Snapshot s = new Snapshot();
        s.showGuides = getBool(v.showGuides, LightConfig.showGuides);
        s.shadowQuality = getInt(v.shadowQuality, LightConfig.shadowQuality);
        s.shadowBlocks = getBool(v.shadowBlocks, LightConfig.shadowBlocks);
        s.maxShaderLights = getInt(v.maxShaderLights, LightConfig.maxShaderLights);
        s.vlIntensity = getFloat(v.vlIntensity, LightConfig.vlIntensity);
        s.vlSteps = getInt(v.vlSteps, LightConfig.vlSteps);
        s.vlMaxDist = getFloat(v.vlMaxDist, LightConfig.vlMaxDist);
        s.vlShadows = getBool(v.vlShadowsLive, LightConfig.vlShadows);
        s.vlShadowStride = getInt(v.vlShadowStride, LightConfig.vlShadowStride);
        s.vlTipBoost = getFloat(v.vlTipBoost, LightConfig.vlTipBoost);
        s.vlTipRadius = getFloat(v.vlTipRadius, LightConfig.vlTipRadius);
        s.vlNoise = getBool(v.vlNoiseLive, LightConfig.vlNoise);
        s.vlNoiseAmount = getFloat(v.vlNoiseAmount, LightConfig.vlNoiseAmount);
        s.vlNoiseScale = getFloat(v.vlNoiseScale, LightConfig.vlNoiseScale);
        s.vlNoiseSpeed = getFloat(v.vlNoiseSpeed, LightConfig.vlNoiseSpeed);
        s.vlNoiseMorph = getFloat(v.vlNoiseMorph, LightConfig.vlNoiseMorph);
        s.vlNoiseStride = getInt(v.vlNoiseStride, LightConfig.vlNoiseStride);
        s.vlBlueNoise = getBool(v.vlBlueNoise, LightConfig.vlBlueNoise);
        s.vlDitherTemporal = getBool(v.vlDitherTemporal, LightConfig.vlDitherTemporal);
        s.vlClusterCull = getBool(v.vlClusterCull, LightConfig.vlClusterCull);
        s.vlShadowHiz = getBool(v.vlShadowHiz, LightConfig.vlShadowHiz);
        s.outline = getBool(v.outline, LightConfig.outline);
        s.outlineTarget = getInt(v.outlineTarget, LightConfig.outlineTarget);
        s.outlineStrength = getFloat(v.outlineStrength, LightConfig.outlineStrength);
        s.outlinePixelSize = getInt(v.outlinePixelSize, LightConfig.outlinePixelSize);
        s.outlineFresnelPower = getFloat(v.outlineFresnelPower, LightConfig.outlineFresnelPower);
        s.outlineBack = getFloat(v.outlineBack, LightConfig.outlineBack);
        s.outlineFront = getBool(v.outlineFront, LightConfig.outlineFront);
        s.outlineFrontStrength = getFloat(v.outlineFrontStrength, LightConfig.outlineFrontStrength);
        s.outlineGlow = getBool(v.outlineGlow, LightConfig.outlineGlow);
        s.outlineGlowStrength = getFloat(v.outlineGlowStrength, LightConfig.outlineGlowStrength);
        s.shadowsLive = getBool(v.shadowsLive, LightConfig.shadowsLive);
        s.shadowSoftness = getFloat(v.shadowSoftness, LightConfig.shadowSoftness);
        s.shadowPartialTile = getBool(v.shadowPartialTile, LightConfig.shadowPartialTile);
        s.surfaceDiffuse = getBool(v.diffuse, LightConfig.surfaceDiffuse);
        s.surfaceIntensity = getFloat(v.intensity, LightConfig.surfaceIntensity);
        s.surfaceSpecular = getBool(v.specular, LightConfig.surfaceSpecular);
        s.surfaceSpecularIntensity = getFloat(v.specularIntensity, LightConfig.surfaceSpecularIntensity);
        s.toon = getBool(v.toon, LightConfig.toon);
        s.toonBands = getInt(v.toonBands, LightConfig.toonBands);
        s.toonSmooth = getFloat(v.toonSmooth, LightConfig.toonSmooth);
        return s;
    }

    private static Snapshot captureCal()
    {
        Snapshot s = new Snapshot();
        s.showGuides = LightConfig.showGuides;
        s.shadowQuality = LightConfig.shadowQuality;
        s.shadowBlocks = LightConfig.shadowBlocks;
        s.maxShaderLights = LightConfig.maxShaderLights;
        s.vlIntensity = LightConfig.vlIntensity;
        s.vlSteps = LightConfig.vlSteps;
        s.vlMaxDist = LightConfig.vlMaxDist;
        s.vlShadows = LightConfig.vlShadows;
        s.vlShadowStride = LightConfig.vlShadowStride;
        s.vlTipBoost = LightConfig.vlTipBoost;
        s.vlTipRadius = LightConfig.vlTipRadius;
        s.vlNoise = LightConfig.vlNoise;
        s.vlNoiseAmount = LightConfig.vlNoiseAmount;
        s.vlNoiseScale = LightConfig.vlNoiseScale;
        s.vlNoiseSpeed = LightConfig.vlNoiseSpeed;
        s.vlNoiseMorph = LightConfig.vlNoiseMorph;
        s.vlNoiseStride = LightConfig.vlNoiseStride;
        s.vlBlueNoise = LightConfig.vlBlueNoise;
        s.vlDitherTemporal = LightConfig.vlDitherTemporal;
        s.vlClusterCull = LightConfig.vlClusterCull;
        s.vlShadowHiz = LightConfig.vlShadowHiz;
        s.outline = LightConfig.outline;
        s.outlineTarget = LightConfig.outlineTarget;
        s.outlineStrength = LightConfig.outlineStrength;
        s.outlinePixelSize = LightConfig.outlinePixelSize;
        s.outlineFresnelPower = LightConfig.outlineFresnelPower;
        s.outlineBack = LightConfig.outlineBack;
        s.outlineFront = LightConfig.outlineFront;
        s.outlineFrontStrength = LightConfig.outlineFrontStrength;
        s.outlineGlow = LightConfig.outlineGlow;
        s.outlineGlowStrength = LightConfig.outlineGlowStrength;
        s.shadowsLive = LightConfig.shadowsLive;
        s.shadowSoftness = LightConfig.shadowSoftness;
        s.shadowPartialTile = LightConfig.shadowPartialTile;
        s.surfaceDiffuse = LightConfig.surfaceDiffuse;
        s.surfaceIntensity = LightConfig.surfaceIntensity;
        s.surfaceSpecular = LightConfig.surfaceSpecular;
        s.surfaceSpecularIntensity = LightConfig.surfaceSpecularIntensity;
        s.toon = LightConfig.toon;
        s.toonBands = LightConfig.toonBands;
        s.toonSmooth = LightConfig.toonSmooth;
        return s;
    }

    private static void applyToCal(Snapshot s)
    {
        LightConfig.showGuides = s.showGuides;
        LightConfig.shadowQuality = s.shadowQuality;
        LightConfig.shadowBlocks = s.shadowBlocks;
        LightConfig.maxShaderLights = s.maxShaderLights;
        LightConfig.vlIntensity = s.vlIntensity;
        LightConfig.vlSteps = s.vlSteps;
        LightConfig.vlMaxDist = s.vlMaxDist;
        LightConfig.vlShadows = s.vlShadows;
        LightConfig.vlShadowStride = s.vlShadowStride;
        LightConfig.vlTipBoost = s.vlTipBoost;
        LightConfig.vlTipRadius = s.vlTipRadius;
        LightConfig.vlNoise = s.vlNoise;
        LightConfig.vlNoiseAmount = s.vlNoiseAmount;
        LightConfig.vlNoiseScale = s.vlNoiseScale;
        LightConfig.vlNoiseSpeed = s.vlNoiseSpeed;
        LightConfig.vlNoiseMorph = s.vlNoiseMorph;
        LightConfig.vlNoiseStride = s.vlNoiseStride;
        LightConfig.vlBlueNoise = s.vlBlueNoise;
        LightConfig.vlDitherTemporal = s.vlDitherTemporal;
        LightConfig.vlClusterCull = s.vlClusterCull;
        LightConfig.vlShadowHiz = s.vlShadowHiz;
        LightConfig.outline = s.outline;
        LightConfig.outlineTarget = s.outlineTarget;
        LightConfig.outlineStrength = s.outlineStrength;
        LightConfig.outlinePixelSize = s.outlinePixelSize;
        LightConfig.outlineFresnelPower = s.outlineFresnelPower;
        LightConfig.outlineBack = s.outlineBack;
        LightConfig.outlineFront = s.outlineFront;
        LightConfig.outlineFrontStrength = s.outlineFrontStrength;
        LightConfig.outlineGlow = s.outlineGlow;
        LightConfig.outlineGlowStrength = s.outlineGlowStrength;
        LightConfig.shadowsLive = s.shadowsLive;
        LightConfig.shadowSoftness = s.shadowSoftness;
        LightConfig.shadowPartialTile = s.shadowPartialTile;
        LightConfig.surfaceDiffuse = s.surfaceDiffuse;
        LightConfig.surfaceIntensity = s.surfaceIntensity;
        LightConfig.surfaceSpecular = s.surfaceSpecular;
        LightConfig.surfaceSpecularIntensity = s.surfaceSpecularIntensity;
        LightConfig.toon = s.toon;
        LightConfig.toonBands = s.toonBands;
        LightConfig.toonSmooth = s.toonSmooth;
    }

    private static void applyToBbs(ConfigValues v, Snapshot s)
    {
        setBool(v.showGuides, s.showGuides);
        setInt(v.shadowQuality, s.shadowQuality);
        setBool(v.shadowBlocks, s.shadowBlocks);
        setInt(v.maxShaderLights, s.maxShaderLights);
        setFloat(v.vlIntensity, s.vlIntensity);
        setInt(v.vlSteps, s.vlSteps);
        setFloat(v.vlMaxDist, s.vlMaxDist);
        setBool(v.vlShadowsLive, s.vlShadows);
        setInt(v.vlShadowStride, s.vlShadowStride);
        setFloat(v.vlTipBoost, s.vlTipBoost);
        setFloat(v.vlTipRadius, s.vlTipRadius);
        setBool(v.vlNoiseLive, s.vlNoise);
        setFloat(v.vlNoiseAmount, s.vlNoiseAmount);
        setFloat(v.vlNoiseScale, s.vlNoiseScale);
        setFloat(v.vlNoiseSpeed, s.vlNoiseSpeed);
        setFloat(v.vlNoiseMorph, s.vlNoiseMorph);
        setInt(v.vlNoiseStride, s.vlNoiseStride);
        setBool(v.vlBlueNoise, s.vlBlueNoise);
        setBool(v.vlDitherTemporal, s.vlDitherTemporal);
        setBool(v.vlClusterCull, s.vlClusterCull);
        setBool(v.vlShadowHiz, s.vlShadowHiz);
        setBool(v.outline, s.outline);
        setInt(v.outlineTarget, s.outlineTarget);
        setFloat(v.outlineStrength, s.outlineStrength);
        setInt(v.outlinePixelSize, s.outlinePixelSize);
        setFloat(v.outlineFresnelPower, s.outlineFresnelPower);
        setFloat(v.outlineBack, s.outlineBack);
        setBool(v.outlineFront, s.outlineFront);
        setFloat(v.outlineFrontStrength, s.outlineFrontStrength);
        setBool(v.outlineGlow, s.outlineGlow);
        setFloat(v.outlineGlowStrength, s.outlineGlowStrength);
        setBool(v.shadowsLive, s.shadowsLive);
        setFloat(v.shadowSoftness, s.shadowSoftness);
        setBool(v.shadowPartialTile, s.shadowPartialTile);
        setBool(v.diffuse, s.surfaceDiffuse);
        setFloat(v.intensity, s.surfaceIntensity);
        setBool(v.specular, s.surfaceSpecular);
        setFloat(v.specularIntensity, s.surfaceSpecularIntensity);
        setBool(v.toon, s.toon);
        setInt(v.toonBands, s.toonBands);
        setFloat(v.toonSmooth, s.toonSmooth);
    }

    private static boolean getBool(ValueBoolean v, boolean fallback)
    {
        return v != null ? v.get() : fallback;
    }

    private static int getInt(ValueInt v, int fallback)
    {
        return v != null ? v.get() : fallback;
    }

    private static float getFloat(ValueFloat v, float fallback)
    {
        return v != null ? v.get() : fallback;
    }

    private static void setBool(ValueBoolean v, boolean val)
    {
        if (v != null && v.get() != val)
        {
            v.set(val);
        }
    }

    private static void setInt(ValueInt v, int val)
    {
        if (v != null && v.get() != val)
        {
            v.set(val);
        }
    }

    private static void setFloat(ValueFloat v, float val)
    {
        if (v != null && Float.compare(v.get(), val) != 0)
        {
            v.set(val);
        }
    }

    private static final class Snapshot
    {
        boolean showGuides;
        int shadowQuality;
        boolean shadowBlocks;
        int maxShaderLights;
        float vlIntensity;
        int vlSteps;
        float vlMaxDist;
        boolean vlShadows;
        int vlShadowStride;
        float vlTipBoost;
        float vlTipRadius;
        boolean vlNoise;
        float vlNoiseAmount;
        float vlNoiseScale;
        float vlNoiseSpeed;
        float vlNoiseMorph;
        int vlNoiseStride;
        boolean vlBlueNoise;
        boolean vlDitherTemporal;
        boolean vlClusterCull;
        boolean vlShadowHiz;
        boolean outline;
        int outlineTarget;
        float outlineStrength;
        int outlinePixelSize;
        float outlineFresnelPower;
        float outlineBack;
        boolean outlineFront;
        float outlineFrontStrength;
        boolean outlineGlow;
        float outlineGlowStrength;
        boolean shadowsLive;
        float shadowSoftness;
        boolean shadowPartialTile;
        boolean surfaceDiffuse;
        float surfaceIntensity;
        boolean surfaceSpecular;
        float surfaceSpecularIntensity;
        boolean toon;
        int toonBands;
        float toonSmooth;

        void copyFrom(Snapshot o)
        {
            this.showGuides = o.showGuides;
            this.shadowQuality = o.shadowQuality;
            this.shadowBlocks = o.shadowBlocks;
            this.maxShaderLights = o.maxShaderLights;
            this.vlIntensity = o.vlIntensity;
            this.vlSteps = o.vlSteps;
            this.vlMaxDist = o.vlMaxDist;
            this.vlShadows = o.vlShadows;
            this.vlShadowStride = o.vlShadowStride;
            this.vlTipBoost = o.vlTipBoost;
            this.vlTipRadius = o.vlTipRadius;
            this.vlNoise = o.vlNoise;
            this.vlNoiseAmount = o.vlNoiseAmount;
            this.vlNoiseScale = o.vlNoiseScale;
            this.vlNoiseSpeed = o.vlNoiseSpeed;
            this.vlNoiseMorph = o.vlNoiseMorph;
            this.vlNoiseStride = o.vlNoiseStride;
            this.vlBlueNoise = o.vlBlueNoise;
            this.vlDitherTemporal = o.vlDitherTemporal;
            this.vlClusterCull = o.vlClusterCull;
            this.vlShadowHiz = o.vlShadowHiz;
            this.outline = o.outline;
            this.outlineTarget = o.outlineTarget;
            this.outlineStrength = o.outlineStrength;
            this.outlinePixelSize = o.outlinePixelSize;
            this.outlineFresnelPower = o.outlineFresnelPower;
            this.outlineBack = o.outlineBack;
            this.outlineFront = o.outlineFront;
            this.outlineFrontStrength = o.outlineFrontStrength;
            this.outlineGlow = o.outlineGlow;
            this.outlineGlowStrength = o.outlineGlowStrength;
            this.shadowsLive = o.shadowsLive;
            this.shadowSoftness = o.shadowSoftness;
            this.shadowPartialTile = o.shadowPartialTile;
            this.surfaceDiffuse = o.surfaceDiffuse;
            this.surfaceIntensity = o.surfaceIntensity;
            this.surfaceSpecular = o.surfaceSpecular;
            this.surfaceSpecularIntensity = o.surfaceSpecularIntensity;
            this.toon = o.toon;
            this.toonBands = o.toonBands;
            this.toonSmooth = o.toonSmooth;
        }

        boolean equalsValues(Snapshot o)
        {
            return this.showGuides == o.showGuides
                && this.shadowQuality == o.shadowQuality
                && this.shadowBlocks == o.shadowBlocks
                && this.maxShaderLights == o.maxShaderLights
                && Float.compare(this.vlIntensity, o.vlIntensity) == 0
                && this.vlSteps == o.vlSteps
                && Float.compare(this.vlMaxDist, o.vlMaxDist) == 0
                && this.vlShadows == o.vlShadows
                && this.vlShadowStride == o.vlShadowStride
                && Float.compare(this.vlTipBoost, o.vlTipBoost) == 0
                && Float.compare(this.vlTipRadius, o.vlTipRadius) == 0
                && this.vlNoise == o.vlNoise
                && Float.compare(this.vlNoiseAmount, o.vlNoiseAmount) == 0
                && Float.compare(this.vlNoiseScale, o.vlNoiseScale) == 0
                && Float.compare(this.vlNoiseSpeed, o.vlNoiseSpeed) == 0
                && Float.compare(this.vlNoiseMorph, o.vlNoiseMorph) == 0
                && this.vlNoiseStride == o.vlNoiseStride
                && this.vlBlueNoise == o.vlBlueNoise
                && this.vlDitherTemporal == o.vlDitherTemporal
                && this.vlClusterCull == o.vlClusterCull
                && this.vlShadowHiz == o.vlShadowHiz
                && this.outline == o.outline
                && this.outlineTarget == o.outlineTarget
                && Float.compare(this.outlineStrength, o.outlineStrength) == 0
                && this.outlinePixelSize == o.outlinePixelSize
                && Float.compare(this.outlineFresnelPower, o.outlineFresnelPower) == 0
                && Float.compare(this.outlineBack, o.outlineBack) == 0
                && this.outlineFront == o.outlineFront
                && Float.compare(this.outlineFrontStrength, o.outlineFrontStrength) == 0
                && this.outlineGlow == o.outlineGlow
                && Float.compare(this.outlineGlowStrength, o.outlineGlowStrength) == 0
                && this.shadowsLive == o.shadowsLive
                && Float.compare(this.shadowSoftness, o.shadowSoftness) == 0
                && this.shadowPartialTile == o.shadowPartialTile
                && this.surfaceDiffuse == o.surfaceDiffuse
                && Float.compare(this.surfaceIntensity, o.surfaceIntensity) == 0
                && this.surfaceSpecular == o.surfaceSpecular
                && Float.compare(this.surfaceSpecularIntensity, o.surfaceSpecularIntensity) == 0
                && this.toon == o.toon
                && this.toonBands == o.toonBands
                && Float.compare(this.toonSmooth, o.toonSmooth) == 0;
        }
    }
}
