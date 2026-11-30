package elgatopro300.irlcal.manager;

/**
 * Pure Domain per-light volumetric and outline override settings, aligned with BBS CML IRLights
 * {@code LightEffects} and {@code elgatopro300.irlcal.core.light.LightProfile}.
 */
public class LightEffectsProfile
{
    public boolean customVl;
    public boolean vlEnabled = true;
    public float vlIntensity = 1F;
    public float vlMaxDist = 96F;
    public boolean vlShadows = true;
    public float vlTipBoost = 1.5F;
    public float vlTipRadius = 1.5F;
    public boolean vlNoise = true;
    public float vlNoiseAmount = 0.6F;
    public float vlNoiseScale = 2F;
    public float vlNoiseSpeed = 0.25F;
    public float vlNoiseMorph;

    public boolean customOutline;
    public boolean outline = true;
    public int outlineTarget = 1;
    public float outlineStrength = 0.65F;
    public float outlinePixelSize;
    public float outlineFresnel = 2.2F;
    public float outlineBack = 1F;
    public boolean outlineFront;
    public float outlineFrontStrength = 0.3F;
    public boolean outlineGlow;
    public float outlineGlowStrength = 0.12F;

    /**
     * Returns true when neither volumetric nor outline per-light overrides are active.
     */
    public boolean isDefault()
    {
        return !this.customVl && !this.customOutline;
    }

    /**
     * Returns a deep copy of this profile.
     */
    public LightEffectsProfile copy()
    {
        LightEffectsProfile out = new LightEffectsProfile();

        out.copyFrom(this);
        return out;
    }

    /**
     * Copies every field from {@code other} into this instance.
     */
    public void copyFrom(LightEffectsProfile other)
    {
        if (other == null)
        {
            return;
        }

        this.customVl = other.customVl;
        this.vlEnabled = other.vlEnabled;
        this.vlIntensity = other.vlIntensity;
        this.vlMaxDist = other.vlMaxDist;
        this.vlShadows = other.vlShadows;
        this.vlTipBoost = other.vlTipBoost;
        this.vlTipRadius = other.vlTipRadius;
        this.vlNoise = other.vlNoise;
        this.vlNoiseAmount = other.vlNoiseAmount;
        this.vlNoiseScale = other.vlNoiseScale;
        this.vlNoiseSpeed = other.vlNoiseSpeed;
        this.vlNoiseMorph = other.vlNoiseMorph;

        this.customOutline = other.customOutline;
        this.outline = other.outline;
        this.outlineTarget = other.outlineTarget;
        this.outlineStrength = other.outlineStrength;
        this.outlinePixelSize = other.outlinePixelSize;
        this.outlineFresnel = other.outlineFresnel;
        this.outlineBack = other.outlineBack;
        this.outlineFront = other.outlineFront;
        this.outlineFrontStrength = other.outlineFrontStrength;
        this.outlineGlow = other.outlineGlow;
        this.outlineGlowStrength = other.outlineGlowStrength;
    }
}
