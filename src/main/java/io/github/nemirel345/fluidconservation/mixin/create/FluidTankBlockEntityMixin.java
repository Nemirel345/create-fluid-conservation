package io.github.nemirel345.fluidconservation.mixin.create;

import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.content.fluids.tank.BoilerData;

import io.github.nemirel345.fluidconservation.config.ConservationConfig;
import io.github.nemirel345.fluidconservation.config.ClientConfig;
import io.github.nemirel345.fluidconservation.fluid.BoilerWaterAccounting;

import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

import java.util.List;

import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FluidTankBlockEntity.class, remap = false)
public abstract class FluidTankBlockEntityMixin {

    @Inject(
            method = "handlerForCapability",
            at = @At("HEAD"),
            cancellable = true
    )
    private void fluidconservation$reservoirCapability(
            CallbackInfoReturnable<IFluidHandler> cir
    ) {
        FluidTankBlockEntity self =
                (FluidTankBlockEntity) (Object) this;

        if (!self.isController()
                || !self.boiler.isActive()
                || self instanceof CreativeFluidTankBlockEntity) {
            return;
        }

        if (!ConservationConfig.SPEC.isLoaded()
                || !ConservationConfig.FINITE_WATER_RESERVOIR.get()) {
            return;
        }

        cir.setReturnValue(self.getTankInventory());
    }


    @Shadow
    public abstract void refreshCapability();

    @Unique
    private Boolean fluidconservation$lastReservoirMode = null;

    @Inject(method = "tick", at = @At("HEAD"))
    private void fluidconservation$refreshReservoirMode(
            CallbackInfo ci
    ) {
        FluidTankBlockEntity self =
                (FluidTankBlockEntity) (Object) this;

        if (self.getLevel() == null
                || self.getLevel().isClientSide()
                || !ConservationConfig.SPEC.isLoaded()
                || self instanceof CreativeFluidTankBlockEntity) {
            return;
        }

        boolean enabled =
                ConservationConfig.FINITE_WATER_RESERVOIR.get();

        if (fluidconservation$lastReservoirMode != null
                && fluidconservation$lastReservoirMode == enabled) {
            return;
        }

        fluidconservation$lastReservoirMode = enabled;

        FluidTankBlockEntity controller =
                self.getControllerBE();

        if (controller != null && controller.boiler.isActive()) {
            refreshCapability();
        }
    }


    @Inject(
            method = "addToGoggleTooltip",
            at = @At("RETURN"),
            cancellable = true
    )
    private void fluidconservation$addReservoirTooltip(
            List<Component> tooltip,
            boolean isPlayerSneaking,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!ConservationConfig.SPEC.isLoaded()
                || !ClientConfig.SPEC.isLoaded()
                || !ConservationConfig.FINITE_WATER_RESERVOIR.get()) {
            return;
        }

        FluidTankBlockEntity self =
                (FluidTankBlockEntity) (Object) this;

        FluidTankBlockEntity controller =
                self.getControllerBE();

        if (controller == null
                || !controller.boiler.isActive()
                || controller instanceof CreativeFluidTankBlockEntity) {
            return;
        }

        boolean added = false;

        if (ClientConfig.SHOW_BOILER_RESERVOIR.get()) {

            added |= ((IHaveGoggleInformation) self)
                    .containedFluidTooltip(
                            tooltip,
                            isPlayerSneaking,
                            controller.getTankInventory()
                    );

        }


        if (ClientConfig.SHOW_BOILER_CONSUMPTION.get()) {

            BoilerData boiler = controller.boiler;

            int sizeLevel = boiler.getMaxHeatLevelForBoilerSize(controller.getTotalTankSize());
            int waterLevel = boiler.getMaxHeatLevelForWaterSupply();

            int operatingLevel = BoilerWaterAccounting.getOperatingLevel(
                    sizeLevel,
                    waterLevel,
                    boiler.activeHeat,
                    boiler.passiveHeat
            );

            int consumption = BoilerWaterAccounting.getWaterConsumption(
                    operatingLevel,
                    boiler.attachedEngines
            );

            CreateLang.text("Engine Water Consumption:")
                    .style(ChatFormatting.GRAY)
                    .forGoggles(tooltip);
            CreateLang.text(consumption + "mB/t")
                    .style(ChatFormatting.AQUA)
                    .forGoggles(tooltip, 1);

            added = true;
        }

        if (added) {
            cir.setReturnValue(true);
        }
    }
}