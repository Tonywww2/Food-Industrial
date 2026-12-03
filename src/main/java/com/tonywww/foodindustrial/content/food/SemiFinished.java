package com.tonywww.foodindustrial.content.food;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.quality.FoodStacks;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.item.PlatformItem;
import com.tonywww.foodindustrial.platform.PlatformRegistry;
import com.tonywww.foodindustrial.platform.item.PlatformFoodData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;

/**
 * The semi-finished item (foods/08 §3, I38): one item for every solid state that belongs to a single product, told
 * apart by its data, the key {@code product|stage} (the product's id without the namespace, the stage key). Its name is "product (stage)"; recipes match the key exactly; it
 * stacks to 64 and is not eaten. Stage names come with the product batches ({@link #stage}). Semi-finished stacks are
 * made and read through the quality mechanism ({@link FoodStacks}), which gets the item from here.
 */
public final class SemiFinished {
    private static final String NS = ModInfo.MOD_ID;
    private static final Map<String, String[]> STAGES = new TreeMap<>();

    public static final Supplier<Item> ITEM = PlatformRegistry.item("semi_finished", SemiFinishedItem::new, new Item.Properties());

    static {
        FoodStacks.bindSemiFinished(ITEM);
        Lang.add(Lang.item("semi_finished"), "半成品", "Semi-finished Product");
        Lang.add("item." + NS + ".semi_finished.of", "%s（%s）", "%s (%s)");
    }

    private SemiFinished() {
    }

    /** Registers the item. Called during mod construction. */
    public static void bootstrap() {
    }

    /** Declares a stage name (foods/08 §3: named in the batch documents). */
    public static void stage(String key, String zh, String en) {
        if (STAGES.putIfAbsent(key, new String[]{zh, en}) == null) {
            Lang.add(stageKey(key), zh, en);
        }
    }

    public static String stageKey(String stage) {
        return "semi_finished." + NS + ".stage." + stage;
    }

    /** The data key of a product's stage. */
    public static String key(String product, String stage) {
        return product + "|" + stage;
    }

    /** Stage names declared so far, by key. */
    public static Map<String, String[]> stages() {
        return Collections.unmodifiableMap(STAGES);
    }

    private static final class SemiFinishedItem extends PlatformItem {
        SemiFinishedItem(Properties properties) {
            super(properties);
        }

        @Override
        public Component getName(ItemStack stack) {
            String key = PlatformFoodData.semiFinished(stack);
            int bar = key.indexOf('|');
            if (bar <= 0) {
                return super.getName(stack);
            }
            return Component.translatable("item." + NS + ".semi_finished.of",
                Component.translatable(Lang.item(key.substring(0, bar))), Component.translatable(stageKey(key.substring(bar + 1))));
        }
    }
}
