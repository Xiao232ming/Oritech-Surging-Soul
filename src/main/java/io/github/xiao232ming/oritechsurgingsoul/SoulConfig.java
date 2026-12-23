package io.github.xiao232ming.oritechsurgingsoul;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class SoulConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue VESSEL_CAPACITY = BUILDER
            .comment("Maximum number of souls stored in one Soul Vessel.")
            .defineInRange("soulVesselCapacity", 1000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue LARGE_VESSEL_CAPACITY = BUILDER
            .comment("Maximum number of souls stored in one 2x2x2 Large Soul Vessel.")
            .defineInRange("largeSoulVesselCapacity", 4000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue PROCESSOR_SOUL_CAPACITY = BUILDER
            .comment("Maximum number of souls buffered in the Soul Processor.")
            .defineInRange("soulProcessorCapacity", 1000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue PIPE_TRANSFER_RATE = BUILDER
            .comment("Maximum number of souls moved by one Soul Pipe interface per attempt.")
            .defineInRange("soulPipeTransferRate", 10, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue PIPE_TRANSFER_INTERVAL = BUILDER
            .comment("Ticks between Soul Pipe transfer attempts.")
            .defineInRange("soulPipeTransferInterval", 3, 1, 1200);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private SoulConfig() {
    }

    public static int vesselCapacity() {
        try {
            return Math.max(1, VESSEL_CAPACITY.get());
        } catch (IllegalStateException notLoadedYet) {
            return VESSEL_CAPACITY.getDefault();
        }
    }

    public static int pipeTransferRate() {
        try {
            return Math.max(1, PIPE_TRANSFER_RATE.get());
        } catch (IllegalStateException notLoadedYet) {
            return PIPE_TRANSFER_RATE.getDefault();
        }
    }

    public static int largeVesselCapacity() {
        try {
            return Math.max(1, LARGE_VESSEL_CAPACITY.get());
        } catch (IllegalStateException notLoadedYet) {
            return LARGE_VESSEL_CAPACITY.getDefault();
        }
    }

    public static int processorSoulCapacity() {
        try {
            return Math.max(1, PROCESSOR_SOUL_CAPACITY.get());
        } catch (IllegalStateException notLoadedYet) {
            return PROCESSOR_SOUL_CAPACITY.getDefault();
        }
    }

    public static int pipeTransferInterval() {
        try {
            return Math.max(1, PIPE_TRANSFER_INTERVAL.get());
        } catch (IllegalStateException notLoadedYet) {
            return PIPE_TRANSFER_INTERVAL.getDefault();
        }
    }
}
