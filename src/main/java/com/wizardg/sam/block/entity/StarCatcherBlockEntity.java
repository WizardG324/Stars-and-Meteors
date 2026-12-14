package com.wizardg.sam.block.entity;

import com.wizardg.sam.SAM;
import com.wizardg.sam.block.ModBlocks;
import com.wizardg.sam.item.ModItems;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

// One Shooting-Star-only slot for its owner's caught stars, loaded catchers are tracked so star spawning can find them
@EventBusSubscriber(modid = SAM.MODID)
public class StarCatcherBlockEntity extends BlockEntity {
    public static final int RANGE = 32;

    private static final Map<ResourceKey<Level>, Set<BlockPos>> LOADED = new HashMap<>();

    private @Nullable UUID owner;
    private final ItemStacksResourceHandler slot = new ItemStacksResourceHandler(1) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return resource.is(ModItems.SHOOTING_STAR_ITEM.get());
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previous) {
            changed();
        }
    };

    public StarCatcherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.STAR_CATCHER_BE.get(), pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlocks.STAR_CATCHER_BE.get(), (be, side) -> be.slot);
    }

    // Singleplayer keeps statics between worlds
    @SubscribeEvent
    static void clear(ServerStoppedEvent event) {
        LOADED.clear();
    }

    // The owner's nearest loaded catcher with room, within RANGE blocks of them on x and z
    public static @Nullable StarCatcherBlockEntity find(ServerPlayer player) {
        ServerLevel level = player.level();
        StarCatcherBlockEntity best = null;
        double bestDist = Double.MAX_VALUE;

        for (BlockPos pos : LOADED.getOrDefault(level.dimension(), Set.of())) {
            if (Math.abs(pos.getX() - player.getBlockX()) > RANGE || Math.abs(pos.getZ() - player.getBlockZ()) > RANGE) continue;
            if (!(level.getBlockEntity(pos) instanceof StarCatcherBlockEntity catcher)) continue;
            if (!player.getUUID().equals(catcher.owner) || !catcher.hasRoom()) continue;

            double dist = pos.distToCenterSqr(player.position());
            if (dist < bestDist) {
                best = catcher;
                bestDist = dist;
            }
        }

        return best;
    }

    public ItemStacksResourceHandler inventory() {
        return slot;
    }

    public int stars() {
        return slot.getAmountAsInt(0);
    }

    private boolean hasRoom() {
        return stars() < ModItems.SHOOTING_STAR_ITEM.get().getDefaultMaxStackSize();
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
        setChanged();
    }

    public boolean catchStar() {
        try (Transaction tx = Transaction.openRoot()) {
            boolean caught = slot.insert(0, ItemResource.of(ModItems.SHOOTING_STAR_ITEM.get()), 1, tx) == 1;
            tx.commit();
            return caught;
        }
    }

    public ItemStack takeAll() {
        ItemStack out = slot.getResource(0).toStack(stars());
        slot.set(0, ItemResource.EMPTY, 0);
        return out;
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) LOADED.computeIfAbsent(server.dimension(), k -> new HashSet<>()).add(worldPosition);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        untrack();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        untrack();
    }

    private void untrack() {
        if (level instanceof ServerLevel server) {
            Set<BlockPos> set = LOADED.get(server.dimension());
            if (set != null) set.remove(worldPosition);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (stars() > 0 && level != null) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), takeAll());
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("Owner", UUIDUtil.CODEC, owner);
        slot.serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        owner = input.read("Owner", UUIDUtil.CODEC).orElse(null);
        slot.deserialize(input);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
