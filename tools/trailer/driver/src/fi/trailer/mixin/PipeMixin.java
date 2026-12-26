package fi.trailer.mixin;

import com.replaymod.render.FFmpegWriter;
import fi.trailer.Held;
import java.io.OutputStream;
import java.nio.channels.WritableByteChannel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Hands whole frames to ffmpeg. */
@Mixin(value = FFmpegWriter.class, remap = false)
public abstract class PipeMixin {
    @Redirect(method = "<init>", at = @At(value = "INVOKE",
        target = "Ljava/nio/channels/Channels;newChannel(Ljava/io/OutputStream;)Ljava/nio/channels/WritableByteChannel;", remap = false), remap = false)
    private WritableByteChannel fitrailer$pipe(OutputStream stream) {
        return Held.pipe(stream);
    }
}
