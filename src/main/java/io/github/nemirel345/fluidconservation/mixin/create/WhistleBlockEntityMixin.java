
package io.github.nemirel345.fluidconservation.mixin.create;

import com.simibubi.create.content.decoration.steamWhistle.WhistleBlockEntity;
//import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.fluid.FluidHelper;

import io.github.nemirel345.fluidconservation.config.ConservationConfig;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WhistleBlockEntity.class, remap = false)
public abstract class WhistleBlockEntityMixin {

    @Shadow
    protected abstract boolean isPowered();

    @Shadow
    public abstract FluidTankBlockEntity getTank();

    @Unique
    private boolean fluidconservation$blowing;

    @Unique
    private boolean fluidconservation$isEnabled() {
        return ConservationConfig.SPEC.isLoaded()
                && ConservationConfig.FINITE_WATER_RESERVOIR.get()
                && ConservationConfig.WHISTLE_WATER_CONSUMPTION.get() > 0;
    }

    @Unique
    private boolean fluidconservation$consumeWater() {
        if (!isPowered())
            return false;

        FluidTankBlockEntity tank = getTank();

        if (tank == null
                || !tank.boiler.isActive()
                || !(tank.boiler.passiveHeat
                || tank.boiler.activeHeat > 0))
            return false;

        /*if (tank instanceof CreativeFluidTankBlockEntity)
            return true;*/

        int consumption =
                ConservationConfig.WHISTLE_WATER_CONSUMPTION.get();

        var reservoir = tank.getTankInventory();
        var stored = reservoir.getFluid();

        if (stored.isEmpty()
                || !FluidHelper.isWater(stored.getFluid())
                || stored.getAmount() < consumption)
            return false;

        var drained = reservoir.drain(
                consumption,
                FluidAction.EXECUTE
        );

        return drained.getAmount() == consumption;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void fluidconservation$tickWhistle(CallbackInfo ci) {
        WhistleBlockEntity self =
                (WhistleBlockEntity) (Object) this;

        if (self.getLevel() == null
                || self.getLevel().isClientSide())
            return;

        boolean blowing = fluidconservation$isEnabled()
                && fluidconservation$consumeWater();

        if (blowing != fluidconservation$blowing) {
            fluidconservation$blowing = blowing;
            self.notifyUpdate();
        }
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/content/decoration/steamWhistle/WhistleBlockEntity;isPowered()Z"
            )
    )
    private boolean fluidconservation$checkSteam(
            WhistleBlockEntity self
    ) {
        if (!fluidconservation$isEnabled()
                || self.isVirtual())
            return isPowered();

        return fluidconservation$blowing;
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void fluidconservation$write(
            CompoundTag tag,
            HolderLookup.Provider registries,
            boolean clientPacket,
            CallbackInfo ci
    ) {
        if (clientPacket)
            tag.putBoolean(
                    "FluidConservationBlowing",
                    fluidconservation$blowing
            );
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void fluidconservation$read(
            CompoundTag tag,
            HolderLookup.Provider registries,
            boolean clientPacket,
            CallbackInfo ci
    ) {
        if (clientPacket)
            fluidconservation$blowing =
                    tag.getBoolean("FluidConservationBlowing");
    }
}
