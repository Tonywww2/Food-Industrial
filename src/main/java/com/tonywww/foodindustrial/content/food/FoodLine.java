package com.tonywww.foodindustrial.content.food;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.content.food.flavor.Flavorings;
import com.tonywww.foodindustrial.content.food.tool.FoodTools;
import com.tonywww.foodindustrial.core.quality.FoodStacks;
import com.tonywww.foodindustrial.core.quality.QualityCommands;
import com.tonywww.foodindustrial.core.quality.QualityText;
import com.tonywww.foodindustrial.core.quality.client.QualityClient;
import com.tonywww.foodindustrial.core.registry.SharedTags;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.item.PlatformItem;
import com.tonywww.foodindustrial.platform.player.PlatformPlayers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The finished-food line's shared pieces (I38): declares which items are finished products and carry quality, and the
 * item class of the products. Reading and writing the quality of stacks and fluids is the quality mechanism's
 * ({@link FoodStacks}), which the recipe and machine framework use.
 */
public final class FoodLine {
    private static final String NS = ModInfo.MOD_ID;

    private FoodLine() {
    }

    /** Registers the food line's items. Called during mod construction, after the finished products. */
    public static void bootstrap() {
        for (FinishedFoods.Food food : FinishedFoods.foods()) {
            FoodStacks.product(food.id());
        }
        FoodStacks.carrier("semi_finished");
        FoodStacks.carrier("fish_fillet");
        FoodStacks.carrier("fish_skin");
        FoodStacks.carrier("surimi");
        FoodStacks.carrier("fish_sauce_mash");
        SemiFinished.bootstrap();
        FoodCrafting.bootstrap();
        Flavorings.bootstrap();
        QualityText.bootstrap();
        QualityCommands.bootstrap();
        if (Platform.isPhysicalClient()) {
            QualityClient.bootstrap();
        }
        for (String member : new String[]{"chemicals/salt", "chemicals/sodium_nitrite", "chemicals/potassium_nitrite"}) {
            SharedTags.item(FoodStacks.SALT_POSITION, "#" + NS + ":" + member);
        }
    }

    /** Item of a finished product: its saturation follows its quality (1.20.1, foods/04 §5.3). */
    public static final class FoodItem extends PlatformItem {
        /** Container path ({@code glass_jar}), or empty; returnable ones come back (I40, machines/05 §4). */
        private final String container;

        public FoodItem(Properties properties) {
            this(properties, "", false);
        }

        /**
         * A product in {@code container}; {@code drunk} gives it the drinking animation and sound (foods/08 §1 rule 8, I56):
         * the mark of the export, set at registration, the use time and the container given back unchanged.
         */
        public FoodItem(Properties properties, String container, boolean drunk) {
            super(properties, drunk);
            this.container = container;
        }

        @Override
        protected float saturationFactor(ItemStack stack) {
            return FoodStacks.saturationFactor(FoodStacks.quality(stack));
        }

        /** The container given back, or {@code null}. */
        @Nullable
        public Item returnedContainer() {
            return !container.isEmpty() && FoodTools.returnable(container)
                ? FoodTools.item(container) : null;
        }

        @Override
        protected Item craftingRemainderItem() {
            return returnedContainer();
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity entity) {
            Item back = returnedContainer();
            boolean creative = entity instanceof net.minecraft.world.entity.player.Player player && player.getAbilities().instabuild;
            ItemStack rest = super.finishUsingItem(stack, level, entity);
            if (back == null || creative) {
                return rest;
            }
            if (rest.isEmpty()) {
                return new ItemStack(back);
            }
            if (entity instanceof net.minecraft.world.entity.player.Player player && !level.isClientSide()) {
                ItemStack container = new ItemStack(back);
                if (!player.getInventory().add(container)) {
                    PlatformPlayers.drop(player, container);
                }
            }
            return rest;
        }
    }
}
