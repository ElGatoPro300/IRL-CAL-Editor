package elgatopro300.irlcal.light;

import elgatopro300.irlcal.core.light.LightProfile;
import elgatopro300.irlcal.core.light.LightRegistry;
import elgatopro300.irlcal.manager.LightEffectsProfile;
import elgatopro300.irlcal.manager.LightInstance;

/**
 * Adapts a {@link LightInstance}'s {@link LightEffectsProfile} to {@code irl-core}'s
 * per-light {@link LightProfile} contract without per-frame heap allocations.
 */
public final class LightProfileRegistration
{
    private LightProfileRegistration()
    {
    }

    /**
     * Pushes or clears the per-light profile for the given light ID in {@link LightRegistry}.
     */
    public static void apply(LightInstance light)
    {
        if (light == null)
        {
            return;
        }

        LightEffectsProfile e = light.getProfile();
        long id = light.id;

        if (e.isDefault())
        {
            LightRegistry.setProfile(id, null);
            return;
        }

        LightProfile p = light.coreProfileCache instanceof LightProfile cached ? cached : new LightProfile();

        light.coreProfileCache = p;

        p.customVl = e.customVl;
        p.customOutline = e.customOutline;
        p.selectedReplays = false;
        p.selectedLightReplays = false;

        p.intensity = e.vlEnabled ? e.vlIntensity : 0F;
        p.maxDist = e.vlMaxDist;
        p.tipBoost = e.vlTipBoost;
        p.tipRadius = e.vlTipRadius;
        p.noiseAmount = e.vlNoiseAmount;
        p.noiseScale = e.vlNoiseScale;
        p.noiseSpeed = e.vlNoiseSpeed;
        p.noiseMorph = e.vlNoiseMorph;
        p.steps = LightConfig.vlSteps();
        p.shadowStride = LightConfig.vlShadowStride();
        p.noiseStride = LightConfig.vlNoiseStride();

        p.flags = (e.vlShadows ? 1 : 0)
            | (e.vlNoise ? 2 : 0)
            | (e.outline ? 256 : 0)
            | (e.outlineFront ? 512 : 0)
            | (e.outlineGlow ? 1024 : 0)
            | ((e.outlineTarget & 3) << 11);

        p.strength = e.outlineStrength;
        p.fresnel = e.outlineFresnel;
        p.back = e.outlineBack;
        p.front = e.outlineFrontStrength;
        p.glow = e.outlineGlowStrength;
        p.pixelSize = e.outlinePixelSize <= 0F ? LightConfig.outlinePixelSize : Math.max(1, Math.round(e.outlinePixelSize));

        LightRegistry.setProfile(id, p);
    }

    /**
     * Copies current global VL or Outline settings into a light's profile and enables that override half.
     */
    public static void copyGlobals(LightEffectsProfile profile, boolean volumetric)
    {
        if (profile == null)
        {
            return;
        }

        if (volumetric)
        {
            profile.vlIntensity = LightConfig.vlIntensity;
            profile.vlMaxDist = LightConfig.vlMaxDist;
            profile.vlShadows = LightConfig.vlShadows;
            profile.vlTipBoost = LightConfig.vlTipBoost;
            profile.vlTipRadius = LightConfig.vlTipRadius;
            profile.vlNoise = LightConfig.vlNoise;
            profile.vlNoiseAmount = LightConfig.vlNoiseAmount;
            profile.vlNoiseScale = LightConfig.vlNoiseScale;
            profile.vlNoiseSpeed = LightConfig.vlNoiseSpeed;
            profile.vlNoiseMorph = LightConfig.vlNoiseMorph;
            profile.vlEnabled = true;
            profile.customVl = true;
        }
        else
        {
            profile.outline = LightConfig.outline;
            profile.outlineTarget = LightConfig.outlineTarget;
            profile.outlineStrength = LightConfig.outlineStrength;
            profile.outlinePixelSize = LightConfig.outlinePixelSize;
            profile.outlineFresnel = LightConfig.outlineFresnelPower;
            profile.outlineBack = LightConfig.outlineBack;
            profile.outlineFront = LightConfig.outlineFront;
            profile.outlineFrontStrength = LightConfig.outlineFrontStrength;
            profile.outlineGlow = LightConfig.outlineGlow;
            profile.outlineGlowStrength = LightConfig.outlineGlowStrength;
            profile.customOutline = true;
        }
    }
}
