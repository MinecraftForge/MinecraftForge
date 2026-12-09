/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.common.loot;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.ToolAction;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * This LootItemCondition "forge:can_tool_perform_action" can be used to check if a tool can perform a given ToolAction.
 */
public record CanToolPerformAction(ToolAction action) implements LootItemCondition.ContextUser {
    public static final MapCodec<CanToolPerformAction> CODEC = RecordCodecBuilder.mapCodec(b -> b.group(
        ToolAction.CODEC.fieldOf("action").forGetter(CanToolPerformAction::action)
    ).apply(b, CanToolPerformAction::new));

    @Override
    public @NotNull MapCodec<CanToolPerformAction> codec() {
        return CODEC;
    }

    @Override
    public @NotNull Set<ContextKey<?>> requiredContextParams() {
        return ImmutableSet.of(LootContextParams.TOOL);
    }

    @Override
    public void validate(final ValidationContext context) {
    }

    @Override
    public boolean test(LootContext ctx) {
        var instance = ctx.getOptional(LootContextParams.TOOL);
        ItemStack item = null;
        if (instance instanceof ItemStack stack)
            item = stack;
        else if (instance instanceof ItemStackTemplate template)
            item = template.create();
        return item != null && item.canPerformAction(this.action);
    }

    public static LootItemCondition.Builder canToolPerformAction(ToolAction action) {
        return () -> new CanToolPerformAction(action);
    }
}