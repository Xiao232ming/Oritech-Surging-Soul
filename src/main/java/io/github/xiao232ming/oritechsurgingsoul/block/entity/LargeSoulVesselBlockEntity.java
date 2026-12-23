package io.github.xiao232ming.oritechsurgingsoul.block.entity;

import io.github.xiao232ming.oritechsurgingsoul.OritechSurgingSoul;
import io.github.xiao232ming.oritechsurgingsoul.SoulConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.StacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import rearth.oritech.api.transfer.energy.DynamicEnergyStorage;
import rearth.oritech.util.MultiblockMachineController;

import java.util.ArrayList;
import java.util.List;

/** 2x2x2 Oritech multiblock soul storage. The controller is the (0,0,0) corner. */
public final class LargeSoulVesselBlockEntity extends SoulVesselBlockEntity implements MultiblockMachineController {
    private static final List<Vec3i> CORE_POSITIONS = List.of(
            new Vec3i(1, 0, 0),
            new Vec3i(0, 1, 0),
            new Vec3i(0, 0, 1),
            new Vec3i(1, 1, 0),
            new Vec3i(1, 0, 1),
            new Vec3i(0, 1, 1),
            new Vec3i(1, 1, 1));

    private final ArrayList<BlockPos> connectedCores = new ArrayList<>();
    private float coreQuality = 1.0f;

    public LargeSoulVesselBlockEntity(BlockPos pos, BlockState state) {
        super(OritechSurgingSoul.LARGE_SOUL_VESSEL_ENTITY.value(), pos, state);
    }

    @Override
    public int maxSouls() {
        return SoulConfig.largeVesselCapacity();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.oritechsurgingsoul.large_soul_vessel");
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        serializeMultiblock(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        deserializeMultiblock(input);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.getServer().execute(() -> {
                if (isRemoved() || getLevel() != serverLevel) return;
                rescanMultiblock();
                setChanged();
            });
        }
    }

    @Override
    public List<Vec3i> getCorePositions() {
        return CORE_POSITIONS;
    }

    @Override
    public Direction getFacingForMultiblock() {
        // The fixed NORTH orientation maps the local core set onto the same 2x2x2 offsets.
        return Direction.NORTH;
    }

    @Override
    public BlockPos getPosForMultiblock() {
        return worldPosition;
    }

    @Override
    public Level getWorldForMultiblock() {
        return level;
    }

    @Override
    public ArrayList<BlockPos> getConnectedCores() {
        return connectedCores;
    }

    @Override
    public void setCoreQuality(float quality) {
        coreQuality = quality;
    }

    @Override
    public float getCoreQuality() {
        return coreQuality;
    }

    @Override
    public StacksResourceHandler<ItemStack, ItemResource> getInventoryForMultiblock() {
        return null;
    }

    @Override
    public DynamicEnergyStorage getEnergyStorageForMultiblock(Direction direction) {
        return null;
    }

    @Override
    public void triggerSetupAnimation() {
        // No machine animation: this multiblock only stores souls.
    }
}
