package io.github.nemirel345.fluidconservation.mixin.create;

import com.simibubi.create.content.fluids.drain.ItemDrainBlock;
import com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity;

import io.github.nemirel345.fluidconservation.config.ConservationConfig;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.simibubi.create.foundation.fluid.FluidHelper;

import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemDrainBlock.class, remap = false)
public abstract class ItemDrainBlockMixin {

    @Inject(
            method = "tryExchange",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/content/fluids/transfer/GenericItemEmptying;canItemBeEmptied(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Z"
            ),
            cancellable = true
    )
    private void fluidconservation$allowManualFluidExtraction(
            Level worldIn,
            Player player,
            InteractionHand handIn,
            ItemStack heldItem,
            ItemDrainBlockEntity be,
            CallbackInfoReturnable<ItemInteractionResult> cir
    )
    {
        if (!(ConservationConfig.SPEC.isLoaded() && ConservationConfig.MANUAL_FLUID_INTERACTION.get()))
            return;

        boolean filled = FluidHelper.tryFillItemFromBE(worldIn, player, handIn, heldItem, be);

        if (filled)
        {
            cir.setReturnValue(ItemInteractionResult.SUCCESS);
        }
    }
}