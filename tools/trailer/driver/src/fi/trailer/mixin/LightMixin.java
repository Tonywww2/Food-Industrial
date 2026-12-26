package fi.trailer.mixin;

import fi.trailer.Held;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The game works out the light once a tick. In a time lapse that shows as twenty steps a second, so there it does it on every frame. */
@Mixin(value = LightTexture.class, remap = false)
public abstract class LightMixin {
    @Shadow(remap = false)
    private boolean f_109873_;

    @Inject(method = "m_109881_", at = @At("HEAD"), remap = false)
    private void fitrailer$everyFrame(float partialTick, CallbackInfo info) {
        if (Held.lapse()) {
            f_109873_ = true;
        }
    }
}
