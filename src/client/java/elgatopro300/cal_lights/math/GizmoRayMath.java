package elgatopro300.cal_lights.math;

import elgatopro300.cal_lights.gizmo.GizmoConstants;
import elgatopro300.cal_lights.gizmo.LightGizmo;
import elgatopro300.cal_lights.manager.LightInstance;

import org.joml.Intersectiond;
import org.joml.Matrix4f;
import org.joml.Vector2d;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.Collection;

/**
 * Pure Java/JOML raycasting, projection, and intersection math for the 3D light gizmo.
 * Zero Minecraft or OpenGL imports.
 */
public final class GizmoRayMath
{
    private GizmoRayMath()
    {
    }

    public static Vector3d computeRayDirection(
        double mouseX,
        double mouseY,
        int screenWidth,
        int screenHeight,
        Matrix4f projection,
        Matrix4f modelView
    )
    {
        float x = (2F * (float) mouseX) / screenWidth - 1F;
        float y = 1F - (2F * (float) mouseY) / screenHeight;

        Matrix4f invProj = new Matrix4f(projection).invert();
        Vector4f rayClip = new Vector4f(x, y, -1F, 1F).mul(invProj);
        Vector3f rayEye = new Vector3f(rayClip.x / rayClip.w, rayClip.y / rayClip.w, rayClip.z / rayClip.w);

        Matrix4f invView = new Matrix4f(modelView).invert();
        Vector4f rayWorld4 = new Vector4f(rayEye.x, rayEye.y, rayEye.z, 0F).mul(invView);
        Vector3f rayWorld = new Vector3f(rayWorld4.x, rayWorld4.y, rayWorld4.z).normalize();

        return new Vector3d(rayWorld.x, rayWorld.y, rayWorld.z);
    }

    public static Vector2d projectToScreen(
        Vector3d worldPos,
        Vector3d camPos,
        Matrix4f modelView,
        Matrix4f projection,
        int screenWidth,
        int screenHeight
    )
    {
        if (worldPos == null)
        {
            return null;
        }

        Vector4f eye = new Vector4f(
            (float) (worldPos.x - camPos.x),
            (float) (worldPos.y - camPos.y),
            (float) (worldPos.z - camPos.z),
            1F
        ).mul(modelView);

        Vector4f clip = new Vector4f(eye).mul(projection);

        if (clip.w <= 1.0E-6F)
        {
            return null;
        }

        double ndcX = clip.x / clip.w;
        double ndcY = clip.y / clip.w;
        double centerX = (ndcX * 0.5D + 0.5D) * screenWidth;
        double centerY = (0.5D - ndcY * 0.5D) * screenHeight;

        return new Vector2d(centerX, centerY);
    }

    public static LightInstance pickBillboard(
        Vector3d rayStart,
        Vector3d rayDir,
        Collection<LightInstance> points,
        Collection<LightInstance> spots
    )
    {
        LightInstance bestMatch = null;
        double bestDist = Double.MAX_VALUE;

        for (LightInstance light : points)
        {
            double distToLine = distanceToRay(rayStart, rayDir, new Vector3d(light.x, light.y, light.z));
            double maxDist = computeBillboardPickRadius(rayStart, light);

            if (distToLine < maxDist && distToLine < bestDist)
            {
                bestDist = distToLine;
                bestMatch = light;
            }
        }

        for (LightInstance light : spots)
        {
            double distToLine = distanceToRay(rayStart, rayDir, new Vector3d(light.x, light.y, light.z));
            double maxDist = computeBillboardPickRadius(rayStart, light);

            if (distToLine < maxDist && distToLine < bestDist)
            {
                bestDist = distToLine;
                bestMatch = light;
            }
        }

        return bestMatch;
    }

