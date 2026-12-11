package io.github.nemirel345.fluidconservation.fluid;

import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;
import java.util.ArrayList;

public final class ContraptionFluidTooltip {
    private ContraptionFluidTooltip() {}

    private record TankInfo(
        FluidStack fluid,
        long amount,
        long capacity
    ) {}

    private static List<TankInfo> collectTanks(
        IFluidHandler storage
    ) {
        List<TankInfo> tanks = new ArrayList<>();

        int tankCount = storage.getTanks();

        for (int i = 0; i < tankCount; i++) {
            FluidStack fluid = storage.getFluidInTank(i).copy();
            long capacity = storage.getTankCapacity(i);

            TankInfo tank = new TankInfo(fluid, fluid.getAmount(), capacity);

            tanks.add(tank);
        }

        return tanks;
    }

    private static List<TankInfo> aggregateTanks(
        List<TankInfo> tanks
    ) {
        List<TankInfo> aggregated = new ArrayList<>();

        for (TankInfo tank : tanks) {
            FluidStack fluid = tank.fluid();
            if (fluid.isEmpty()) continue;

            boolean found = false;
            for (int i = 0; i < aggregated.size(); i++) {
                TankInfo existing = aggregated.get(i);

                if (FluidStack.isSameFluidSameComponents(fluid, existing.fluid()))
                {
                    found = true;
                    TankInfo replacement = new TankInfo(fluid, tank.amount() + existing.amount(), tank.capacity() + existing.capacity());
                    aggregated.set(i, replacement);
                    break;
                }
            }

            if (!found)
            {
                aggregated.add(tank);
            }
        }

        return aggregated;
    }

    private static void appendCapacity(
        List<Component> tooltip,
        long amount,
        long capacity,
        int indentation
    )
    {
        CreateLang.number(amount)
            .style(ChatFormatting.GOLD)
            .add(
                CreateLang.translate("generic.unit.millibuckets")
                    .style(ChatFormatting.GOLD)
                    .component()
            )
            .add(
                CreateLang.text(" / ")
                    .style(ChatFormatting.GRAY)
            )
            .add(
                CreateLang.number(capacity)
                    .style(ChatFormatting.DARK_GRAY)
                    .add(
                        CreateLang.translate("generic.unit.millibuckets")
                            .style(ChatFormatting.DARK_GRAY)
                            .component()
                    )
            )
            .forGoggles(tooltip, indentation);
    }

    public static boolean appendTooltip(
        List<Component> tooltip,
        boolean isPlayerSneaking,
        IFluidHandler storage
    ) {
        List<TankInfo> tanks = collectTanks(storage);
        long totalAmount = 0;
        long totalCapacity = 0;
        long emptyCapacity = 0;

        for (TankInfo tank : tanks) {
            totalAmount += tank.amount();
            totalCapacity += tank.capacity();
            if (tank.fluid().isEmpty())
            {
                emptyCapacity += tank.capacity();
            }
        }

        if (totalCapacity == 0)
            return false;

        if (!isPlayerSneaking)
        {
            tanks = aggregateTanks(tanks);
        }

        CreateLang.text("Contraption Fluid Storage:")
            .style(ChatFormatting.WHITE)
            .forGoggles(tooltip);

        for (TankInfo tank : tanks)
        {
            CreateLang.builder()
                .add(tank.fluid().isEmpty()
                    ? Component.literal("Empty")
                    : tank.fluid().getHoverName()
                )
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip, 1);
            appendCapacity(tooltip, tank.amount(), tank.capacity(), 1);
        }

        if (!isPlayerSneaking && emptyCapacity > 0) {
            CreateLang.text("Empty Capacity:")
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip, 1);
            CreateLang.number(emptyCapacity)
                .style(ChatFormatting.GOLD)
                .add(
                    CreateLang.translate("generic.unit.millibuckets")
                        .style(ChatFormatting.GOLD)
                        .component()
                )
                .forGoggles(tooltip, 1);
        }

        CreateLang.text("Total Storage:")
            .style(ChatFormatting.WHITE)
            .forGoggles(tooltip, 1);
        appendCapacity(tooltip, totalAmount, totalCapacity, 1);

        return true;
    }
}
