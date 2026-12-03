package com.tonywww.foodindustrial.core.storage;

import com.tonywww.foodindustrial.platform.fluid.PlatformFluidContainers;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;

/**
 * An item that keeps a fluid itself rather than through the loaders' fluid containers (the tank blocks' items): the
 * machine windows pour it into a tank and fill it from one directly, in any amount (2026-11-19, user).
 */
public interface FluidHoldingItem {
    /** The fluid one such stack carries, or empty. */
    FluidAmount heldFluid(ItemStack stack);

    /** Pours at most {@code max} mB out of one of these items. */
    PlatformFluidContainers.Transfer drainHeld(ItemStack stack, int max, HolderLookup.Provider registries);

    /** Takes as much of {@code offered} as one of these items holds. */
    PlatformFluidContainers.Transfer fillHeld(ItemStack stack, FluidAmount offered, HolderLookup.Provider registries);
}
