package io.github.nemirel345.fluidconservation.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientConfig {

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue
            SHOW_BOILER_RESERVOIR;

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

        builder.pop();

        SPEC = builder.build();
    }

    private ClientConfig() {}
}