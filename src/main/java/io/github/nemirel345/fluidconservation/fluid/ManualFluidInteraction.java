package io.github.nemirel345.fluidconservation.fluid;

import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import com.simibubi.create.content.fluids.transfer.GenericItemFilling;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

import static net.minecraft.world.ItemInteractionResult.*;

public final class ManualFluidInteraction {
    private ManualFluidInteraction() {}

    public static ItemInteractionResult interact(
        Level level,
        Player player,
        InteractionHand hand,
        BlockPos pos,
        BlockHitResult hitResult
    )
    {
        IFluidHandler handler = FluidUtil.getFluidHandler(
            level, pos, hitResult.getDirection()
        ).orElse(null);

        if (handler == null) return PASS_TO_DEFAULT_BLOCK_INTERACTION;

        return interact(level, player, hand, handler);
    }

    public static ItemInteractionResult interact(
        Level level,
        Player player,
        InteractionHand hand,
        IFluidHandler handler
    )
    {
        ItemStack single = player.getItemInHand(hand).copyWithCount(1);

        boolean canEmpty = GenericItemEmptying.canItemBeEmptied(level, single);
        boolean canFill = GenericItemFilling.canItemBeFilled(level, single);

        if (!canEmpty && !canFill) return PASS_TO_DEFAULT_BLOCK_INTERACTION;

        if (level.isClientSide) return SUCCESS;

        if (canEmpty && tryEmptyContainer(level, player, hand, handler)) return CONSUME;
        if (canFill && tryFillContainer(level, player, hand, handler)) return CONSUME;

        return CONSUME;
    }

    private static boolean tryEmptyContainer(
        Level level,
        Player player,
        InteractionHand hand,
        IFluidHandler handler
    )
    {
        ItemStack item = player.getItemInHand(hand);
        ItemStack single = item.copyWithCount(1);

        Pair<FluidStack, ItemStack> result =
            GenericItemEmptying.emptyItem(level, single, false);

        FluidStack fluid = result.getFirst();
        ItemStack container = result.getSecond();

        if (fluid.isEmpty()) return false;
        int amount = fluid.getAmount();

        int accepted = handler.fill(fluid, FluidAction.SIMULATE);
        if (accepted != amount) return false;

        if (handler.fill(fluid, FluidAction.EXECUTE) != amount) return false;

        ItemStack containerResult = ItemUtils.createFilledResult(item, player, container);
        player.setItemInHand(hand, containerResult);

        return true;
    }

    private static boolean tryFillContainer(
        Level level,
        Player player,
        InteractionHand hand,
        IFluidHandler handler
    )
    {
        ItemStack item = player.getItemInHand(hand);
        ItemStack single = item.copyWithCount(1);

        int tankCount = handler.getTanks();
        for (int i = 0; i <tankCount; i++) {
            FluidStack fluid = handler.getFluidInTank(i).copy();
            if (fluid.isEmpty()) continue;

            int required = GenericItemFilling.getRequiredAmountForItem(
                level, single, fluid
            );
            if (required <= 0) continue;

            FluidStack requested = fluid.copyWithAmount(required);
            FluidStack drained = handler.drain(requested, FluidAction.SIMULATE);
            if (drained.getAmount() != required || !FluidStack.isSameFluidSameComponents(requested, drained)) continue;

            ItemStack container = GenericItemFilling.fillItem(
                level, required, single.copy(), requested.copy()
            );
            if (container.isEmpty()) continue;

            drained = handler.drain(requested, FluidAction.EXECUTE);
            if (drained.getAmount() != required || !FluidStack.isSameFluidSameComponents(requested, drained)) return false;
            player.setItemInHand(
                hand, ItemUtils.createFilledResult(item, player, container)
            );
            return true;
        }

        return false;
    }
}
