package elgatopro300.irlcal.bbs.client.diag;

import elgatopro300.irlcal.core.light.VlGlobalsBuffer;
import elgatopro300.irlcal.light.LightConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Level-2 differential sweep of the VL march (deferred2) cost, unlocked by the
 * zero-recompile VlGlobals UBO. Standalone-safe (reads {@link LightConfig}).
 */
final class VlSweep
{
    private static final int WARMUP_FRAMES = 240;
    private static final int SPAN = 120;
    private static final int SKIP = 20;
    private static final int MIN_SAMPLES = 10;
    private static final int DRAIN_GRACE = 10;
    private static final int STALL_FRAMES = 120;

    private static final int BIT_SHADOWS = 1;
    private static final int BIT_NOISE = 2;
    private static final int BIT_CULL = 16;
    private static final int BIT_HIZ = 32;

    private final Config[] CONFIGS = {
        new Config("baseline (all on)", ~0, false, false),
        new Config("shadows OFF", ~BIT_SHADOWS, false, false),
        new Config("noise OFF", ~BIT_NOISE, false, false),
        new Config("morph 0", ~0, true, false),
        new Config("Hi-Z OFF", ~BIT_HIZ, false, true),
        new Config("cluster cull OFF", ~BIT_CULL, false, true),
        new Config("bare march (no shadows/noise/morph)", ~(BIT_SHADOWS | BIT_NOISE), true, false),
    };

    private enum Phase
    {
        WAIT_VL, WARMUP, RUN, DONE
    }

    private Phase phase = Phase.WAIT_VL;
    private boolean vlSeen;
    private boolean waitLogged;
    private long warmupStart;
    private long runStart;
    private long currentFrame;
    private long lastSampleFrame;

    private final List<List<Long>> samples = new ArrayList<>();

    {
        for (int i = 0; i < this.CONFIGS.length; i++)
        {
            this.samples.add(new ArrayList<>());
        }
    }

    VlSweep()
    {}

    void reset()
    {
        this.phase = Phase.WAIT_VL;
        this.vlSeen = this.waitLogged = false;
        this.warmupStart = this.runStart = this.currentFrame = this.lastSampleFrame = 0L;
        for (List<Long> list : this.samples)
        {
            list.clear();
        }
    }

    private static final class Config
    {
        final String label;
        final int flagMask;
        final boolean zeroMorph;
        final boolean optimization;

        Config(String label, int flagMask, boolean zeroMorph, boolean optimization)
        {
            this.label = label;
            this.flagMask = flagMask;
            this.zeroMorph = zeroMorph;
            this.optimization = optimization;
        }
    }

    void tick(long frameNo)
    {
        this.currentFrame = frameNo;
        switch (this.phase)
        {
            case WAIT_VL ->
            {
                if (!this.waitLogged)
                {
                    this.waitLogged = true;
                    VlProfiler.log("armed — waiting for the first " + VlProfiler.PASS_VL + " GPU sample (world + shaders + VL required)");
                }
                if (this.vlSeen)
                {
                    this.phase = Phase.WARMUP;
                    this.warmupStart = frameNo;
                    VlProfiler.log("VL pass detected, warming up " + WARMUP_FRAMES + " frames");
                }
            }
            case WARMUP ->
            {
                if (frameNo - this.warmupStart >= WARMUP_FRAMES)
                {
                    this.phase = Phase.RUN;
                    this.runStart = frameNo;
                    this.lastSampleFrame = frameNo;
                    VlProfiler.log("sweep started: " + this.CONFIGS.length + " configs x " + SPAN + " frames");
                    VlProfiler.chat("[IRLite] VL sweep started (" + this.CONFIGS.length + " configs, ~"
                        + (this.CONFIGS.length * SPAN) + " frames) — keep the camera still");
                }
            }
            case RUN ->
            {
                if (frameNo - this.lastSampleFrame > STALL_FRAMES)
                {
                    this.phase = Phase.WAIT_VL;
                    this.vlSeen = false;
                    this.runStart = 0;
                    for (List<Long> list : this.samples)
                    {
                        list.clear();
                    }
                    VlProfiler.log("VL pass lost mid-sweep — discarding partial run, re-arming");
                }
                else if (frameNo - this.runStart >= (long) this.CONFIGS.length * SPAN + DRAIN_GRACE)
                {
                    this.phase = Phase.DONE;
                    report();
                }
            }
            case DONE ->
            {
            }
        }
    }

    private int configIndexFor(long frame)
    {
        if (this.runStart == 0 || frame < this.runStart)
        {
            return -1;
        }
        long offset = frame - this.runStart;
        int idx = (int) (offset / SPAN);
        if (idx >= this.CONFIGS.length)
        {
            return -1;
        }
        return offset % SPAN >= SKIP ? idx : -1;
    }

