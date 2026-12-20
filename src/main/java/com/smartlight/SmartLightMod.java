package com.smartlight;

import com.smartlight.block.LampBlock;
import com.smartlight.block.SwitchBlock;
import com.smartlight.block.entity.SwitchBlockEntity;
import com.smartlight.item.LinkerItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;

public class SmartLightMod implements ModInitializer {
    public static final String MOD_ID = "smartlight";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Block SMART_LAMP = registerBlock(
            "smart_lamp",
            LampBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(0.6F)
                    .sound(SoundType.GLASS)
                    .lightLevel(LampBlock::getLuminance)
    );

    public static final Block SMART_SWITCH = registerBlock(
            "smart_switch",
            SwitchBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(0.8F)
                    .sound(SoundType.STONE)
    );

    public static final BlockEntityType<SwitchBlockEntity> SWITCH_BLOCK_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            id("switch_block_entity"),
            FabricBlockEntityTypeBuilder.create(SwitchBlockEntity::new, SMART_SWITCH).build()
    );

    public static final Item SMART_LINKER = registerItem(
            "smart_linker",
            LinkerItem::new,
            new Item.Properties().stacksTo(1)
    );

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static Block registerBlock(
            String name,
            Function<BlockBehaviour.Properties, Block> factory,
            BlockBehaviour.Properties properties
    ) {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id(name));
        Block block = factory.apply(properties.setId(blockKey));
        Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(name));
        BlockItem blockItem = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
        return block;
    }

    private static Item registerItem(
            String name,
            Function<Item.Properties, Item> factory,
            Item.Properties properties
    ) {
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(name));
        Item item = factory.apply(properties.setId(itemKey));
        return Registry.register(BuiltInRegistries.ITEM, itemKey, item);
    }

    @Override
    public void onInitialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(output -> {
            output.accept(SMART_LAMP);
            output.accept(SMART_SWITCH);
            output.accept(SMART_LINKER);
        });
        LOGGER.info("SmartLight initialized for Minecraft 26.2!");
    }
}
