package fi.trailer.mixin;

import com.replaymod.core.versions.MCVer;
import com.replaymod.render.capturer.OpenGlFrameCapturer;
import fi.trailer.Held;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Draws a replay frame larger than the picture; {@link SmallFrameMixin} shrinks it before it is read. */
@Mixin(value = OpenGlFrameCapturer.class, remap = false)
public abstract class BigFrameMixin {
    @Redirect(method = "renderFrame(IFLcom/replaymod/render/capturer/CaptureData;)Lcom/replaymod/render/frame/OpenGlFrame;",
        at = @At(value = "INVOKE", target = "Lcom/replaymod/core/versions/MCVer;resizeMainWindow(Lnet/minecraft/client/Minecraft;II)V", remap = false), remap = false)
    private void fitrailer$big(Minecraft mc, int width, int height) {
        MCVer.resizeMainWindow(mc, width * Held.supersample, height * Held.supersample);
    }
}
