package io.github.nemirel345.fluidconservation.mixin.create;

import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        value = SmartFluidTankBehaviour.class,
        remap = false
)
public interface SmartFluidTankBehaviourAccessor {
    @Accessor("insertionAllowed")
    boolean fluidconservation$isInsertionAllowed();
}