/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.server.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class EnumArgument<T extends Enum<T>> implements SerializableArgument.ContextFree<T> {
    private static final Dynamic2CommandExceptionType INVALID_ENUM = new Dynamic2CommandExceptionType(
            (found, constants) -> Component.translatable("commands.forge.arguments.enum.invalid", constants, found));

    private static final MapCodec<EnumArgument<?>> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(Codec.STRING.fieldOf("enum").forGetter(o -> o.enumClass.getName())).apply(i, EnumArgument::fromName)
    );
    private static final StreamCodec<ByteBuf, EnumArgument<?>> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, o -> o.enumClass.getName(), EnumArgument::fromName
    );
    public static final SerializableArgument.Type<EnumArgument<?>> TYPE = new SerializableArgument.Type<>(MAP_CODEC, STREAM_CODEC);

    private final Class<T> enumClass;

    public static <R extends Enum<R>> ArgumentType<R> enumArgument(Class<R> enumClass) {
        return new EnumArgument<>(enumClass).toBrigadier();
    }
    private EnumArgument(final Class<T> enumClass) {
        this.enumClass = enumClass;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static EnumArgument<?> fromName(final String name) {
        try {
            return new EnumArgument(Class.forName(name));
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Unknown enum class: " + name, e);
        }
    }

    @Override
    public T parse(final StringReader reader) throws CommandSyntaxException {
        String name = reader.readUnquotedString();
        try {
            return Enum.valueOf(enumClass, name);
        } catch (IllegalArgumentException e) {
            throw INVALID_ENUM.create(name, Arrays.toString(Arrays.stream(enumClass.getEnumConstants()).map(Enum::name).toArray()));
        }
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(final CommandContext<? extends SuggestionContext> context, final SuggestionsBuilder builder) {
        return SuggestionContext.suggest(Stream.of(enumClass.getEnumConstants()).map(Enum::name), builder);
    }

    @Override
    public Collection<String> getExamples() {
        return Stream.of(enumClass.getEnumConstants()).map(Enum::name).collect(Collectors.toList());
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public SerializableArgument.Type<? extends SerializableArgument.ContextFree<T>> type() {
        return (SerializableArgument.Type<? extends SerializableArgument.ContextFree<T>>) (SerializableArgument.Type) TYPE;
    }
}
