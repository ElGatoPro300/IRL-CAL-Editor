package elgatopro300.cal_lights.math;

import elgatopro300.cal_lights.manager.LightInstance;

/**
 * Pure Java orientation helpers converting between Euler angles (degrees) and spot direction vectors.
 */
public final class LightOrientationMath
{
    private static final float DIRECTION_EPSILON = 0.0001F;

    private LightOrientationMath()
    {
    }

    /**
     * Converts RX, RY, RZ Euler angles (in degrees) to a unit direction vector by rotating (0, 0, -1).
     */
    public static float[] directionFromEuler(float rx, float ry, float rz)
    {
        float radX = (float) Math.toRadians(rx);
        float radY = (float) Math.toRadians(ry);
        float radZ = (float) Math.toRadians(rz);

        float x = 0F;
        float y = 0F;
        float z = -1F;

        /* 1. Rotate around X axis */
        float cosX = (float) Math.cos(radX);
        float sinX = (float) Math.sin(radX);
        float y1 = y * cosX - z * sinX;
        float z1 = y * sinX + z * cosX;
        float x1 = x;

        /* 2. Rotate around Y axis */
        float cosY = (float) Math.cos(radY);
        float sinY = (float) Math.sin(radY);
        float x2 = x1 * cosY + z1 * sinY;
        float y2 = y1;
        float z2 = -x1 * sinY + z1 * cosY;

        /* 3. Rotate around Z axis */
        float cosZ = (float) Math.cos(radZ);
        float sinZ = (float) Math.sin(radZ);
        float x3 = x2 * cosZ - y2 * sinZ;
        float y3 = x2 * sinZ + y2 * cosZ;
        float z3 = z2;

        return new float[] { x3, y3, z3 };
    }

    /**
     * Updates a light's direction vector (dx, dy, dz) from its Euler rotation (rx, ry, rz).
     */
    public static void applyEulerToSpotDirection(LightInstance light)
    {
        if (light == null)
        {
            return;
        }

        float[] dir = directionFromEuler(light.rx, light.ry, light.rz);

        light.dx = dir[0];
        light.dy = dir[1];
        light.dz = dir[2];
    }

    /**
     * Synchronizes a light's Euler angles (rx, ry) from its current direction vector.
     */
    public static void updateEulerFromDirection(
        LightInstance light,
        boolean normalize,
        boolean wrapRyPositive,
        boolean resetOnZero
    )
    {
        if (light == null)
        {
            return;
        }

        if (normalize)
        {
            float len = (float) Math.sqrt(light.dx * light.dx + light.dy * light.dy + light.dz * light.dz);

            if (len > DIRECTION_EPSILON)
            {
                float ndx = light.dx / len;
                float ndy = Math.max(-1F, Math.min(1F, light.dy / len));
                float ndz = light.dz / len;

                light.rx = (float) Math.toDegrees(Math.asin(ndy));
                light.ry = (float) Math.toDegrees(Math.atan2(-ndx, -ndz));

                if (wrapRyPositive && light.ry < 0F)
                {
                    light.ry += 360F;
                }
            }
            else if (resetOnZero)
            {
                light.rx = -90F;
                light.ry = 0F;
            }

            if (resetOnZero)
            {
                light.rz = 0F;
            }

            return;
        }

        float clampedDy = Math.max(-1F, Math.min(1F, light.dy));

        light.rx = (float) Math.toDegrees(Math.asin(clampedDy));
        light.ry = (float) Math.toDegrees(Math.atan2(-light.dx, -light.dz));
    }
}
