
package io.github.nemirel345.fluidconservation.fluid;

import com.simibubi.create.foundation.fluid.FluidHelper;
import io.github.nemirel345.fluidconservation.config.ConservationConfig;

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

    public static int getWaterConsumption(int operatingLevel, int attachedEngines) {
        if (attachedEngines == 0) {
            return 0;
        }
        double rate = ConservationConfig.ENGINE_WATER_CONSUMPTION.get();

        //double waterDemand = attachedEngines * rate;

        double consumption = switch (ConservationConfig.STEAM_CONSUMPTION_MODE.get()) {
            case LEVEL -> operatingLevel * rate;
            case COUNT -> Math.min(operatingLevel, attachedEngines) * rate;
            //case DEMAND -> Math.min(operatingLevel * rate, waterDemand); // Temporarily equivalent
        };

        return (int) Math.ceil(consumption);
    }

    public static int getOperatingLevel(
            int sizeLevel,
            int waterLevel,
            int activeHeat,
            boolean passiveHeat
    )
    {
        return Math.min(
                passiveHeat ? 1 : activeHeat,
                Math.min(waterLevel, sizeLevel)
        );
    }

    public static float tick(
            FluidTank reservoir,
            int sizeLevel,
            int activeHeat,
            boolean passiveHeat,
            int attachedEngines,
            int previousWaterLevel
    ) {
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

        int operatingLevel = getOperatingLevel(
                sizeLevel,
                waterLevel,
                activeHeat,
                passiveHeat
        );

        int consumption = getWaterConsumption(operatingLevel, attachedEngines);

        if (consumption > 0) {
            reservoir.drain(
                    consumption,
                    FluidAction.EXECUTE
            );
        }

        return (float) waterLevel * rate;
    }
}
