package com.tonywww.foodindustrial.core.gui;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * JEI information pages of items (additives/10 §5 原料来源, I22): where raw materials come from and what else an item is.
 * The content modules add them during mod construction ({@code content.world.WorldInfo}, the world sources, the
 * flavour aliases of {@code content.recipes.flavor.FlavorRecipes}); the JEI plugin shows them in this order.
 */
public final class RecipeInfo {
    /** Item (resolved when JEI asks) → language key of its information page. */
    private static final Map<Supplier<? extends Item>, String> PAGES = new LinkedHashMap<>();

    private RecipeInfo() {
    }

    /** Adds a page for item {@code name} (path in the mod namespace) or the item {@code item} supplies. */
    private static void add(String name, Supplier<? extends Item> item, String zh, String en) {
        String key = "jei." + ModInfo.MOD_ID + ".info." + name;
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
