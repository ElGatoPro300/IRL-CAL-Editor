package elgatopro300.irlcal.core.light.shadow;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Per-frame occluder collection (bounded nearest-N SoA pool), per-light range/cone/face shortlisting,
 * caster batch emission, and projected dynamic-rect calculation for partial-tile spot overlays.
 */
final class ShadowCasterCollector
{
    static final int MAX_OCCLUDERS = 128;
    static final float OVERLAP_MARGIN = 0.5F;
    static final int COVERS_MOST_NUM = 15;
    static final int COVERS_MOST_DEN = 16;

    static final int CASTERS_ALL = 0;
    static final int CASTERS_STATIC = 1;
    static final int CASTERS_DYNAMIC = 2;

    static final long STATIC_COUNT_MIX = 0x9E3779B97F4A7C15L;

    private static final long FNV_OFFSET = 1469598103934665603L;
    private static final long FNV_PRIME = 1099511628211L;
    private static final float CONE_ANGLE_MARGIN = 0.05F;
    private static final float SQRT2 = 1.4142135F;

    private static final Object[] occ = new Object[MAX_OCCLUDERS];
    private static final int[] occType = new int[MAX_OCCLUDERS];
    private static final float[] ox = new float[MAX_OCCLUDERS];
    private static final float[] oy = new float[MAX_OCCLUDERS];
    private static final float[] oz = new float[MAX_OCCLUDERS];
    private static final float[] orad = new float[MAX_OCCLUDERS];
    private static final float[] orh = new float[MAX_OCCLUDERS];
    private static final float[] ohv = new float[MAX_OCCLUDERS];
    private static final boolean[] oStatic = new boolean[MAX_OCCLUDERS];
    private static final long[] ostatichash = new long[MAX_OCCLUDERS];
    private static final CasterRevision[] oRevision = new CasterRevision[MAX_OCCLUDERS];
    private static final float[] odist2 = new float[MAX_OCCLUDERS];
    private static final FarthestCasterHeap farthestOccHeap = new FarthestCasterHeap(odist2);

    static final ShadowOverlayCache.Members overlayMembers = new ShadowOverlayCache.Members();
    private static final ShadowOverlayCache.Member[] spotMembersBySlot = new ShadowOverlayCache.Member[MAX_OCCLUDERS];

    private static final int[] shortIdx = new int[MAX_OCCLUDERS];
    private static final int[] shortFaceMask = new int[MAX_OCCLUDERS];
    private static final Matrix4f dynRectMatrix = new Matrix4f();
    private static final Vector4f dynRectVec = new Vector4f();

    static int occCount;
    static boolean dynamicInRangeScratch;
    static long staticOccSigScratch;
    static int staticInRangeScratch;
    static int dynFaceMaskScratch;

    private static int shortCount;
    private static int farthestOccIdx;
    private static float farthestOccDist2;
    private static float occCamX;
    private static float occCamY;
    private static float occCamZ;

    private static final OccluderSink SINK = new OccluderSink()
    {
        @Override
        public void emitFromBox(
            Object caster,
            int type,
            boolean isStatic,
            double interpX,
            double interpY,
            double interpZ,
            Box box,
            float scale,
            long staticHash
        )
        {
            double ex = box.maxX - box.minX;
            double ey = box.maxY - box.minY;
            double ez = box.maxZ - box.minZ;
            float rad = (float) (0.5D * Math.sqrt(ex * ex + ey * ey + ez * ez) * scale) + OVERLAP_MARGIN;
            float rh = (float) (0.5D * Math.sqrt(ex * ex + ez * ez) * scale);
            float hv = (float) (0.5D * ey * scale);

            put(caster, type, isStatic, (float) interpX, (float) (interpY + ey * 0.5D), (float) interpZ, rad, rh, hv, staticHash);
        }

        @Override
        public void emit(Object caster, int type, boolean isStatic, float cx, float cy, float cz, float radius, long staticHash)
        {
            put(caster, type, isStatic, cx, cy, cz, radius, radius, radius, staticHash);
        }
    };

    static void clearRefs()
    {
        overlayMembers.clear();
        Arrays.fill(occ, null);
        Arrays.fill(oRevision, null);
        Arrays.fill(spotMembersBySlot, null);
    }

