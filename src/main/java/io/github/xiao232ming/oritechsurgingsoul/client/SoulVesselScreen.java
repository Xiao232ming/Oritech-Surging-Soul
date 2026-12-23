package io.github.xiao232ming.oritechsurgingsoul.client;

import io.github.xiao232ming.oritechsurgingsoul.menu.SoulVesselMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class SoulVesselScreen extends AbstractContainerScreen<SoulVesselMenu> {
    private static final Identifier SOUL_COMPONENTS = Identifier.fromNamespaceAndPath("oritech", "textures/gui/modular/machine_gui_components_souls.png");
    // Arcane Catalyst's ScreenProvider.BarConfiguration is (8, 7, 18, 71).
    private static final int SOUL_BAR_WIDTH = 18;
    private static final int SOUL_BAR_HEIGHT = 71;

    public SoulVesselScreen(SoulVesselMenu menu, Inventory inventory, Component title) {
        // Keep only the gauge area; the actual sprite region/fill behavior matches SoulDisplayWidget.
        super(menu, inventory, title, SOUL_BAR_WIDTH, SOUL_BAR_HEIGHT);
        inventoryLabelY = 1000;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int capacity = Math.max(1, menu.maxSouls());
        float fillRatio = Math.clamp(menu.storedSouls() / (float) capacity, 0f, 1f);
        int filledHeight = (int) (SOUL_BAR_HEIGHT * fillRatio);

        // This is the same sprite region and vertical fill calculation as Oritech's SoulDisplayWidget.
        graphics.blit(RenderPipelines.GUI_TEXTURED, SOUL_COMPONENTS, leftPos, topPos,
                24, 0, SOUL_BAR_WIDTH, SOUL_BAR_HEIGHT, 24, 96, 98, 96);
        if (filledHeight > 0) {
            int drawY = topPos + SOUL_BAR_HEIGHT - filledHeight;
            int sourceY = SOUL_BAR_HEIGHT - (int) (SOUL_BAR_HEIGHT * fillRatio);
            int sourceHeight = SOUL_BAR_HEIGHT - sourceY;
            int sourceX = 98 - (SOUL_BAR_WIDTH * 3) / 2;
            graphics.blit(RenderPipelines.GUI_TEXTURED, SOUL_COMPONENTS, leftPos, drawY,
                    sourceX, sourceY, SOUL_BAR_WIDTH, filledHeight, SOUL_BAR_WIDTH, sourceHeight, 98, 96);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        // Intentionally empty: the vessel screen contains only the soul-capacity gauge.
    }
}
