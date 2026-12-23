package io.github.xiao232ming.oritechsurgingsoul.soul;

import io.github.xiao232ming.oritechsurgingsoul.OritechSurgingSoul;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.jetbrains.annotations.Nullable;

/** Integer soul storage shared by the vessel and Soul Pipe network. */
public interface SoulStorage {
    BlockCapability<SoulStorage, @Nullable Direction> CAPABILITY =
            BlockCapability.createSided(Identifier.fromNamespaceAndPath(OritechSurgingSoul.MOD_ID, "soul_storage"), SoulStorage.class);

    int storedSouls();

    default SoulStorage getSoulStorage(@Nullable Direction side) {
        return this;
    }

    int maxSouls();

    /** Inserts at most amount souls and returns how many were accepted. */
    int insertSouls(int amount);

    /** Extracts at most amount souls and returns how many were removed. */
    int extractSouls(int amount);
}