    static void collect(ClientWorld world, Vec3d cameraPos, float tickDelta)
    {
        occCamX = (float) cameraPos.x;
        occCamY = (float) cameraPos.y;
        occCamZ = (float) cameraPos.z;
        occCount = 0;
        farthestOccIdx = 0;
        farthestOccDist2 = Float.NEGATIVE_INFINITY;
        farthestOccHeap.reset();
        Arrays.fill(spotMembersBySlot, null);

        ShadowEngine.source().collect(world, cameraPos, tickDelta, SINK);

        for (int k = 0; k < occCount; k++)
        {
            CasterRevision revision = CasterRevision.UNKNOWN;

            if (!oStatic[k] && !ShadowTilePool.NO_OVERLAY_REUSE && ShadowEngine.config().shadowCache())
            {
                try
                {
                    revision = ShadowEngine.source().revision(occ[k], occType[k], tickDelta);
                }
                catch (RuntimeException | LinkageError unavailable)
                {
                    /* Optional host capability failure changes cost, never correctness. */
                }
            }

            oRevision[k] = revision == null ? CasterRevision.UNKNOWN : revision;

            if (!oStatic[k])
            {
                ShadowBakerProfiler.probeCount(oRevision[k].known() ? "caster.known" : "caster.unknown", 1);
            }
        }

        Arrays.fill(occ, occCount, MAX_OCCLUDERS, null);
        Arrays.fill(oRevision, occCount, MAX_OCCLUDERS, null);
    }

    static List<BlockShadowEntry> collectBlocks(long id, ClientWorld world, float lx, float ly, float lz, float range)
    {
        if (!ShadowEngine.config().shadowBlocks() || world == null)
        {
            return Collections.emptyList();
        }

        return BlockShadowCache.getOrCompute(id, world, lx, ly, lz, Math.min(range, (float) ShadowEngine.config().shadowBlockRadius()));
    }

    static long lightGeomSig(float lx, float ly, float lz, float dx, float dy, float dz, float range, float cosOuter, boolean shadows)
    {
        long h = FNV_OFFSET;

        h = mix(h, lx);
        h = mix(h, ly);
        h = mix(h, lz);
        h = mix(h, dx);
        h = mix(h, dy);
        h = mix(h, dz);
        h = mix(h, range);
        h = mix(h, cosOuter);
        h = (h ^ (shadows ? 1L : 0L)) * FNV_PRIME;
        return h;
    }

    static long overlayPolicy(double x, double y, double z)
    {
        long h = mix64(Double.doubleToLongBits(x));

        h = mix64(h ^ Double.doubleToLongBits(y));
        h = mix64(h ^ Double.doubleToLongBits(z));
        h = mix64(h ^ Float.floatToIntBits(ShadowEngine.config().shadowPoseReach()));
        return mix64(h ^ (ShadowEngine.config().shadowPartialTile() ? 1L : 0L));
    }

    static int scanInRange(
        float lx,
        float ly,
        float lz,
        float reachBase,
        float dirX,
        float dirY,
        float dirZ,
        float coneTheta,
        boolean cone
    )
    {
        overlayMembers.clear(!ShadowTilePool.NO_OVERLAY_REUSE && ShadowEngine.config().shadowCache());

        int sc = 0;
        int statics = 0;
        boolean dyn = false;
        long sig = 0L;
        int dynFaces = 0;

        for (int k = 0; k < occCount; k++)
        {
            float ddx = ox[k] - lx;
            float ddy = oy[k] - ly;
            float ddz = oz[k] - lz;
            float reach = reachBase + orad[k];
            float d2c = ddx * ddx + ddy * ddy + ddz * ddz;

            if (d2c > reach * reach)
            {
                if (ShadowClipTelemetry.ENABLED)
                {
                    float probeReach = reachBase + orad[k] * ShadowClipTelemetry.PROBE_MUL + ShadowClipTelemetry.PROBE_ADD;

                    if (d2c <= probeReach * probeReach)
                    {
                        ShadowClipTelemetry.noteRangeMiss(occType[k], ox[k], oy[k], oz[k], (float) Math.sqrt(d2c) - reach);
                    }
                }

                continue;
            }

            if (cone && !insideCone(dirX, dirY, dirZ, coneTheta, ddx, ddy, ddz, orad[k]))
            {
                if (ShadowClipTelemetry.ENABLED
                    && insideCone(dirX, dirY, dirZ, coneTheta, ddx, ddy, ddz, orad[k] * ShadowClipTelemetry.PROBE_MUL + ShadowClipTelemetry.PROBE_ADD))
                {
                    ShadowClipTelemetry.noteConeMiss(occType[k], ox[k], oy[k], oz[k]);
                }

                continue;
            }

            if (ShadowClipTelemetry.ENABLED)
            {
                float axial = cone
                    ? ddx * dirX + ddy * dirY + ddz * dirZ
                    : Math.max(Math.abs(ddx), Math.max(Math.abs(ddy), Math.abs(ddz)));
                float overhang = axial + orad[k] - reachBase;

                if (overhang > 0F)
                {
                    ShadowClipTelemetry.noteFarCross(occType[k], ox[k], oy[k], oz[k], overhang);
                }
            }

            int faceMask = cone ? 0 : computeFaceMask(k, ddx, ddy, ddz);

            shortIdx[sc] = k;
            shortFaceMask[sc] = faceMask;
            sc++;

            if (oStatic[k])
            {
                sig ^= mix64(ostatichash[k]);
                statics++;
            }
            else
            {
                dyn = true;
                dynFaces |= faceMask;

                if (cone)
                {
                    overlayMembers.addSpot(spotMembersBySlot, k, occ[k], occType[k], oRevision[k], ox[k], oy[k], oz[k], orad[k], orh[k], ohv[k]);
                }
                else
                {
                    overlayMembers.add(occ[k], occType[k], oRevision[k], ox[k], oy[k], oz[k], orad[k], orh[k], ohv[k], faceMask);
                }
            }
        }

        shortCount = sc;
        dynFaceMaskScratch = dynFaces;
        dynamicInRangeScratch = dyn;
        staticOccSigScratch = sig;
        staticInRangeScratch = statics;
        return sc;
    }

