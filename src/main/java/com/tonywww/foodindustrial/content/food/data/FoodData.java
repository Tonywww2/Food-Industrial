package com.tonywww.foodindustrial.content.food.data;

import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.content.food.FinishedFoods;

import java.util.ArrayList;
import java.util.List;

/**
 * Generated item models (and 26.1 item definitions) of the finished products (I21) and the semi-finished item (I38),
 * and the buckets and liquid blocks of the products' bulk fluids (I47).
 */
public final class FoodData {
    private FoodData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        List<String> ids = new ArrayList<>(FinishedFoods.ownIds());
        ids.add("semi_finished");
        for (String id : ids) {
            Models.generatedItem(sink, id);
        }
    }

    /** The generator {@code product fluids}: bucket models and liquid block states of the bulk fluids. */
    public static void productFluids(PlatformDatagen.Sink sink) {
        for (String id : FinishedFoods.fluidIds()) {
            Models.fluidBlock(sink, id);
        }
    }
}
