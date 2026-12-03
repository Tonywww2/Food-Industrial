package com.tonywww.foodindustrial.core.quality;

import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Quality settlement of a processing run (I38, foods/05 §2): what each consumed input brings to the quality of the
 * products, and the products stamped with the run's quality. An ingredient step hands its inputs to
 * {@link QualityRules#ingredient}; any other step carries the inputs' quality over, merged with
 * {@link FoodQuality#merge}. The machines' recipe processing ({@code core.machine.processing.RecipeSettlement}) goes
 * through a recipe's inputs and calls these.
 */
public final class QualitySettlement {
    private QualitySettlement() {
    }

    /** An item input of the ingredient step: {@code stack}, consumed in the recipe position {@code ingredient}. */
    public static QualityRules.Input input(ItemStack stack, Ingredient ingredient) {
        String material = QualityRules.material(stack);
        boolean asSalt = material != null && QualityRules.NITRITES.contains(material) && FoodStacks.isSaltPosition(ingredient);
        return new QualityRules.Input(Purity.grade(stack).orElse(null), FoodStacks.quality(stack), material, asSalt);
    }

    /** A fluid input of the ingredient step. */
    public static QualityRules.Input input(FluidAmount fluid) {
        return new QualityRules.Input(Purity.grade(fluid).orElse(null), fluid.quality(),
            QualityRules.plain(Purity.materialOf(fluid.fluid())), false);
    }

    /**
     * The quality an item input of any other step carries over: the stack's own; nitrite in any product recipe's salt
     * position is noted, ingredient step or not (foods/02 §4.4, I47).
     */
    public static int carried(ItemStack stack, Ingredient ingredient) {
        int value = FoodStacks.quality(stack);
        if (FoodStacks.isSaltPosition(ingredient) && QualityRules.isNitrite(QualityRules.material(stack))) {
            value |= FoodQuality.NITRITE_MISUSE;
        }
        return value;
    }

    /** The product with the run's quality: the main product always, others when they carry quality (I38). */
    public static ItemStack stamped(ItemStack stack, int code, boolean main) {
        return code != 0 && (main || FoodStacks.carries(stack.getItem())) ? FoodStacks.withQuality(stack, code) : stack;
    }

    public static FluidAmount stamped(FluidAmount fluid, int code, boolean main) {
        return code != 0 && (main || FoodStacks.carries(fluid.fluid())) ? fluid.withQuality(code) : fluid;
    }
}
