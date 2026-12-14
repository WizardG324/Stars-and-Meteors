package com.wizardg.sam.entity;

import com.wizardg.sam.SAM;
import com.wizardg.sam.client.CometControls;
import com.wizardg.sam.item.ModItems;
import com.wizardg.sam.mana.Mana;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import org.jspecify.annotations.Nullable;

// The star a Comet Rider stands on. The rider's client flies it like a boat, the server charges mana for the distance moved
@EventBusSubscriber(modid = SAM.MODID)
public class Comet extends Entity implements ItemSupplier {
    public static final double SPEED = 0.6;
    public static final double SPRINT_SPEED = 1.4;
    public static final double CLIMB = 0.4;
    public static final double SPRINT_CLIMB = 0.9;
    public static final int MANA_PER_TICK = 1;
    public static final int SPRINT_MANA_PER_TICK = 3;
    public static final int FALL_EFFECT_TICKS = 1200;
    private static final double ACCELERATION = 0.25;

    private final InterpolationHandler interpolation = new InterpolationHandler(this, 3);
    private boolean releasing;
    private Vec3 lastPos;

    public Comet(EntityType<? extends Comet> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override
    public void tick() {
        super.tick();
        interpolation.interpolate();

        if (!(getControllingPassenger() instanceof Player rider)) {
            if (!level().isClientSide()) discard();
            return;
        }

        resetFallDistance();
        rider.resetFallDistance();

        if (isLocalInstanceAuthoritative()) {
            Input input = CometControls.input(rider);
            boolean canFly = rider.hasInfiniteMaterials() || Mana.get(rider).value() > 0;
            setYRot(rider.getYRot());
            setDeltaMovement(getDeltaMovement().lerp(canFly ? velocity(input, rider.getYRot()) : Vec3.ZERO, ACCELERATION));
            move(MoverType.SELF, getDeltaMovement());
        }

        if (level().isClientSide()) {
            // Only the rider's client has a velocity, so others go by how far it moved
            if (position().distanceToSqr(xo, yo, zo) > 0.01) {
                level().addParticle(SAM.STAR_FLARE.get(), getRandomX(0.6), getY() + 0.2, getRandomZ(0.6), 0, 0, 0);
            }
        } else if (rider instanceof ServerPlayer player) {
            charge(player);
        }
    }

    private static Vec3 velocity(Input input, float yaw) {
        double speed = input.sprint() ? SPRINT_SPEED : SPEED;
        double climb = input.sprint() ? SPRINT_CLIMB : CLIMB;
        double strafe = (input.left() ? 1 : 0) - (input.right() ? 1 : 0);
        double forward = (input.forward() ? 1 : 0) - (input.backward() ? 1 : 0);
        double length = Math.sqrt(strafe * strafe + forward * forward);
        double up = ((input.jump() ? 1 : 0) - (input.shift() ? 1 : 0)) * climb;
        if (length == 0) return new Vec3(0, up, 0);

        double sin = Math.sin(Math.toRadians(yaw));
        double cos = Math.cos(Math.toRadians(yaw));
        strafe = strafe / length * speed;
        forward = forward / length * speed;

        return new Vec3(strafe * cos - forward * sin, up, forward * cos + strafe * sin);
    }

    // Moving costs mana every tick, hovering only holds back regen, and touching down while descending gets off
    private void charge(ServerPlayer player) {
        Vec3 pos = position();
        Vec3 moved = lastPos == null ? Vec3.ZERO : pos.subtract(lastPos);
        lastPos = pos;

        if (onGround() && moved.y < -0.01) {
            release(player);
            return;
        }

        if (moved.lengthSqr() < 1.0E-4) {
            Mana.tryUse(player, 0);
        } else if (!Mana.tryUse(player, player.getLastClientInput().sprint() ? SPRINT_MANA_PER_TICK : MANA_PER_TICK)) {
            release(player);
            player.addEffect(new MobEffectInstance(SAM.FALLING, FALL_EFFECT_TICKS));
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS, 1.0f, 1.4f);
            ((ServerLevel) level()).sendParticles(SAM.STAR_FLARE.get(), getX(), getY() + 0.2, getZ(), 30, 0.4, 0.2, 0.4, 0.05);
        }
    }

    public void release(Player rider) {
        releasing = true;
        rider.stopRiding();
        discard();
    }

    // Sneak is the descend key here, so the vanilla sneak dismount is blocked
    @SubscribeEvent
    static void keepRiding(EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityBeingMounted() instanceof Comet comet && !comet.releasing && !comet.isRemoved()
                && event.getEntityMounting() instanceof Player player && player.isAlive() && player.isShiftKeyDown()) {
            event.setCanceled(true);
        }
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player player ? player : null;
    }

    // Players have a sitting offset that would sink them into the star, so the rider's feet go right on top instead
    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        moveFunction.accept(passenger, getX(), getY() + getBbHeight(), getZ());
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public InterpolationHandler getInterpolation() {
        return interpolation;
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(ModItems.SHOOTING_STAR_ITEM.get());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }
}
