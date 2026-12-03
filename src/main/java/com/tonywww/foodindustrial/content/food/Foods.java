package com.tonywww.foodindustrial.content.food;

import com.tonywww.foodindustrial.content.food.metabolism.Metabolism;
import com.tonywww.foodindustrial.content.food.nutrition.Nutrition;
import com.tonywww.foodindustrial.content.food.tool.FoodTools;

/**
 * The entry of the module {@code content.food}: the finished products, the molds and containers, the food line
 * (semi-finished items, workbench crafting, flavourings, quality), the nutrition and the metabolism, started in this
 * order.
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
    }
}
