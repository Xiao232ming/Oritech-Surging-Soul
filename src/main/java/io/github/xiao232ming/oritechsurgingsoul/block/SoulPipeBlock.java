package io.github.xiao232ming.oritechsurgingsoul.block;

import io.github.xiao232ming.oritechsurgingsoul.OritechSurgingSoul;
import io.github.xiao232ming.oritechsurgingsoul.block.entity.SoulPipeInterfaceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.apache.commons.lang3.function.TriFunction;
import org.jetbrains.annotations.Nullable;
import rearth.oritech.block.blocks.pipes.GenericPipeBlock;
import rearth.oritech.block.entity.pipes.GenericPipeInterfaceEntity;
import io.github.xiao232ming.oritechsurgingsoul.soul.SoulStorage;

import java.util.HashMap;

public final class SoulPipeBlock extends GenericPipeBlock {
    public static final HashMap<Identifier, GenericPipeInterfaceEntity.PipeNetworkData> NETWORKS = new HashMap<>();
    public static final SavedDataType<GenericPipeInterfaceEntity.PipeNetworkData> NETWORK_TYPE =
            new SavedDataType<>(Identifier.fromNamespaceAndPath(OritechSurgingSoul.MOD_ID, "soul_pipe_data"),
                    GenericPipeInterfaceEntity.PipeNetworkData::new, GenericPipeInterfaceEntity.PipeNetworkData.CODEC, null);

    public SoulPipeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public TriFunction<Level, BlockPos, Direction, Boolean> apiValidationFunction() {
        return (level, pos, direction) -> level.getCapability(SoulStorage.CAPABILITY, pos, direction) != null
                || level.getBlockEntity(pos) instanceof rearth.oritech.block.entity.arcane.ArcaneCatalystBlockEntity;
    }

    @Override
    public BlockState getConnectionBlock() {
        return OritechSurgingSoul.SOUL_PIPE_CONNECTION.value().defaultBlockState();
    }

    @Override
    public BlockState getNormalBlock() {
        return OritechSurgingSoul.SOUL_PIPE.value().defaultBlockState();
    }

    @Override
    public SavedDataType<GenericPipeInterfaceEntity.PipeNetworkData> getNetworkDataType() {
        return NETWORK_TYPE;
    }

    @Override
    public boolean connectToOwnBlockType(Block block) {
        return block instanceof SoulPipeBlock || block instanceof SoulPipeConnectionBlock;
    }

    @Override
    public boolean isCompatibleTarget(Block block) {
        return block instanceof SoulPipeBlock || block instanceof SoulPipeConnectionBlock
                || block == OritechSurgingSoul.SOUL_VESSEL.value()
                || block instanceof LargeSoulVesselBlock
                || block instanceof rearth.oritech.block.blocks.processing.MachineCoreBlock
                || block == rearth.oritech.init.BlockContent.ARCANE_CATALYST.get();
    }

    @Override
    public boolean shouldConnect(BlockState current, Direction direction, BlockPos currentPos, Level level, boolean createConnection) {
        BlockPos targetPos = currentPos.relative(direction);
        BlockState targetState = level.getBlockState(targetPos);
        // Match GenericPipeBlock: explicit placement/toggle requests force the initial connection,
        // even when the neighbour's opposite side is not connected yet.
        if (createConnection)
            return isValidConnectionTarget(targetState.getBlock(), level, direction.getOpposite(), targetPos);
        if (targetState.getBlock() instanceof rearth.oritech.block.blocks.pipes.AbstractPipeBlock pipeBlock)
            return pipeBlock.isConnectingInDirection(targetState, direction.getOpposite(), targetPos, level, false);
        return isConnectingInDirection(current, direction, currentPos, level, false)
                && isValidInterfaceTarget(targetState.getBlock(), level, direction.getOpposite(), targetPos);
    }

    @Override
    public GenericPipeInterfaceEntity.PipeNetworkData getNetworkData(Level level) {
        var key = level.dimension().identifier();
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            return NETWORKS.computeIfAbsent(key, ignored -> serverLevel.getDataStorage().computeIfAbsent(NETWORK_TYPE));
        }
        return NETWORKS.computeIfAbsent(key, ignored -> new GenericPipeInterfaceEntity.PipeNetworkData());
    }

    @Override
    protected void onBlockRemoved(BlockPos pos, BlockState oldState, Level level) {
        updateNeighbors(level, pos, false);
        GenericPipeInterfaceEntity.removeNode(level, pos, false, oldState, getNetworkData(level));
    }
}
