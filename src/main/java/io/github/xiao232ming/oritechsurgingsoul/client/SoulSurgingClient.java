package io.github.xiao232ming.oritechsurgingsoul.client;

import io.github.xiao232ming.oritechsurgingsoul.OritechSurgingSoul;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = OritechSurgingSoul.MOD_ID, value = Dist.CLIENT)
public final class SoulSurgingClient {
    private SoulSurgingClient() {
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(OritechSurgingSoul.SOUL_VESSEL_MENU.value(), SoulVesselScreen::new);
        event.register(OritechSurgingSoul.SOUL_PROCESSOR_MENU.value(), SoulProcessorScreen::new);
    }
}
