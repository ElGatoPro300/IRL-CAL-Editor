package elgatopro300.irlcal.ui.animation;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Lightweight bounded registry of {@link UIAnimation} instances keyed by control geometry/tag,
 * giving immediate-mode UI buttons, switches, headers, and list rows smooth framerate-independent
 * BBS CML 3.0 transitions without boilerplate per-widget fields.
 */
public final class UIAnimationRegistry
{
    private static final int MAX_ENTRIES = 512;
    private static final float HOVER_DURATION_MS = 120F;
    private static final float TOGGLE_DURATION_MS = 120F;

    private static final Map<Long, UIAnimation> ANIMATIONS = new LinkedHashMap<>(128, 0.75F, true)
    {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, UIAnimation> eldest)
        {
            return this.size() > MAX_ENTRIES;
        }
    };

    private UIAnimationRegistry()
    {
    }

    public static float hover(int x, int y, int w, int h, int tag, boolean hovered)
    {
        long key = packKey(x, y, w, h, tag);
        UIAnimation anim = ANIMATIONS.get(key);

        if (anim == null)
        {
            anim = new UIAnimation(HOVER_DURATION_MS, Easing.EASE_OUT_CUBIC, hovered ? 1F : 0F);
            ANIMATIONS.put(key, anim);
            return anim.getValue();
        }

        anim.setForward(hovered);
        return anim.update();
    }

    public static float toggle(int x, int y, int w, int h, boolean active)
    {
        long key = packKey(x, y, w, h, 99);
        UIAnimation anim = ANIMATIONS.get(key);

        if (anim == null)
        {
            anim = new UIAnimation(TOGGLE_DURATION_MS, Easing.EASE_OUT_CUBIC, active ? 1F : 0F);
            ANIMATIONS.put(key, anim);
            return anim.getValue();
        }

        anim.setForward(active);
        return anim.update();
    }

    public static void clear()
    {
        ANIMATIONS.clear();
    }

    private static long packKey(int x, int y, int w, int h, int tag)
    {
        long hash = 1469598103934665603L;

        hash = (hash ^ (x & 0xFFFFL)) * 1099511628211L;
        hash = (hash ^ (y & 0xFFFFL)) * 1099511628211L;
        hash = (hash ^ (w & 0xFFFFL)) * 1099511628211L;
        hash = (hash ^ (h & 0xFFFFL)) * 1099511628211L;
        hash = (hash ^ (tag & 0xFFFFL)) * 1099511628211L;
        return hash;
    }
}
