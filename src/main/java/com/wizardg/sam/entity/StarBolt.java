package com.wizardg.sam.entity;

import com.wizardg.sam.item.ModItems;
import com.wizardg.sam.SAM;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class StarBolt extends ThrowableItemProjectile {
    private float damage;

    public StarBolt(EntityType<? extends StarBolt> type, Level level) {
        super(type, level);
    }

    public StarBolt(ServerLevel level, LivingEntity owner, ItemStack ignored) {
        this(SAM.STAR_BOLT.get(), owner, level);
    }

    protected StarBolt(EntityType<? extends StarBolt> type, LivingEntity owner, Level level) {
        super(type, owner, level, new ItemStack(ModItems.SHOOTING_STAR_ITEM.get()));
    }

    protected boolean trailParticles() {
        return true;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat("Damage", damage);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        damage = input.getFloatOr("Damage", 0);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SHOOTING_STAR_ITEM.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0;
    }

    @Override
    public void tick() {
        Vec3 v = getDeltaMovement();
        super.tick();

        // Undo vanilla drag so it keeps its speed through water instead of stalling there
        setDeltaMovement(v);

        if (level().isClientSide()) {
            if (trailParticles()) level().addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(), 0, 0, 0);
        } else if (tickCount > 60) {
            discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);

        if (level() instanceof ServerLevel server) {
            hit.getEntity().hurtServer(server, damageSources().indirectMagic(this, getOwner()), damage);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);

        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.FIREWORK, getX(), getY(), getZ(), 12, 0.1, 0.1, 0.1, 0.1);
            discard();
        }
    }
}
