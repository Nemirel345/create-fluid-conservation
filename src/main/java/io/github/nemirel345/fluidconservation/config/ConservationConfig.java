package io.github.nemirel345.fluidconservation.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ConservationConfig {

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue
            FINITE_WATER_RESERVOIR;

    public static final ModConfigSpec.EnumValue<SteamConsumptionMode>
            STEAM_CONSUMPTION_MODE;

    public static final ModConfigSpec.IntValue
            ENGINE_WATER_CONSUMPTION;

    public static final ModConfigSpec.IntValue
            WHISTLE_WATER_CONSUMPTION;

    public static final ModConfigSpec.BooleanValue
            MANUAL_FLUID_INTERACTION;

    public static final ModConfigSpec.BooleanValue
            BIDIRECTIONAL_FLUID_TRANSFER;

    static {
        ModConfigSpec.Builder builder =
                new ModConfigSpec.Builder();

        builder.push("boiler");

        FINITE_WATER_RESERVOIR = builder
                .comment(
                        "Whether boilers retain and consume stored water.",
                        "When disabled, boilers use Create's original",
                        "throughput-based water supply mechanics."
                )
                .define("finiteWaterReservoir", true);

        STEAM_CONSUMPTION_MODE = builder
                .comment(
                        "Determines how boiler water consumption is calculated.",
                        "LEVEL: Consumption is based on the boiler's operating level.",
                        "COUNT: Consumption is limited by the number of attached steam consumers."
                        //,"DEMAND: Consumption is limited by the effective demand of attached steam consumers, allowing throttling."
                )
                .defineEnum("steamConsumptionMode", SteamConsumptionMode.COUNT);

        ENGINE_WATER_CONSUMPTION = builder
                .comment(
                        "Water required per tick per active boiler level, in mB.",
                        "Applies to both finite and throughput-based boilers.",
                        "Create's original water requirement is 10."
                )
                .defineInRange(
                        "engineWaterConsumption",
                        10,
                        1,
                        Integer.MAX_VALUE
                );

        WHISTLE_WATER_CONSUMPTION = builder
                .comment(
                        "Water consumed per tick by each blowing steam whistle.",
                        "Only applies when finiteWaterReservoir is enabled.",
                        "Set to 0 to preserve original Create whistle behaviour."
                )
                .defineInRange(
                        "whistleWaterConsumption",
                        1,
                        0,
                        Integer.MAX_VALUE
                );

        MANUAL_FLUID_INTERACTION = builder
                .comment("Allow manual fluid insertion and extraction on supported Create machinery.")
                .define("manualFluidInteraction", true);

        BIDIRECTIONAL_FLUID_TRANSFER = builder
                .comment("Allow automated fluid insertion into item drains.")
                .define("bidirectionalFluidTransfer", true);

        builder.pop();

        SPEC = builder.build();
    }

    private ConservationConfig() {}
}