package io.github.nemirel345.fluidconservation.mixin.create;

import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.MountedStorageManager;
import com.simibubi.create.content.trains.entity.CarriageContraption;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CarriageContraption.class, remap = false)
public abstract class CarriageContraptionMixin extends Contraption {

    @Shadow
    protected MountedStorageManager storageProxy;

    @Inject(
        method = "readNBT",
        at = @At("TAIL")
    )
    private void fluidconservation$isolateClientStorage(
        Level world,
        CompoundTag nbt,
        boolean spawnData,
        CallbackInfo ci
    )
    {
        if (!world.isClientSide || storageProxy != null) return;

        storageProxy = storage;
    }
}
