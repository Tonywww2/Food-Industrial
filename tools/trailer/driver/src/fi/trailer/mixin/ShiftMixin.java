package fi.trailer.mixin;

import fi.trailer.Held;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets a script hold Shift for the tooltip shot without touching the real keyboard. */
@Mixin(value = Screen.class, remap = false)
public abstract class ShiftMixin {
    @Inject(method = "m_96638_", at = @At("HEAD"), cancellable = true, remap = false)
    private static void fitrailer$held(CallbackInfoReturnable<Boolean> info) {
        if (Held.shift) {
            info.setReturnValue(true);
        }
    }
}