    static void renderInRangeCone(int filter, float tickDelta)
    {
        ShadowRenderer.beginCasterBatch();

        for (int s = 0; s < shortCount; s++)
        {
            int k = shortIdx[s];

            if (!casterMatches(filter, oStatic[k]))
            {
                continue;
            }

            ShadowRenderer.emitCaster(ShadowEngine.source(), occ[k], occType[k], tickDelta);
        }

        ShadowRenderer.endCasterBatch();
    }

    static void renderInRangeFace(int face, int filter, float tickDelta)
    {
        int bit = 1 << face;

        ShadowRenderer.beginCasterBatch();

        for (int s = 0; s < shortCount; s++)
        {
            if ((shortFaceMask[s] & bit) == 0)
            {
                continue;
            }

            int k = shortIdx[s];

            if (!casterMatches(filter, oStatic[k]))
            {
                continue;
            }

            ShadowRenderer.emitCaster(ShadowEngine.source(), occ[k], occType[k], tickDelta);
        }

        ShadowRenderer.endCasterBatch();
    }

    static long computeSpotDynRect(
        float lx,
        float ly,
        float lz,
        double lxD,
        double lyD,
        double lzD,
        float ndx,
        float ndy,
        float ndz,
        boolean validDir,
        float range,
        float outerDeg,
        int ts,
        long id
    )
    {
        if (!validDir || Math.abs(lx) > 8_388_608F || Math.abs(ly) > 8_388_608F || Math.abs(lz) > 8_388_608F)
        {
            return ShadowRect.FULL;
        }

        int axi = Math.round(lx);
        int ayi = Math.round(ly);
        int azi = Math.round(lz);
        float ex = (float) (lxD - axi);
        float ey = (float) (lyD - ayi);
        float ez = (float) (lzD - azi);
        float fovDeg = Math.max(outerDeg, 1F);
        float far = Math.max(range, 0.15F);
        boolean zUp = Math.abs(ndy) > 0.99F;

        dynRectMatrix.identity()
            .perspective((float) Math.toRadians(fovDeg), 1F, 0.05F, far)
            .lookAt(ex, ey, ez, ex + ndx, ey + ndy, ez + ndz, 0F, zUp ? 0F : 1F, zUp ? 1F : 0F);

        float poseReach = ShadowEngine.config().shadowPoseReach();

        if (!(poseReach >= 0F))
        {
            poseReach = 1F;
        }

        float minU = Float.POSITIVE_INFINITY;
        float minV = Float.POSITIVE_INFINITY;
        float maxU = Float.NEGATIVE_INFINITY;
        float maxV = Float.NEGATIVE_INFINITY;
        boolean any = false;

        float pMinU = Float.POSITIVE_INFINITY;
        float pMinV = Float.POSITIVE_INFINITY;
        float pMaxU = Float.NEGATIVE_INFINITY;
        float pMaxV = Float.NEGATIVE_INFINITY;
        boolean probeBailed = false;

        for (int s = 0; s < shortCount; s++)
        {
            int k = shortIdx[s];

            if (oStatic[k])
            {
                continue;
            }

            any = true;
            float cx = ox[k] - axi;
            float cy = oy[k] - ayi;
            float cz = oz[k] - azi;
            float slack = Math.max(OVERLAP_MARGIN, poseReach * ohv[k]);
            float hh = orh[k] + slack;
            float hy = ohv[k] + slack;

            for (int corner = 0; corner < 8; corner++)
            {
                dynRectVec.set(
                    cx + (((corner & 1) == 0) ? -hh : hh),
                    cy + (((corner & 2) == 0) ? -hy : hy),
                    cz + (((corner & 4) == 0) ? -hh : hh),
                    1F
                );
                dynRectMatrix.transform(dynRectVec);

                if (dynRectVec.w < 0.05F)
                {
                    return ShadowRect.FULL;
                }

                float u = (dynRectVec.x / dynRectVec.w * 0.5F + 0.5F) * ts;
                float v = (dynRectVec.y / dynRectVec.w * 0.5F + 0.5F) * ts;

                minU = Math.min(minU, u);
                minV = Math.min(minV, v);
                maxU = Math.max(maxU, u);
                maxV = Math.max(maxV, v);
            }

            if (ShadowClipTelemetry.ENABLED && !probeBailed)
            {
                float phh = orh[k] * ShadowClipTelemetry.PROBE_MUL + ShadowClipTelemetry.PROBE_ADD + slack;
                float phy = ohv[k] * ShadowClipTelemetry.PROBE_MUL + ShadowClipTelemetry.PROBE_ADD + slack;

                for (int corner = 0; corner < 8; corner++)
                {
                    dynRectVec.set(
                        cx + (((corner & 1) == 0) ? -phh : phh),
                        cy + (((corner & 2) == 0) ? -phy : phy),
                        cz + (((corner & 4) == 0) ? -phh : phh),
                        1F
                    );
                    dynRectMatrix.transform(dynRectVec);

                    if (dynRectVec.w < 0.05F)
                    {
                        probeBailed = true;
                        break;
                    }

                    float pu = (dynRectVec.x / dynRectVec.w * 0.5F + 0.5F) * ts;
                    float pv = (dynRectVec.y / dynRectVec.w * 0.5F + 0.5F) * ts;

                    pMinU = Math.min(pMinU, pu);
                    pMinV = Math.min(pMinV, pv);
                    pMaxU = Math.max(pMaxU, pu);
                    pMaxV = Math.max(pMaxV, pv);
                }
            }
        }

        if (!any)
        {
            return ShadowRect.FULL;
        }

        int x0 = Math.max(0, (int) Math.floor(minU) - 1);
        int y0 = Math.max(0, (int) Math.floor(minV) - 1);
        int x1 = Math.min(ts, (int) Math.ceil(maxU) + 1);
        int y1 = Math.min(ts, (int) Math.ceil(maxV) + 1);

        if (x1 <= x0 || y1 <= y0)
        {
            return ShadowRect.FULL;
        }

        long rect = ShadowRect.pack(x0, y0, x1, y1);

        if (ShadowRect.coversMost(rect, ts, COVERS_MOST_NUM, COVERS_MOST_DEN))
        {
            return ShadowRect.FULL;
        }

        if (ShadowClipTelemetry.ENABLED)
        {
            recordRectTelemetry(id, ts, x0, y0, x1, y1, pMinU, pMinV, pMaxU, pMaxV, probeBailed);
        }

        return rect;
    }

