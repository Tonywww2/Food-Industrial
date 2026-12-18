package com.tonywww.foodindustrial.core.gui;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * JEI information pages of items (additives/10 §5 原料来源, I22): where raw materials come from and what else an item is.
 * The content modules add them during mod construction ({@code content.world.WorldInfo}, the world sources, the
 * flavour aliases of {@code content.recipes.flavor.FlavorRecipes}); the JEI plugin shows them in this order.
 */
public final class RecipeInfo {
    /** Item (resolved when JEI asks) → language key of its information page. */
    private static final Map<Supplier<? extends Item>, String> PAGES = new LinkedHashMap<>();
    /** Fluid id → language key of its information page (I56: gases, which have no item). */
    private static final Map<String, String> FLUID_PAGES = new LinkedHashMap<>();
    /** Keys of the pages whose text the data run writes ({@link #generatedPage}). */
    private static final Set<String> GENERATED = new LinkedHashSet<>();

    private RecipeInfo() {
    }

    private static String key(String name) {
        return "jei." + ModInfo.MOD_ID + ".info." + name;
    }

    /** Adds a page for item {@code name} (path in the mod namespace) or the item {@code item} supplies. */
    private static void add(String name, Supplier<? extends Item> item, String zh, String en) {
        String key = key(name);
        Lang.add(key, zh, en);
        PAGES.put(item, key);
    }

    private static void add(String name, String zh, String en) {
        add(name, () -> PlatformTags.item(ModInfo.MOD_ID + ":" + name).orElse(null), zh, en);
    }

    /**
     * Adds an information page for the item {@code foodindustrial:<item>} with the text keyed {@code jei.foodindustrial.info.<item>}
     * (I44: where the plants' parts come from). Call during mod construction.
     */
    public static void page(String item, String zh, String en) {
        add(item, zh, en);
    }

    /** Adds an information page keyed {@code jei.foodindustrial.info.<name>} for the item {@code item} supplies. Call during mod construction. */
    public static void page(String name, Supplier<? extends Item> item, String zh, String en) {
        add(name, item, zh, en);
    }

    /**
     * Adds a page keyed {@code jei.foodindustrial.info.<name>} for the item {@code item} supplies whose text the data run
     * writes later with {@link #text} (I54: a finished product's route, known only once its recipes are generated). Call
     * during mod construction.
     */
    public static void generatedPage(String name, Supplier<? extends Item> item) {
        String key = key(name);
        PAGES.put(item, key);
        GENERATED.add(key);
    }

    /** The text of a page added with {@link #generatedPage}; data generation only. */
    public static void text(String name, String zh, String en) {
        Lang.add(key(name), zh, en);
    }

    /** Keys of the pages added with {@link #generatedPage} that have no text yet; for the data run's check. */
    public static List<String> missingTexts() {
        List<String> missing = new ArrayList<>();
        for (String key : GENERATED) {
            if (!Lang.zh().containsKey(key)) {
                missing.add(key);
            }
        }
        return missing;
    }

    /**
     * Adds an information page keyed {@code jei.foodindustrial.info.<name>} for the fluid {@code foodindustrial:<name>} (I56: where a
     * gas comes from, the gases having no item). Call during mod construction.
     */
    public static void fluidPage(String name, String zh, String en) {
        String key = key(name);
        Lang.add(key, zh, en);
        FLUID_PAGES.put(ModInfo.MOD_ID + ":" + name, key);
    }

    /** Fluid pages to register: 1,000 mB of each fluid with the key of its text (fluids that do not exist are left out). */
    public static List<Map.Entry<FluidAmount, String>> fluidPages() {
        List<Map.Entry<FluidAmount, String>> result = new ArrayList<>();
        FLUID_PAGES.forEach((id, key) -> PlatformTags.fluid(id).ifPresent(fluid -> result.add(Map.entry(FluidAmount.of(fluid, 1000), key))));
        return result;
    }

    /** Pages to register: item stacks with the key of their text (items that do not exist are left out). */
    public static List<Map.Entry<ItemStack, String>> pages() {
        List<Map.Entry<ItemStack, String>> result = new ArrayList<>();
        PAGES.forEach((item, key) -> {
            Item found = item == null ? null : item.get();
            if (found != null) {
                result.add(Map.entry(new ItemStack(found), key));
            }
        });
        return result;
    }
}
