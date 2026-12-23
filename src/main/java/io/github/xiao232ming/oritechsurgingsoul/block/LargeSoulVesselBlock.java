package io.github.xiao232ming.oritechsurgingsoul.block;

import com.mojang.serialization.MapCodec;
import io.github.xiao232ming.oritechsurgingsoul.block.entity.LargeSoulVesselBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import rearth.oritech.util.MultiblockMachineController;

import static rearth.oritech.block.base.block.MultiblockMachine.ASSEMBLED;

/** Controller for the fixed-orientation 2x2x2 Large Soul Vessel multiblock. */
public final class LargeSoulVesselBlock extends Block implements EntityBlock {
    public LargeSoulVesselBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ASSEMBLED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(LargeSoulVesselBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ASSEMBLED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LargeSoulVesselBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof LargeSoulVesselBlockEntity vessel) {
            boolean wasAssembled = state.getValue(ASSEMBLED);
            if (!wasAssembled && vessel.tryPlaceNextCore(player)) return InteractionResult.SUCCESS;

            boolean assembled = vessel.initMultiblock(state);
            if (assembled && !wasAssembled) {
                vessel.triggerSetupAnimation();
                return InteractionResult.SUCCESS;
            }
            if (!assembled) {
                player.sendSystemMessage(Component.translatable("message.oritech.machine.missing_core"));
                return InteractionResult.SUCCESS;
            }
            player.openMenu(vessel, pos);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && state.getValue(ASSEMBLED)
                && level.getBlockEntity(pos) instanceof MultiblockMachineController controller) {
            controller.onControllerBroken();
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
