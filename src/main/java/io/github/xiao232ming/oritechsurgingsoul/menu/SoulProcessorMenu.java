package io.github.xiao232ming.oritechsurgingsoul.menu;

import io.github.xiao232ming.oritechsurgingsoul.OritechSurgingSoul;
import io.github.xiao232ming.oritechsurgingsoul.block.entity.SoulProcessorBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import rearth.oritech.client.ui.OritechScreenHandler;
import rearth.oritech.api.screen.data.DisplayDataSource;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import rearth.oritech.util.ScreenProvider;
import net.minecraft.network.RegistryFriendlyByteBuf;

public final class SoulProcessorMenu extends OritechScreenHandler {
    public final SoulProcessorBlockEntity processor;

    public SoulProcessorMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        super(containerId, inventory, buffer);
        this.processor = (SoulProcessorBlockEntity) blockEntity;
    }

    public SoulProcessorMenu(int containerId, Inventory inventory, BlockEntity blockEntity) {
        super(containerId, inventory, blockEntity);
        this.processor = (SoulProcessorBlockEntity) blockEntity;
    }

    @Override
    public void addAdditionalDisplays() {
        if (!(blockEntity instanceof SoulProcessorBlockEntity vessel)) return;
        getDataDisplays().add(DisplayDataSource.CreateSoul(
                () -> (long) vessel.maxSouls(),
                () -> (long) vessel.storedSouls(),
                vessel.getSoulConfiguration()));
        getDataDisplays().add(DisplayDataSource.CreateProgress(screenData, vessel));
    }

    public long energyAmount() { return processor.energyStorage.getAmountAsLong(); }
    public long energyCapacity() { return processor.energyStorage.getCapacityAsLong(); }
    public int soulAmount() { return processor.storedSouls(); }
    public int soulCapacity() { return processor.maxSouls(); }
    public float progress() { return processor.getProgress(); }

    @Override
    public void addMachineSlot(int inventorySlot, int x, int y, boolean output) {
        addSlot(new ResourceHandlerSlot(processor.inventory, processor.inventory::set, inventorySlot, x, y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return !output && super.mayPlace(stack);
            }

            @Override
            public boolean mayPickup(Player player) {
                return output && super.mayPickup(player);
            }

            @Override
            public boolean isActive() {
                return true;
            }
        });
    }

}
