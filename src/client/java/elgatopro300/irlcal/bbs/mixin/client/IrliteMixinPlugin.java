package elgatopro300.irlcal.bbs.mixin.client;

import net.fabricmc.loader.api.FabricLoader;

import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import org.objectweb.asm.tree.ClassNode;

import java.util.List;
import java.util.Set;

/**
 * Conditional mixin plugin gating BBS-dependent and replay mixins behind the presence of {@code bbs}.
 * Standalone-safe mixins (such as the Iris pass timer) remain active even when BBS is not installed.
 */
public final class IrliteMixinPlugin implements IMixinConfigPlugin
{
    private static final boolean BBS_LOADED = FabricLoader.getInstance().isModLoaded("bbs");
    private static final String STANDALONE_TIMER_MIXIN = "elgatopro300.irlcal.bbs.mixin.client.iris.CompositeRendererTimerMixin";

    @Override
    public void onLoad(String mixinPackage)
    {}

    @Override
    public String getRefMapperConfig()
    {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName)
    {
        if (BBS_LOADED)
        {
            return true;
        }

        return STANDALONE_TIMER_MIXIN.equals(mixinClassName);
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets)
    {}

    @Override
    public List<String> getMixins()
    {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo)
    {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo)
    {}
}
