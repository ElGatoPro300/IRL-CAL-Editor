package elgatopro300.irlcal.core.light.shadow;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Standalone entity shadow caster source for CAL across both immediate and raw shadow backends.
 */
public final class RedactorEntityCasterSource implements ShadowCasterSource
{
    private static final double COLLECT_DIST = 72D;
    private static final double COLLECT_DIST_SQ = COLLECT_DIST * COLLECT_DIST;

    @Override
    public void collect(ClientWorld world, Vec3d camPos, float tickDelta, OccluderSink sink)
    {
        double camX = camPos.x;
        double camY = camPos.y;
        double camZ = camPos.z;

        for (Entity entity : world.getEntities())
        {
            if (!(entity instanceof LivingEntity) && !(entity instanceof ItemEntity))
            {
                continue;
            }

            double ex = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
            double ey = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
            double ez = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());
            double dx = ex - camX;
            double dy = ey - camY;
            double dz = ez - camZ;

            if (dx * dx + dy * dy + dz * dz > COLLECT_DIST_SQ)
            {
                continue;
            }

            sink.emitFromBox(entity, CasterType.ENTITY, false, ex, ey, ez, entity.getBoundingBox(), 1F, 0L);
        }
    }

    @Override
    public void emitOccluder(Object caster, int type, float tickDelta, OccluderBatch batch)
    {
        CalEntityCasterHelper.emitEntity((Entity) caster, tickDelta, batch);
    }
}
