package io.github.xiao232ming.oritechsurgingsoul.block.entity;

import io.github.xiao232ming.oritechsurgingsoul.OritechSurgingSoul;
import io.github.xiao232ming.oritechsurgingsoul.SoulConfig;
import io.github.xiao232ming.oritechsurgingsoul.recipe.SoulProcessorRecipe;
import io.github.xiao232ming.oritechsurgingsoul.soul.SoulStorage;
import io.github.xiao232ming.oritechsurgingsoul.menu.SoulProcessorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.StacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;
import rearth.oritech.api.networking.NetworkedBlockEntity;
import rearth.oritech.api.networking.SyncField;
import rearth.oritech.api.networking.SyncType;
import rearth.oritech.api.transfer.energy.DynamicEnergyStorage;
import rearth.oritech.api.transfer.energy.EnergyProvider;
import rearth.oritech.api.transfer.item.ItemProvider;
import rearth.oritech.api.transfer.item.InOutInventoryStorage;
import rearth.oritech.util.ContainerSlotAssignment;
import rearth.oritech.util.ComparatorOutputProvider;
import rearth.oritech.util.InventoryInputMode;
import rearth.oritech.util.ScreenProvider;

import java.util.List;
import java.util.Optional;

public final class SoulProcessorBlockEntity extends NetworkedBlockEntity
        implements ItemProvider, EnergyProvider, SoulStorage, ScreenProvider, ComparatorOutputProvider, MenuProvider {

    private static final int INPUT_SLOT = 0;
    private static final int OUTPUT_SLOT = 1;
    private static final long ENERGY_CAPACITY = 1_000_000L;
    private static final long ENERGY_INSERT_RATE = 10_000L;

    public final InOutInventoryStorage inventory = new InOutInventoryStorage(2, this::setChanged, new ContainerSlotAssignment(INPUT_SLOT, 1, OUTPUT_SLOT, 1));
    public final DynamicEnergyStorage energyStorage = new DynamicEnergyStorage(
            ENERGY_CAPACITY, ENERGY_INSERT_RATE, 0, 0, this::setChanged, true);
    @SyncField({SyncType.GUI_TICK, SyncType.GUI_OPEN})
    private int storedSoulAmount;
    @SyncField({SyncType.GUI_TICK, SyncType.GUI_OPEN})
    private int soulCapacity = 1000;
    @SyncField({SyncType.GUI_TICK, SyncType.GUI_OPEN})
    private int craftProgress;
    @SyncField({SyncType.GUI_TICK, SyncType.GUI_OPEN})
    private int craftDuration;
    private Optional<RecipeHolder<SoulProcessorRecipe>> activeRecipe = Optional.empty();

    public SoulProcessorBlockEntity(BlockPos pos, BlockState state) {
        super(OritechSurgingSoul.SOUL_PROCESSOR_ENTITY.value(), pos, state);
        soulCapacity = SoulConfig.processorSoulCapacity();
    }

    @Override
    public void serverTick(ServerLevel serverLevel, BlockPos pos, BlockState state, NetworkedBlockEntity blockEntity) {
        boolean wasLit = state.getValue(BlockStateProperties.LIT);
        soulCapacity = SoulConfig.processorSoulCapacity();
        if (storedSoulAmount > soulCapacity) storedSoulAmount = soulCapacity;
        SoulProcessorRecipe previousRecipe = activeRecipe.map(RecipeHolder::value).orElse(null);

        activeRecipe = findRecipe(serverLevel);
        SoulProcessorRecipe nextRecipe = activeRecipe.map(RecipeHolder::value).orElse(null);
        if (previousRecipe != nextRecipe) {
            if (previousRecipe == null || nextRecipe == null || !previousRecipe.equals(nextRecipe)) craftProgress = 0;
            setChanged();
        }
        boolean canWork = activeRecipe.isPresent() && hasOutputRoom(activeRecipe.get().value())
                && storedSoulAmount >= activeRecipe.get().value().soulCost()
                && energyStorage.getAmountAsLong() >= activeRecipe.get().value().energyCost();

        if (!canWork) {
            if (craftProgress != 0) {
                craftProgress = 0;
                craftDuration = activeRecipe.map(holder -> holder.value().duration()).orElse(0);
                setChanged();
            }
            if (wasLit) level.setBlock(pos, state.setValue(BlockStateProperties.LIT, false), net.minecraft.world.level.block.Block.UPDATE_ALL);
            return;
        }

        SoulProcessorRecipe recipe = activeRecipe.orElseThrow().value();
        craftDuration = recipe.duration();
        try (var tx = Transaction.openRoot()) {
            long energyBefore = recipe.energyCost() * (long) craftProgress / craftDuration;
            long energyAfter = recipe.energyCost() * (long) (craftProgress + 1) / craftDuration;
            long energyForTick = energyAfter - energyBefore;
            long energyTaken = energyStorage.internalExtract(energyForTick, tx);
            if (energyTaken != energyForTick) return;
            craftProgress++;
            if (craftProgress >= craftDuration) {
                if (!craftOne(recipe, tx)) {
                    craftProgress = Math.max(0, craftDuration - 1);
                    return;
                }
                craftProgress = 0;
                setChanged();
            }
            tx.commit();
        }
        if (!wasLit) level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), net.minecraft.world.level.block.Block.UPDATE_ALL);
        setChanged();
    }

    private Optional<RecipeHolder<SoulProcessorRecipe>> findRecipe(ServerLevel serverLevel) {
        ItemStack input = inventory.getItem(INPUT_SLOT);
        if (input.isEmpty()) return Optional.empty();
        return serverLevel.recipeAccess().getRecipeFor(SoulProcessorRecipe.TYPE, new SoulProcessorRecipe.Input(input), level);
    }

    private boolean hasOutputRoom(SoulProcessorRecipe recipe) {
        ItemStack result = recipe.result().create();
        ItemStack output = inventory.getItem(OUTPUT_SLOT);
        return output.isEmpty() || (ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize());
    }

    private boolean craftOne(SoulProcessorRecipe recipe, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
        ItemStack result = recipe.result().create();
        ItemStack output = inventory.getItem(OUTPUT_SLOT);
        if (!output.isEmpty() && !ItemStack.isSameItemSameComponents(output, result)) return false;
        if (storedSoulAmount < recipe.soulCost() || !hasOutputRoom(recipe)) return false;

        ItemStack input = inventory.getItem(INPUT_SLOT);
        if (!recipe.ingredient().test(input)) return false;

        int inserted = inventory.getOutputContainer().insert(OUTPUT_SLOT, ItemResource.of(result), result.getCount(), transaction);
        if (inserted != result.getCount()) return false;
        int extracted = inventory.getInputContainer().extract(INPUT_SLOT, ItemResource.of(input), 1, transaction);
        if (extracted != 1) return false;
        storedSoulAmount -= recipe.soulCost();
        return true;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        inventory.serialize(output);
        energyStorage.serialize(output);
        output.putInt("souls", storedSoulAmount);
        output.putInt("craftProgress", craftProgress);
        output.putInt("craftDuration", craftDuration);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        inventory.deserialize(input);
        energyStorage.deserialize(input);
        storedSoulAmount = Math.max(0, input.getIntOr("souls", 0));
        craftProgress = Math.max(0, input.getIntOr("craftProgress", 0));
        craftDuration = Math.max(0, input.getIntOr("craftDuration", 0));
        activeRecipe = Optional.empty();
    }

    @Override
    public SoulStorage getSoulStorage(@Nullable Direction side) { return this; }

    @Override
    public int storedSouls() { return storedSoulAmount; }

    @Override
    public int maxSouls() { return soulCapacity; }

    @Override
    public int insertSouls(int amount) {
        if (amount <= 0) return 0;
        int accepted = Math.min(amount, Math.max(0, soulCapacity - storedSoulAmount));
        if (accepted > 0) {
            storedSoulAmount += accepted;
            setChanged();
            sendUpdate(SyncType.GUI_TICK);
        }
        return accepted;
    }

    @Override
    public int extractSouls(int amount) {
        if (amount <= 0) return 0;
        int extracted = Math.min(amount, storedSoulAmount);
        if (extracted > 0) {
            storedSoulAmount -= extracted;
            setChanged();
            sendUpdate(SyncType.GUI_TICK);
        }
        return extracted;
    }

    @Override
    public net.neoforged.neoforge.transfer.energy.EnergyHandler getEnergyLookup(@Nullable Direction direction) { return energyStorage; }

    @Override
    public net.neoforged.neoforge.transfer.ResourceHandler<ItemResource> getItemLookup(@Nullable Direction direction) { return inventory.getExternalAccess(); }

    @Override
    public List<GuiSlot> getGuiSlots() { return List.of(new GuiSlot(INPUT_SLOT, 64, 35), new GuiSlot(OUTPUT_SLOT, 112, 35, true)); }

    @Override
    public float getDisplayedEnergyUsage() {
        return activeRecipe.map(recipe -> (float) recipe.value().energyCost()).orElse(0f);
    }

    @Override
    public float getProgress() { return craftDuration <= 0 ? 0 : Math.clamp(craftProgress / (float) craftDuration, 0f, 1f); }

    @Override
    public InventoryInputMode getInventoryInputMode() { return InventoryInputMode.FILL_LEFT_TO_RIGHT; }

    @Override
    public StacksResourceHandler<ItemStack, ItemResource> getDisplayedInventory() { return inventory; }

    @Override
    public MenuType<?> getScreenHandlerType() { return OritechSurgingSoul.SOUL_PROCESSOR_MENU.value(); }

    @Override
    public BarConfiguration getEnergyConfiguration() { return new BarConfiguration(8, 7, 18, 71); }

    public BarConfiguration getSoulConfiguration() { return new BarConfiguration(29, 7, 18, 71); }

    @Override
    public boolean showEnergyTransfer() { return false; }

    @Override
    public boolean showEnergyUsage() { return false; }

    @Override
    public int getComparatorOutput() {
        return Math.max(0, Math.min(15, storedSoulAmount * 15 / Math.max(1, soulCapacity)));
    }

    @Override
    public Component getDisplayName() { return Component.translatable("block.oritechsurgingsoul.soul_processor"); }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        sendUpdate(SyncType.GUI_OPEN);
        return new SoulProcessorMenu(containerId, inventory, this);
    }
}
