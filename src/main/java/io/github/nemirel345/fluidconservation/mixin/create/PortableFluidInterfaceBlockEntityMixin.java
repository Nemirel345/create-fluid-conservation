package io.github.nemirel345.fluidconservation.mixin.create;

import io.github.nemirel345.fluidconservation.config.ClientConfig;
import io.github.nemirel345.fluidconservation.fluid.ContraptionFluidStorageView;
import io.github.nemirel345.fluidconservation.fluid.ContraptionFluidTooltip;

import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.actors.psi.PortableFluidInterfaceBlockEntity;
import com.simibubi.create.content.contraptions.MountedStorageManager;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;
import java.lang.ref.WeakReference;

@Mixin(value = PortableFluidInterfaceBlockEntity.class, remap = false)
public abstract class PortableFluidInterfaceBlockEntityMixin
    implements IHaveGoggleInformation, ContraptionFluidStorageView
{
    @Unique
    private WeakReference<Contraption> fluidconservation$clientContraption;

    @Override
    public void fluidconservation$setClientContraption(Contraption contraption) {
        if (fluidconservation$clientContraption == null
            || fluidconservation$clientContraption.get() != contraption)
            fluidconservation$clientContraption = new WeakReference<>(contraption);

        PortableFluidInterfaceBlockEntity self =
            (PortableFluidInterfaceBlockEntity) (Object) this;
        if (self.getLevel() == null) return;
        fluidconservation$lastSeenTick = self.getLevel().getGameTime();
    }

    @Unique
    private long fluidconservation$lastSeenTick;

    @Override
    public boolean addToGoggleTooltip(
        List<Component> tooltip,
        boolean isPlayerSneaking
    ) {
        if (!ClientConfig.SPEC.isLoaded()
                || !ClientConfig.SHOW_CONTRAPTION_FLUID_STORAGE.get()) {
            return false;
        }

        PortableFluidInterfaceBlockEntity self =
            (PortableFluidInterfaceBlockEntity) (Object) this;

        Level level = self.getLevel();

        if (level == null
            || fluidconservation$clientContraption == null
            || level.getGameTime() - fluidconservation$lastSeenTick > 5)
            return false;

        Contraption contraption = fluidconservation$clientContraption.get();
        if (contraption == null) return false;

        MountedStorageManager storage = contraption.getStorage();
        if (storage == null) return false;

        return ContraptionFluidTooltip.appendTooltip(
            tooltip,
            isPlayerSneaking,
            storage.getFluids()
        );
    }
}