    private static void recordRectTelemetry(
        long id,
        int ts,
        int x0,
        int y0,
        int x1,
        int y1,
        float pMinU,
        float pMinV,
        float pMaxU,
        float pMaxV,
        boolean probeBailed
    )
    {
        if (probeBailed)
        {
            ShadowClipTelemetry.noteRectTight(id, ts);
        }
        else
        {
            int px0 = Math.max(0, (int) Math.floor(pMinU) - 1);
            int py0 = Math.max(0, (int) Math.floor(pMinV) - 1);
            int px1 = Math.min(ts, (int) Math.ceil(pMaxU) + 1);
            int py1 = Math.min(ts, (int) Math.ceil(pMaxV) + 1);
            int escape = Math.max(Math.max(x0 - px0, px1 - x1), Math.max(y0 - py0, py1 - y1));

            if (escape > 0)
            {
                ShadowClipTelemetry.noteRectTight(id, escape);
            }
        }
    }

    private static int computeFaceMask(int k, float ddx, float ddy, float ddz)
    {
        float kr = orad[k] * SQRT2;
        int faceMask = 0;

        for (int face = 0; face < 6; face++)
        {
            if (sphereTouchesFace(face, ddx, ddy, ddz, kr))
            {
                faceMask |= 1 << face;
            }
        }

        if (ShadowClipTelemetry.ENABLED)
        {
            float pkr = (orad[k] * ShadowClipTelemetry.PROBE_MUL + ShadowClipTelemetry.PROBE_ADD) * SQRT2;
            int probeMask = 0;

            for (int face = 0; face < 6; face++)
            {
                if (sphereTouchesFace(face, ddx, ddy, ddz, pkr))
                {
                    probeMask |= 1 << face;
                }
            }

            int missingFaces = probeMask & ~faceMask;

            if (missingFaces != 0)
            {
                ShadowClipTelemetry.noteFaceMiss(occType[k], ox[k], oy[k], oz[k], missingFaces);
            }
        }

        return faceMask;
    }