    public static int pickAxisHandle(
        Vector3d rayStart,
        Vector3d rayDir,
        Vector3d lightPos,
        double scale,
        LightGizmo.Mode mode,
        float sx,
        float sy,
        float sz,
        Vector3f camDir,
        Vector2d center2D,
        Vector2d viewEdge2D,
        double mouseX,
        double mouseY
    )
    {
        Vector3d localRayStart = new Vector3d(rayStart).sub(lightPos).mul(1D / scale);

        if ((mode == LightGizmo.Mode.ROTATE || mode == LightGizmo.Mode.COMBINED) && center2D != null && viewEdge2D != null)
        {
            double ringScreenRadius = center2D.distance(viewEdge2D);
            double mouseDist = center2D.distance(new Vector2d(mouseX, mouseY));

            if (Math.abs(mouseDist - ringScreenRadius) <= 14D)
            {
                return GizmoConstants.STENCIL_VIEW;
            }
        }

        if ((mode == LightGizmo.Mode.TRANSLATE || mode == LightGizmo.Mode.COMBINED)
            && intersectAABB(localRayStart, rayDir, -0.05D, -0.05D, -0.05D, 0.05D, 0.05D, 0.05D))
        {
            return GizmoConstants.STENCIL_FREE;
        }

        if (mode == LightGizmo.Mode.TRANSLATE || mode == LightGizmo.Mode.COMBINED)
        {
            int planeHit = pickPlaneHandle(localRayStart, rayDir, sx, sy, sz);

            if (planeHit != GizmoConstants.STENCIL_NONE)
            {
                return planeHit;
            }

            int axisHit = pickTranslateBarHandle(localRayStart, rayDir, sx, sy, sz);

            if (axisHit != GizmoConstants.STENCIL_NONE)
            {
                return axisHit;
            }
        }

        if (mode == LightGizmo.Mode.ROTATE || mode == LightGizmo.Mode.COMBINED || mode == LightGizmo.Mode.TOP)
        {
            double ringR = 0.22D * GizmoConstants.COMBINED_ROTATE_SCALE;
            double ringT = 0.04D;
            double viewRingR = ringR * GizmoConstants.VIEW_RING_SCALE;

            if (intersectViewRing(localRayStart, rayDir, camDir, viewRingR, ringT))
            {
                return GizmoConstants.STENCIL_VIEW;
            }

            if (intersectTorus(localRayStart, rayDir, LightGizmo.Axis.X, ringR, ringT))
            {
                return GizmoConstants.STENCIL_ROTATE_X;
            }

            if (intersectTorus(localRayStart, rayDir, LightGizmo.Axis.Y, ringR, ringT))
            {
                return GizmoConstants.STENCIL_ROTATE_Y;
            }

            if (intersectTorus(localRayStart, rayDir, LightGizmo.Axis.Z, ringR, ringT))
            {
                return GizmoConstants.STENCIL_ROTATE_Z;
            }

            double trackR = ringR * 1.85D * 0.5D;

            if (hitsTrackball(localRayStart, rayDir, trackR))
            {
                return GizmoConstants.STENCIL_TRACKBALL;
            }
        }

        return GizmoConstants.STENCIL_NONE;
    }

    public static Vector3d projectMouseOnAxis(Vector3d rayStart, Vector3d rayDir, Vector3d axisOrigin, int axis)
    {
        Vector3d axisDir = axis == 0 ? new Vector3d(1D, 0D, 0D) : axis == 1 ? new Vector3d(0D, 1D, 0D) : new Vector3d(0D, 0D, 1D);
        Vector3d w0 = new Vector3d(axisOrigin).sub(rayStart);
        double a = axisDir.dot(axisDir);
        double b = axisDir.dot(rayDir);
        double c = rayDir.dot(rayDir);
        double d = axisDir.dot(w0);
        double e = rayDir.dot(w0);
        double denom = a * c - b * b;

        if (Math.abs(denom) < 1.0E-5D)
        {
            return new Vector3d(axisOrigin);
        }

        double s = (b * e - c * d) / denom;

        return new Vector3d(axisOrigin).fma(s, axisDir);
    }

    public static Vector3d projectMouseOnPlane(Vector3d rayStart, Vector3d rayDir, Vector3d planeOrigin, int plane)
    {
        Vector3d normal = plane == 3 ? new Vector3d(0D, 1D, 0D) : plane == 4 ? new Vector3d(0D, 0D, 1D) : new Vector3d(1D, 0D, 0D);
        double denom = normal.dot(rayDir);

        if (Math.abs(denom) < 1.0E-5D)
        {
            return new Vector3d(planeOrigin);
        }

        double t = new Vector3d(planeOrigin).sub(rayStart).dot(normal) / denom;

        return new Vector3d(rayStart).fma(t, rayDir);
    }

