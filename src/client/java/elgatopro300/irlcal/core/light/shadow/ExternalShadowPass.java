package elgatopro300.irlcal.core.light.shadow;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Tells BBS CML that its forms are being drawn for an addon shadow bake, not for the screen.
 *
 * <p>CML 3.0 skips particle emitters (no draw, no emitter movement) while
 * {@code BBSRendering.isExternalShadowPass()} is on. The two methods are resolved by name, once, so an older
 * CML without them keeps working: the bracket is then a no-op.</p>
 */
final class ExternalShadowPass implements AutoCloseable
{
    private static final String CLASS_NAME = "mchorse.bbs_mod.client.BBSRendering";
    private static final MethodHandle BEGIN = find("beginExternalShadowPass");
    private static final MethodHandle END = find("endExternalShadowPass");

    private final boolean active;

    private ExternalShadowPass(boolean active)
    {
        this.active = active;
    }

    static ExternalShadowPass open()
    {
        if (BEGIN == null || END == null)
        {
            return new ExternalShadowPass(false);
        }

        try
        {
            BEGIN.invoke();

            return new ExternalShadowPass(true);
        }
        catch (Throwable t)
        {
            return new ExternalShadowPass(false);
        }
    }

    @Override
    public void close()
    {
        if (!this.active)
        {
            return;
        }

        try
        {
            END.invoke();
        }
        catch (Throwable t)
        {
            /* Nothing to undo: the bracket is only a hint for BBS */
        }
    }

    private static MethodHandle find(String name)
    {
        try
        {
            Class<?> type = Class.forName(CLASS_NAME);

            return MethodHandles.publicLookup().findStatic(type, name, MethodType.methodType(void.class));
        }
        catch (Throwable t)
        {
            return null;
        }
    }
}
