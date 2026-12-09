/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.server.console;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A {@link SuggestionContext} for the dedicated-server console.
 *
 * <p>Mirrors vanilla's {@code ServerPlayerSuggestionContext} but is not tied to any
 * {@code ServerPlayer}; it represents the server console itself with full
 * permissions, so {@code /tab} completion works for admin commands.
 */
final class ConsoleSuggestionContext implements SuggestionContext
{
    private final MinecraftServer server;
    private final HolderLookup.Provider filteredProvider;

    public ConsoleSuggestionContext(final MinecraftServer server)
    {
        this.server = server;
        FeatureFlagSet enabledFeatures = server.overworld().enabledFeatures();
        this.filteredProvider = server.reloadableRegistries().lookup().filterFeatures(enabledFeatures);
    }

    @Override
    public PermissionSet permissions()
    {
        return PermissionSet.ALL_PERMISSIONS;
    }

    @Override
    public Vec3 position()
    {
        return Vec3.ZERO;
    }

    @Override
    public Level level()
    {
        return this.server.overworld();
    }

    @Override
    public FeatureFlagSet enabledFeatures()
    {
        return this.server.overworld().enabledFeatures();
    }

    @Override
    public Entity entity()
    {
        return null;
    }

    @Override
    public MinecraftServer server()
    {
        return this.server;
    }

    @Override
    public Collection<String> onlinePlayerNames()
    {
        return List.of(this.server.getPlayerNames());
    }

    @Override
    public Collection<String> allTeams()
    {
        return this.server.getScoreboard().getTeamNames();
    }

    @Override
    public Stream<Identifier> availableSounds()
    {
        return BuiltInRegistries.SOUND_EVENT.stream().map(SoundEvent::location);
    }

    @Override
    public Stream<Identifier> availablePostEffects()
    {
        return Stream.empty();
    }

    @Override
    public CompletableFuture<Suggestions> suggestObjectiveNames(final CommandContext<?> context, final SuggestionsBuilder builder)
    {
        return SuggestionContext.suggest(this.server.getScoreboard().getObjectiveNames(), builder);
    }

    @Override
    public CompletableFuture<Suggestions> customSuggestion(final CommandContext<?> context)
    {
        return Suggestions.empty();
    }

    @Override
    public <E> CompletableFuture<Suggestions> suggestRegistryElements(
        final CommandContext<?> context,
        final ResourceKey<? extends Registry<? extends E>> key,
        final SuggestionContext.ElementSuggestionType elements,
        final SuggestionsBuilder builder,
        final Predicate<E> filter
    )
    {
        return this.holderLookups().lookup(key).map(registry -> {
            this.suggestRegistryElements(registry, elements, builder, filter);
            return builder.buildFuture();
        }).orElseGet(Suggestions::empty);
    }

    @Override
    public Set<ResourceKey<Level>> levels()
    {
        return this.server.levelKeys();
    }

    @Override
    public HolderLookup.Provider holderLookups()
    {
        return this.filteredProvider;
    }
}
