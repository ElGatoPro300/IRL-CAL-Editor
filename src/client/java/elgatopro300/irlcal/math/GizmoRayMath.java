package elgatopro300.irlcal.math;

import elgatopro300.irlcal.gizmo.GizmoAxis;
import elgatopro300.irlcal.gizmo.GizmoConstants;
import elgatopro300.irlcal.gizmo.GizmoHandleLayout;
import elgatopro300.irlcal.gizmo.GizmoSettingsSnapshot;
import elgatopro300.irlcal.manager.LightInstance;

import org.joml.Intersectiond;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector2d;
import org.joml.Vector2f;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.Collection;

/**
 * Pure Java/JOML raycasting, projection, and handle intersection math synchronized 1:1
 * with {@link GizmoHandleLayout}. Zero Minecraft or OpenGL imports.
 */
public final class GizmoRayMath
{
    private GizmoRayMath()
    {
    }

    /**
     * Unprojects screen mouse coordinates into a normalized world-space ray direction.
     */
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

    /**
     * Projects a world position to 2D scaled screen coordinates using camera-relative model-view + projection.
     */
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

    /**
     * Finds the nearest light billboard under the world ray.
     */
    public static LightInstance pickBillboard(
        Vector3d rayStart,
        Vector3d rayDir,
        Collection<LightInstance> points,
        Collection<LightInstance> spots
    )
    {
        LightInstance bestMatch = null;
        double bestDist = Double.MAX_VALUE;

        bestMatch = scanBillboardList(rayStart, rayDir, points, bestMatch, bestDist);

        if (bestMatch != null)
        {
            bestDist = distanceToRay(rayStart, rayDir, new Vector3d(bestMatch.x, bestMatch.y, bestMatch.z));
        }

        return scanBillboardList(rayStart, rayDir, spots, bestMatch, bestDist);
    }

    private static LightInstance scanBillboardList(
        Vector3d rayStart,
        Vector3d rayDir,
        Collection<LightInstance> lights,
        LightInstance bestMatch,
        double bestDist
    )
    {
        LightInstance currentBest = bestMatch;
        double currentDist = bestDist;

        for (LightInstance light : lights)
        {
            double distToLine = distanceToRay(rayStart, rayDir, new Vector3d(light.x, light.y, light.z));
            double maxDist = computeBillboardPickRadius(rayStart, light);

            if (distToLine < maxDist && distToLine < currentDist)
            {
                currentDist = distToLine;
                currentBest = light;
            }
        }

        return currentBest;
    }

    /**
     * Picks the highest-priority gizmo handle matching {@link GizmoHandleLayout.Layout} in local or global basis.
     */
    public static int pickAxisHandle(
        Vector3d rayStart,
        Vector3d rayDir,
        Vector3d lightPos,
        Matrix3f basis,
        double distanceScale,
        GizmoHandleLayout.Layout layout,
        GizmoSettingsSnapshot settings,
        Vector3f worldCamDir,
        Vector2d center2D,
        Vector2d viewEdge2D,
        double mouseX,
        double mouseY
    )
    {
        Matrix3f invBasis = new Matrix3f(basis).transpose();
        Vector3d localOriginWorld = new Vector3d(rayStart).sub(lightPos).mul(1D / distanceScale);
        Vector3d localOrigin = transformVec(invBasis, localOriginWorld);
        Vector3d localDir = transformVec(invBasis, rayDir).normalize();
        Vector3f localCamPos = new Vector3f((float) localOrigin.x, (float) localOrigin.y, (float) localOrigin.z);
        Vector3f localCamDir = invBasis.transform(new Vector3f(worldCamDir)).normalize();

        if (layout.showMove && intersectCenterBox(localOrigin, localDir, GizmoHandleLayout.centerCubeHalf(layout)))
        {
            return GizmoConstants.STENCIL_SCREEN;
        }

        if (layout.showScale && !layout.showMove && intersectCenterBox(localOrigin, localDir, GizmoHandleLayout.centerCubeHalf(layout)))
        {
            return GizmoConstants.STENCIL_SCALE_ALL;
        }

        if (layout.showScale)
        {
            int scaleHit = pickScaleCubes(localOrigin, localDir, layout);

            if (scaleHit != GizmoConstants.STENCIL_NONE)
            {
                return scaleHit;
            }
        }

        if (layout.showsBoxes())
        {
            int planeHit = pickPlaneHandles(localOrigin, localDir, layout);

            if (planeHit != GizmoConstants.STENCIL_NONE)
            {
                return planeHit;
            }

            int barHit = pickBarAndConeHandles(localOrigin, localDir, layout);

            if (barHit != GizmoConstants.STENCIL_NONE)
            {
                return barHit;
            }
        }

        if (layout.showViewRing && center2D != null && viewEdge2D != null)
        {
            double ringScreenRadius = center2D.distance(viewEdge2D);
            double mouseDist = center2D.distance(new Vector2d(mouseX, mouseY));
            double tol = Math.max(8D, 14D * settings.hitbox);

            if (Math.abs(mouseDist - ringScreenRadius) <= tol)
            {
                return GizmoConstants.STENCIL_VIEW;
            }

            double ringHitRadius = layout.ringRadius * GizmoConstants.VIEW_RING_SCALE;
            double ringThick = Math.max(0.035D, GizmoHandleLayout.RING_THICKNESS_FACTOR * layout.scale * layout.thickness * 2.2D);

            if (intersectViewRing(localOrigin, localDir, localCamDir, ringHitRadius, ringThick))
            {
                return GizmoConstants.STENCIL_VIEW;
            }
        }

        if (layout.showRings)
        {
            int ringHit = pickRotationRings(localOrigin, localDir, localCamPos, layout, settings);

            if (ringHit != GizmoConstants.STENCIL_NONE)
            {
                return ringHit;
            }
        }

        if (layout.showSphere)
        {
            double trackR = GizmoHandleLayout.trackballRadius(layout.mode, layout, settings);

            if (hitsTrackball(localOrigin, localDir, trackR))
            {
                return GizmoConstants.STENCIL_TRACKBALL;
            }
        }

        return GizmoConstants.STENCIL_NONE;
    }

