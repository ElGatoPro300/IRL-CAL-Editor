package elgatopro300.irlcal.core.light.shadow;

import elgatopro300.irlcal.core.light.LightRegistry;

import java.util.Locale;

/**
 * Optional shadow bake profiler ({@code -Dirlite.profileShadows=true}) and GPU bake probe helpers.
 */
final class ShadowBakerProfiler
{
    static final boolean PROFILE = Boolean.getBoolean("irlite.profileShadows");
    static final String[] SPOT_BAKE_KEY = {"sp.bake.t0", "sp.bake.t1", "sp.bake.t2"};
    static final String[] POINT_BAKE_KEY = {"pt.bake.t0", "pt.bake.t1", "pt.bake.t2"};

    private static long profWindowStart;
    private static long profNanos;
    private static long profMaxNanos;
    private static int profFrames;
    private static int profSpotBakes;
    private static int profPointBakes;
    private static int profSpotOverlays;
    private static int profPointOverlays;
    private static int profSpotDemand;
    private static int profPointDemand;
    private static int profSpotBehind;
    private static int profPointBehind;

    static void probeSection(String name)
    {
        ShadowBakeProbe p = ShadowEngine.bakeProbe();

        if (p != null)
        {
            p.section(name);
        }
    }

    static void probeCount(String key, int amount)
    {
        ShadowBakeProbe p = ShadowEngine.bakeProbe();

        if (p != null && amount != 0)
        {
            p.counter(key, amount);
        }
    }

    static void probeDetailedSection(String name)
    {
        ShadowBakeProbe p = ShadowEngine.bakeProbe();

        if (p != null && p.detailedTimings())
        {
            p.section(name);
        }
    }

    static void incSpotBakes()
    {
        if (PROFILE)
        {
            profSpotBakes++;
        }
    }

    static void incPointBakes()
    {
        if (PROFILE)
        {
            profPointBakes++;
        }
    }

    static void incSpotOverlays()
    {
        if (PROFILE)
        {
            profSpotOverlays++;
        }
    }

    static void incPointOverlays()
    {
        if (PROFILE)
        {
            profPointOverlays++;
        }
    }

    static void recordSpotDemand(int spotRank, int behindSpots)
    {
        if (PROFILE)
        {
            profSpotDemand = Math.max(profSpotDemand, spotRank);
            profSpotBehind = Math.max(profSpotBehind, behindSpots);
        }
    }

    static void recordPointDemand(int pointRank, int behindPoints)
    {
        if (PROFILE)
        {
            profPointDemand = Math.max(profPointDemand, pointRank);
            profPointBehind = Math.max(profPointBehind, behindPoints);
        }
    }

    static void recordFrame(long nanos, int occCount, int spotPoolSize, int pointPoolSize)
    {
        profNanos += nanos;

        if (nanos > profMaxNanos)
        {
            profMaxNanos = nanos;
        }

        profFrames++;

        long now = System.nanoTime();

        if (profWindowStart == 0L)
        {
            profWindowStart = now;
            return;
        }

        if (now - profWindowStart < 1_000_000_000L)
        {
            return;
        }

        System.out.println(String.format(
            Locale.ROOT,
            "[irlite] shadows: bake avg %.2f ms, max %.2f ms | static bakes: %d spot, %d point(x6) | overlays: %d spot, %d point | demand: spot %d/%d (behind %d), point %d/%d (behind %d) | occluders %d, lights %d | %d frames",
            profNanos / 1e6D / Math.max(profFrames, 1),
            profMaxNanos / 1e6D,
            profSpotBakes,
            profPointBakes,
            profSpotOverlays,
            profPointOverlays,
            profSpotDemand,
            spotPoolSize,
            profSpotBehind,
            profPointDemand,
            pointPoolSize,
            profPointBehind,
            occCount,
            LightRegistry.getCount(),
            profFrames
        ));

        profWindowStart = now;
        profNanos = 0L;
        profMaxNanos = 0L;
        profFrames = 0;
        profSpotBakes = 0;
        profPointBakes = 0;
        profSpotOverlays = 0;
        profPointOverlays = 0;
        profSpotDemand = 0;
        profPointDemand = 0;
        profSpotBehind = 0;
        profPointBehind = 0;
    }

    private ShadowBakerProfiler()
    {
    }
}