    private static void put(
        Object caster,
        int type,
        boolean isStatic,
        float cx,
        float cy,
        float cz,
        float radius,
        float rh,
        float hv,
        long staticHash
    )
    {
        float ddx = cx - occCamX;
        float ddy = cy - occCamY;
        float ddz = cz - occCamZ;
        float d2 = ddx * ddx + ddy * ddy + ddz * ddz;

        if (!Float.isFinite(d2) || !Float.isFinite(radius) || radius < 0F)
        {
            return;
        }

        if (!(rh >= 0F) || !(hv >= 0F))
        {
            rh = radius;
            hv = radius;
        }

        int idx;
        boolean replacedFarthest = false;

        if (occCount < MAX_OCCLUDERS)
        {
            idx = occCount++;
        }
        else
        {
            if (ShadowClipTelemetry.ENABLED)
            {
                ShadowClipTelemetry.notePoolDrop();
            }

            if (d2 >= farthestOccDist2)
            {
                return;
            }

            idx = farthestOccIdx;
            replacedFarthest = true;
        }

        occ[idx] = caster;
        occType[idx] = type;
        oStatic[idx] = isStatic;
        ox[idx] = cx;
        oy[idx] = cy;
        oz[idx] = cz;
        orad[idx] = radius;
        orh[idx] = rh;
        ohv[idx] = hv;
        ostatichash[idx] = staticHash;
        odist2[idx] = d2;

        if (!replacedFarthest)
        {
            if (d2 > farthestOccDist2)
            {
                farthestOccIdx = idx;
                farthestOccDist2 = d2;
            }

            return;
        }

        farthestOccIdx = farthestOccHeap.afterReplace();
        farthestOccDist2 = odist2[farthestOccIdx];
    }

    private static boolean casterMatches(int filter, boolean isStatic)
    {
        if (filter == CASTERS_STATIC)
        {
            return isStatic;
        }

        if (filter == CASTERS_DYNAMIC)
        {
            return !isStatic;
        }

        return true;
    }

    private static long mix(long h, float v)
    {
        return (h ^ (Float.floatToRawIntBits(v) & 0xFFFFFFFFL)) * FNV_PRIME;
    }

    private static long mix64(long z)
    {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    private static boolean insideCone(float dirX, float dirY, float dirZ, float coneTheta, float vx, float vy, float vz, float r)
    {
        float d2 = vx * vx + vy * vy + vz * vz;

        if (d2 <= r * r)
        {
            return true;
        }

        float dist = (float) Math.sqrt(d2);
        float cosPhi = (vx * dirX + vy * dirY + vz * dirZ) / dist;
        float phi = (float) Math.acos(MathHelper.clamp(cosPhi, -1F, 1F));
        float alpha = (float) Math.asin(MathHelper.clamp(r / dist, 0F, 1F));

        return phi - alpha <= coneTheta + CONE_ANGLE_MARGIN;
    }

    private static boolean sphereTouchesFace(int face, float vx, float vy, float vz, float k)
    {
        float pd;
        float a;
        float b;

        switch (face)
        {
            case 0:
                pd = vx;
                a = Math.abs(vy);
                b = Math.abs(vz);
                break;
            case 1:
                pd = -vx;
                a = Math.abs(vy);
                b = Math.abs(vz);
                break;
            case 2:
                pd = vy;
                a = Math.abs(vx);
                b = Math.abs(vz);
                break;
            case 3:
                pd = -vy;
                a = Math.abs(vx);
                b = Math.abs(vz);
                break;
            case 4:
                pd = vz;
                a = Math.abs(vx);
                b = Math.abs(vy);
                break;
            default:
                pd = -vz;
                a = Math.abs(vx);
                b = Math.abs(vy);
                break;
        }

        float lim = pd + k;
        return lim >= a && lim >= b;
    }

    private ShadowCasterCollector()
    {
    }
}
