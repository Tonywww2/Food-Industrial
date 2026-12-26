package fi.trailer.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.replaymod.render.capturer.PboOpenGlFrameCapturer;
import fi.trailer.Held;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Reads the shrunk frame instead of the large one: a quarter of the data to carry to ffmpeg. */
@Mixin(value = PboOpenGlFrameCapturer.class, remap = false)
public abstract class SmallFrameMixin {
    @Redirect(method = "captureFrame(ILjava/lang/Enum;)Lcom/replaymod/render/frame/OpenGlFrame;",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/RenderTarget;m_83947_(Z)V", remap = false), remap = false)
    private void fitrailer$small(RenderTarget target, boolean viewport) {
        if (Held.supersample > 1) {
            Held.shrink(target);
        } else {
            target.m_83947_(viewport);
        }
    }
}
