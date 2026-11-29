package elgatopro300.cal_lights.manager;

import elgatopro300.cal_lights.animation.LightAnimation;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Pure Java mapper between runtime {@link LightInstance} objects and {@link LightInstanceDto} snapshots.
 */
public final class LightDtoMapper
{
    private static final Gson GSON = new Gson();

    private LightDtoMapper()
    {
    }

    /**
     * Collects persistent point and spot lights into DTO snapshots.
     */
    public static List<LightInstanceDto> collectPersistentDtos(LightManager manager)
    {
        List<LightInstanceDto> list = new ArrayList<>();

        appendPersistent(manager.getPointLights(), list);
        appendPersistent(manager.getSpotLights(), list);

        return list;
    }

    /**
     * Duplicates a copied DTO with a new ID, position, and name, deep-cloning any animation.
     */
    public static LightInstance duplicateIntoManager(
        LightManager manager,
        LightInstanceDto template,
        int newId,
        double x,
        double y,
        double z,
        String newName
    )
    {
        String json = GSON.toJson(template);
        LightInstanceDto copy = GSON.fromJson(json, LightInstanceDto.class);

        copy.id = newId;
        copy.x = x;
        copy.y = y;
        copy.z = z;
        copy.name = newName;

        if (template.animation != null)
        {
            copy.animation = GSON.fromJson(GSON.toJson(template.animation), LightAnimation.class);
        }

        return applyToManager(manager, copy, false);
    }

    /**
     * Restores a DTO into the given {@link LightManager}, unifying common point/spot attributes.
     */
    public static LightInstance applyToManager(
        LightManager manager,
        LightInstanceDto dto,
        boolean applyZeroDefaults
    )
    {
        LightInstance light;

        if (dto.isSpot)
        {
            light = manager.updateSpot(
                dto.id,
                dto.x,
                dto.y,
                dto.z,
                dto.dx,
                dto.dy,
                dto.dz,
                dto.r,
                dto.g,
                dto.b,
                dto.intensity,
                dto.innerAngle,
                dto.outerAngle,
                dto.distance
            );
            light.goboName = dto.goboName == null ? "None" : dto.goboName;
            light.goboRotation = dto.goboRotation;
            light.cookieScale = dto.cookieScale == 0F ? 1F : dto.cookieScale;
            light.cookieInvert = dto.cookieInvert;

            if (!applyZeroDefaults || dto.rx != 0F || dto.ry != 0F || dto.rz != 0F)
            {
                light.rx = dto.rx;
                light.ry = dto.ry;
                light.rz = dto.rz;
            }
        }
        else
        {
            light = manager.updatePoint(
                dto.id,
                dto.x,
                dto.y,
                dto.z,
                dto.r,
                dto.g,
                dto.b,
                dto.intensity,
                dto.radius
            );
        }

        light.persistent = true;
        light.visible = dto.visible;
        light.fogEnabled = dto.fogEnabled;
        light.name = dto.name == null ? "" : dto.name;

        if (applyZeroDefaults)
        {
            light.beamStrength = dto.fogDispersion == 0F ? 1F : dto.fogDispersion;
            light.vlDensity = dto.fogDensity == 0F ? 0.05F : dto.fogDensity;
            light.anisotropy = dto.fogAnisotropy == 0F ? 0.4F : dto.fogAnisotropy;
        }
        else
        {
            light.beamStrength = dto.fogDispersion;
            light.vlDensity = dto.fogDensity;
            light.anisotropy = dto.fogAnisotropy;
        }

        light.shadowEnabled = dto.shadowEnabled;
        light.bulbSize = dto.shadowSoftness;
        light.entitiesOnly = dto.entitiesOnly;
        light.blocksOnly = dto.blocksOnly;

        if (dto.animation != null)
        {
            light.animation = dto.animation;
        }

        if (dto.profile != null)
        {
            light.getProfile().copyFrom(dto.profile);
        }

        return light;
    }

    private static void appendPersistent(Collection<LightInstance> lights, List<LightInstanceDto> out)
    {
        for (LightInstance light : lights)
        {
            if (light.persistent)
            {
                out.add(new LightInstanceDto(light));
            }
        }
    }
}
