/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.debug.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.data.AtlasIds;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.gametest.GameTest;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.test.BaseTestMod;

@GameTestNamespace("forge")
@Mod(UndersizedTextureClientHelperTest.MODID)
public class UndersizedTextureClientHelperTest extends BaseTestMod {
    public static final String MODID = "undersized_texture_client_helper_test";
    public static final Identifier id = Identifier.fromNamespaceAndPath(UndersizedTextureTest.MODID, "test_undersized_resource");

    public UndersizedTextureClientHelperTest(FMLJavaModLoadingContext context) {
        super(context, false, false);
    }

    @GameTest
    public static void check_resource_size(GameTestHelper helper) {
        Minecraft mc = Minecraft.getInstance();
        var sprite = mc.getAtlasManager()
                .getAtlasOrThrow(AtlasIds.BLOCKS)
                .getSprite(id.withPrefix("block/"));
        int mips = mc.options.mipmapLevels().get();
        helper.assertTrue(sprite.contents().name().equals(id.withPrefix("block/")), "Received wrong target sprite when trying to test upscaled resource.");
        helper.assertTrue(sprite.contents().height() == sprite.contents().width(), "Dimensions of modified output sprite were not identical. They should be");
        boolean inspect = sprite.contents().width() == Math.powExact(2, mips);
        helper.assertTrue(inspect, "Resized texture should be exactly large enough for mipmaps. It was not.");
        helper.succeed();
    }
}
