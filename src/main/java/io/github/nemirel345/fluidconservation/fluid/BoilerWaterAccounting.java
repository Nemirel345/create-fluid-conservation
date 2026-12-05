
package io.github.nemirel345.fluidconservation.fluid;
import com.simibubi.create.content.fluids.tank.BoilerData;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import io.github.nemirel345.fluidconservation.config.ConservationConfig;

import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.stress.BlockStressValues;

import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class BoilerWaterAccounting {

    private BoilerWaterAccounting() {}

    public static boolean isEnabled() {
        return ConservationConfig.SPEC.isLoaded()
                && ConservationConfig.FINITE_WATER_RESERVOIR.get();
    }

    public static int getAvailableWater(FluidTank reservoir) {
        var stored = reservoir.getFluid();

        return !stored.isEmpty()
                && FluidHelper.isWater(stored.getFluid())
                ? stored.getAmount()
                : 0;
    }

    public static int getWaterConsumption(FluidTankBlockEntity controller) {
        return getWaterConsumption(
                controller,
                controller.boiler.getMaxHeatLevelForWaterSupply()
        );
    }
    public static int getWaterConsumption(FluidTankBlockEntity controller, int waterLevel) {
        BoilerData boiler = controller.boiler;
        if (boiler.attachedEngines == 0) {
            return 0;
        }
        double rate = ConservationConfig.ENGINE_WATER_CONSUMPTION.get();
        int operatingLevel = BoilerWaterAccounting.getOperatingLevel(controller, waterLevel);

        //double waterDemand = attachedEngines * rate;

        double consumption = switch (ConservationConfig.STEAM_CONSUMPTION_MODE.get()) {
            case LEVEL -> operatingLevel * rate;
            case COUNT -> Math.min(operatingLevel, boiler.attachedEngines) * rate;
            //case DEMAND -> Math.min(operatingLevel * rate, waterDemand); // Temporarily equivalent
        };

        return (int) Math.ceil(consumption);
    }

    public static int getExtractableSU(FluidTankBlockEntity controller)
    {
        BoilerData boiler = controller.boiler;

        if (boiler.attachedEngines == 0) {
            return 0;
        }

        double engineCapacity = BlockStressValues.getCapacity(AllBlocks.STEAM_ENGINE.get());
        double efficiency = boiler.getEngineEfficiency(controller.getTotalTankSize());
        double capacity = 16 * engineCapacity * efficiency * boiler.attachedEngines;

        return (int) Math.round(capacity);
    }

    public static int getOperatingLevel(FluidTankBlockEntity controller, int waterLevel)
    {
        BoilerData boiler = controller.boiler;

        return Math.min(
                boiler.passiveHeat ? 1 : boiler.activeHeat,
                Math.min(waterLevel, boiler.getMaxHeatLevelForBoilerSize(controller.getTotalTankSize()))
        );
    }

    public static float tick(FluidTankBlockEntity controller){
        FluidTank reservoir = controller.getTankInventory();
        BoilerData boiler = controller.boiler;
        int previousWaterLevel = boiler.getMaxHeatLevelForWaterSupply();

        int availableWater = getAvailableWater(reservoir);
        int rate = ConservationConfig.ENGINE_WATER_CONSUMPTION.get();


        // Asymmetric hysteresis prevents brief interruptions in feedwater supply from destabilizing the boiler.
        // Increase at full bucket thresholds, with a 1.5-bucket downward tolerance, subject to available water.
        int lowerLevel = availableWater / 1000;
        int upperLevel = (int) Math.ceilDiv(
                availableWater + 500L, 1000
        );

        int waterLevel = Math.min(
                Math.min(
                        18,
                        Math.clamp(
                            previousWaterLevel,
                            lowerLevel,
                            upperLevel
                        )
                ),
                availableWater / rate
        );

        int consumption = getWaterConsumption(controller, waterLevel);

        if (consumption > 0) {
            reservoir.drain(
                    consumption,
                    FluidAction.EXECUTE
            );
        }

        return (float) waterLevel * rate;
    }
}
