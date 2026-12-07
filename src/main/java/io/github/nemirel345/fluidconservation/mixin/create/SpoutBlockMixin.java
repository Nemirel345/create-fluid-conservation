package io.github.nemirel345.fluidconservation.mixin.create;

import io.github.nemirel345.fluidconservation.config.ConservationConfig;

import com.simibubi.create.content.fluids.spout.SpoutBlock;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import com.simibubi.create.foundation.fluid.FluidHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import net.minecraft.MethodsReturnNonnullByDefault;
import javax.annotation.ParametersAreNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
@Mixin(value = SpoutBlock.class, remap = false)
public abstract class SpoutBlockMixin extends Block
{
    protected SpoutBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    )
    {
        if (!(
                ConservationConfig.SPEC.isLoaded()
                        && ConservationConfig.MANUAL_FLUID_INTERACTION.get()
                        && level.getBlockEntity(pos) instanceof SpoutBlockEntity be
                        && hitResult.getDirection() != Direction.DOWN
        )) return super.useItemOn(stack, state, level, pos, player, hand, hitResult);

        boolean success = FluidHelper.tryEmptyItemIntoBE(level, player, hand, stack, be);

        if (!success)
            success = FluidHelper.tryFillItemFromBE(level, player, hand, stack, be);

        if (success) return ItemInteractionResult.SUCCESS;

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
}
