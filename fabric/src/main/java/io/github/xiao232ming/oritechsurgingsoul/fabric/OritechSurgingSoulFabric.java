package io.github.xiao232ming.oritechsurgingsoul.fabric;

import io.github.xiao232ming.oritechsurgingsoul.OritechSurgingSoul;
import net.fabricmc.api.ModInitializer;

public final class OritechSurgingSoulFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        OritechSurgingSoul.init();
    }
}
