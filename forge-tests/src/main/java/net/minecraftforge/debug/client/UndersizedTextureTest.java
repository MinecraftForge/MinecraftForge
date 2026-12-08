/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.debug.client;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.test.BaseTestMod;

import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@GameTestNamespace("forge")
@Mod(UndersizedTextureTest.MODID)
public class UndersizedTextureTest extends BaseTestMod {
    public static final String MODID = "undersized_texture_test";

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Block> EXAMPLE_BLOCK = BLOCKS.register("test_undersized_resource",
            () -> new Block(BlockBehaviour.Properties.of()
                    .setId(BLOCKS.key("test_undersized_resource"))
                    .mapColor(MapColor.STONE)
            )
    );
    public static final RegistryObject<Item> EXAMPLE_BLOCK_ITEM = ITEMS.register("test_undersized_resource",
            () -> new BlockItem(EXAMPLE_BLOCK.get(), new Item.Properties().setId(ITEMS.key("test_undersized_resource")))
    );

    public UndersizedTextureTest(FMLJavaModLoadingContext context) {
        super(context, false, false);
        var busgroup = context.getModBusGroup();

        BLOCKS.register(busgroup);
        ITEMS.register(busgroup);

        BuildCreativeModeTabContentsEvent.BUS.addListener(UndersizedTextureTest::addCreative);
        GatherDataEvent.getBus(busgroup).addListener(UndersizedTextureTest::datagen);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS)
            event.accept(EXAMPLE_BLOCK_ITEM);
    }

    public static void datagen(GatherDataEvent event) {
        var gen = event.getGenerator();
        var packOutput = gen.getPackOutput();
        gen.addProvider(event.includeClient(), new ModelGen(packOutput));
    }

    private static class ModelGen extends ModelProvider {
        public ModelGen(PackOutput output) {
            super(output);
        }

        @Override
        protected Stream<Block> getKnownBlocks() {
            return BLOCKS.getEntries().stream().map(RegistryObject::get);
        }

        @Override
        protected Stream<Item> getKnownItems() {
            return ITEMS.getEntries().stream().map(RegistryObject::get);
        }

        @Override
        protected BlockModelGenerators getBlockModelGenerators(BlockStateGeneratorCollector blocks, ItemInfoCollector items, SimpleModelCollector models) {
            return new BlockModelGenerators(blocks, items, models) {
                @Override
                public void run() {
                    createTrivialCube(EXAMPLE_BLOCK.get());

                }
            };
        }

        @Override
        protected ItemModelGenerators getItemModelGenerators(ItemInfoCollector items, SimpleModelCollector models) {
            return new ItemModelGenerators(items, models) {
                @Override
                public void run() {
                    items.accept(EXAMPLE_BLOCK_ITEM.get(), ItemModelUtils.plainModel(EXAMPLE_BLOCK_ITEM.getId()));
                }
            };
        }
    }
}
