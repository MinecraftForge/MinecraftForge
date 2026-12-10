/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.fluids;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DropItemDispenseBehavior;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.NotNull;

/**
 * Fills or drains a fluid container item using a Dispenser.
 */
public class DispenseFluidContainer implements DispenseBehavior {
    private static final DispenseFluidContainer INSTANCE = new DispenseFluidContainer();
    public static final MapCodec<DispenseFluidContainer> MAP_CODEC = MapCodec.unit(INSTANCE);

    public static DispenseFluidContainer getInstance() {
        return INSTANCE;
    }

    private DispenseFluidContainer() {}

    @Override
    @NotNull
    public DispenseBehavior.DispenseResult execute(@NotNull BlockSource source, @NotNull ItemStack stack) {
        if (FluidUtil.getFluidContained(stack).isPresent())
            return dumpContainer(source, stack);
        else
            return fillContainer(source, stack);
    }

    /**
     * Picks up fluid in front of a Dispenser and fills a container with it.
     */
    @NotNull
    private DispenseBehavior.DispenseResult fillContainer(@NotNull BlockSource source, @NotNull ItemStack stack) {
        Level level = source.level();
        Direction dispenserFacing = source.state().getValue(DispenserBlock.FACING);
        BlockPos blockpos = source.pos().relative(dispenserFacing);

        FluidActionResult actionResult = FluidUtil.tryPickUpFluid(stack, null, level, blockpos, dispenserFacing.getOpposite());
        ItemStack resultStack = actionResult.getResult();

        if (!actionResult.isSuccess() || resultStack.isEmpty())
            return DispenseBehavior.DispenseResult.failure();

        if (stack.getCount() == 1)
            return DispenseBehavior.DispenseResult.success(resultStack);

        source.blockEntity().insertItem(resultStack);

        if (!resultStack.isEmpty())
            DropItemDispenseBehavior.spawnItem(source, resultStack);

        ItemStack stackCopy = stack.copy();
        stackCopy.shrink(1);
        return DispenseBehavior.DispenseResult.success(stackCopy);
    }

    /**
     * Drains a filled container and places the fluid in front of the Dispenser.
     */
    @NotNull
    private DispenseBehavior.DispenseResult dumpContainer(BlockSource source, @NotNull ItemStack stack) {
        ItemStack singleStack = stack.copy();
        singleStack.setCount(1);
        IFluidHandlerItem fluidHandler = FluidUtil.getFluidHandler(singleStack).orElse(null);
        if (fluidHandler == null)
            return DispenseBehavior.DispenseResult.failure();

        FluidStack fluidStack = fluidHandler.drain(FluidType.BUCKET_VOLUME, IFluidHandler.FluidAction.EXECUTE);
        Direction dispenserFacing = source.state().getValue(DispenserBlock.FACING);
        BlockPos blockpos = source.pos().relative(dispenserFacing);
        FluidActionResult result = FluidUtil.tryPlaceFluid(null, source.level(), InteractionHand.MAIN_HAND, blockpos, stack, fluidStack);

        if (result.isSuccess()) {
            ItemStack drainedStack = result.getResult();

            if (drainedStack.getCount() == 1)
                return DispenseBehavior.DispenseResult.success(drainedStack);

            if (!drainedStack.isEmpty()) {
                source.blockEntity().insertItem(drainedStack);
                DropItemDispenseBehavior.spawnItem(source, drainedStack);
            }

            ItemStack stackCopy = drainedStack.copy();
            stackCopy.shrink(1);
            return DispenseBehavior.DispenseResult.success(stackCopy);
        } else {
            return DispenseBehavior.DispenseResult.failure();
        }
    }

    @Override
    public MapCodec<DispenseFluidContainer> codec() {
        return MAP_CODEC;
    }
}