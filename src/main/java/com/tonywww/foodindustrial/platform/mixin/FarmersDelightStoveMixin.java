package com.tonywww.foodindustrial.platform.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//? if <1.21 {
import com.tonywww.foodindustrial.platform.item.PlatformCookingResults;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Optional;
//?}

/**
 * Farmer's Delight 1.2 (1.20.1) drops a campfire recipe's fixed result from its stove, so the purity of a bridge
 * recipe and the food quality of what went in were lost; this drops what the vanilla campfire makes of the same item
 * ({@code PlatformCookingResults}, answered by the bridge; I54, 用户定 2026-12-15). Only FD's own names are targeted,
 * so no refmap is involved. Farmer's Delight 1.3 (1.21.1) assembles from the input itself: empty there; skipped
 * without Farmer's Delight (from 26.1 on).
 */
@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.common.block.entity.StoveBlockEntity")
public abstract class FarmersDelightStoveMixin {
    //? if <1.21 {
    @Unique
    private Container foodindustrial$cooking;
    @Unique
    private Optional<?> foodindustrial$recipe;

    /** The one-item container the stove matches the recipe with. */
    @ModifyVariable(method = "cookAndOutputItems", at = @At("STORE"), remap = false, require = 0)
    private Container foodindustrial$keepCooking(Container cooking) {
        foodindustrial$cooking = cooking;
        return cooking;
    }

    @ModifyVariable(method = "cookAndOutputItems", at = @At("STORE"), remap = false, require = 0)
    private Optional<?> foodindustrial$keepRecipe(Optional<?> recipe) {
        foodindustrial$recipe = recipe;
        return recipe;
    }

    @ModifyArg(method = "cookAndOutputItems", at = @At(value = "INVOKE", remap = false,
        target = "Lvectorwing/farmersdelight/common/utility/ItemUtils;spawnItemEntity(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;DDDDDD)V"),
        index = 1, remap = false, require = 0)
    private ItemStack foodindustrial$cooked(ItemStack result) {
        if (foodindustrial$cooking == null || foodindustrial$recipe == null) {
            return result;
        }
        ItemStack made = PlatformCookingResults.of(foodindustrial$recipe.orElse(null), foodindustrial$cooking.getItem(0));
        return made == null ? result : made;
    }
    //?}
}
