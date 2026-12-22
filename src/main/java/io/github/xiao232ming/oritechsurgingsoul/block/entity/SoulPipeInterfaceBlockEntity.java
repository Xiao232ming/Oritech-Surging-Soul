package io.github.xiao232ming.oritechsurgingsoul.block.entity;

import io.github.xiao232ming.oritechsurgingsoul.OritechSurgingSoul;
import io.github.xiao232ming.oritechsurgingsoul.SoulConfig;
import io.github.xiao232ming.oritechsurgingsoul.block.SoulPipeBlock;
import io.github.xiao232ming.oritechsurgingsoul.block.SoulPipeConnectionBlock;
import io.github.xiao232ming.oritechsurgingsoul.soul.SoulStorage;
import io.github.xiao232ming.oritechsurgingsoul.soul.SoulStorageTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jetbrains.annotations.Nullable;
import rearth.oritech.block.blocks.pipes.ExtractablePipeConnectionBlock;
import rearth.oritech.block.entity.arcane.ArcaneCatalystBlockEntity;
import rearth.oritech.block.entity.pipes.ExtractablePipeInterfaceEntity;
import rearth.oritech.block.entity.pipes.GenericPipeInterfaceEntity;

import java.util.ArrayList;
import java.util.List;

/** Oritech network interface that extracts souls from configured sides and injects them into connected stores. */
public final class SoulPipeInterfaceBlockEntity extends ExtractablePipeInterfaceEntity implements SoulStorage {
    private int souls;
    private List<BlockCapabilityCache<SoulStorage, Direction>> cachedTargets = List.of();
    private int nextTargetIndex;
    private long nextAttemptTick;
    private long idleSinceTick = -1;
    private int retryInterval;

    public SoulPipeInterfaceBlockEntity(BlockPos pos, BlockState state) {
        super(OritechSurgingSoul.SOUL_PIPE_ENTITY.value(), pos, state);
    }

    @Override
    public int storedSouls() {
        return Math.max(0, souls);
    }

    @Override
    public int maxSouls() {
        return Integer.MAX_VALUE;
    }

    @Override
    public int insertSouls(int amount) {
        if (amount <= 0) return 0;
        souls = (int) Math.min(Integer.MAX_VALUE, (long) souls + amount);
        setChanged();
        return amount;
    }

