package com.tonywww.foodindustrial.core.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Vanilla crafting-table recipes of the mod's items. Ingredients are item ids or {@code #tags}
 * ({@link PlatformDatagen#ingredient}); results are paths in the mod's namespace.
 */
public final class Crafting {
    private static final String NS = ModInfo.MOD_ID;

    private Crafting() {
    }

    /** The key of a shaped recipe from pairs of symbol and ingredient: {@code keys('I', iron, 'C', copper)}. */
    public static Map<Character, String> keys(Object... pairs) {
        Map<Character, String> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((Character) pairs[i], (String) pairs[i + 1]);
        }
        return map;
    }

    /** Writes a shaped recipe of the category {@code misc} for {@code count} × {@code result}, named like the result. */
    public static void shaped(PlatformDatagen.Sink sink, String result, int count, Map<Character, String> keys, String... pattern) {
        sink.json(PlatformDatagen.Kind.RECIPE, NS, result, shaped("misc", result, count, keys, pattern));
    }

    /** A shaped recipe of {@code category} for {@code count} × {@code result}. */
    public static JsonObject shaped(String category, String result, int count, Map<Character, String> keys, String... pattern) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", category);
        JsonObject key = new JsonObject();
        keys.forEach((symbol, value) -> key.add(String.valueOf(symbol), PlatformDatagen.ingredient(value)));
        recipe.add("key", key);
        JsonArray rows = new JsonArray();
        for (String row : pattern) {
            rows.add(row);
        }
        recipe.add("pattern", rows);
        recipe.add("result", PlatformDatagen.recipeResult(NS + ":" + result, count));
        return recipe;
    }

    /**
     * A vanilla cooking recipe ({@code minecraft:smelting}, {@code minecraft:blasting}) of the category {@code misc}:
     * one ingredient (item id or {@code #tag}), one result item id, the experience and the cooking time in ticks.
     */
    public static JsonObject cooking(String type, String ingredient, String result, float experience, int ticks, String group) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", type);
        recipe.addProperty("category", "misc");
        recipe.addProperty("cookingtime", ticks);
        recipe.addProperty("experience", experience);
        recipe.addProperty("group", group);
        recipe.add("ingredient", PlatformDatagen.ingredient(ingredient));
        recipe.add("result", PlatformDatagen.cookingResult(result));
        return recipe;
    }

    /** A shapeless recipe of {@code category} for {@code count} × {@code result}. */
    public static JsonObject shapeless(String category, String result, int count, String... ingredients) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shapeless");
        recipe.addProperty("category", category);
        JsonArray list = new JsonArray();
        for (String ingredient : ingredients) {
            list.add(PlatformDatagen.ingredient(ingredient));
        }
        recipe.add("ingredients", list);
        recipe.add("result", PlatformDatagen.recipeResult(NS + ":" + result, count));
        return recipe;
    }
}
