package fi.trailer.mixin;

import fi.trailer.Held;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The time of day of a replay shot is set by the shot, and may run fast. */
@Mixin(value = ClientLevel.ClientLevelData.class, remap = false)
public abstract class DayMixin {
    @Inject(method = "m_6792_", at = @At("HEAD"), cancellable = true, remap = false)
    private void fitrailer$day(CallbackInfoReturnable<Long> info) {
        long time = Held.dayTime();
        if (time >= 0) {
            info.setReturnValue(time);
        }
    }
}