    @Override
    public int extractSouls(int amount) {
        if (amount <= 0) return 0;
        int extracted = Math.min(souls, amount);
        souls -= extracted;
        if (extracted > 0) setChanged();
        return extracted;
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
        cachedNetworkTargets = null;
        cachedTargets = List.of();
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state, GenericPipeInterfaceEntity blockEntity) {
        if (level.isClientSide() || !(state.getBlock() instanceof SoulPipeConnectionBlock pipe) || !pipe.isExtractable(state)) return;

        int transferPeriod = isBoostAvailable() ? 1 : SoulConfig.pipeTransferInterval();
        if (!shouldAttempt(level.getGameTime(), transferPeriod)) return;

        var data = SoulPipeBlock.NETWORKS.get(level.dimension().identifier());
        if (data == null) return;
        var targets = findNetworkTargets(pos, data);
        if (targets == null) {
            recordAttempt(level.getGameTime(), transferPeriod, false);
            return;
        }
        refreshTargets((ServerLevel) level, targets);
        if (cachedTargets.isEmpty()) {
            recordAttempt(level.getGameTime(), transferPeriod, false);
            return;
        }

        int count = cachedTargets.size();
        int start = nextTargetIndex;
        nextTargetIndex = (nextTargetIndex + 1) % count;
        int transferLimit = isBoostAvailable() ? Math.min(Integer.MAX_VALUE, SoulConfig.pipeTransferRate() * 100) : SoulConfig.pipeTransferRate();
        boolean moved = false;

        for (Direction sourceSide : data.getMachineDirections(pos)) {
            if (!pipe.isSideExtracting(state, sourceSide)) continue;
            BlockPos sourcePos = pos.relative(sourceSide);
            Direction sourceFace = sourceSide.getOpposite();
            if (!isSoulSource(level, sourcePos)) continue;

            // A Soul Pipe may connect to Oritech's catalyst even though it does not expose a soul capability.
            // Its current soul amount and dynamic capacity are public; transfer the exact accepted amount.
            var sourceEntity = level.getBlockEntity(sourcePos);
            if (sourceEntity instanceof ArcaneCatalystBlockEntity catalyst) {
                int available = Math.min(transferLimit, Math.max(0, catalyst.collectedSouls));
                if (available <= 0) continue;
                for (int offset = 0; offset < count && available > 0; offset++) {
                    var target = cachedTargets.get((start + offset) % count).getCapability();
                    if (target == null || target == this) continue;
                    int inserted = target instanceof SoulStorageTarget adapter
                            ? adapter.insertFromPipe(available)
                            : target.insertSouls(available);
                    if (inserted <= 0) continue;
                    int taken = Math.min(inserted, catalyst.collectedSouls);
                    catalyst.collectedSouls -= taken;
                    catalyst.setChanged();
                    available -= taken;
                    moved |= taken > 0;
                }
                continue;
            }

            SoulStorage source = level.getCapability(SoulStorage.CAPABILITY, sourcePos, sourceFace);
            if (source == null || source == this) continue;
            int remaining = Math.min(transferLimit, source.storedSouls());
            if (remaining <= 0) continue;
            for (int offset = 0; offset < count && remaining > 0; offset++) {
                var target = cachedTargets.get((start + offset) % count).getCapability();
                if (target == null || target == source || target == this) continue;
                int accepted = target instanceof SoulStorageTarget adapter
                        ? adapter.insertFromPipe(remaining)
                        : target.insertSouls(remaining);
                if (accepted <= 0) continue;
                int extracted = source.extractSouls(accepted);
                if (extracted != accepted) {
                    // Restore any partial extraction; stores only accept integral soul counts.
                    if (target instanceof SoulStorageTarget adapter) adapter.extractFromPipe(accepted - extracted);
                    else target.extractSouls(accepted - extracted);
                    continue;
                }
                remaining -= accepted;
                moved = true;
            }
        }

        if (moved && isBoostAvailable()) onBoostUsed();
        recordAttempt(level.getGameTime(), transferPeriod, moved);
    }

    private boolean isSoulSource(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ArcaneCatalystBlockEntity
                || level.getCapability(SoulStorage.CAPABILITY, pos, null) != null;
    }

    private boolean shouldAttempt(long gameTime, int interval) {
        if (retryInterval > 0) return gameTime >= nextAttemptTick;
        return Math.floorMod(gameTime, interval) == Math.floorMod(worldPosition.hashCode(), interval);
    }

    private void recordAttempt(long gameTime, int interval, boolean transferred) {
        if (transferred) {
            retryInterval = 0;
            idleSinceTick = gameTime;
            return;
        }
        if (idleSinceTick < 0) idleSinceTick = gameTime;
        if (gameTime - idleSinceTick < 100) return;
        retryInterval = Math.clamp(2L * Math.max(interval, retryInterval), interval, Math.max(interval, 200));
        nextAttemptTick = gameTime + retryInterval;
    }

    private void refreshTargets(ServerLevel level, java.util.Set<GenericPipeInterfaceEntity.PipeNetworkTarget> targets) {
        if (targets == cachedNetworkTargets) return;
        var caches = new ArrayList<BlockCapabilityCache<SoulStorage, Direction>>();
        for (var target : targets) {
            var pipePos = target.getPipePos();
            var pipeState = level.getBlockState(pipePos);
            if (pipeState.getBlock() instanceof SoulPipeConnectionBlock connection && connection.isSideExtracting(pipeState, target.getPipeFacing()))
                continue;
            caches.add(BlockCapabilityCache.create(SoulStorage.CAPABILITY, level, target.machinePos(), target.insertedFrom()));
        }
        cachedTargets = List.copyOf(caches);
        cachedNetworkTargets = targets;
        nextTargetIndex = cachedTargets.isEmpty() ? 0 : Math.floorMod(worldPosition.hashCode(), cachedTargets.size());
    }

    @Override
    public void invalidateTargetCache() {
        super.invalidateTargetCache();
        cachedTargets = List.of();
    }

    @Override
    public void setChanged() {
        if (level != null) level.blockEntityChanged(worldPosition);
    }
}
