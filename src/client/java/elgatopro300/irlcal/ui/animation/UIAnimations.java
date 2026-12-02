package elgatopro300.irlcal.ui.animation;

import elgatopro300.irlcal.ui.EditorSettings;

/**
 * Client policy shared by decorative UI transitions, independent of document playback
 * (ported from BBS CML 3.0).
 */
public final class UIAnimations
{
    public static final float DURATION = 150F;

    private UIAnimations()
    {
    }

    public static boolean isEnabled()
    {
        return !EditorSettings.INSTANCE.simplifyAnimations;
    }
}
