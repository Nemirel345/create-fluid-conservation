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
    private void fluidconservation$addBoilerTooltip(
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

        boolean tooltipAdded = false;
        boolean reservoirShown = false;

        if (ClientConfig.SHOW_EXTRACTABLE_CAPACITY.get()) {

            int extractableSU = BoilerWaterAccounting.getExtractableSU(controller);

            if (extractableSU > 0) {
                CreateLang.text("Extractable Stress Capacity:")
                        .style(ChatFormatting.GRAY)
                        .forGoggles(tooltip);
                CreateLang.number(extractableSU)
                        .translate("generic.unit.stress")
                        .style(ChatFormatting.AQUA)
                        .space()
                        .add(
                                CreateLang.text("max")
                                .style(ChatFormatting.DARK_GRAY))
                        .forGoggles(tooltip, 1);

                tooltipAdded = true;
            }

        }

        if (ClientConfig.SHOW_BOILER_RESERVOIR.get()) {

            reservoirShown = ((IHaveGoggleInformation) self)
                    .containedFluidTooltip(
                            tooltip,
                            isPlayerSneaking,
                            controller.getTankInventory()
                    );
            tooltipAdded |= reservoirShown;
        }

        if (ClientConfig.SHOW_BOILER_CONSUMPTION.get()
                && controller.boiler.attachedEngines > 0) {

            int consumption = BoilerWaterAccounting.getWaterConsumption(controller);

            CreateLang.text("Water Consumption:")
                    .style(ChatFormatting.GRAY)
                    .forGoggles(tooltip, reservoirShown ? 1 : 0);
            CreateLang.number(consumption)
                    .style(ChatFormatting.GOLD)
                    .add(CreateLang.translate(
                            "boiler.per_tick",
                            CreateLang.translate("generic.unit.millibuckets")
                                    .style(ChatFormatting.GOLD)
                                    .component()
                    ).style(ChatFormatting.DARK_GRAY))
                    .forGoggles(tooltip, 1);

            tooltipAdded = true;
        }

        if (tooltipAdded) {
            cir.setReturnValue(true);
        }
    }
}