package elgatopro300.cal_lights.manager;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Central registry for active point and spot lights in the client session.
 */
public class LightManager
{
    public static final LightManager INSTANCE = new LightManager();

    private final Map<Integer, LightInstance> pointLights = new LinkedHashMap<>();
    private final Map<Integer, LightInstance> spotLights = new LinkedHashMap<>();

    public LightInstance updatePoint(int id, double x, double y, double z, float r, float g, float b, float intensity, float radius)
    {
        LightInstance inst = this.pointLights.computeIfAbsent(id, k -> new LightInstance(id));

        inst.mark();
        inst.setPoint(x, y, z, r, g, b, intensity, radius);

        return inst;
    }

    public LightInstance updateSpot(
        int id,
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
        float innerAngle,
        float outerAngle,
        float distance
    )
    {
        LightInstance inst = this.spotLights.computeIfAbsent(id, k -> new LightInstance(id));

        inst.mark();
        inst.setSpot(x, y, z, dx, dy, dz, r, g, b, intensity, innerAngle, outerAngle, distance);

        return inst;
    }

    public void removePoint(int id)
    {
        this.pointLights.remove(id);
    }

    public void removeSpot(int id)
    {
        this.spotLights.remove(id);
    }

    public void convertLightType(int id, boolean makeSpot)
    {
        if (makeSpot)
        {
            LightInstance inst = this.pointLights.remove(id);

            if (inst != null)
            {
                inst.isSpot = true;
                this.spotLights.put(id, inst);
            }
        }
        else
        {
            LightInstance inst = this.spotLights.remove(id);

            if (inst != null)
            {
                inst.isSpot = false;
                this.pointLights.put(id, inst);
            }
        }
    }

    public LightInstance findById(int id)
    {
        LightInstance point = this.pointLights.get(id);

        if (point != null)
        {
            return point;
        }

        return this.spotLights.get(id);
    }

    public void tick()
    {
        long now = System.currentTimeMillis();

        this.tickLightCollection(this.pointLights, now);
        this.tickLightCollection(this.spotLights, now);
    }

    public Collection<LightInstance> getPointLights()
    {
        return this.pointLights.values();
    }

    public Collection<LightInstance> getSpotLights()
    {
        return this.spotLights.values();
    }

    public void clear()
    {
        this.pointLights.clear();
        this.spotLights.clear();
    }

    private void tickLightCollection(Map<Integer, LightInstance> lights, long now)
    {
        lights.entrySet().removeIf(entry ->
        {
            LightInstance light = entry.getValue();

            if (light.persistent)
            {
                if (light.animation != null && light.animation.enabled)
                {
                    light.animation.apply(light, now);
                }

                return false;
            }

            light.counter--;

            return light.counter <= 0;
        });
    }
}
