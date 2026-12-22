package io.github.xiao232ming.oritechsurgingsoul.client;

import io.github.xiao232ming.oritechsurgingsoul.menu.SoulVesselMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class SoulVesselScreen extends AbstractContainerScreen<SoulVesselMenu> {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath("oritech", "textures/gui/modular/gui_base.png");
    private static final Identifier SOUL_COMPONENTS = Identifier.fromNamespaceAndPath("oritech", "textures/gui/modular/machine_gui_components_souls.png");

    public SoulVesselScreen(SoulVesselMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 100);
        inventoryLabelY = 1000;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
        int capacity = Math.max(1, menu.maxSouls());
        int soulY = topPos + 24 + 72 - (int) ((long) menu.storedSouls() * 72 / capacity);
        if (soulY < topPos + 24) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, SOUL_COMPONENTS, leftPos + 9, topPos + 24, 0, 0, 14, 72, 256, 256);
            int fillHeight = Math.max(0, topPos + 96 - soulY);
            if (fillHeight > 0)
                graphics.blit(RenderPipelines.GUI_TEXTURED, SOUL_COMPONENTS, leftPos + 10, soulY, 14, 72 - fillHeight, 12, fillHeight, 256, 256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, 8, 6, 0xFFFFFFFF, false);
        graphics.text(font, Component.translatable("screen.oritechsurgingsoul.soul_vessel.amount", menu.storedSouls(), menu.maxSouls()), 35, 34, 0xFF1B1B1B, false);
    }
}
