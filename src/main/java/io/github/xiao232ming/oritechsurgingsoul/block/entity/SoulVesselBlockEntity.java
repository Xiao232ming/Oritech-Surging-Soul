package io.github.xiao232ming.oritechsurgingsoul.block.entity;

import io.github.xiao232ming.oritechsurgingsoul.OritechSurgingSoul;
import io.github.xiao232ming.oritechsurgingsoul.SoulConfig;
import io.github.xiao232ming.oritechsurgingsoul.soul.SoulStorage;
import io.github.xiao232ming.oritechsurgingsoul.menu.SoulVesselMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public class SoulVesselBlockEntity extends BlockEntity implements SoulStorage, MenuProvider {
    protected int souls;

    public SoulVesselBlockEntity(BlockPos pos, BlockState state) {
        this(OritechSurgingSoul.SOUL_VESSEL_ENTITY.value(), pos, state);
    }

    protected SoulVesselBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public int storedSouls() {
        return Math.max(0, souls);
    }

    @Override
    public int maxSouls() {
        return SoulConfig.vesselCapacity();
    }

    @Override
    public int insertSouls(int amount) {
        if (amount <= 0) return 0;
        int inserted = Math.min(amount, Math.max(0, maxSouls() - souls));
        if (inserted > 0) {
            souls += inserted;
            setChanged();
            syncClient();
        }
        return inserted;
    }

    @Override
    public int extractSouls(int amount) {
        if (amount <= 0) return 0;
        int extracted = Math.min(amount, souls);
        if (extracted > 0) {
            souls -= extracted;
            setChanged();
            syncClient();
        }
        return extracted;
    }

    public int getComparatorOutput() {
        int capacity = maxSouls();
        return capacity <= 0 ? 0 : Math.min(15, storedSouls() * 15 / capacity);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("souls", souls);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        souls = Math.max(0, input.getIntOr("souls", 0));
    }

    @Override
    public void onLoad() {
        super.onLoad();
        syncClient();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.oritechsurgingsoul.soul_vessel");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new SoulVesselMenu(containerId, inventory, this);
    }

    public void syncClient() {
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
    }

    public int clientViewSouls() {
        return souls;
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
