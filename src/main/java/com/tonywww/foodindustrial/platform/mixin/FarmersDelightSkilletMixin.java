package com.tonywww.foodindustrial.platform.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//? if <1.21 {
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

/**
 * Farmer's Delight 1.2 (1.20.1) assembles the handheld skillet's campfire recipe from an empty container, so the
 * purity of a bridge recipe and the food quality of what went in were lost; this hands the recipe the item being
 * cooked, kept on the skillet under {@code Cooking} until the result is given (I54, 用户定 2026-12-15). Only FD's own
 * names and a constructor are targeted, so no refmap is involved. Farmer's Delight 1.3 (1.21.1) passes the input
 * itself: empty there; skipped without Farmer's Delight (from 26.1 on).
 */
@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.common.item.SkilletItem")
public abstract class FarmersDelightSkilletMixin {
    //? if <1.21 {
    @Unique
    private static final ThreadLocal<ItemStack> foodindustrial$skillet = new ThreadLocal<>();

    /** The lambda {@code finishUsingItem} gives the recipe to: level, player, the skillet, the recipe. */
    @Inject(method = "lambda$finishUsingItem$1", at = @At("HEAD"), remap = false, require = 0)
    private static void foodindustrial$keepSkillet(Level level, Player player, ItemStack skillet, CampfireCookingRecipe recipe,
                                                    CallbackInfo info) {
        foodindustrial$skillet.set(skillet);
    }

    @Redirect(method = "lambda$finishUsingItem$1", remap = false, require = 0,
        at = @At(value = "NEW", target = "([Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/SimpleContainer;", remap = false))
    private static SimpleContainer foodindustrial$cooking(ItemStack[] none) {
        ItemStack skillet = foodindustrial$skillet.get();
        foodindustrial$skillet.remove();
        if (skillet == null || !skillet.hasTag() || !skillet.getTag().contains("Cooking")) {
            return new SimpleContainer(none);
        }
        return new SimpleContainer(ItemStack.of(skillet.getTag().getCompound("Cooking")));
    }
    //?}
}
