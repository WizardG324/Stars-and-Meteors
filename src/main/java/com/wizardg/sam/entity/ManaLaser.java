package com.wizardg.sam.entity;

import com.wizardg.sam.SAM;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

// The Mana Blaster's shot: a Star Bolt drawn as a blue laser (client/renderer/ManaLaserRenderer) instead of a spinning star
public class ManaLaser extends StarBolt {
    // Entities it can still pass through. Each one hit is remembered so it isn't hit again while the laser is inside it
    private int pierce;
    private final IntSet hit = new IntOpenHashSet();

    public ManaLaser(EntityType<? extends ManaLaser> type, Level level) {
        super(type, level);
    }

    public ManaLaser(ServerLevel level, LivingEntity owner, ItemStack ignored) {
        super(SAM.MANA_LASER.get(), owner, level);
    }

    public void setPierce(int pierce) {
        this.pierce = pierce;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Pierce", pierce);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        pierce = input.getIntOr("Pierce", 0);
    }

    @Override
    protected void onHit(HitResult result) {
        if (result instanceof EntityHitResult entityHit && pierce > 0) {
            onHitEntity(entityHit);
            hit.add(entityHit.getEntity().getId());
            pierce--;
            return;
        }

        super.onHit(result);
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && !hit.contains(entity.getId());
    }

    @Override
    protected boolean trailParticles() {
        return false;
    }
}
