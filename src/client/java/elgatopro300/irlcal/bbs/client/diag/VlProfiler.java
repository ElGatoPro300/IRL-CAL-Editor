package elgatopro300.irlcal.bbs.client.diag;

import net.irisshaders.iris.shaderpack.programs.ProgramSource;

/** Stateless compatibility bridge for Core and Iris callbacks; standalone-safe. */
public final class VlProfiler
{
    /** Engine-neutral drawing boundary for diagnostic HUD text. */
    @FunctionalInterface
    public interface HudCanvas
    {
        void text(String message, int x, int y, int color);
    }

    public static final String PASS_BAKE = "bake-head";
    public static final String PASS_VL = "deferred2";

    private static final ProfileSession SESSION = new ProfileSession();

    private VlProfiler()
    {}

    public static ProfileSession session()
    {
        return SESSION;
    }

    public static boolean isEnabled()
    {
        return SESSION.isEnabled();
    }

    public static boolean isEnabledOrPending()
    {
        return SESSION.isEnabledOrPending();
    }

    public static void toggle()
    {
        SESSION.toggle();
    }

    public static void registerPassName(Object program, String name)
    {
        SESSION.registerPassName(program, name);
    }

    public static String irisPassName(Object program)
    {
        return SESSION.irisPassName(program);
    }

    public static void programSource(ProgramSource source)
    {
        SESSION.programSource(source);
    }

    public static void frameTick()
    {
        SESSION.frameTick();
    }

    public static boolean detailedTimings()
    {
        return SESSION.detailedTimings();
    }

    public static void invalidateFrame()
    {
        SESSION.invalidateFrame();
    }

    public static void switchPass(String name)
    {
        SESSION.switchPass(name);
    }

    public static void cpuSample(String name, long ns)
    {
        SESSION.cpuSample(name, ns);
    }

    public static void counter(String key, int amount)
    {
        SESSION.counter(key, amount);
    }

    public static void beginPass(String name)
    {
        SESSION.beginPass(name);
    }

    public static void endPass()
    {
        SESSION.endPass();
    }

    public static void overrideVlGlobals()
    {
        SESSION.overrideVlGlobals();
    }

    public static void renderHud(HudCanvas ctx)
    {
        SESSION.renderHud(ctx);
    }

    static void log(String message)
    {
        SESSION.log(message);
    }

    static void chat(String message)
    {
        SESSION.chat(message);
    }
}
