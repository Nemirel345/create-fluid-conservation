package io.github.nemirel345.fluidconservation.mixin.create;

import io.github.nemirel345.fluidconservation.fluid.ContraptionFluidStorageView;

import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceMovement;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import net.createmod.catnip.nbt.NBTHelper;


import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(value = PortableStorageInterfaceMovement.class, remap = false)
public class PortableStorageInterfaceMovementMixin {
    @Inject(
        method = "findInterface",
        at = @At("RETURN")
    )
    private void fluidconservation$associateClientContraption(
        MovementContext context,
        BlockPos pos,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!context.world.isClientSide || !cir.getReturnValue())
            return;

        BlockPos pfi = NBTHelper.readBlockPos(context.data, "WorkingPos");

        if (context.world.getBlockEntity(pfi) instanceof ContraptionFluidStorageView view) {
            view.fluidconservation$setClientContraption(context.contraption);
        }
    }
}
