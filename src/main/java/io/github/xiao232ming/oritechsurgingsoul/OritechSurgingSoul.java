package io.github.xiao232ming.oritechsurgingsoul;

import net.neoforged.fml.common.Mod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.DeferredRegister;
import io.github.xiao232ming.oritechsurgingsoul.block.SoulPipeBlock;
import io.github.xiao232ming.oritechsurgingsoul.block.SoulPipeConnectionBlock;
import io.github.xiao232ming.oritechsurgingsoul.block.SoulVesselBlock;
import io.github.xiao232ming.oritechsurgingsoul.block.LargeSoulVesselBlock;
import io.github.xiao232ming.oritechsurgingsoul.block.entity.LargeSoulVesselBlockEntity;
import io.github.xiao232ming.oritechsurgingsoul.block.entity.SoulPipeInterfaceBlockEntity;
import io.github.xiao232ming.oritechsurgingsoul.block.entity.SoulVesselBlockEntity;
import io.github.xiao232ming.oritechsurgingsoul.menu.SoulVesselMenu;
import io.github.xiao232ming.oritechsurgingsoul.block.SoulProcessorBlock;
import io.github.xiao232ming.oritechsurgingsoul.block.entity.SoulProcessorBlockEntity;
import io.github.xiao232ming.oritechsurgingsoul.menu.SoulProcessorMenu;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import io.github.xiao232ming.oritechsurgingsoul.soul.SoulStorage;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import io.github.xiao232ming.oritechsurgingsoul.recipe.SoulProcessorRecipe;

