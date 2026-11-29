package elgatopro300.cal_lights.manager;

import elgatopro300.cal_lights.animation.LightAnimation;

/**
 * Serializable light snapshot DTO shared by world persistence, undo history, and clipboard copy/paste.
 */
public class LightInstanceDto
{
    public int id;
    public String name = "";
    public boolean isSpot;
    public double x;
    public double y;
    public double z;
    public float r;
    public float g;
    public float b;
    public float intensity;
    public float radius;
    public float dx;
    public float dy;
    public float dz;
    public float innerAngle;
    public float outerAngle;
    public float distance;
    public boolean visible;
    public boolean fogEnabled;
    public float fogDispersion;
    public float fogDensity;
    public float fogAnisotropy;
    public float rx;
    public float ry;
    public float rz;
    public boolean shadowEnabled;
    public float shadowSoftness;
    public boolean entitiesOnly;
    public boolean blocksOnly;
    public String goboName = "None";
    public float goboRotation;
    public float cookieScale = 1F;
    public boolean cookieInvert;
    public LightAnimation animation;
    public LightEffectsProfile profile;

    public LightInstanceDto()
    {
    }

    public LightInstanceDto(LightInstance light)
    {
        this.id = light.id;
        this.name = light.name == null ? "" : light.name;
        this.isSpot = light.isSpot;
        this.x = light.x;
        this.y = light.y;
        this.z = light.z;
        this.r = light.r;
        this.g = light.g;
        this.b = light.b;
        this.intensity = light.intensity;
        this.radius = light.radius;
        this.dx = light.dx;
        this.dy = light.dy;
        this.dz = light.dz;
        this.innerAngle = light.angle;
        this.outerAngle = light.soft;
        this.distance = light.distance;
        this.visible = light.visible;
        this.fogEnabled = light.fogEnabled;
        this.fogDispersion = light.beamStrength;
        this.fogDensity = light.vlDensity;
        this.fogAnisotropy = light.anisotropy;
        this.rx = light.rx;
        this.ry = light.ry;
        this.rz = light.rz;
        this.shadowEnabled = light.shadowEnabled;
        this.shadowSoftness = light.bulbSize;
        this.entitiesOnly = light.entitiesOnly;
        this.blocksOnly = light.blocksOnly;
        this.goboName = light.goboName == null ? "None" : light.goboName;
        this.goboRotation = light.goboRotation;
        this.cookieScale = light.cookieScale;
        this.cookieInvert = light.cookieInvert;
        this.animation = light.animation;
        this.profile = light.getProfile().copy();
    }
}
