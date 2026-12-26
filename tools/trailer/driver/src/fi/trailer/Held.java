package fi.trailer;

import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL11;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.client.multiplayer.ClientLevel;
import java.util.function.Consumer;
import java.util.Map;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.core.machine.display.MachineDisplay;
import com.replaymod.replay.ReplayHandler;
import com.replaymod.replay.ReplayModReplay;
import java.io.FileOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.WritableByteChannel;
import sun.misc.Unsafe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.ResourceLocation;

/** What a script holds for the mixins to see. */
public final class Held {
    /** The game's own Steve: every player in the trailer wears it. */
    public static final ResourceLocation STEVE = new ResourceLocation("textures/entity/player/wide/steve.png");
    public static volatile boolean shift;
    /** Colour (ARGB) laid behind windows in place of the game's dark veil, or 0. */
    public static volatile int backdrop;
    /** The day time of a replay shot: {from, to} in ticks between the replay times {start, end} in ms, or null. */
    private static volatile double[] day;
    private static Field clouds;
    private static int cloudsAt;
    private static Field selected;
    /** Replay frames are drawn this many times wider and higher and shrunk on the graphics card, before they are read. */
    public static volatile int supersample = 1;
    private static TextureTarget small;

    private Held() {
    }

    public static void day(double[] value) {
        day = value;
        cloudsAt = 1000;
    }

    /** Whether the light runs fast enough for its steps to be seen. */
    public static boolean lapse() {
        double[] d = day;
        return d != null && Math.abs(d[1] - d[0]) > 100;
    }

    /** The day time to show now, or -1 to leave it. In a time lapse the clouds race along. */
    public static long dayTime() {
        double[] d = day;
        ReplayHandler handler = d == null ? null : ReplayModReplay.instance.getReplayHandler();
        if (handler == null) {
            return -1;
        }
        double u = d[3] <= d[2] ? 0 : Math.max(0, Math.min(1, (handler.getReplaySender().currentTimeStamp() - d[2]) / (d[3] - d[2])));
        double passed = (d[1] - d[0]) * u;
        if (Math.abs(d[1] - d[0]) > 500) {
            try {
                if (clouds == null) {
                    clouds = LevelRenderer.class.getDeclaredField("f_109477_");
                    clouds.setAccessible(true);
                }
                clouds.setInt(Minecraft.m_91087_().f_91060_, cloudsAt + (int) (passed * 0.4));
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
        return Math.round(d[0] + passed);
    }

    /**
     * In a replay the panels of the machines are drawn from recorded answers. An answer that comes before its machine was
     * drawn is lost, so every machine an answer is about counts as drawn and chosen.
     */
    public static void know(MachineDisplay.Reply reply, Map<BlockPos, ?> shown, Consumer<MachineBlockEntity> draw) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null || ReplayModReplay.instance.getReplayHandler() == null) {
            return;
        }
        try {
            for (MachineDisplay.Update update : reply.updates()) {
                BlockPos pos = new BlockPos(update.x(), update.y(), update.z());
                if (update.gone() || !(level.m_7702_(pos) instanceof MachineBlockEntity machine)) {
                    continue;
                }
                boolean known = shown.containsKey(pos);
                draw.accept(machine);
                Object entry = shown.get(pos);
                if (!known && entry != null) {
                    if (selected == null) {
                        selected = entry.getClass().getDeclaredField("selected");
                        selected.setAccessible(true);
                    }
                    selected.setBoolean(entry, true);
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * A way to the encoder that hands over whole frames. The usual one cuts them into pieces of 8 KB, which takes longer
     * than drawing them.
     */
    public static WritableByteChannel pipe(OutputStream stream) {
        try {
            Field access = Unsafe.class.getDeclaredField("theUnsafe");
            access.setAccessible(true);
            Unsafe unsafe = (Unsafe) access.get(null);
            Object inner = unsafe.getObject(stream, unsafe.objectFieldOffset(FilterOutputStream.class.getDeclaredField("out")));
            if (inner instanceof FileOutputStream file) {
                return new Whole(file.getChannel());
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            e.printStackTrace();
        }
        return Channels.newChannel(stream);
    }

    private record Whole(FileChannel file) implements WritableByteChannel {
        @Override
        public int write(ByteBuffer from) throws IOException {
            int written = 0;
            while (from.hasRemaining()) {
                written += file.write(from);
            }
            return written;
        }

        @Override
        public boolean isOpen() {
            return file.isOpen();
        }

        @Override
        public void close() throws IOException {
            file.close();
        }
    }

    /** Shrinks what {@code big} shows into a target of the picture's own size and leaves that one bound for reading. */
    public static void shrink(RenderTarget big) {
        int width = big.f_83915_ / supersample;
        int height = big.f_83916_ / supersample;
        if (small == null || small.f_83915_ != width || small.f_83916_ != height) {
            if (small != null) {
                small.m_83930_();
            }
            small = new TextureTarget(width, height, false, false);
        }
        boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        if (scissor) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, big.f_83920_);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, small.f_83920_);
        // twice the size: every point lies between four texels, so the filter is a plain average
        GL30.glBlitFramebuffer(0, 0, big.f_83915_, big.f_83916_, 0, 0, width, height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_LINEAR);
        if (scissor) {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
        }
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, small.f_83920_);
    }
}
