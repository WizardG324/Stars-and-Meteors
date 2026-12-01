package com.wizardg.sam.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public abstract class SkyObject extends ThrowableItemProjectile {
    protected SkyObject(EntityType<? extends SkyObject> type, Level level) {
        super(type, level);
    }

    // Starts high above and to one side of the target so it comes in at an angle
    public static void launch(SkyObject obj, ServerLevel level, BlockPos target, double speed) {
        double angle = level.getRandom().nextDouble() * Math.PI * 2;
        double up = Math.min(90, level.getMaxY() - 2 - target.getY());
        Vec3 end = Vec3.atBottomCenterOf(target);
        Vec3 start = end.add(Math.cos(angle) * up * 0.7, up, Math.sin(angle) * up * 0.7);
        obj.setPos(start);
        obj.setDeltaMovement(end.subtract(start).normalize().scale(speed));
        level.addFreshEntity(obj);
    }

    protected abstract ParticleOptions trail();

    // Ticks before it gives up and vanishes without landing
    private static final int MAX_LIFE = 600;

    protected abstract void impact(ServerLevel level, HitResult hit);

    @Override
    protected double getDefaultGravity() {
        return 0;
    }

    @Override
    public void tick() {
        Vec3 v = getDeltaMovement();
        super.tick();
        setDeltaMovement(v); // Undo vanilla drag so it keeps its speed, including through water

        if (level().isClientSide()) {
            // Rendered between old and new position, so the trail starts at the old one
            double h = getBbHeight() / 2;
            for (int i = 0; i < 4; i++) {
                double f = i / 4.0;
                level().addParticle(trail(), xo - v.x * f, yo + h - v.y * f, zo - v.z * f, 0, 0, 0);
            }
        } else if (tickCount > MAX_LIFE) {
            discard();
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);

        if (level() instanceof ServerLevel server && !isRemoved()) {
            impact(server, hit);
            discard();
        }
    }
}
