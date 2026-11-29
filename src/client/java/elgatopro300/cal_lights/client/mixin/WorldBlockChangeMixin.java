package elgatopro300.cal_lights.client.mixin;

import org.qualet.irl.light.shadow.BlockShadowCache;

import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Invalidates cached block shadows when a client-visible block state changes.
 *
 * Targets {@code ClientWorld.updateListeners} instead of {@code World.setBlockState}
 * so the target method is unambiguous across mappings (e.g. Sinytra Connector) and
 * directly provides both {@code oldState} and {@code newState}. Defers to {@code irlite}
 * when loaded so shadow invalidation is not triggered twice.
 */
@Mixin(ClientWorld.class)
public class WorldBlockChangeMixin
{
    @Inject(
        method = "updateListeners(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/block/BlockState;I)V",
        at = @At("HEAD")
    )
    private void irlite$invalidateBlockShadows(
        BlockPos pos, BlockState oldState, BlockState newState, int flags,
        CallbackInfo ci)
    {
        if (FabricLoader.getInstance().isModLoaded("irlite"))
        {
            return;
        }
        if (oldState == newState)
        {
            return;
        }
        BlockShadowCache.invalidateChange((ClientWorld) (Object) this, pos, oldState, newState);
    }
}
