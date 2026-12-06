package io.github.nemirel345.fluidconservation.mixin.create;

import com.simibubi.create.content.fluids.tank.FluidTankBlock;

import io.github.nemirel345.fluidconservation.config.ConservationConfig;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = FluidTankBlock.class, remap = false)
public abstract class FluidTankBlockMixin {

    @Redirect(
            method = "useItemOn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;isCreative()Z"
            )
    )
    private boolean fluidconservation$allowManualFluidInteraction(Player player)
    {
        return player.isCreative()
                || (ConservationConfig.SPEC.isLoaded()
                && ConservationConfig.MANUAL_FLUID_INTERACTION.get());
    }
}