    /**
     * Projects the mouse ray onto a world-oriented line through {@code axisOrigin} along {@code axisDir}.
     */
    public static Vector3d projectMouseOnAxis(Vector3d rayStart, Vector3d rayDir, Vector3d axisOrigin, Vector3f axisDirVec)
    {
        Vector3d axisDir = new Vector3d(axisDirVec.x, axisDirVec.y, axisDirVec.z).normalize();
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

    /**
     * Intersects the mouse ray with a plane passing through {@code planeOrigin} with normal {@code normalVec}.
     */
    public static Vector3d projectMouseOnPlane(Vector3d rayStart, Vector3d rayDir, Vector3d planeOrigin, Vector3f normalVec)
    {
        Vector3d normal = new Vector3d(normalVec.x, normalVec.y, normalVec.z).normalize();
        double denom = normal.dot(rayDir);

        if (Math.abs(denom) < 1.0E-5D)
        {
            return new Vector3d(planeOrigin);
        }

        double t = new Vector3d(planeOrigin).sub(rayStart).dot(normal) / denom;

        return new Vector3d(rayStart).fma(t, rayDir);
    }

    /**
     * Computes ray-ring intersection angle around an oriented axis vector in degrees.
     */
    public static double compute3DRingAngle(Vector3d rayStart, Vector3d rayDir, Vector3d origin, Matrix3f basis, GizmoAxis axis)
    {
        Vector3f normalF = basis.getColumn(axis.ordinal(), new Vector3f()).normalize();
        Vector3d normal = new Vector3d(normalF.x, normalF.y, normalF.z);
        double denom = normal.dot(rayDir);

        if (Math.abs(denom) < 1.0E-6D)
        {
            return 0D;
        }

        double t = new Vector3d(origin).sub(rayStart).dot(normal) / denom;
        Vector3d worldHit = new Vector3d(rayStart).fma(t, rayDir).sub(origin);
        Matrix3f inv = new Matrix3f(basis).transpose();
        Vector3d local = transformVec(inv, worldHit);

        double rad;

        if (axis == GizmoAxis.X)
        {
            rad = Math.atan2(local.z, local.y);
        }
        else if (axis == GizmoAxis.Y)
        {
            /* Right-hand rule around +Y: +Z x +X = +Y, so positive rotation moves from +Z toward +X. */
            rad = Math.atan2(local.x, local.z);
        }
        else
        {
            rad = Math.atan2(local.y, local.x);
        }

        return Math.toDegrees(rad);
    }

    /**
     * Wraps an angular delta cleanly into {@code [-180, 180]} degrees.
     */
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

    /**
     * Computes shortest perpendicular distance from a 3D point to a ray.
     */
    public static double distanceToRay(Vector3d rayStart, Vector3d rayDir, Vector3d point)
    {
        Vector3d w = new Vector3d(point).sub(rayStart);
        double c1 = w.dot(rayDir);
        double c2 = rayDir.dot(rayDir);
        double b = c1 / c2;
        Vector3d pb = new Vector3d(rayStart).fma(b, rayDir);

        return point.distance(pb);
    }

    private static Vector3d transformVec(Matrix3f m, Vector3d v)
    {
        Vector3f f = m.transform(new Vector3f((float) v.x, (float) v.y, (float) v.z));

        return new Vector3d(f.x, f.y, f.z);
    }

    private static double computeBillboardPickRadius(Vector3d rayStart, LightInstance light)
    {
        double dist = rayStart.distance(light.x, light.y, light.z);
        double size = 0.35F * Math.max(1D, dist * 0.15D);

        return size * 0.8D;
    }

    private static boolean intersectCenterBox(Vector3d localOrigin, Vector3d localDir, float half)
    {
        double r = Math.max(0.03D, half * 1.35D);

        return intersectAABB(localOrigin, localDir, -r, -r, -r, r, r, r);
    }

    private static int pickScaleCubes(Vector3d localOrigin, Vector3d localDir, GizmoHandleLayout.Layout layout)
    {
        float absEnd = Math.abs(layout.axisSize);
        float tipLength = GizmoHandleLayout.tipLength(layout);
        float tipCubeGap = GizmoHandleLayout.tipCubeGap(layout);
        float centerDist = GizmoHandleLayout.cubeCenter(layout.combined, layout.style, absEnd, tipLength, tipCubeGap, layout.cubeHalf, layout.ringRadius);
        double r = Math.max(0.025D, layout.cubeHalf * 1.45D * (layout.thickness / Math.max(0.1F, layout.scale * 0.5F + 0.5F)));

        double cx = centerDist * layout.sx;
        double cy = centerDist * layout.sy;
        double cz = centerDist * layout.sz;

        if (intersectAABB(localOrigin, localDir, cx - r, -r, -r, cx + r, r, r))
        {
            return GizmoConstants.STENCIL_SCALE_X;
        }

        if (intersectAABB(localOrigin, localDir, -r, cy - r, -r, r, cy + r, r))
        {
            return GizmoConstants.STENCIL_SCALE_Y;
        }

        if (intersectAABB(localOrigin, localDir, -r, -r, cz - r, r, r, cz + r))
        {
            return GizmoConstants.STENCIL_SCALE_Z;
        }

        return GizmoConstants.STENCIL_NONE;
    }

    private static int pickPlaneHandles(Vector3d localOrigin, Vector3d localDir, GizmoHandleLayout.Layout layout)
    {
        float planeStart = Math.abs(layout.axisSize) * 0.2F;
        float planeEnd = planeStart + Math.abs(layout.axisSize) * 0.2F * layout.planeSize;
        double thick = Math.max(0.01D, layout.axisOffset * 0.9D);

        double psx = planeStart * layout.sx;
        double psy = planeStart * layout.sy;
        double psz = planeStart * layout.sz;
        double pex = planeEnd * layout.sx;
        double pey = planeEnd * layout.sy;
        double pez = planeEnd * layout.sz;

        if (intersectAABB(localOrigin, localDir, Math.min(psx, pex), -thick, Math.min(psz, pez), Math.max(psx, pex), thick, Math.max(psz, pez)))
        {
            return layout.showMove ? GizmoConstants.STENCIL_XZ : GizmoConstants.STENCIL_SCALE_XZ;
        }

        if (intersectAABB(localOrigin, localDir, Math.min(psx, pex), Math.min(psy, pey), -thick, Math.max(psx, pex), Math.max(psy, pey), thick))
        {
            return layout.showMove ? GizmoConstants.STENCIL_XY : GizmoConstants.STENCIL_SCALE_XY;
        }

        if (intersectAABB(localOrigin, localDir, -thick, Math.min(psy, pey), Math.min(psz, pez), thick, Math.max(psy, pey), Math.max(psz, pez)))
        {
            return layout.showMove ? GizmoConstants.STENCIL_ZY : GizmoConstants.STENCIL_SCALE_ZY;
        }

        return GizmoConstants.STENCIL_NONE;
    }

    private static int pickBarAndConeHandles(Vector3d localOrigin, Vector3d localDir, GizmoHandleLayout.Layout layout)
    {
        float tip = layout.showMove && !(layout.combined && layout.style == 2) ? GizmoHandleLayout.tipLength(layout) : 0F;
        double lenX = (layout.axisSize + tip) * layout.sx;
        double lenY = (layout.axisSize + tip) * layout.sy;
        double lenZ = (layout.axisSize + tip) * layout.sz;
        double thick = Math.max(0.025D, layout.axisOffset * 2.5D);

        if (intersectAABB(localOrigin, localDir, Math.min(0D, lenX), -thick, -thick, Math.max(0D, lenX), thick, thick))
        {
            return layout.showMove ? GizmoConstants.STENCIL_X : GizmoConstants.STENCIL_SCALE_X;
        }

        if (intersectAABB(localOrigin, localDir, -thick, Math.min(0D, lenY), -thick, thick, Math.max(0D, lenY), thick))
        {
            return layout.showMove ? GizmoConstants.STENCIL_Y : GizmoConstants.STENCIL_SCALE_Y;
        }

        if (intersectAABB(localOrigin, localDir, -thick, -thick, Math.min(0D, lenZ), thick, thick, Math.max(0D, lenZ)))
        {
            return layout.showMove ? GizmoConstants.STENCIL_Z : GizmoConstants.STENCIL_SCALE_Z;
        }

        return GizmoConstants.STENCIL_NONE;
    }

    private static int pickRotationRings(
        Vector3d localOrigin,
        Vector3d localDir,
        Vector3f localCamPos,
        GizmoHandleLayout.Layout layout,
        GizmoSettingsSnapshot settings
    )
    {
        double ringR = layout.ringRadius;
        double ringT = Math.max(0.032D, GizmoHandleLayout.RING_THICKNESS_FACTOR * layout.scale * layout.thickness * 2.2D);

        if (intersectTorus(localOrigin, localDir, localCamPos, GizmoAxis.X, ringR, ringT, settings))
        {
            return GizmoConstants.STENCIL_ROTATE_X;
        }

        if (intersectTorus(localOrigin, localDir, localCamPos, GizmoAxis.Y, ringR, ringT, settings))
        {
            return GizmoConstants.STENCIL_ROTATE_Y;
        }

        if (intersectTorus(localOrigin, localDir, localCamPos, GizmoAxis.Z, ringR, ringT, settings))
        {
            return GizmoConstants.STENCIL_ROTATE_Z;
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

    private static boolean intersectViewRing(Vector3d localRayStart, Vector3d localRayDir, Vector3f localCamDir, double radius, double thickness)
    {
        Vector3d normal = new Vector3d(localCamDir.x, localCamDir.y, localCamDir.z);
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

        return Math.abs(dist - radius) <= thickness * 1.4D;
    }

    private static boolean intersectTorus(
        Vector3d rayStart,
        Vector3d rayDir,
        Vector3f localCamPos,
        GizmoAxis axis,
        double majorR,
        double minorR,
        GizmoSettingsSnapshot settings
    )
    {
        Vector2f arc = new Vector2f();

        GizmoGeometryMath.visibleArc(localCamPos, axis, settings, arc);

        Quaternionf rot = new Quaternionf();

        if (axis == GizmoAxis.X)
        {
            rot.rotationZ((float) (Math.PI / 2D));
        }
        else if (axis == GizmoAxis.Z)
        {
            rot.rotationX((float) (Math.PI / 2D));
        }

        int samples = 48;
        Vector3f pt = new Vector3f();

        for (int i = 0; i < samples; i++)
        {
            float deg = 360F * i / samples;

            if (!GizmoGeometryMath.isAngleInArc(deg, arc.x, arc.y))
            {
                continue;
            }

            double rad = Math.toRadians(deg);

            pt.set((float) (majorR * Math.cos(rad)), 0F, (float) (majorR * Math.sin(rad)));
            rot.transform(pt);

            if (distanceToRay(rayStart, rayDir, new Vector3d(pt.x, pt.y, pt.z)) <= minorR)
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

        if (tmin > tymax || tymin > tmax)
        {
            return false;
        }

        if (tymin > tmin)
        {
            tmin = tymin;
        }

        if (tymax < tmax)
        {
            tmax = tymax;
        }

        double tzmin = (minZ - rayStart.z) / rayDir.z;
        double tzmax = (maxZ - rayStart.z) / rayDir.z;

        if (tzmin > tzmax)
        {
            double temp = tzmin;

            tzmin = tzmax;
            tzmax = temp;
        }

        if (tmin > tzmax || tzmin > tmax)
        {
            return false;
        }

        if (tzmin > tmin)
        {
            tmin = tzmin;
        }

        if (tzmax < tmax)
        {
            tmax = tzmax;
        }

        return tmax >= 0D;
    }
}
