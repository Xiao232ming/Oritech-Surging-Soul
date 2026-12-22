package io.github.xiao232ming.oritechsurgingsoul.menu;

import io.github.xiao232ming.oritechsurgingsoul.OritechSurgingSoul;
import io.github.xiao232ming.oritechsurgingsoul.block.entity.SoulVesselBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class SoulVesselMenu extends AbstractContainerMenu {
    private final SoulVesselBlockEntity vessel;
    private final boolean clientSide;
    private int syncedSouls;
    private int syncedCapacity;

    public SoulVesselMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, inventory, inventory.player.level().getBlockEntity(buffer.readBlockPos()), true);
    }

    public SoulVesselMenu(int containerId, Inventory inventory, BlockEntity blockEntity) {
        this(containerId, inventory, blockEntity, false);
    }

    private SoulVesselMenu(int containerId, Inventory inventory, BlockEntity blockEntity, boolean clientSide) {
        super(OritechSurgingSoul.SOUL_VESSEL_MENU.value(), containerId);
        this.vessel = (SoulVesselBlockEntity) blockEntity;
        this.clientSide = clientSide;
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return SoulVesselMenu.this.clientSide ? syncedSouls : SoulVesselMenu.this.vessel.storedSouls();
            }

            @Override
            public void set(int value) {
                syncedSouls = value;
            }
        });
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return SoulVesselMenu.this.clientSide ? syncedCapacity : SoulVesselMenu.this.vessel.maxSouls();
            }

            @Override
            public void set(int value) {
                syncedCapacity = value;
            }
        });
    }

    public int storedSouls() {
        return clientSide ? syncedSouls : vessel.storedSouls();
    }

    public int maxSouls() {
        return clientSide ? syncedCapacity : vessel.maxSouls();
    }

    @Override
    public net.minecraft.world.item.ItemStack quickMoveStack(Player player, int slot) {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return vessel != null && player.distanceToSqr(vessel.getBlockPos().getCenter()) <= 64.0;
    }
}