    void addSample(long frame, long ns)
    {
        this.vlSeen = true;
        if (this.phase != Phase.RUN)
        {
            return;
        }
        this.lastSampleFrame = this.currentFrame;
        int idx = configIndexFor(frame);
        if (idx >= 0)
        {
            this.samples.get(idx).add(ns);
        }
    }

    void overrideVlGlobals()
    {
        if (this.phase != Phase.RUN)
        {
            return;
        }
        long offset = this.currentFrame - this.runStart;
        int idx = (int) (offset / SPAN);
        if (idx <= 0 || idx >= this.CONFIGS.length)
        {
            return;
        }
        Config config = this.CONFIGS[idx];
        int userFlags = (LightConfig.vlShadows() ? 1 : 0) | (LightConfig.vlNoise() ? 2 : 0)
            | (LightConfig.vlBlueNoise() ? 4 : 0) | (LightConfig.vlDitherTemporal() ? 8 : 0)
            | (LightConfig.vlClusterCull() ? 16 : 0) | (LightConfig.vlShadowHiz() ? 32 : 0)
            | (LightConfig.VL_BILATERAL ? 64 : 0);
        VlGlobalsBuffer.set(
            LightConfig.vlIntensity(),
            LightConfig.vlMaxDist(),
            LightConfig.vlTipBoost(),
            LightConfig.vlTipRadius(),
            LightConfig.vlNoiseAmount(),
            LightConfig.vlNoiseScale(),
            LightConfig.vlNoiseSpeed(),
            config.zeroMorph ? 0F : LightConfig.vlNoiseMorph(),
            LightConfig.vlSteps(),
            LightConfig.vlShadowStride(),
            LightConfig.vlNoiseStride(),
            userFlags & config.flagMask
        );
    }

    String statusLine()
    {
        return switch (this.phase)
        {
            case WAIT_VL -> "vl-sweep: waiting for VL pass";
            case WARMUP -> String.format(Locale.ROOT, "vl-sweep: warmup %d/%d",
                this.currentFrame - this.warmupStart, WARMUP_FRAMES);
            case RUN ->
            {
                long offset = this.currentFrame - this.runStart;
                if (offset >= (long) this.CONFIGS.length * SPAN)
                {
                    yield "vl-sweep: draining";
                }
                int idx = Math.min((int) (offset / SPAN), this.CONFIGS.length - 1);
                yield String.format(Locale.ROOT, "vl-sweep: %d/%d %s (%d/%d)",
                    idx + 1, this.CONFIGS.length, this.CONFIGS[idx].label, offset % SPAN, SPAN);
            }
            case DONE -> null;
        };
    }

    private double medianMs(int idx)
    {
        List<Long> list = this.samples.get(idx);
        if (list.size() < MIN_SAMPLES)
        {
            return Double.NaN;
        }
        List<Long> sorted = new ArrayList<>(list);
        Collections.sort(sorted);
        int n = sorted.size();
        long median = (n % 2 == 1) ? sorted.get(n / 2)
            : (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2L;
        return median / 1_000_000D;
    }

    private void report()
    {
        double base = medianMs(0);
        List<String> lines = new ArrayList<>();
        lines.add("===== VL differential sweep — " + VlProfiler.PASS_VL + " GPU median =====");
        for (int i = 0; i < this.CONFIGS.length; i++)
        {
            double ms = medianMs(i);
            int n = this.samples.get(i).size();
            if (Double.isNaN(ms))
            {
                lines.add(String.format(Locale.ROOT, "%-36s insufficient samples (n=%d)", this.CONFIGS[i].label, n));
                continue;
            }
            String delta = "";
            if (i > 0 && !Double.isNaN(base))
            {
                boolean isSkipOpt = this.CONFIGS[i].optimization;
                double d = isSkipOpt ? ms - base : base - ms;
                String verb = isSkipOpt ? "saves" : "costs";
                double pct = base > 0.0005 ? d / base * 100D : 0D;
                delta = String.format(Locale.ROOT, "  -> %s %.3f ms (%.1f%%)", verb, d, pct);
            }
            lines.add(String.format(Locale.ROOT, "%-36s %8.3f ms (n=%d)%s", this.CONFIGS[i].label, ms, n, delta));
        }
        lines.add("user config restored; numbers are medians over ~" + (SPAN - SKIP) + " frames each");

        for (String line : lines)
        {
            VlProfiler.log(line);
        }
        for (String line : lines)
        {
            VlProfiler.chat("[IRLite] " + line);
        }
    }
}
