package io.github.nemirel345.fluidconservation.mixin.create;

import io.github.nemirel345.fluidconservation.config.ConservationConfig;

import com.simibubi.create.content.fluids.spout.SpoutBlock;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import net.neoforged.neoforge.fluids.FluidUtil;

import net.minecraft.core.BlockPos;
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
                && level.getBlockEntity(pos) instanceof SpoutBlockEntity
                && FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent()
                && FluidUtil.getFluidHandler(level, pos, hitResult.getDirection()).isPresent()
        )) return super.useItemOn(stack, state, level, pos, player, hand, hitResult);

        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;

        FluidUtil.interactWithFluidHandler(
            player, hand, level, pos, hitResult.getDirection()
        );

        return ItemInteractionResult.CONSUME;
    }
}