    public static Vector3d projectMouseFree(Vector3d rayStart, Vector3d rayDir, Vector3d origin, Vector3d camDir)
    {
        double denom = camDir.dot(rayDir);

        if (Math.abs(denom) < 1.0E-5D)
        {
            return new Vector3d(origin);
        }

        double t = new Vector3d(origin).sub(rayStart).dot(camDir) / denom;

        return new Vector3d(rayStart).fma(t, rayDir);
    }

    public static double compute3DRingAngle(Vector3d rayStart, Vector3d rayDir, Vector3d lightPos, LightGizmo.Axis axis)
    {
        Vector3d normal = axis == LightGizmo.Axis.X
            ? new Vector3d(1D, 0D, 0D)
            : axis == LightGizmo.Axis.Y ? new Vector3d(0D, 1D, 0D) : new Vector3d(0D, 0D, 1D);
        double denom = normal.dot(rayDir);

        if (Math.abs(denom) < 1.0E-6D)
        {
            return 0D;
        }

        double t = new Vector3d(lightPos).sub(rayStart).dot(normal) / denom;
        Vector3d hitPoint = new Vector3d(rayStart).fma(t, rayDir);
        Vector3d local = hitPoint.sub(lightPos);

        double rad;

        if (axis == LightGizmo.Axis.X)
        {
            rad = Math.atan2(local.z, local.y);
        }
        else if (axis == LightGizmo.Axis.Y)
        {
            rad = Math.atan2(local.z, local.x);
        }
        else
        {
            rad = Math.atan2(local.y, local.x);
        }

        return Math.toDegrees(rad);
    }

    public static double normalizeAngleDelta(double deltaDeg)
    {
        double result = deltaDeg;

        while (result > 180D)
        {
            result -= 360D;
        }

        while (result < -180D)
        {
            result += 360D;
        }

        return result;
    }

    public static double distanceToRay(Vector3d rayStart, Vector3d rayDir, Vector3d point)
    {
        Vector3d w = new Vector3d(point).sub(rayStart);
        double c1 = w.dot(rayDir);
        double c2 = rayDir.dot(rayDir);
        double b = c1 / c2;
        Vector3d pb = new Vector3d(rayStart).fma(b, rayDir);

        return point.distance(pb);
    }

    private static double computeBillboardPickRadius(Vector3d rayStart, LightInstance light)
    {
        double dist = rayStart.distance(light.x, light.y, light.z);
        double size = 0.35F * Math.max(1D, dist * 0.15D);

        return size * 0.8D;
    }

    private static int pickPlaneHandle(Vector3d localRayStart, Vector3d rayDir, float sx, float sy, float sz)
    {
        double pIn = 0.08D * GizmoConstants.COMBINED_MOVE_SCALE;
        double pOut = 0.18D * GizmoConstants.COMBINED_MOVE_SCALE;
        double off = 0.005D;

        if (intersectAABB(
            localRayStart,
            rayDir,
            Math.min(pIn * sx, pOut * sx),
            -off,
            Math.min(pIn * sz, pOut * sz),
            Math.max(pIn * sx, pOut * sx),
            off,
            Math.max(pIn * sz, pOut * sz)
        ))
        {
            return GizmoConstants.STENCIL_XZ;
        }

        if (intersectAABB(
            localRayStart,
            rayDir,
            Math.min(pIn * sx, pOut * sx),
            Math.min(pIn * sy, pOut * sy),
            -off,
            Math.max(pIn * sx, pOut * sx),
            Math.max(pIn * sy, pOut * sy),
            off
        ))
        {
            return GizmoConstants.STENCIL_XY;
        }

        if (intersectAABB(
            localRayStart,
            rayDir,
            -off,
            Math.min(pIn * sy, pOut * sy),
            Math.min(pIn * sz, pOut * sz),
            off,
            Math.max(pIn * sy, pOut * sy),
            Math.max(pIn * sz, pOut * sz)
        ))
        {
            return GizmoConstants.STENCIL_ZY;
        }

        return GizmoConstants.STENCIL_NONE;
    }

