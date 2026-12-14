package com.wizardg.sam.entity;

import com.wizardg.sam.item.ModItems;
import com.wizardg.sam.block.ModBlocks;
import com.wizardg.sam.config.ServerConfig;
import com.wizardg.sam.block.ShootingStarBlock;
import com.wizardg.sam.block.entity.StarCatcherBlockEntity;
import com.wizardg.sam.compat.Claims;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

public class FallingStar extends SkyObject {
    // Star Catcher it was sent to (not saved: if it reloads mid-fall it just lands normally)
    private @Nullable BlockPos catcher;

    public FallingStar(EntityType<? extends FallingStar> type, Level level) {
        super(type, level);
    }

    public void setCatcher(BlockPos catcher) {
        this.catcher = catcher;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SHOOTING_STAR_ITEM.get();
    }

    @Override
    public void tick() {
        super.tick();

        // Volume above 1 only widens the range (16 blocks per point). Stars start ~90 blocks up, to give the falling star look (duh)
        if (!level().isClientSide() && tickCount % 6 == 0) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.AMBIENT,
                    7.0f, 1.4f + random.nextFloat() * 0.5f);
        }
    }

    @Override
    protected ParticleOptions trail() {
        return ParticleTypes.END_ROD;
    }

    // In a claimed chunk it only hurts hostile mobs, sparing players, animals, and pets
    // Only the team the stars fall into, can pickup the star
    @Override
    protected void impact(ServerLevel level, HitResult hit) {
        if (catcher != null && level.getBlockEntity(catcher) instanceof StarCatcherBlockEntity c && c.catchStar()) {
            level.sendParticles(ParticleTypes.FIREWORK, catcher.getX() + 0.5, catcher.getY() + 1, catcher.getZ() + 0.5, 20, 0.2, 0.2, 0.2, 0.1);
            level.playSound(null, catcher, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 2.0f, 1.2f);
            return;
        }

        BlockPos pos = hit instanceof BlockHitResult b ? b.getBlockPos().relative(b.getDirection()) : blockPosition();
        float damage = ServerConfig.FALLING_STAR_DAMAGE.get().floatValue();

        if (damage > 0 && hit instanceof EntityHitResult e && (e.getEntity() instanceof Enemy || !Claims.claimed(level, pos))) {
            double fallSpeed = Math.max(0, -getDeltaMovement().y);
            damage += (float) (ServerConfig.FALLING_STAR_DAMAGE_VELOCITY.get() * fallSpeed);
            e.getEntity().hurtServer(level, damageSources().thrown(this, null), damage);
        }

        BlockState star = ModBlocks.SHOOTING_STAR.get().defaultBlockState()
                .setValue(ShootingStarBlock.WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER));

        // Lands as a block only with something under it
        if (level.getBlockState(pos).canBeReplaced() && star.canSurvive(level, pos)) {
            level.setBlockAndUpdate(pos, star);
        } else {
            level.addFreshEntity(new ItemEntity(level, getX(), getY(), getZ(), new ItemStack(ModItems.SHOOTING_STAR_ITEM.get())));
        }

        level.sendParticles(ParticleTypes.FIREWORK, getX(), getY(), getZ(), 30, 0.3, 0.3, 0.3, 0.15);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.AMBIENT, 3.0f, 1.2f);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.AMBIENT, 3.0f, 0.8f);
    }
}
