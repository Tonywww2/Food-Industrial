package fi.trailer.mixin;

import fi.trailer.Held;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A flat colour behind the windows of the interface shots, so that they can be laid over a filmed background. */
@Mixin(value = Screen.class, remap = false)
public abstract class BackdropMixin {
    @Inject(method = "m_280273_", at = @At("HEAD"), cancellable = true, remap = false)
    private void fitrailer$backdrop(GuiGraphics graphics, CallbackInfo info) {
        if (Held.backdrop != 0) {
            var window = net.minecraft.client.Minecraft.m_91087_().m_91268_();
            graphics.m_280509_(0, 0, window.m_85445_(), window.m_85446_(), Held.backdrop);
            info.cancel();
        }
    }
}
