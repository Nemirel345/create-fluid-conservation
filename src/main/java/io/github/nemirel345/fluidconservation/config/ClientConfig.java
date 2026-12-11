package io.github.nemirel345.fluidconservation.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientConfig {

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue
            SHOW_BOILER_RESERVOIR;

    public static final ModConfigSpec.BooleanValue
            SHOW_BOILER_CONSUMPTION;

    public static final ModConfigSpec.BooleanValue
            SHOW_EXTRACTABLE_CAPACITY;

    public static final ModConfigSpec.BooleanValue
            SHOW_HOSE_PULLEY_BUFFER;

    public static final ModConfigSpec.BooleanValue
            SHOW_CONTRAPTION_FLUID_STORAGE;

    static {
        ModConfigSpec.Builder builder =
                new ModConfigSpec.Builder();

        builder.push("tooltips");

        SHOW_BOILER_RESERVOIR = builder
                .comment(
                        "Show the stored fluid and capacity beneath "
                                + "the boiler information when wearing goggles."
                )
                .define("showBoilerReservoir", true);

        SHOW_BOILER_CONSUMPTION = builder
                .comment(
                        "Show the current water consumption beneath "
                                + "the boiler information when wearing goggles."
                )
                .define("showBoilerConsumption", true);

        SHOW_EXTRACTABLE_CAPACITY = builder
                .comment(
                        "Show the currently extractable Stress Units beneath "
                            + "the boiler information when wearing goggles."
                )
                .define("showExtractableCapacity", true);

        SHOW_HOSE_PULLEY_BUFFER = builder
                .comment("Show the internal fluid buffer of hose pulleys when wearing goggles.")
                .define("showHosePulleyBuffer", true);

        SHOW_CONTRAPTION_FLUID_STORAGE = builder
            .comment("Show the fluid storage of contraptions connected to a "
                            + "Portable Fluid Interface when wearing goggles.")
            .define("showContraptionFluidStorage", true);

        builder.pop();

        SPEC = builder.build();
    }

    private ClientConfig() {}
}