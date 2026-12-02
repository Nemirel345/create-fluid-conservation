package io.github.nemirel345.fluidconservation.mixin.create;

import com.simibubi.create.content.fluids.tank.BoilerData;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import java.util.Arrays;

import io.github.nemirel345.fluidconservation.config.ConservationConfig;
import io.github.nemirel345.fluidconservation.fluid.BoilerWaterAccounting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BoilerData.class, remap = false)
public abstract class BoilerDataMixin {

    @ModifyConstant(
            method = "getMaxHeatLevelForWaterSupply",
            constant = @Constant(intValue = 10)
    )
    private int fluidconservation$waterConsumption(int original) {
        return ConservationConfig.ENGINE_WATER_CONSUMPTION.get();
    }

    @ModifyConstant(
            method = "addToGoggleTooltip",
            constant = @Constant(doubleValue = 10.0)
    )
    private double fluidconservation$waterConsumptionTooltip(double original) {
        return ConservationConfig.ENGINE_WATER_CONSUMPTION.get();
    }

    @ModifyConstant(
            method = "tick",
            constant = @Constant(floatValue = 200.0F)
    )
    private float fluidconservation$creativeWaterSupply(float original) {
        return 20.0F * ConservationConfig.ENGINE_WATER_CONSUMPTION.get();
    }


    @Shadow public float waterSupply;

    @Shadow int gatheredSupply;
    @Shadow float[] supplyOverTime;
    @Shadow int ticksUntilNextSample;
    @Shadow int currentIndex;

    @Unique
    private boolean fluidconservation$wasFinite;

    @Shadow public boolean passiveHeat;
    @Shadow public int activeHeat;
    @Shadow public int attachedEngines;

    @Shadow
    public abstract int getMaxHeatLevelForBoilerSize(int boilerSize);

    @Shadow
    private int getActualHeat(int boilerSize) {
        throw new AssertionError();
    }

    @Shadow
    public abstract int getMaxHeatLevelForWaterSupply();


    @Inject(
            method = "tick",
            at = @At(
                    value = "FIELD",
                    target = "Lcom/simibubi/create/content/fluids/tank/BoilerData;ticksUntilNextSample:I",
                    opcode = org.objectweb.asm.Opcodes.GETFIELD,
                    ordinal = 0
            ),
            cancellable = true
    )
    private void fluidconservation$calculateWaterSupply(
            FluidTankBlockEntity controller,
            CallbackInfo ci
    ) {
        if (!ConservationConfig.SPEC.isLoaded()
                || controller instanceof CreativeFluidTankBlockEntity)
            return;

        boolean finite =
                ConservationConfig.FINITE_WATER_RESERVOIR.get();

        // Reset historical throughput when switching modes.
        if (finite != fluidconservation$wasFinite) {
            gatheredSupply = 0;
            Arrays.fill(supplyOverTime, 0.0F);
            currentIndex = 0;
            ticksUntilNextSample = 0;
            waterSupply = 0.0F;

            fluidconservation$wasFinite = finite;
            controller.notifyUpdate();
        }

        if (!finite)
            return;

        // Shared boiler water accounting.
        float newSupply = BoilerWaterAccounting.tick(
                controller.getTankInventory(),
                getMaxHeatLevelForBoilerSize(
                        controller.getTotalTankSize()
                ),
                activeHeat,
                passiveHeat,
                attachedEngines,
                getMaxHeatLevelForWaterSupply()
        );

        boolean supplyChanged = waterSupply != newSupply;
        waterSupply = newSupply;

        if (getActualHeat(controller.getTotalTankSize()) == 18)
            controller.award(AllAdvancements.STEAM_ENGINE_MAXED);

        if (supplyChanged)
            controller.notifyUpdate();

        ci.cancel();
    }


}