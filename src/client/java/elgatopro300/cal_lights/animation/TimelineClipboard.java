package elgatopro300.cal_lights.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Pure Java keyframe clipboard storing relative timings and multi-track paste logic.
 */
public final class TimelineClipboard
{
    private static final List<CopiedKeyframe> BUFFER = new ArrayList<>();

    private TimelineClipboard()
    {
    }

    public static boolean isEmpty()
    {
        return BUFFER.isEmpty();
    }

    public static void copy(LightAnimation anim, Set<LightKeyframe> selectedKeyframes)
    {
        if (anim == null || selectedKeyframes == null || selectedKeyframes.isEmpty())
        {
            return;
        }

        float minTick = Float.MAX_VALUE;

        for (LightKeyframe kf : selectedKeyframes)
        {
            if (kf.tick < minTick)
            {
                minTick = kf.tick;
            }
        }

        BUFFER.clear();

        for (LightAnimationTrack tr : anim.tracks)
        {
            for (LightKeyframe kf : tr.keyframes)
            {
                if (selectedKeyframes.contains(kf))
                {
                    CopiedKeyframe ck = new CopiedKeyframe();

                    ck.property = tr.property;
                    ck.relativeTick = kf.tick - minTick;
                    ck.value = kf.value;
                    ck.vecY = kf.vecY;
                    ck.vecZ = kf.vecZ;
                    ck.interp = kf.interp;
                    BUFFER.add(ck);
                }
            }
        }
    }

    public static void paste(LightAnimation anim, Set<LightKeyframe> selectedKeyframes)
    {
        if (anim == null || BUFFER.isEmpty())
        {
            return;
        }

        float pasteAnchor = (float) anim.playbackTimeMs;

        selectedKeyframes.clear();

        for (CopiedKeyframe ck : BUFFER)
        {
            LightAnimationTrack targetTrack = findTrackByProperty(anim, ck.property);

            if (targetTrack == null)
            {
                continue;
            }

            float newTick = Math.max(0F, Math.min(targetTrack.duration, pasteAnchor + ck.relativeTick));
            LightKeyframe existing = findKeyframeNearTick(targetTrack, newTick);

            if (existing != null)
            {
                existing.value = ck.value;
                existing.vecY = ck.vecY;
                existing.vecZ = ck.vecZ;
                existing.interp = ck.interp;
                selectedKeyframes.add(existing);
            }
            else
            {
                LightKeyframe newKf = new LightKeyframe(newTick, ck.value);

                newKf.vecY = ck.vecY;
                newKf.vecZ = ck.vecZ;
                newKf.interp = ck.interp;
                targetTrack.keyframes.add(newKf);
                selectedKeyframes.add(newKf);
            }
        }

        for (LightAnimationTrack tr : anim.tracks)
        {
            tr.keyframes.sort((a, b) -> Float.compare(a.tick, b.tick));
        }
    }

    private static LightAnimationTrack findTrackByProperty(LightAnimation anim, String property)
    {
        for (LightAnimationTrack tr : anim.tracks)
        {
            if (tr.property.equals(property))
            {
                return tr;
            }
        }

        return null;
    }

    private static LightKeyframe findKeyframeNearTick(LightAnimationTrack track, float tick)
    {
        for (LightKeyframe kf : track.keyframes)
        {
            if (Math.abs(kf.tick - tick) < 0.1F)
            {
                return kf;
            }
        }

        return null;
    }

    public static class CopiedKeyframe
    {
        public String property;
        public float relativeTick;
        public float value;
        public Float vecY;
        public Float vecZ;
        public LightInterpolation interp;
    }
}
