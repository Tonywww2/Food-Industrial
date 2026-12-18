package com.tonywww.foodindustrial.content.food;

import com.tonywww.foodindustrial.content.food.metabolism.Metabolism;
import com.tonywww.foodindustrial.content.food.nutrition.Nutrition;
import com.tonywww.foodindustrial.content.food.tool.FoodTools;
import com.tonywww.foodindustrial.content.material.ModMaterials;
import com.tonywww.foodindustrial.platform.item.PlatformCompost;

/**
 * The entry of the module {@code content.food}: the finished products, the molds and containers, the food line
 * (semi-finished items, workbench crafting, flavourings, quality), the nutrition and the metabolism, started in this
 * order; and the composter's chance for the juices' pomace.
 */
public final class Foods {
    private Foods() {
    }

    /** Starts the module's parts in their registration order. Called once by the content catalogue during mod construction. */
    public static void bootstrap() {
        FinishedFoods.bootstrap();
        FoodTools.bootstrap();
        FoodLine.bootstrap();
        Nutrition.bootstrap();
        Metabolism.bootstrap();
        // the pomace of the juices goes in the composter (I53, 2026-12-15 user; the chance is a draft to review)
        PlatformCompost.register(ModMaterials.get("pomace").item(), 0.5F);
    }
}
