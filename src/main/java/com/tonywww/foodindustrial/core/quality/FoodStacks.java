package com.tonywww.foodindustrial.core.quality;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.item.PlatformFoodData;
import com.tonywww.foodindustrial.platform.purity.PlatformIngredients;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

/**
 * The finished-food line's data on stacks (I38), which the recipe and machine framework read and write: the quality
 * code of stacks and fluids, which items and fluids carry quality, the salt positions of recipes, and the key of the
 * semi-finished item. The content declares the products, carriers and the semi-finished item ({@code content.food}).
 * <p>
 * Quality goes onto the main product of a step whenever the step has some, and onto other products only when they
 * carry quality: finished products, semi-finished items, and the intermediates and liquid states declared with
 * {@link #carrier} (foods/08 §1 rules 3–5).
 */
public final class FoodStacks {
    private static final String NS = ModInfo.MOD_ID;
    private static final Set<String> PRODUCTS = new HashSet<>();
    private static final Set<String> CARRIERS = new HashSet<>();
    /** The semi-finished item, set by the content when it registers it. */
    private static Supplier<Item> semiFinished;

    /**
     * The item tag of a salt position (foods/02 §4.4): recipes write their salt as this tag, which also holds the
     * nitrites, so that nitrite mistaken for salt goes in and marks the product.
     */
    public static final String SALT_POSITION = NS + ":salt_position";

    private FoodStacks() {
    }

    // ---- products and carriers ----

    /** Declares a finished product (this mod's path): a product, and it carries quality. Call during mod construction. */
    public static void product(String id) {
        PRODUCTS.add(NS + ":" + id);
        CARRIERS.add(NS + ":" + id);
    }

    /** Declares an item or fluid id (this mod's path or a full id) that carries quality as a by-product too. */
    public static void carrier(String id) {
        CARRIERS.add(id.contains(":") ? id : NS + ":" + id);
    }

    /** Whether {@code item} is one of the finished products (additives/12, foods/01). */
    public static boolean isProduct(@Nullable Item item) {
        return item != null && PRODUCTS.contains(PlatformTags.itemId(item));
    }

    /** Whether {@code fluid} is a finished product in its fluid form (same ID as the product item, foods/10 opening). */
    public static boolean isProduct(@Nullable Fluid fluid) {
        return fluid != null && PRODUCTS.contains(PlatformTags.fluidId(fluid));
    }

    /** Whether the item or fluid {@code id} (full id) carries quality: a product, a declared carrier (data generation, I54). */
    public static boolean carriesId(String id) {
        return CARRIERS.contains(id);
    }

    public static boolean carries(Item item) {
        return CARRIERS.contains(PlatformTags.itemId(item));
    }

    public static boolean carries(Fluid fluid) {
        return CARRIERS.contains(PlatformTags.fluidId(fluid));
    }

    /** Whether a recipe input's ingredient is a salt position. */
    public static boolean isSaltPosition(Ingredient ingredient) {
        return PlatformIngredients.references(ingredient).toString().contains(SALT_POSITION);
    }

    // ---- quality ----

    /** Quality code of a stack ({@link FoodQuality}), {@code 0} for none. */
    public static int quality(ItemStack stack) {
        return stack.isEmpty() ? FoodQuality.NONE : PlatformFoodData.quality(stack);
    }

    public static int quality(FluidAmount fluid) {
        return fluid.quality();
    }

    /** Saturation factor of a quality grade (foods/04 §4, §5.3): ×1.0, ×1.2, ×1.4. */
    public static float saturationFactor(int code) {
        return switch (FoodQuality.grade(code)) {
            case FoodQuality.EXCELLENT -> 1.4F;
            case FoodQuality.GOOD -> 1.2F;
            default -> 1F;
        };
    }

    /** {@code stack} with quality {@code code} (in place); its saturation follows the grade (foods/04 §5.3). */
    public static ItemStack withQuality(ItemStack stack, int code) {
        if (!stack.isEmpty()) {
            PlatformFoodData.setQuality(stack, code);
            PlatformFoodData.scaleSaturation(stack, saturationFactor(code));
        }
        return stack;
    }

    // ---- the semi-finished item ----

    /** Sets the semi-finished item; called by the content when it registers it. */
    public static void bindSemiFinished(Supplier<Item> item) {
        semiFinished = item;
    }

    /** The semi-finished item (foods/08 §3). */
    public static Item semiFinishedItem() {
        return semiFinished.get();
    }

    /** {@code count} semi-finished items of the key {@code product|stage}. */
    public static ItemStack semiFinished(String key, int count) {
        ItemStack stack = new ItemStack(semiFinishedItem(), count);
        PlatformFoodData.setSemiFinished(stack, key);
        return stack;
    }

    /** Key {@code product|stage} of a semi-finished stack, or empty for other items. */
    public static String semiFinishedKey(ItemStack stack) {
        return stack.getItem() == semiFinishedItem() ? PlatformFoodData.semiFinished(stack) : "";
    }
}
