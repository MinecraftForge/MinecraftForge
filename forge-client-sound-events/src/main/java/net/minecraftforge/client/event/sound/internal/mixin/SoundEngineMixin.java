/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.client.event.sound.internal.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.client.event.sound.PlaySoundSourceEvent;
import net.minecraftforge.client.event.sound.PlayStreamingSourceEvent;
import net.minecraftforge.client.event.sound.SoundEngineLoadEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

@Mixin(SoundEngine.class)
abstract class SoundEngineMixin {
    @Inject(method = {"<init>", "reload"}, at = @At("TAIL"))
    private void forgeClientSoundEvents$onLoad(CallbackInfo ci) {
        SoundEngineLoadEvent.BUS.post(new SoundEngineLoadEvent((SoundEngine) (Object) this));
    }

    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void forgeClientSoundEvents$firePlaySound(CallbackInfoReturnable<SoundEngine.PlayResult> cir,
                                          @Local(argsOnly = true) LocalRef<SoundInstance> instanceRef) {
        var instance = instanceRef.get();
        if (!instance.canPlaySound())
            return;

        var newInstance = PlaySoundEvent.BUS.fire(new PlaySoundEvent((SoundEngine) (Object) this, instance)).getSound();
        if (newInstance == null || !newInstance.canPlaySound()) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
            return;
        }

        instanceRef.set(newInstance);
    }

    @ModifyArg(method = "play", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;thenAccept(Ljava/util/function/Consumer;)Ljava/util/concurrent/CompletableFuture;", ordinal = 0))
    private <T> Consumer<T> forgeClientSoundEvents$onPlaySoundSource(Consumer<T> action,
                                                         @Local(argsOnly = true) SoundInstance instance,
                                                         @Local(name = "handle") ChannelAccess.ChannelHandle handle) {
        var engine = (SoundEngine) (Object) this;
        return action.andThen(_ -> handle.execute(channel -> PlaySoundSourceEvent.BUS.post(new PlaySoundSourceEvent(engine, instance, channel))));
    }

    @ModifyArg(method = "play", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;thenAccept(Ljava/util/function/Consumer;)Ljava/util/concurrent/CompletableFuture;", ordinal = 1))
    private <T> Consumer<T> forgeClientSoundEvents$onPlayStreamingSource(Consumer<T> action,
                                                             @Local(argsOnly = true) SoundInstance instance,
                                                             @Local(name = "handle") ChannelAccess.ChannelHandle handle) {
        var engine = (SoundEngine) (Object) this;
        return action.andThen(_ -> handle.execute(channel -> PlayStreamingSourceEvent.BUS.post(new PlayStreamingSourceEvent(engine, instance, channel))));
    }
}
