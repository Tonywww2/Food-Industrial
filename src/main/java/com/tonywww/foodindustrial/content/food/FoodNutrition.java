package com.tonywww.foodindustrial.content.food;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tonywww.foodindustrial.content.food.nutrition.Component;
import com.tonywww.foodindustrial.platform.item.PlatformItems;
import net.minecraft.world.item.Item;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Per-serving nutrition of the finished products (I45), read from {@code /foodindustrial/food_nutrition.json}
 * ({@code tools/export/food_nutrition.py} builds it from the batch inputs and the composition sources). It gives the
 * products their hunger and saturation at registration (foods/04 §5.2, §5.3; products without data are not eaten)
 * and the entries of the generated nutrition data file {@code foodindustrial.json} (I34). Keys the composition
 * source does not give stay out of the data (they are never written as 0); keys of components the mod does not
 * know are skipped.
 */
public final class FoodNutrition {
    public static final String RESOURCE = "/foodindustrial/food_nutrition.json";

    /**
     * One product.
     *
     * @param hunger      hunger points (0: eaten any time)
     * @param coefficient saturation coefficient (0.1, 0.3, 0.6, 0.8): the item's saturation modifier
     * @param energyKcal  energy of one serving
     * @param proteinG    protein of one serving, for the coefficient check
     * @param servingG    grams of one serving
     * @param perServing  per-serving amounts by data key ({@code vitamin_c_mg}), only the ones known
     * @param curingNitrite nitrite added by a colour-retention agent (mg)
     * @param misuseNitrite nitrite when misused for salt (mg)
     * @param basis       where the numbers come from (food, card, sources, processing, assumptions)
     */
    public record Values(int hunger, float coefficient, double energyKcal, double proteinG, double servingG, Map<String, Double> perServing,
                         double curingNitrite, double misuseNitrite, JsonObject basis) {
    }

    private static final Map<String, Values> VALUES = load();

    private FoodNutrition() {
    }

    /** The product's values, or {@code null} when it is not eaten. */
    public static Values of(String id) {
        return VALUES.get(id);
    }

    /** All products with values, by id. */
    public static Map<String, Values> all() {
        return Collections.unmodifiableMap(VALUES);
    }

    /** Item properties with the product's food values, or plain properties when it is not eaten. */
    public static Item.Properties properties(String id) {
        Values values = VALUES.get(id);
        if (values == null) {
            return new Item.Properties();
        }
        return PlatformItems.food(new Item.Properties(), values.hunger(), values.coefficient(), values.hunger() == 0);
    }

    private static Map<String, Values> load() {
        try (InputStream in = FoodNutrition.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("Missing " + RESOURCE + "; run tools/fi.py export nutrition");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                Map<String, Values> result = new LinkedHashMap<>();
                JsonObject foods = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("foods");
                for (Map.Entry<String, JsonElement> entry : foods.entrySet()) {
                    JsonObject json = entry.getValue().getAsJsonObject();
                    Map<String, Double> perServing = new LinkedHashMap<>();
                    for (Map.Entry<String, JsonElement> amount : json.getAsJsonObject("per_serving").entrySet()) {
                        // keys the mod does not know are skipped
                        if (Component.byKey(amount.getKey()) != null) {
                            perServing.put(amount.getKey(), amount.getValue().getAsDouble());
                        }
                    }
                    result.put(entry.getKey(), new Values(json.get("hunger").getAsInt(), json.get("saturation_coefficient").getAsFloat(),
                        json.get("energy_kcal").getAsDouble(), json.get("protein_g").getAsDouble(), json.get("serving_g").getAsDouble(),
                        Collections.unmodifiableMap(perServing),
                        json.has("curing_nitrite_mg") ? json.get("curing_nitrite_mg").getAsDouble() : 0.0,
                        json.has("misuse_nitrite_mg") ? json.get("misuse_nitrite_mg").getAsDouble() : 0.0,
                        json.getAsJsonObject("basis")));
                }
                return Collections.unmodifiableMap(result);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read " + RESOURCE, exception);
        }
    }
}
