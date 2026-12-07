package io.github.nemirel345.fluidconservation.mixin.create;

import com.simibubi.create.content.fluids.drain.ItemDrainBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;

import io.github.nemirel345.fluidconservation.config.ConservationConfig;

import org.objectweb.asm.Opcodes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
        value = SmartFluidTankBehaviour.InternalFluidHandler.class,
        remap = false
)
public class SmartFluidTankInternalHandlerMixin {
    @Redirect(
            method = "fill",
            at = @At(
                    value = "FIELD",
                    target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/fluid/SmartFluidTankBehaviour;insertionAllowed:Z",
                    opcode = Opcodes.GETFIELD
            )
    )
    private boolean fluidconservation$allowInsertion(
            SmartFluidTankBehaviour behaviour
    )
    {
        if (behaviour.blockEntity instanceof ItemDrainBlockEntity && ConservationConfig.SPEC.isLoaded() && ConservationConfig.BIDIRECTIONAL_FLUID_TRANSFER.get())
        {
            return true;
        }

        return ((SmartFluidTankBehaviourAccessor) behaviour)
                .fluidconservation$isInsertionAllowed();
    }
}
