package io.github.xiao232ming.oritechsurgingsoul.client;

import io.github.xiao232ming.oritechsurgingsoul.menu.SoulProcessorMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import rearth.oritech.client.ui.OritechWidgetScreen;
import rearth.oritech.api.screen.data.DisplayDataSource;
import rearth.oritech.client.ui.OritechMachineScreen;
import net.minecraft.world.entity.player.Inventory;
import java.util.ArrayList;
import java.util.List;

/** Furnace-layout Oritech machine GUI with energy and soul gauges on the left. */
public final class SoulProcessorScreen extends OritechMachineScreen<SoulProcessorMenu> {
    public SoulProcessorScreen(SoulProcessorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void buildComponents() {
        super.buildComponents();
    }

    @Override
    public net.minecraft.world.level.block.state.BlockState getTitleState() {
        return menu.machineBlock;
    }
}
