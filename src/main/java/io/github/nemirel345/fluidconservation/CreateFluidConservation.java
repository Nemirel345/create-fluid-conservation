package io.github.nemirel345.fluidconservation;

import io.github.nemirel345.fluidconservation.config.ClientConfig;
import io.github.nemirel345.fluidconservation.config.ConservationConfig;

import com.simibubi.create.content.fluids.tank.BoilerData;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(CreateFluidConservation.MOD_ID)
public class CreateFluidConservation {

    public static final String MOD_ID =
            "create_fluid_conservation";

    public CreateFluidConservation(ModContainer modContainer) {
        modContainer.registerConfig(
                ModConfig.Type.SERVER,
                ConservationConfig.SPEC
        );
        modContainer.registerConfig(
                ModConfig.Type.CLIENT,
                ClientConfig.SPEC
        );
    }

    private BoilerData test;
}