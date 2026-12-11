package io.github.nemirel345.fluidconservation.mixin.create;

import io.github.nemirel345.fluidconservation.config.ConservationConfig;
import io.github.nemirel345.fluidconservation.fluid.ManualFluidInteraction;

import com.simibubi.create.content.contraptions.actors.psi.PortableFluidInterfaceBlockEntity;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceBlock;
import com.simibubi.create.foundation.block.WrenchableDirectionalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.MethodsReturnNonnullByDefault;
import javax.annotation.ParametersAreNonnullByDefault;

import static net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
@Mixin(value = PortableStorageInterfaceBlock.class, remap = false)
public abstract class PortableStorageInterfaceBlockMixin extends WrenchableDirectionalBlock {

    protected PortableStorageInterfaceBlockMixin(Properties properties) {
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
                && level.getBlockEntity(pos) instanceof PortableFluidInterfaceBlockEntity
        )) return super.useItemOn(stack, state, level, pos, player, hand, hitResult);

        ItemInteractionResult result =
            ManualFluidInteraction.interact(level, player, hand, pos, hitResult);

        if (result == PASS_TO_DEFAULT_BLOCK_INTERACTION) return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        return result;
    }
}