    private static int pickTranslateBarHandle(Vector3d localRayStart, Vector3d rayDir, float sx, float sy, float sz)
    {
        double axisLength = 0.22D * GizmoConstants.COMBINED_ROTATE_SCALE * 0.50D;
        double thick = 0.03D;

        if (intersectAABB(localRayStart, rayDir, Math.min(0D, axisLength * sx), -thick, -thick, Math.max(0D, axisLength * sx), thick, thick))
        {
            return GizmoConstants.STENCIL_X;
        }

        if (intersectAABB(localRayStart, rayDir, -thick, Math.min(0D, axisLength * sy), -thick, thick, Math.max(0D, axisLength * sy), thick))
        {
            return GizmoConstants.STENCIL_Y;
        }

        if (intersectAABB(localRayStart, rayDir, -thick, -thick, Math.min(0D, axisLength * sz), thick, thick, Math.max(0D, axisLength * sz)))
        {
            return GizmoConstants.STENCIL_Z;
        }

        return GizmoConstants.STENCIL_NONE;
    }

    private static boolean hitsTrackball(Vector3d localOrigin, Vector3d localDir, double radius)
    {
        Vector2d hit = new Vector2d();

        return Intersectiond.intersectRaySphere(
            localOrigin.x,
            localOrigin.y,
            localOrigin.z,
            localDir.x,
            localDir.y,
            localDir.z,
            0D,
            0D,
            0D,
            radius * radius,
            hit
        );
    }

    private static boolean intersectViewRing(Vector3d localRayStart, Vector3d localRayDir, Vector3f camDir, double radius, double thickness)
    {
        Vector3d normal = new Vector3d(camDir.x, camDir.y, camDir.z);
        double denom = normal.dot(localRayDir);

        if (Math.abs(denom) < 1.0E-6D)
        {
            return false;
        }

        double t = -localRayStart.dot(normal) / denom;

        if (t < 0D)
        {
            return false;
        }

        Vector3d hit = new Vector3d(localRayStart).fma(t, localRayDir);
        double dist = hit.length();

        return Math.abs(dist - radius) <= thickness * 1.5D;
    }

    private static boolean intersectTorus(Vector3d rayStart, Vector3d rayDir, LightGizmo.Axis axis, double majorR, double minorR)
    {
        int samples = 32;

        for (int i = 0; i < samples; i++)
        {
            double ang = Math.PI * 2D * i / samples;
            double px = 0D;
            double py = 0D;
            double pz = 0D;

            if (axis == LightGizmo.Axis.X)
            {
                py = majorR * Math.cos(ang);
                pz = majorR * Math.sin(ang);
            }
            else if (axis == LightGizmo.Axis.Y)
            {
                px = majorR * Math.cos(ang);
                pz = majorR * Math.sin(ang);
            }
            else
            {
                px = majorR * Math.cos(ang);
                py = majorR * Math.sin(ang);
            }

            if (distanceToRay(rayStart, rayDir, new Vector3d(px, py, pz)) <= minorR * 1.5D)
            {
                return true;
            }
        }

        return false;
    }

    private static boolean intersectAABB(
        Vector3d rayStart,
        Vector3d rayDir,
        double minX,
        double minY,
        double minZ,
        double maxX,
        double maxY,
        double maxZ
    )
    {
        double tmin = (minX - rayStart.x) / rayDir.x;
        double tmax = (maxX - rayStart.x) / rayDir.x;

        if (tmin > tmax)
        {
            double temp = tmin;

            tmin = tmax;
            tmax = temp;
        }

        double tymin = (minY - rayStart.y) / rayDir.y;
        double tymax = (maxY - rayStart.y) / rayDir.y;

        if (tymin > tymax)
        {
            double temp = tymin;

            tymin = tymax;
            tymax = temp;
        }

        if ((tmin > tymax) || (tymin > tmax))
        {
            return false;
        }

        if (tymin > tmin) tmin = tymin;
        if (tymax < tmax) tmax = tymax;

        double tzmin = (minZ - rayStart.z) / rayDir.z;
        double tzmax = (maxZ - rayStart.z) / rayDir.z;

        if (tzmin > tzmax)
        {
            double temp = tzmin;

            tzmin = tzmax;
            tzmax = temp;
        }

        if ((tmin > tzmax) || (tzmin > tmax))
        {
            return false;
        }

        if (tzmin > tmin) tmin = tzmin;
        if (tzmax < tmax) tmax = tzmax;

        return tmax >= 0D;
    }
}