/** Mod entry point and deferred registries. */
@Mod(OritechSurgingSoul.MOD_ID)
public final class OritechSurgingSoul {
    public static final String MOD_ID = "oritechsurgingsoul";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items BLOCK_ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    public static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    public static final DeferredRegister<net.minecraft.world.item.crafting.RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, MOD_ID);
    public static final DeferredRegister<net.minecraft.world.item.crafting.RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MOD_ID);
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<SoulProcessorRecipe>> SOUL_PROCESSOR_RECIPE_TYPE = RECIPE_TYPES.register("soul_processor", () -> SoulProcessorRecipe.TYPE);
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, net.minecraft.world.item.crafting.RecipeSerializer<SoulProcessorRecipe>> SOUL_PROCESSOR_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("soul_processor", () -> SoulProcessorRecipe.SERIALIZER);

    public static final net.neoforged.neoforge.registries.DeferredBlock<SoulVesselBlock> SOUL_VESSEL = BLOCKS.registerBlock("soul_vessel", SoulVesselBlock::new, () -> net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0f));
    public static final net.neoforged.neoforge.registries.DeferredBlock<LargeSoulVesselBlock> LARGE_SOUL_VESSEL = BLOCKS.registerBlock("large_soul_vessel", LargeSoulVesselBlock::new, () -> net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.0f));
    public static final net.neoforged.neoforge.registries.DeferredBlock<SoulPipeBlock> SOUL_PIPE = BLOCKS.registerBlock("soul_pipe", SoulPipeBlock::new, () -> net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).strength(1.0f, 2.0f));
    public static final net.neoforged.neoforge.registries.DeferredBlock<SoulPipeConnectionBlock> SOUL_PIPE_CONNECTION = BLOCKS.registerBlock("soul_pipe_connection", SoulPipeConnectionBlock::new, () -> net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS).strength(1.0f, 2.0f));
    public static final net.neoforged.neoforge.registries.DeferredBlock<SoulProcessorBlock> SOUL_PROCESSOR = BLOCKS.registerBlock("soul_processor", SoulProcessorBlock::new, () -> net.minecraft.world.level.block.state.BlockBehaviour.Properties.ofFullCopy(Blocks.FURNACE).strength(3.5f));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> SOUL_VESSEL_ITEM = BLOCK_ITEMS.registerItem("soul_vessel", props -> new BlockItem(SOUL_VESSEL.value(), props));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> LARGE_SOUL_VESSEL_ITEM = BLOCK_ITEMS.registerItem("large_soul_vessel", props -> new BlockItem(LARGE_SOUL_VESSEL.value(), props));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> SOUL_PIPE_ITEM = BLOCK_ITEMS.registerItem("soul_pipe", props -> new BlockItem(SOUL_PIPE.value(), props));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> SOUL_PROCESSOR_ITEM = BLOCK_ITEMS.registerItem("soul_processor", props -> new BlockItem(SOUL_PROCESSOR.value(), props));

    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<SoulVesselBlockEntity>> SOUL_VESSEL_ENTITY = BLOCK_ENTITIES.register("soul_vessel", () -> new net.minecraft.world.level.block.entity.BlockEntityType<>(SoulVesselBlockEntity::new, SOUL_VESSEL.value()));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<LargeSoulVesselBlockEntity>> LARGE_SOUL_VESSEL_ENTITY = BLOCK_ENTITIES.register("large_soul_vessel", () -> new net.minecraft.world.level.block.entity.BlockEntityType<>(LargeSoulVesselBlockEntity::new, LARGE_SOUL_VESSEL.value()));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<SoulPipeInterfaceBlockEntity>> SOUL_PIPE_ENTITY = BLOCK_ENTITIES.register("soul_pipe", () -> new net.minecraft.world.level.block.entity.BlockEntityType<>(SoulPipeInterfaceBlockEntity::new, SOUL_PIPE_CONNECTION.value()));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.block.entity.BlockEntityType<?>, net.minecraft.world.level.block.entity.BlockEntityType<SoulProcessorBlockEntity>> SOUL_PROCESSOR_ENTITY = BLOCK_ENTITIES.register("soul_processor", () -> new net.minecraft.world.level.block.entity.BlockEntityType<>(SoulProcessorBlockEntity::new, SOUL_PROCESSOR.value()));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>, net.minecraft.world.inventory.MenuType<SoulVesselMenu>> SOUL_VESSEL_MENU = MENUS.register("soul_vessel", () -> IMenuTypeExtension.create(SoulVesselMenu::new));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.inventory.MenuType<?>, net.minecraft.world.inventory.MenuType<SoulProcessorMenu>> SOUL_PROCESSOR_MENU = MENUS.register("soul_processor", () -> IMenuTypeExtension.create(SoulProcessorMenu::new));

    public static final java.util.function.Supplier<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.oritechsurgingsoul.main"))
            .icon(() -> new ItemStack(SOUL_VESSEL))
            .displayItems((parameters, output) -> {
                output.accept(SOUL_VESSEL_ITEM.value());
                output.accept(LARGE_SOUL_VESSEL_ITEM.value());
                output.accept(SOUL_PIPE_ITEM.value());
                output.accept(SOUL_PROCESSOR_ITEM.value());
            }).build());

    public OritechSurgingSoul(IEventBus modBus, ModContainer container) {
        BLOCKS.register(modBus);
        BLOCK_ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        MENUS.register(modBus);
        TABS.register(modBus);
        RECIPE_TYPES.register(modBus);
        RECIPE_SERIALIZERS.register(modBus);
        modBus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(SoulStorage.CAPABILITY, SOUL_VESSEL_ENTITY.value(), (entity, side) -> entity);
            event.registerBlockEntity(SoulStorage.CAPABILITY, LARGE_SOUL_VESSEL_ENTITY.value(), (entity, side) -> entity);
            event.registerBlockEntity(SoulStorage.CAPABILITY, SOUL_PIPE_ENTITY.value(), (entity, side) -> entity);
            event.registerBlockEntity(SoulStorage.CAPABILITY, SOUL_PROCESSOR_ENTITY.value(), (entity, side) -> entity.getSoulStorage(side));
            // Machine cores forward the controller's soul storage so pipes can connect to any core.
            event.registerBlock(SoulStorage.CAPABILITY, (level, pos, state, blockEntity, side) -> {
                if (blockEntity instanceof rearth.oritech.block.entity.MachineCoreEntity core
                        && state.getValue(rearth.oritech.block.blocks.processing.MachineCoreBlock.USED)
                        && core.getCachedController() instanceof SoulStorage storage) {
                    return storage;
                }
                return null;
            },
                    rearth.oritech.init.BlockContent.MACHINE_CORE_1.get(),
                    rearth.oritech.init.BlockContent.MACHINE_CORE_2.get(),
                    rearth.oritech.init.BlockContent.MACHINE_CORE_3.get(),
                    rearth.oritech.init.BlockContent.MACHINE_CORE_4.get(),
                    rearth.oritech.init.BlockContent.MACHINE_CORE_5.get(),
                    rearth.oritech.init.BlockContent.MACHINE_CORE_6.get(),
                    rearth.oritech.init.BlockContent.MACHINE_CORE_7.get(),
                    rearth.oritech.init.BlockContent.COMPLEX_PLATING.get());
        });
        container.registerConfig(ModConfig.Type.COMMON, SoulConfig.SPEC);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent event) -> SoulPipeBlock.NETWORKS.clear());
    }
}
