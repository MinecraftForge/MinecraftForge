/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.debug.client;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.gametest.GameTest;
import net.minecraftforge.gametest.GameTestNamespace;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.test.BaseTestMod;

@GameTestNamespace("forge")
@Mod(ClientRegistryTest.MODID)
public class ClientRegistryTest extends BaseTestMod {
    public static final String MODID = "client_registry";

    private static final DeferredRegister<DebugScreenEntry> RENDERERS = DeferredRegister.create(ClientRegistries.DEBUG_SCREEN_ENTRY, MODID);
    public static final RegistryObject<DebugScreenEntry> TEST_RENDERER = RENDERERS.register("test", () -> new TestDebugScreenEntry());

    public ClientRegistryTest(FMLJavaModLoadingContext context) {
        super(context, false, true);
    }

    @GameTest
    public static void deferred_registered(GameTestHelper helper) {
        helper.assertTrue(TEST_RENDERER.get() != null, "Test RegistryObject did not load");
        var fromReg = BuiltInClientRegistries.DEBUG_SCREEN_ENTRY.getValue(TEST_RENDERER.getId());
        helper.assertValueEqual(fromReg, TEST_RENDERER.get(), "registry");
        helper.succeed();
    }

    private static final class TestDebugScreenEntry implements DebugScreenEntry {
        @Override
        public void display(DebugScreenDisplayer displayer, @Nullable Level serverOrClientLevel, @Nullable LevelChunk clientChunk, @Nullable LevelChunk serverChunk) {
            displayer.addPriorityLine(TEST_RENDERER.getKey().toString());
        }

        @Override
        public boolean isAllowed(final boolean reducedDebugInfo) {
            return true;
        }
    }
}
