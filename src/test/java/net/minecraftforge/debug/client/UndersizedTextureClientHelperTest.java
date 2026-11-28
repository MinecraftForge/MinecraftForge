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
    public UndersizedTextureClientHelperTest(FMLJavaModLoadingContext context) {
        super(context, false, false);
    }

    @GameTest
    public static void check_resource_size(GameTestHelper helper) {
        Minecraft mc = Minecraft.getInstance();
        var sprite = mc.getAtlasManager()
                .getAtlasOrThrow(AtlasIds.BLOCKS)// Deprecated, wrong?
                .getSprite(Identifier.fromNamespaceAndPath(UndersizedTextureTest.MODID, "test_undersized_resource"));
        int mips = mc.options.mipmapLevels().get();
        boolean inspect = Integer.lowestOneBit(sprite.getX()) >= mips && Integer.lowestOneBit(sprite.getY()) >= mips;
        helper.assertTrue(inspect, "At least one dimension of the modified sprite was incorrect ");
        helper.succeed();
    }
}
