package io.github.nemirel345.fluidconservation.mixin.create;

import io.github.nemirel345.fluidconservation.config.ClientConfig;

import com.simibubi.create.content.fluids.hosePulley.HosePulleyBlockEntity;
import com.simibubi.create.foundation.fluid.SmartFluidTank;

import net.minecraft.network.chat.Component;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = HosePulleyBlockEntity.class, remap = false)
public abstract class HosePulleyBlockEntityMixin
{

    @Shadow
    private SmartFluidTank internalTank;

    @Inject(
            method = "addToGoggleTooltip",
            at = @At("RETURN"),
            cancellable = true
    )
    private void fluidconservation$addHosePulleyTooltip(
            List<Component> tooltip,
            boolean isPlayerSneaking,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!ClientConfig.SPEC.isLoaded()
                || !ClientConfig.SHOW_HOSE_PULLEY_BUFFER.get()) {
            return;
        }

        HosePulleyBlockEntity self =
                (HosePulleyBlockEntity) (Object) this;

        if (self.containedFluidTooltip(
                tooltip,
                isPlayerSneaking,
                internalTank
        )) {
            cir.setReturnValue(true);
        }
    }
}
