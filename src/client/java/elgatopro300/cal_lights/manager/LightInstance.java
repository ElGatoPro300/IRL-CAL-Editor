package elgatopro300.cal_lights.manager;

import elgatopro300.cal_lights.animation.LightAnimation;
import elgatopro300.cal_lights.math.LightOrientationMath;

/**
 * Runtime representation of a point or spot light managed by the CAL editor.
 */
public class LightInstance
{
    public final int id;
    public String name = "";
    public boolean isSpot;
    public boolean visible = true;

    public double x;
    public double y;
    public double z;

    public float r = 1F;
    public float g = 1F;
    public float b = 1F;

    public float intensity = 1F;
    public float radius = 6F;

    public float dx;
    public float dy = -1F;
    public float dz;

    /* Spot cone: angle = outer cone full angle (1..179 deg), soft = penumbra width (0..60 deg) */
    public float angle = 35F;
    public float soft = 10F;
    public float distance = 12F;

    public float rx = -90F;
    public float ry;
    public float rz;

    public boolean fogEnabled = true;
    public float beamStrength = 1F;
    public float vlDensity = 0.05F;
    public float anisotropy = 0.4F;

    public boolean shadowEnabled;
    public float bulbSize;

    public boolean entitiesOnly;
    public boolean blocksOnly;

    public String goboName = "None";
    public float goboRotation;
    public float cookieScale = 1F;
    public boolean cookieInvert;

    public boolean persistent;
    public int counter = 2;

    public Double shaderX;
    public Double shaderY;
    public Double shaderZ;
    public Float shaderDx;
    public Float shaderDy;
    public Float shaderDz;

    public LightAnimation animation;
    public LightEffectsProfile profile = new LightEffectsProfile();
    public transient Object coreProfileCache;

    public LightInstance(int id)
    {
        this.id = id;
    }

    /**
     * Returns the non-null per-light volumetric and outline override profile.
     */
    public LightEffectsProfile getProfile()
    {
        if (this.profile == null)
        {
            this.profile = new LightEffectsProfile();
        }

        return this.profile;
    }

    public double getShaderX()
    {
        return this.shaderX != null ? this.shaderX : this.x;
    }

    public double getShaderY()
    {
        return this.shaderY != null ? this.shaderY : this.y;
    }

    public double getShaderZ()
    {
        return this.shaderZ != null ? this.shaderZ : this.z;
    }

    public float getShaderDx()
    {
        return this.shaderDx != null ? this.shaderDx : this.dx;
    }

    public float getShaderDy()
    {
        return this.shaderDy != null ? this.shaderDy : this.dy;
    }

    public float getShaderDz()
    {
        return this.shaderDz != null ? this.shaderDz : this.dz;
    }

    /**
     * Derived outer angle in degrees (= angle).
     */
    public float getOuterAngleDeg()
    {
        return this.angle;
    }

    /**
     * Derived inner angle in degrees = max(1, angle - soft), clamped to <= angle.
     */
    public float getInnerAngleDeg()
    {
        float inner = Math.max(1F, this.angle - this.soft);

        return Math.min(inner, this.angle);
    }

    public void mark()
    {
        /* Keeps non-persistent lights alive for 2 ticks to bridge frame gaps */
        this.counter = 2;
    }

    public void setPoint(double x, double y, double z, float r, float g, float b, float intensity, float radius)
    {
        this.isSpot = false;
        this.x = x;
        this.y = y;
        this.z = z;
        this.r = r;
        this.g = g;
        this.b = b;
        this.intensity = intensity;
        this.radius = radius;
        this.clearShaderOverrides();
    }

    public void setSpot(
        double x,
        double y,
        double z,
        float dx,
        float dy,
        float dz,
        float r,
        float g,
        float b,
        float intensity,
        float angle,
        float soft,
        float distance
    )
    {
        this.isSpot = true;
        this.x = x;
        this.y = y;
        this.z = z;
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
        this.r = r;
        this.g = g;
        this.b = b;
        this.intensity = intensity;
        this.angle = angle;
        this.soft = soft;
        this.distance = distance;
        this.clearShaderOverrides();

        LightOrientationMath.updateEulerFromDirection(this, true, true, true);
    }

    private void clearShaderOverrides()
    {
        this.shaderX = null;
        this.shaderY = null;
        this.shaderZ = null;
        this.shaderDx = null;
        this.shaderDy = null;
        this.shaderDz = null;
    }
}
