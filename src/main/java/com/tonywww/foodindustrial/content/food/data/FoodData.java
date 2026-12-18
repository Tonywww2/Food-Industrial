package com.tonywww.foodindustrial.content.food.data;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.content.food.FinishedFoods;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Generated item models (and 26.1 item definitions) of the finished products (I21) and the semi-finished item (I38),
 * and the buckets and liquid blocks of the products' bulk fluids (I47).
 */
public final class FoodData {
    private FoodData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        checkDrinks();
        List<String> ids = new ArrayList<>(FinishedFoods.ownIds());
        ids.add("semi_finished");
        for (String id : ids) {
            Models.generatedItem(sink, id);
        }
    }

    /** Drunk products by category (foods/08 §1 rule 8, I56, 2026-12-16): 32 beverages and 17 alcoholic drinks. */
    private static final Map<String, Integer> DRINKS = Map.of("beverages", 32, "alcoholic", 17);

    /**
     * Checks the products marked drunk by the export against foods/08 §1 rule 8: the counts per category, and that each one
     * is food (has food values) so that it really gets the drinking animation.
     */
    private static void checkDrinks() {
        Map<String, Integer> counts = new TreeMap<>();
        for (FinishedFoods.Food food : FinishedFoods.foods()) {
            if (food.drink()) {
                if (!FinishedFoods.drunk(food)) {
                    throw new IllegalStateException("Drunk product " + food.id() + " has no food values");
                }
                counts.merge(food.category(), 1, Integer::sum);
            }
        }
        if (!counts.equals(new TreeMap<>(DRINKS))) {
            throw new IllegalStateException("Drunk products per category " + counts + ", foods/08 §1 rule 8 sets " + new TreeMap<>(DRINKS));
        }
        ModInfo.LOGGER.info("Drunk products: {} ({} in all)", counts, counts.values().stream().mapToInt(Integer::intValue).sum());
    }

    /** The generator {@code product fluids}: bucket models and liquid block states of the bulk fluids. */
    public static void productFluids(PlatformDatagen.Sink sink) {
        for (String id : FinishedFoods.fluidIds()) {
            Models.fluidBlock(sink, id);
        }
    }
}
