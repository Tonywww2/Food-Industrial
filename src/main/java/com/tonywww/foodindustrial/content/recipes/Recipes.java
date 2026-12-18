package com.tonywww.foodindustrial.content.recipes;

import com.tonywww.foodindustrial.content.recipes.additive.Additives;
import com.tonywww.foodindustrial.content.recipes.chemical.Chemicals;
import com.tonywww.foodindustrial.content.recipes.culture.Cultures;
import com.tonywww.foodindustrial.content.recipes.flavor.FlavorRecipes;
import com.tonywww.foodindustrial.content.recipes.food.FoodRecipes;
import com.tonywww.foodindustrial.core.gui.MachineSlotChecks;
import com.tonywww.foodindustrial.core.recipe.gen.SlotFit;

/**
 * All recipes of the content, written by data generation, by domain: basic chemicals ({@code chemical}), additives
 * ({@code additive}), flavourings ({@code flavor}), cultures ({@code culture}) and finished products ({@code food}). The
 * entry of the module {@code content.recipes}: the content catalogue starts it with {@link #bootstrap()}.
 */
public final class Recipes {
    private Recipes() {
    }

    /** Registers the recipe generators and their checks. Called during mod construction. */
    public static void bootstrap() {
        Chemicals.bootstrap();
        Additives.bootstrap();
        FlavorRecipes.bootstrap();
        Cultures.bootstrap();
        FoodRecipes.bootstrap();
        MachineSlotChecks.bootstrap();
        SlotFit.bootstrap();
        RecipeCoverage.bootstrap();
    }
}
