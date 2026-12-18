package com.tonywww.foodindustrial.platform.item;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.BiFunction;

/**
 * What a cooking recipe makes of one input, for the blocks of other mods that take a recipe's fixed result instead
 * (Farmer's Delight 1.2's stove, I54). The recipe framework registers the answer ({@code PlatformVanillaCooking} for
 * the bridge recipes); the mixins, which sit in the foundation, ask here.
 */
public final class PlatformCookingResults {
    private static volatile BiFunction<Object, ItemStack, ItemStack> resolver = (recipe, input) -> null;

    private PlatformCookingResults() {
    }

    /** Sets who answers {@link #of}: the result for a recipe (or a holder of one) and an input, or {@code null}. */
    public static void setResolver(BiFunction<Object, ItemStack, ItemStack> answer) {
        resolver = Objects.requireNonNull(answer);
    }

    /** What {@code recipe} makes of {@code input}, or {@code null} when the registered resolver does not know it. */
    @Nullable
    public static ItemStack of(@Nullable Object recipe, ItemStack input) {
        return resolver.apply(recipe, input);
    }
}
