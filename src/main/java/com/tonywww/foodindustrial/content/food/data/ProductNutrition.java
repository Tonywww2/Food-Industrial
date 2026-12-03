package com.tonywww.foodindustrial.content.food.data;

import com.tonywww.foodindustrial.content.food.FinishedFoods;
import com.tonywww.foodindustrial.content.food.FoodNutrition;
import com.tonywww.foodindustrial.content.food.FoodNutrition.Values;
import com.tonywww.foodindustrial.content.food.FoodValues;
import com.tonywww.foodindustrial.content.food.nutrition.Component;
import com.tonywww.foodindustrial.content.food.nutrition.NutritionFile;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Data generation of the finished products' nutrition (I45, {@link FoodNutrition}): their entries of the generated
 * nutrition data file {@code foodindustrial.json} (I34) and the check of their food values.
 */
public final class ProductNutrition {
    private static final String NS = ModInfo.MOD_ID;

    private ProductNutrition() {
    }

    /** The products' entries of the nutrition data file, for {@link NutritionGen#addProducts}. */
    public static List<NutritionFile.Entry> entries() {
        List<NutritionFile.Entry> entries = new ArrayList<>();
        FoodNutrition.all().forEach((id, values) -> {
            double[] amounts = new double[Component.all().length];
            int missing = 0;
            for (Component component : Component.all()) {
                Double amount = values.perServing().get(component.key());
                if (amount == null) {
                    missing |= component.bit();
                } else {
                    amounts[component.ordinal()] = amount;
                }
            }
            entries.add(new NutritionFile.Entry(List.of(NS + ":" + id), values.servingG(), amounts, missing, 0.0, values.curingNitrite(),
                values.misuseNitrite(), Optional.of(values.energyKcal()), Optional.of(values.basis()), Optional.empty()));
        });
        return entries;
    }

    /**
     * The generator {@code food_nutrition}, a check that writes nothing (I39, I45): every product with values is a finished
     * product and has the hunger and saturation coefficient the algorithm gives for its energy and composition.
     */
    public static void check(PlatformDatagen.Sink sink) {
        for (Map.Entry<String, Values> entry : FoodNutrition.all().entrySet()) {
            Values values = entry.getValue();
            if (values.hunger() != FoodValues.hunger(values.energyKcal())) {
                throw new IllegalStateException("Food nutrition " + entry.getKey() + ": hunger " + values.hunger() + " is not "
                    + FoodValues.hunger(values.energyKcal()) + " for " + values.energyKcal() + " kcal");
            }
            double kcal = values.energyKcal();
            double sugar = values.perServing().getOrDefault(Component.FAST_SUGAR.key(), 0.0);
            float coefficient = kcal > 0 ? FoodValues.coefficient(values.proteinG() * 4 / kcal, sugar * 4 / kcal) : 0.3F;
            if (Math.abs(coefficient - values.coefficient()) > 1e-6) {
                throw new IllegalStateException("Food nutrition " + entry.getKey() + ": saturation coefficient " + values.coefficient()
                    + " is not " + coefficient);
            }
        }
        Set<String> products = new HashSet<>();
        FinishedFoods.foods().forEach(food -> products.add(food.id()));
        for (String id : FoodNutrition.all().keySet()) {
            if (!products.contains(id)) {
                throw new IllegalStateException("Food nutrition names " + id + ", which is not a finished product");
            }
        }
    }
}
