/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.client.soundevents.test;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.client.event.sound.PlaySoundSourceEvent;
import net.minecraftforge.client.event.sound.PlayStreamingSourceEvent;
import net.minecraftforge.client.event.sound.SoundEngineLoadEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.gametest.ForgeGameTestHooks;
import net.minecraftforge.gametest.GameTest;
import net.minecraftforge.gametest.GameTestPrefix;
import net.minecraftforge.registries.RegisterEvent;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@GameTestPrefix("client_sound_events")
@Mod(ClientSoundEventsTest.MODID)
public final class ClientSoundEventsTest {
    public static final String MODID = "forge_client_sound_events_tests";

    private static final AtomicInteger INIT_LOAD_COUNT = new AtomicInteger();
    private static final AtomicReference<SoundEngine> LAST_LOADED_ENGINE = new AtomicReference<>();

    public ClientSoundEventsTest(FMLJavaModLoadingContext context) {
        SoundEngineLoadEvent.BUS.addListener(event -> {
            INIT_LOAD_COUNT.incrementAndGet();
            LAST_LOADED_ENGINE.set(event.getEngine());
        });

        var tests = ForgeGameTestHooks.gatherTests(getClass(), this);
        RegisterEvent.getBus(context.getModBusGroup()).addListener(event -> {
            if (event.getRegistryKey() != Registries.TEST_FUNCTION)
                return;

            for (var entry : tests.entrySet())
                event.register(Registries.TEST_FUNCTION, entry.getKey(), entry.getValue()::consumer);
        });
    }

    @GameTest
    public static void sound_engine_load_fires_on_init_and_reload(GameTestHelper helper) {
        helper.assertTrue(INIT_LOAD_COUNT.get() >= 1, "Expected SoundEngineLoadEvent during client init");
        helper.assertTrue(LAST_LOADED_ENGINE.get() != null, "Expected non-null SoundEngine from init load event");

        var reloadedEngine = new AtomicReference<SoundEngine>();
        helper.addRecordListener(SoundEngineLoadEvent.BUS, event -> reloadedEngine.set(event.getEngine()));
        Minecraft.getInstance().execute(() -> Minecraft.getInstance().getSoundManager().reload());

        helper.succeedWhen(() -> helper.assertTrue(reloadedEngine.get() != null, "Expected SoundEngineLoadEvent on reload"));
    }

    @GameTest
    public static void play_sound_event_fires(GameTestHelper helper) {
        var sound = SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK);
        var playEvent = new AtomicReference<PlaySoundEvent>();
        var sourceEvent = new AtomicReference<PlaySoundSourceEvent>();

        helper.addMutableListener(PlaySoundEvent.BUS, event -> {
            if (event.getOriginalSound() == sound)
                playEvent.set(event);
        });
        helper.addEventListener(PlaySoundSourceEvent.BUS, event -> {
            if (event.getSound() == sound)
                sourceEvent.set(event);
        });

        Minecraft.getInstance().execute(() -> Minecraft.getInstance().getSoundManager().play(sound));

        helper.succeedWhen(() -> {
            var play = playEvent.get();
            var src = sourceEvent.get();
            helper.assertTrue(play != null && src != null, "Expected both PlaySoundEvent and PlaySoundSourceEvent to fire");
            helper.assertTrue(play.getEngine() != null && src.getEngine() == play.getEngine(), "Expected matching non-null SoundEngine");
            helper.assertTrue(play.getSound() == sound && src.getChannel() != null, "Expected sound and non-null channel");
            helper.assertTrue("ui.button.click".equals(play.getName()) && "ui.button.click".equals(src.getName()), "Expected sound name 'ui.button.click'");
        });
    }

    @GameTest
    public static void play_sound_event_cancel(GameTestHelper helper) {
        var sound = SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK);
        var result = new AtomicReference<SoundEngine.PlayResult>();
        var sourceFired = new AtomicBoolean();

        helper.addMutableListener(PlaySoundEvent.BUS, event -> {
            if (event.getOriginalSound() == sound)
                event.setSound(null);
        });
        helper.addEventListener(PlaySoundSourceEvent.BUS, event -> {
            if (event.getSound() == sound)
                sourceFired.set(true);
        });

        Minecraft.getInstance().execute(() -> result.set(Minecraft.getInstance().getSoundManager().play(sound)));

        helper.runAfterDelay(5, () -> {
            helper.assertTrue(result.get() == SoundEngine.PlayResult.NOT_STARTED, "Expected NOT_STARTED when cancelled, got " + result.get());
            helper.assertFalse(sourceFired.get(), "Expected PlaySoundSourceEvent not to fire for cancelled sound");
            helper.succeed();
        });
    }

    @GameTest
    public static void play_sound_event_replace(GameTestHelper helper) {
        var original = SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK);
        var replacement = SimpleSoundInstance.forPreview(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.UI, 0.25F);
        var originalSourceFired = new AtomicBoolean();
        var replacementSource = new AtomicReference<PlaySoundSourceEvent>();

        helper.addMutableListener(PlaySoundEvent.BUS, event -> {
            if (event.getOriginalSound() == original)
                event.setSound(replacement);
        });
        helper.addEventListener(PlaySoundSourceEvent.BUS, event -> {
            if (event.getSound() == original)
                originalSourceFired.set(true);
            else if (event.getSound() == replacement)
                replacementSource.set(event);
        });

        Minecraft.getInstance().execute(() -> Minecraft.getInstance().getSoundManager().play(original));

        helper.succeedWhen(() -> {
            helper.assertFalse(originalSourceFired.get(), "Expected original sound not to play after replacement");
            var src = replacementSource.get();
            helper.assertTrue(src != null && src.getSound() == replacement, "Expected PlaySoundSourceEvent for replacement sound");
            helper.assertTrue("entity.experience_orb.pickup".equals(src.getName()), "Expected replacement sound name, got " + src.getName());
        });
    }

    @GameTest
    public static void play_streaming_source_event_fires(GameTestHelper helper) {
        var music = SimpleSoundInstance.forMusic(SoundEvents.MUSIC_MENU.value());
        var streamEvent = new AtomicReference<PlayStreamingSourceEvent>();

        helper.addEventListener(PlayStreamingSourceEvent.BUS, event -> {
            if (event.getSound() == music)
                streamEvent.set(event);
        });

        Minecraft.getInstance().execute(() -> Minecraft.getInstance().getSoundManager().play(music));

        helper.succeedWhen(() -> {
            var event = streamEvent.get();
            helper.assertTrue(event != null && event.getEngine() != null && event.getChannel() != null, "Expected PlayStreamingSourceEvent with non-null engine and channel");
            helper.assertTrue("music.menu".equals(event.getName()), "Expected streaming sound name 'music.menu', got " + event.getName());
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().getSoundManager().stop(music));
        });
    }
}
