package fi.trailer.mixin;

import fi.trailer.Held;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every player looks like the game's own Steve, without a cape. */
@Mixin(value = AbstractClientPlayer.class, remap = false)
public abstract class SteveMixin {
    @Inject(method = "m_108560_", at = @At("HEAD"), cancellable = true, remap = false)
    private void fitrailer$skin(CallbackInfoReturnable<ResourceLocation> info) {
        info.setReturnValue(Held.STEVE);
    }

    @Inject(method = {"m_108561_", "m_108563_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void fitrailer$noCape(CallbackInfoReturnable<ResourceLocation> info) {
        info.setReturnValue(null);
    }

    @Inject(method = "m_108564_", at = @At("HEAD"), cancellable = true, remap = false)
    private void fitrailer$wide(CallbackInfoReturnable<String> info) {
        info.setReturnValue("default");
    }
}
