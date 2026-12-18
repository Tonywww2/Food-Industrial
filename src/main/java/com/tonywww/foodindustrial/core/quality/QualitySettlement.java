package com.tonywww.foodindustrial.core.quality;

import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

    /** The raw fish itself has no stored quality. Only recipe inputs acquire its flag (foods/18 §6). */
    public static int ingredientQuality(ItemStack stack) {
        return FoodStacks.quality(stack) | (stack.is(Items.PUFFERFISH) ? FoodQuality.PUFFERFISH : 0);
    }

    /** An item input of the ingredient step: {@code stack}, consumed in the recipe position {@code ingredient}. */
    public static QualityRules.Input input(ItemStack stack, Ingredient ingredient) {
        String material = QualityRules.material(stack);
        boolean asSalt = material != null && QualityRules.NITRITES.contains(material) && FoodStacks.isSaltPosition(ingredient);
        return new QualityRules.Input(Purity.grade(stack).orElse(null), ingredientQuality(stack), material, asSalt);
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
        int value = ingredientQuality(stack);
        // the material first: the salt-position test writes the ingredient out, at each completion of every recipe (I27, 2026-12-16)
        if (QualityRules.isNitrite(QualityRules.material(stack)) && FoodStacks.isSaltPosition(ingredient)) {
            value |= FoodQuality.NITRITE_MISUSE;
        }
        return value;
    }

    /** The product with the run's quality: the main product always, others when they carry quality (I38). */
    public static ItemStack stamped(ItemStack stack, int code, boolean main) {
        if (code == FoodQuality.NONE) {
            return stack;
        }
        code = productCode(code, main, FoodStacks.carries(stack.getItem()));
        return code == FoodQuality.NONE ? stack : FoodStacks.withQuality(stack, code);
    }

    public static FluidAmount stamped(FluidAmount fluid, int code, boolean main) {
        if (code == FoodQuality.NONE) {
            return fluid;
        }
        code = productCode(code, main, FoodStacks.carries(fluid.fluid()));
        return code == FoodQuality.NONE ? fluid : fluid.withQuality(code);
    }

    private static int productCode(int code, boolean main, boolean carrier) {
        // Raw fish also supplies enzyme cultures. Only food and its intermediates inherit the fish effect.
        return carrier ? code : main ? code & ~FoodQuality.PUFFERFISH : FoodQuality.NONE;
    }
}
