package fi.trailer;

import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL21;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

/**
 * Live capture of the game's own frame buffer into ffmpeg at a constant rate, for shots a replay cannot hold
 * (windows, the immersive display). A frame that comes late is written again to keep the clock.
 */
final class Recorder {
    private static final int BUFFERS = 3;
    private final int width;
    private final int height;
    private final int fps;
    private final int size;
    private final Process ffmpeg;
    private final Thread writer;
    private final int[] pbo = new int[BUFFERS];
    private final int[] copies = new int[BUFFERS];
    private final ArrayBlockingQueue<ByteBuffer> free = new ArrayBlockingQueue<>(12);
    private final ArrayBlockingQueue<Object[]> full = new ArrayBlockingQueue<>(13);
    private int turn;
    private long start;
    private long frames;
    private long repeated;
    private volatile Throwable failure;

    Recorder(Path exe, Path out, int width, int height, int fps, boolean lossless) throws Exception {
        this.width = width;
        this.height = height;
        this.fps = fps;
        this.size = width * height * 4;
        List<String> command = new ArrayList<>(List.of(exe.toString(), "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "bgr0", "-s", width + "x" + height,
            "-r", String.valueOf(fps), "-i", "-", "-vf", "vflip"));
        command.addAll(lossless ? List.of("-c:v", "libx264rgb", "-preset", "ultrafast", "-qp", "0", "-pix_fmt", "bgr0")
            : List.of("-c:v", "h264_nvenc", "-preset", "p5", "-rc", "constqp", "-qp", "14", "-pix_fmt", "yuv420p"));
        command.add(out.toString());
        ffmpeg = new ProcessBuilder(command)
            .redirectErrorStream(true).redirectOutput(out.resolveSibling(out.getFileName() + ".log").toFile()).start();
        for (int i = 0; i < 12; i++) {
            free.add(MemoryUtil.memAlloc(size));
        }
        for (int i = 0; i < BUFFERS; i++) {
            pbo[i] = GL15.glGenBuffers();
            GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, pbo[i]);
            GL15.glBufferData(GL21.GL_PIXEL_PACK_BUFFER, size, GL15.GL_STREAM_READ);
        }
        GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, 0);
        writer = new Thread(this::write, "FI trailer writer");
        writer.start();
    }

    private void write() {
        try (OutputStream stream = ffmpeg.getOutputStream(); WritableByteChannel channel = Held.pipe(stream)) {
            while (true) {
                Object[] item = full.take();
                if (item.length == 0) {
                    return;
                }
                ByteBuffer pixels = (ByteBuffer) item[0];
                for (int i = 0; i < (Integer) item[1]; i++) {
                    pixels.rewind();
                    while (pixels.hasRemaining()) {
                        channel.write(pixels);
                    }
                }
                free.add(pixels);
            }
        } catch (Throwable t) {
            failure = t;
        }
    }

    /** Nanoseconds that follow the frames taken, not the wall clock: what moves by it moves evenly from frame to frame. */
    long clock() {
        return start == 0 ? System.nanoTime() : start + frames * 1_000_000_000L / fps;
    }

    void frame(Minecraft mc) throws Exception {
        if (failure != null) {
            throw new IllegalStateException(failure);
        }
        long now = System.nanoTime();
        if (start == 0) {
            start = now;
        }
        long due = (now - start) * fps / 1_000_000_000L + 1;
        if (due <= frames) {
            return;
        }
        int count = (int) (due - frames);
        repeated += count - 1;
        frames = due;
        int slot = turn++ % BUFFERS;
        take(slot);
        int before = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int drawn = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        if (Held.supersample > 1) {
            Held.shrink(mc.m_91385_());
        } else {
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, mc.m_91385_().f_83920_);
        }
        GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, pbo[slot]);
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 4);
        GL11.glReadPixels(0, 0, width, height, GL12.GL_BGRA, GL11.GL_UNSIGNED_BYTE, 0L);
        GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, 0);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, before);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, drawn);
        copies[slot] = count;
    }

    private void take(int slot) throws Exception {
        if (copies[slot] == 0) {
            return;
        }
        ByteBuffer pixels = free.take();
        GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, pbo[slot]);
        ByteBuffer mapped = GL15.glMapBuffer(GL21.GL_PIXEL_PACK_BUFFER, GL15.GL_READ_ONLY);
        pixels.clear();
        MemoryUtil.memCopy(mapped, pixels);
        GL15.glUnmapBuffer(GL21.GL_PIXEL_PACK_BUFFER);
        GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER, 0);
        full.put(new Object[] {pixels, copies[slot]});
        copies[slot] = 0;
    }

    String finish() throws Exception {
        for (int i = 0; i < BUFFERS; i++) {
            take((turn + i) % BUFFERS);
        }
        full.put(new Object[0]);
        writer.join();
        for (int buffer : pbo) {
            GL15.glDeleteBuffers(buffer);
        }
        free.forEach(MemoryUtil::memFree);
        return "recorded " + frames + " frames, " + repeated + " repeated, ffmpeg exit " + ffmpeg.waitFor() + (failure == null ? "" : " FAILED " + failure);
    }
}
