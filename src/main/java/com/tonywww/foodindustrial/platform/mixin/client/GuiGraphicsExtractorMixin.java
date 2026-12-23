package com.tonywww.foodindustrial.platform.mixin.client;
//? if >=26.4 {

/*import com.llamalad7.mixinextras.sugar.Local;
import com.tonywww.foodindustrial.platform.client.PlatformClient;
import com.tonywww.foodindustrial.platform.mixin.MixinPlugin;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/^*
 * The parts of {@link PlatformClient#onTooltipRows} in the tooltips of slots: from 26.4 on a slot is a widget that hands
 * over finished lines, which do not pass the loader's event for tooltip parts. The item comes with the loader's overload;
 * where a loader version changes it, the tooltips stay without the parts ({@code require = 0}). Client only, listed by
 * {@link MixinPlugin}.
 ^/
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {
    @Unique
    private ItemStack foodindustrial$item = ItemStack.EMPTY;

    @Inject(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;IIZLnet/minecraft/resources/Identifier;I)V",
        at = @At("HEAD"), require = 0)
    private void foodindustrial$itemTooltip(CallbackInfo info, @Local(argsOnly = true) ItemStack stack) {
        foodindustrial$item = stack;
    }

    @Inject(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;IIZLnet/minecraft/resources/Identifier;I)V",
        at = @At("RETURN"), require = 0)
    private void foodindustrial$itemTooltipEnd(CallbackInfo info) {
        foodindustrial$item = ItemStack.EMPTY;
    }

    @ModifyArg(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;IIZLnet/minecraft/resources/Identifier;I)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrameInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;ZI)V"),
        index = 1, require = 0)
    private List<ClientTooltipComponent> foodindustrial$parts(List<ClientTooltipComponent> lines,
                                                              @Local(argsOnly = true) List<FormattedCharSequence> texts) {
        return PlatformClient.withRows(foodindustrial$item, texts, lines);
    }
}
*///?}
