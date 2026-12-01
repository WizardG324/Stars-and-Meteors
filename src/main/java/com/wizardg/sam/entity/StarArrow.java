package com.wizardg.sam.entity;

import com.wizardg.sam.item.ModItems;
import com.wizardg.sam.SAM;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

// Flies straight at a constant speed like the staff's bolt, passes through every mob it hits, and fades after LIFETIME ticks
public class StarArrow extends AbstractArrow {
    private static final int LIFETIME = 40;

    // Damage kept per mob already pierced, compounding: 100%, 90%, 81%...
    private static final double PIERCE_FALLOFF = 0.9;
    private int pierced;

    // Mirrors AbstractArrow's private baseDamage, which has no getter
    private double base = 2.0;

    // Client only: where the arrow was over the last few ticks, newest first, for StarArrowRenderer's streak
    public static final int TRAIL = 6;
    public final Deque<Vec3> trail = new ArrayDeque<>();

    public StarArrow(EntityType<? extends StarArrow> type, Level level) {
        super(type, level);
    }

    public StarArrow(Level level, LivingEntity owner, ItemStack pickup, @Nullable ItemStack weapon) {
        super(SAM.STAR_ARROW_ENTITY.get(), owner, level, pickup, weapon);
    }

    public StarArrow(Level level, double x, double y, double z, ItemStack pickup, @Nullable ItemStack weapon) {
        super(SAM.STAR_ARROW_ENTITY.get(), x, y, z, level, pickup, weapon);
    }

    @Override
    protected double getDefaultGravity() {
        return 0;
    }

    // Vanilla only pierces with the Piercing enchantment. The level is how many extra mobs it passes through
    @Override
    public byte getPierceLevel() {
        return Byte.MAX_VALUE;
    }

    @Override
    public void tick() {
        double speed = getDeltaMovement().length();
        super.tick();

        // Undo air and water drag, keeping any change of direction (a shield deflecting it)
        Vec3 v = getDeltaMovement();
        if (!isInGround() && v.lengthSqr() > 0) setDeltaMovement(v.normalize().scale(speed));

        if (level().isClientSide()) {
            trail.addFirst(position());
            if (trail.size() > TRAIL) trail.removeLast();

            if (!isInGround()) {
                // A flare where the arrow is and one halfway back along its last step, so the trail reads as a line
                Vec3 half = getDeltaMovement().scale(0.5);
                level().addParticle(SAM.STAR_FLARE.get(), getX(), getY(), getZ(), 0, 0, 0);
                level().addParticle(SAM.STAR_FLARE.get(), getX() - half.x, getY() - half.y, getZ() - half.z, 0, 0, 0);
            }
        } else if (tickCount > LIFETIME) {
            pop();
        }
    }

    // Never crits, even from a fully drawn bow
    @Override
    public void setCritArrow(boolean crit) {
        super.setCritArrow(false);
    }

    @Override
    public void setBaseDamage(double damage) {
        super.setBaseDamage(damage);
        base = damage;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        double full = base;
        Vec3 motion = getDeltaMovement();
        float yRot = getYRot(), xRot = getXRot();
        setBaseDamage(full * Math.pow(PIERCE_FALLOFF, pierced));
        super.onHitEntity(hit);
        setBaseDamage(full);
        pierced++;

        // A hit that deals no damage (always on the client, or a mob still invulnerable) reverses vanilla arrows
        setDeltaMovement(motion);
        setYRot(yRot);
        setXRot(xRot);
        yRotO = yRot;
        xRotO = xRot;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        base = input.getDoubleOr("damage", 2.0);
    }

    // Vanishes instead of sticking in the block
    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (!level().isClientSide()) pop();
    }

    // Server side: vanishes with a pop and a burst of flares
    private void pop() {
        if (level() instanceof ServerLevel level) {
            level.playSound(null, getX(), getY(), getZ(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.6f, 1.5f + random.nextFloat() * 0.3f);
            level.sendParticles(SAM.STAR_FLARE.get(), getX(), getY(), getZ(), 12, 0.25, 0.25, 0.25, 0);
        }

        discard();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.STAR_ARROW.get());
    }
}
