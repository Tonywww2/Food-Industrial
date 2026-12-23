package com.tonywww.foodindustrial.platform.mixin;
//? if >=26.4 {

/*import com.llamalad7.mixinextras.sugar.Local;
import com.tonywww.foodindustrial.platform.PlatformEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/^*
 * Tells {@link PlatformEvents#onAxeStrip} listeners of blocks that axes strip: from 26.4 on tools change blocks by data
 * (a block transformer), without the loader's event. Listed by {@link MixinPlugin} on the nodes that have the class.
 ^/
@Mixin(BlockTransformer.class)
public abstract class BlockTransformerMixin {
    @Inject(method = "transformBlock(Lnet/minecraft/world/item/context/UseOnContext;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/InteractionResult;",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private void foodindustrial$transformed(UseOnContext context, @Nullable Holder<BlockTransformer> transformer,
                                            CallbackInfoReturnable<InteractionResult> info,
                                            @Local BlockTransformer.BlockTransformData data) {
        PlatformEvents.blockTransformed(context, data.sound().orElse(null));
    }
}
*///?}
