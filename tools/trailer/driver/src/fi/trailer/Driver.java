package fi.trailer;

import com.replaymod.core.ReplayMod;
import com.replaymod.core.versions.MCVer;
import com.replaymod.recording.ReplayModRecording;
import com.replaymod.render.RenderSettings;
import com.replaymod.render.rendering.VideoRenderer;
import com.replaymod.replay.ReplayHandler;
import com.replaymod.replay.ReplayModReplay;
import com.replaymod.replaystudio.data.Marker;
import com.replaymod.simplepathing.InterpolatorType;
import com.replaymod.simplepathing.SPTimeline;
import com.replaymod.recording.Setting;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.display.client.ImmersiveDisplay;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;

/**
 * Runs filming scripts for the FI trailer inside the game: one command per line, files taken from
 * driver/queue in name order. Written against the production (SRG) names, so it compiles with plain javac.
 * With an empty queue it does nothing.
 */
@Mod("fitrailerdriver")
public final class Driver {
    private final Path dir = FMLPaths.GAMEDIR.get().resolve("driver");
    private final Path queue = dir.resolve("queue");
    private final ArrayDeque<String> lines = new ArrayDeque<>();
    private String script;
    private BooleanSupplier until;
    private String waitingFor;
    private long deadline;
    private long ticks;
    private long nextStep;
    private SPTimeline path;
    private volatile String renderResult;
    private static Recorder recorder;
    private Fly flying;
    private Fly nextFly;
    private boolean flown;
    private double[] mouse;
    private Pointer pointer;
    private long markedAt;
    /** First and last replay time of the camera path. */
    private int[] span;

    public Driver() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    /** The recorder's time while it runs, else the wall clock. */
    static long clock() {
        Recorder running = recorder;
        return running == null ? System.nanoTime() : running.clock();
    }

    private static Minecraft mc() {
        return Minecraft.m_91087_();
    }

    private void log(String text) {
        try {
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("driver.log"), LocalTime.now().withNano(0) + " " + text + "\n",
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Runs on frames, not on client ticks: a paused replay has no client ticks. One step here is 50 ms of real time. */
    @SubscribeEvent
    public void frame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            if (mouse != null) {
                set("f_91507_", mouse[0]);
                set("f_91508_", mouse[1]);
            }
            if (pointer != null) {
                pointer.frame();
                set("f_91507_", pointer.x * mc().m_91268_().m_85443_() / mc().m_91268_().m_85445_());
                set("f_91508_", pointer.y * mc().m_91268_().m_85444_() / mc().m_91268_().m_85446_());
            }
            if (flying != null && mc().f_91074_ != null && flying.frame(mc())) {
                flown = true;
            }
            return;
        }
        if (recorder != null) {
            try {
                recorder.frame(mc());
            } catch (Throwable t) {
                log("FAILED recording: " + t);
                recorder = null;
            }
        }
        long now = clock();
        if (now < nextStep) {
            return;
        }
        nextStep = Math.max(nextStep + 50_000_000L, recorder == null ? now : 0);
        step();
    }

    @SubscribeEvent
    public void overWindow(ScreenEvent.Render.Post event) {
        if (pointer != null) {
            pointer.draw(event.getGuiGraphics());
        }
    }

    private void set(String field, double value) {
        try {
            Field f = MouseHandler.class.getDeclaredField(field);
            f.setAccessible(true);
            f.setDouble(mc().f_91067_, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Runs {@code work} on the server and waits for its answer. */
    private void server(Function<ServerLevel, String> work) {
        server(work, 30);
    }

    private void server(Function<ServerLevel, String> work, int seconds) {
        IntegratedServer server = mc().m_91092_();
        CompletableFuture<String> done = new CompletableFuture<>();
        server.execute(() -> {
            try {
                done.complete(work.apply(server.m_129783_()));
            } catch (Throwable t) {
                done.completeExceptionally(t);
            }
        });
        await("server", seconds, () -> {
            if (!done.isDone()) {
                return false;
            }
            String text = done.join();
            if (text != null) {
                log("  " + text);
            }
            return true;
        });
    }

    private static int i(String text) {
        return Integer.parseInt(text);
    }

    private static BlockPos pos(String[] a, int at) {
        return new BlockPos(Integer.parseInt(a[at]), Integer.parseInt(a[at + 1]), Integer.parseInt(a[at + 2]));
    }

    private void step() {
        ticks++;
        IntegratedServer running = mc().m_91092_();
        if (running != null && ticks % 5 == 0) {
            running.execute(() -> Stage.tick(running.m_129783_()));
        }
        try {
            if (until != null) {
                if (until.getAsBoolean()) {
                    until = null;
                } else if (System.currentTimeMillis() > deadline) {
                    until = null;
                    throw new IllegalStateException("timed out waiting for " + waitingFor);
                } else {
                    return;
                }
            }
            if (lines.isEmpty()) {
                if (script != null) {
                    log("END " + script);
                    script = null;
                }
                if (ticks % 10 == 0 && mc().m_91265_() == null) {
                    next();
                }
                return;
            }
            String line = lines.poll().trim();
            if (!line.isEmpty() && !line.startsWith("#")) {
                log("> " + line);
                run(line);
            }
        } catch (Throwable t) {
            log("FAILED " + t);
            for (StackTraceElement e : t.getStackTrace()) {
                log("    at " + e);
            }
            lines.clear();
        }
    }

    private void next() throws Exception {
        if (!Files.isDirectory(queue)) {
            return;
        }
        Path file;
        try (Stream<Path> files = Files.list(queue)) {
            file = files.filter(p -> p.toString().endsWith(".txt")).min(Comparator.naturalOrder()).orElse(null);
        }
        if (file == null) {
            return;
        }
        List<String> all = Files.readAllLines(file);
        Files.move(file, file.resolveSibling(file.getFileName() + "." + System.currentTimeMillis() + ".done"));
        // out of the way of whoever uses the computer: no window, no focus, no captured mouse
        GLFW.glfwHideWindow(mc().m_91268_().m_85439_());
        mc().f_91067_.m_91602_();
        script = file.getFileName().toString();
        log("BEGIN " + script);
        lines.addAll(all);
    }

    private void await(String what, int seconds, BooleanSupplier condition) {
        waitingFor = what;
        deadline = System.currentTimeMillis() + seconds * 1000L;
        until = condition;
    }

    private void later(Runnable task) {
        mc().m_6937_(task);
    }

    private void run(String line) throws Exception {
        String[] a = line.split("\\s+");
        String rest = line.substring(a[0].length()).trim();
        Minecraft mc = mc();
        switch (a[0]) {
            case "build" -> server(level -> Stage.build(level, a[1], pos(a, 2), Direction.valueOf(a[5].toUpperCase())));
            case "supply" -> server(level -> Stage.supply(level, pos(a, 1), a[4]));
            case "status" -> server(Stage::status);
            case "unsupply" -> Stage.clear();
            case "slot" -> server(level -> {
                Stage.slot(level, pos(a, 1), SlotRole.valueOf(a[4].toUpperCase()), Integer.parseInt(a[5]), Stage.stack(a[6], Integer.parseInt(a[7]), 0));
                return null;
            });
            case "put" -> server(level -> {
                ((net.minecraft.world.Container) level.m_7702_(pos(a, 1))).m_6836_(Integer.parseInt(a[4]),
                    Stage.stack(a[5], Integer.parseInt(a[6]), a.length > 7 ? Integer.parseInt(a[7]) : 0));
                return null;
            });
            case "give" -> server(level -> {
                level.m_6907_().get(0).m_150109_().m_6836_(Integer.parseInt(a[1]),
                    Stage.stack(a[2], Integer.parseInt(a[3]), a.length > 4 ? Integer.parseInt(a[4]) : 0));
                return null;
            });
            case "fly" -> {
                flying = null;
                nextFly = new Fly();
            }
            case "fk" -> nextFly.keys.add(Stream.of(a).skip(1).mapToDouble(Double::parseDouble).toArray());
            case "hold" -> flying = nextFly;
            case "go" -> {
                flown = false;
                flying = nextFly;
                flying.start();
            }
            case "flown" -> await("end of the camera path", 120, () -> flown);
            case "land" -> flying = null;
            case "shift" -> Held.shift = a[1].equals("on");
            case "mouse" -> mouse = a[1].equals("off") ? null : new double[] {Double.parseDouble(a[1]), Double.parseDouble(a[2])};
            case "pointer" -> {
                if (a[1].equals("off")) {
                    pointer = null;
                } else {
                    double[] at = Pointer.place(mc, a[1]);
                    pointer = new Pointer();
                    pointer.x = at[0];
                    pointer.y = at[1];
                    pointer.to(at[0], at[1], 0);
                }
            }
            case "glide" -> {
                double[] at = Pointer.place(mc, a[1]);
                pointer.to(at[0], at[1], Long.parseLong(a[2]));
                await("pointer", 30, () -> pointer.frame());
            }
            case "click" -> pointer.click(mc.f_91080_, a.length > 1 && a[1].equals("right") ? 1 : 0);
            case "guileft" -> Pointer.left(mc, Integer.parseInt(a[1]), a.length > 2);
            case "slots" -> log("  " + Pointer.slots(mc));
            case "backdrop" -> Held.backdrop = a[1].equals("off") ? 0 : (int) Long.parseLong(a[1], 16);
            case "hotbar" -> mc.f_91074_.m_150109_().f_35977_ = Integer.parseInt(a[1]);
            case "walk" -> mc.f_91066_.f_92085_.m_7249_(a[1].equals("on"));
            case "lang" -> {
                mc.f_91066_.f_92075_ = a[1];
                mc.m_91102_().m_264110_(a[1]);
                CompletableFuture<Void> loaded = mc.m_91391_();
                await("language", 180, () -> loaded.isDone() && mc().m_91265_() == null);
            }
            case "inventory" -> mc.m_91152_(new InventoryScreen(mc.f_91074_));
            case "size" -> {
                int w = Integer.parseInt(a[1]);
                int h = Integer.parseInt(a[2]);
                GLFW.glfwSetWindowSize(mc.m_91268_().m_85439_(), w, h);
                await("window size", 10, () -> mc().m_91385_().f_83915_ == w && mc().m_91385_().f_83916_ == h);
            }
            case "canvas" -> {
                // the picture may be larger than any window on this screen
                int w = Integer.parseInt(a[1]);
                int h = Integer.parseInt(a[2]);
                MCVer.resizeMainWindow(mc, w, h);
                later(() -> mc().m_5741_());
                await("canvas", 10, () -> mc().m_91385_().f_83915_ == w && mc().m_91385_().f_83916_ == h && mc().m_91268_().m_85441_() == w);
            }
            case "world" -> {
                flying = null;
                later(() -> mc().m_231466_().m_233133_(new TitleScreen(), rest));
                await("world", 120, () -> mc().f_91073_ != null && mc().f_91074_ != null && mc().m_91092_() != null
                    && mc().f_91080_ == null && mc().f_91074_.f_19797_ > 40);
            }
            case "newworld" -> {
                long seed = Long.parseLong(a[2]);
                later(() -> mc().m_231466_().m_233157_(a[1], new LevelSettings(a[1], GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(),
                    WorldDataConfiguration.f_244649_), new WorldOptions(seed, false, false), WorldPresets::m_246552_));
                await("new world", 240, () -> mc().f_91073_ != null && mc().f_91074_ != null && mc().m_91092_() != null
                    && mc().f_91080_ == null && mc().f_91074_.f_19797_ > 40);
            }
            case "record" -> ReplayMod.instance.getSettingsRegistry().set(Setting.RECORD_SINGLEPLAYER, a[1].equals("on"));
            case "view" -> mc.f_91066_.m_231984_().m_231514_(Integer.parseInt(a[1]));
            case "chunks" -> {
                long[] calm = {0};
                await("chunks", a.length > 1 ? Integer.parseInt(a[1]) : 90, () -> {
                    calm[0] = mc().f_91060_.m_109825_() ? calm[0] + 1 : 0;
                    return calm[0] > 40;
                });
            }
            case "immersive" -> {
                if (ImmersiveDisplay.enabled() != a[1].equals("on")) {
                    ImmersiveDisplay.toggle();
                }
            }
            case "survey" -> {
                ServerLevel level = mc.m_91092_().m_129783_();
                List<Long> seeds = Stream.of(a).skip(5).map(Long::parseLong).toList();
                CompletableFuture<String> done = new CompletableFuture<>();
                Thread worker = new Thread(() -> {
                    try {
                        done.complete(Survey.scan(level, dir.resolve("survey"), Integer.parseInt(a[1]), Integer.parseInt(a[2]),
                            Integer.parseInt(a[3]), Integer.parseInt(a[4]), seeds));
                    } catch (Throwable t) {
                        done.completeExceptionally(t);
                    }
                }, "FI trailer survey");
                worker.start();
                await("survey", 1200, () -> {
                    if (done.isDone()) {
                        log("  " + done.join());
                    }
                    return done.isDone();
                });
            }
            case "heights" -> server(level -> Land.heights(level, i(a[1]), i(a[2]), i(a[3]), i(a[4])), 120);
            case "dump" -> server(level -> {
                try {
                    return Land.dump(level, i(a[1]), i(a[2]), i(a[3]), i(a[4]), dir.resolve("survey").resolve(a[5]));
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            }, 240);
            case "fell" -> server(level -> "felled " + Land.fell(level, i(a[1]), i(a[2]), i(a[3]), i(a[4])), 120);
            case "pad" -> server(level -> Land.pad(level, i(a[1]), i(a[2]), i(a[3]), i(a[4]), i(a[5]), i(a[6]), line.hashCode()), 120);
            case "scatter" -> server(level -> Land.scatter(level, i(a[1]), i(a[2]), i(a[3]), i(a[4]), i(a[5]), a[6].split(","), line.hashCode()), 120);
            case "trail" -> server(level -> Land.trail(level, Stream.of(a).skip(3).mapToDouble(Double::parseDouble).toArray(), Double.parseDouble(a[1]), a[2],
                line.hashCode()), 120);
            case "ripen" -> server(level -> Land.ripen(level, i(a[1]), i(a[2]), i(a[3]), i(a[4]), i(a[5]), i(a[6]), a.length > 7 ? i(a[7]) : 100, line.hashCode()), 120);
            case "ground" -> {
                // ground x z <command with {y}, {y+1} ...>: y is the block above the ground there
                String command = rest.substring(a[1].length()).trim().substring(a[2].length()).trim();
                IntegratedServer server = mc.m_91092_();
                server(level -> {
                    int y = Land.height(level, i(a[1]), i(a[2])) + 1;
                    Matcher matcher = Pattern.compile("\\{y([+-]\\d+)?}").matcher(command);
                    String text = matcher.replaceAll(m -> String.valueOf(y + (m.group(1) == null ? 0 : Integer.parseInt(m.group(1)))));
                    server.m_129892_().m_230957_(server.m_129893_(), text);
                    return null;
                });
            }
            case "exec" -> {
                // exec <file>: server commands, one a line, all in one go; "@ x z <command with {y}>" puts it on the ground there
                List<String> commands = Files.readAllLines(Path.of(rest));
                IntegratedServer server = mc.m_91092_();
                server(level -> {
                    int done = 0;
                    StringBuilder none = new StringBuilder();
                    int failed = 0;
                    for (String command : commands) {
                        String text = command.trim();
                        if (text.isEmpty() || text.startsWith("#")) {
                            continue;
                        }
                        if (text.startsWith("@")) {
                            String[] parts = text.split("\\s+", 4);
                            int y = Land.height(level, i(parts[1]), i(parts[2])) + 1;
                            text = Pattern.compile("\\{y([+-]\\d+)?}").matcher(parts[3])
                                .replaceAll(m -> String.valueOf(y + (m.group(1) == null ? 0 : Integer.parseInt(m.group(1)))));
                        }
                        if (server.m_129892_().m_230957_(server.m_129893_(), text) == 0) {
                            if (failed++ < 6) {
                                none.append("\n      0: ").append(text, 0, Math.min(150, text.length()));
                            }
                        }
                        done++;
                    }
                    return "ran " + done + " commands, " + failed + " without effect" + none;
                }, 240);
            }
            case "leave" -> {
                Stage.clear();
                later(() -> {
                    mc().f_91073_.m_7462_();
                    mc().m_91320_(new TitleScreen());
                    mc().m_91152_(new TitleScreen());
                });
                await("title screen", 60, () -> mc().f_91073_ == null && mc().m_91092_() == null);
            }
            case "cmd" -> {
                IntegratedServer server = mc.m_91092_();
                server.execute(() -> server.m_129892_().m_230957_(server.m_129893_(), rest));
            }
            case "wait" -> {
                long end = ticks + Integer.parseInt(a[1]);
                await("ticks", 600, () -> ticks >= end);
            }
            case "at" -> {
                // at <ms>: goes on this long after the last mark
                long due = markedAt + Long.parseLong(a[1]) * 1_000_000L;
                await("moment", 120, () -> System.nanoTime() >= due);
            }
            case "hud" -> mc.f_91066_.f_92062_ = a[1].equals("off");
            case "fov" -> mc.f_91066_.m_231837_().m_231514_(Integer.parseInt(a[1]));
            case "guiscale" -> {
                mc.f_91066_.m_231928_().m_231514_(Integer.parseInt(a[1]));
                later(() -> mc().m_5741_());
            }
            case "swing" -> mc.f_91074_.m_6674_(InteractionHand.MAIN_HAND);
            case "use" -> {
                BlockPos pos = new BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
                Direction side = Direction.valueOf(a.length > 4 ? a[4].toUpperCase() : "NORTH");
                Vec3 at = new Vec3(pos.m_123341_() + 0.5, pos.m_123342_() + 0.5, pos.m_123343_() + 0.5);
                Object result = mc.f_91072_.m_233732_(mc.f_91074_, InteractionHand.MAIN_HAND, new BlockHitResult(at, side, pos, false));
                mc.f_91074_.m_6674_(InteractionHand.MAIN_HAND);
                log("  use -> " + result);
            }
            case "attack" -> {
                // one blow at a block: crops and flowers break at once
                BlockPos pos = pos(a, 1);
                log("  attack -> " + mc.f_91072_.m_105269_(pos, Direction.valueOf(a.length > 4 ? a[4].toUpperCase() : "UP")));
                mc.f_91072_.m_105276_();
                mc.f_91074_.m_6674_(InteractionHand.MAIN_HAND);
            }
            case "supersample" -> Held.supersample = Integer.parseInt(a[1]);
            case "sneak" -> mc.f_91066_.f_92090_.m_7249_(a[1].equals("on"));
            case "power" -> server(level -> Stage.power(level, pos(a, 1)));
            case "close" -> mc.f_91074_.m_6915_();
            case "state" -> log("  screen=" + mc.f_91080_ + " level=" + (mc.f_91073_ != null) + " fps=" + mc.m_260875_() + " " + heap()
                + (mc.f_91074_ == null ? "" : " pos=" + mc.f_91074_.m_20185_() + "," + mc.f_91074_.m_20186_() + "," + mc.f_91074_.m_20189_()));
            case "shot" -> {
                Path out = dir.resolve("shots").resolve(a[1] + ".png");
                Files.createDirectories(out.getParent());
                try (var image = net.minecraft.client.Screenshot.m_92279_(mc.m_91385_())) {
                    image.m_85056_(out.toFile());
                }
            }
            case "rec" -> {
                Path out = dir.resolve("video").resolve(a[1] + ".mp4");
                Files.createDirectories(out.getParent());
                recorder = new Recorder(ffmpeg(), out, mc.m_91385_().f_83915_ / Held.supersample, mc.m_91385_().f_83916_ / Held.supersample, a.length > 2 ? Integer.parseInt(a[2]) : 60,
                    a.length > 3 && a[3].equals("lossless"));
            }
            case "stop" -> {
                Recorder done = recorder;
                recorder = null;
                log("  " + done.finish());
            }
            case "saved" -> await("saved replay", 120, () -> {
                try (Stream<Path> files = Files.list(recordings().resolve("recording"))) {
                    return files.findAny().isEmpty();
                } catch (Exception e) {
                    return true;
                }
            });
            case "replay" -> {
                File file = a.length > 1 ? recordings().resolve(rest).toFile() : latest();
                log("  opening " + file.getName());
                later(() -> {
                    try {
                        ReplayModReplay.instance.startReplay(file);
                    } catch (Exception e) {
                        log("FAILED to open: " + e);
                    }
                });
                await("replay", 120, () -> handler() != null && mc().f_91073_ != null && mc().f_91074_ != null && mc().m_91265_() == null);
            }
            case "pause" -> handler().getReplaySender().setReplaySpeed(0);
            case "duration" -> log("  duration " + handler().getReplayDuration() + " ms");
            case "path" -> {
                path = new SPTimeline();
                span = null;
                path.setDefaultInterpolatorType(a.length > 1 ? InterpolatorType.valueOf(a[1]) : InterpolatorType.CATMULL_ROM);
            }
            case "mark" -> {
                var listener = ReplayModRecording.instance.getConnectionEventHandler().getPacketListener();
                listener.addMarker(a[1]);
                markedAt = System.nanoTime();
                log("  at " + listener.getCurrentDuration() + " ms");
            }
            case "marks" -> handler().getReplayFile().getMarkers().or(Set.of()).forEach(m -> log("  " + m.getName() + " " + m.getTime()));
            case "tk" -> {
                int at = time(a[2]);
                if (span == null) {
                    span = new int[] {at, at};
                }
                span[1] = at;
                path.addTimeKeyframe(Long.parseLong(a[1]), at);
            }
            // tod <from> [to]: the day time shown along the path, ticks; off: as recorded
            case "tod" -> Held.day(a[1].equals("off") ? null : new double[] {Double.parseDouble(a[1]), Double.parseDouble(a[a.length > 2 ? 2 : 1]), span[0], span[1]});
            case "inspect" -> server(level -> Stage.inspect(level, pos(a, 1)));
            case "pk" -> path.addPositionKeyframe(Long.parseLong(a[1]), Double.parseDouble(a[2]), Double.parseDouble(a[3]),
                Double.parseDouble(a[4]), Float.parseFloat(a[5]), Float.parseFloat(a[6]), a.length > 7 ? Float.parseFloat(a[7]) : 0F, -1);
            case "render" -> render(a);
            case "endreplay" -> {
                later(() -> {
                    try {
                        Held.day(null);
                        handler().endReplay();
                        mc().m_91152_(new TitleScreen());
                    } catch (Exception e) {
                        log("FAILED to end replay: " + e);
                    }
                });
                await("end of replay", 60, () -> handler() == null && mc().f_91073_ == null);
            }
            case "quit" -> {
                log("END " + script + " (quit)");
                script = null;
                lines.clear();
                mc.m_91395_();
            }
            default -> throw new IllegalArgumentException("unknown command " + a[0]);
        }
    }

    private static String heap() {
        Runtime r = Runtime.getRuntime();
        return "heap " + (r.totalMemory() - r.freeMemory() >> 20) + " of " + (r.totalMemory() >> 20) + " MB";
    }

    /** render name width height fps [antialiasing] */
    private void render(String[] a) throws Exception {
        Path out = dir.resolve("video").resolve(a[1] + ".mp4");
        Files.createDirectories(out.getParent());
        RenderSettings.EncodingPreset preset = RenderSettings.EncodingPreset.MP4_CUSTOM;
        RenderSettings settings = new RenderSettings(RenderSettings.RenderMethod.DEFAULT, preset, Integer.parseInt(a[2]), Integer.parseInt(a[3]),
            Integer.parseInt(a[4]), (int) Math.min(170L << 20, (60L << 20) * Integer.parseInt(a[2]) * Integer.parseInt(a[3]) * Integer.parseInt(a[4]) / (1920L * 1080 * 60)), out.toFile(), false, false, false, false, false, null, 360, 180, false, false, false,
            a.length > 5 ? RenderSettings.AntiAliasing.valueOf(a[5]) : RenderSettings.AntiAliasing.NONE, "", preset.getValue().replaceAll("-b:v\\s+\\S+", "-preset veryfast -crf 11"), false);
        ReplayHandler handler = handler();
        SPTimeline timeline = path;
        renderResult = null;
        ReplayMod.instance.runLaterWithoutLock(() -> {
            long start = System.currentTimeMillis();
            try {
                boolean ok = new VideoRenderer(settings, handler, timeline.getTimeline()).renderVideo();
                renderResult = "rendered ok=" + ok + " in " + (System.currentTimeMillis() - start) + " ms";
            } catch (Throwable t) {
                renderResult = "FAILED render " + t;
                log(Stream.of(t.getStackTrace()).limit(12).map(Object::toString).collect(Collectors.joining("\n    ")));
            }
        });
        await("render", 3600, () -> {
            if (renderResult == null) {
                return false;
            }
            log("  " + renderResult + " " + out.toFile().length() + " bytes, " + heap());
            return true;
        });
    }

    /** Replay milliseconds, or {@code @marker}, {@code @marker+500}. */
    private static int time(String text) throws Exception {
        if (!text.startsWith("@")) {
            return Integer.parseInt(text);
        }
        String[] parts = text.substring(1).split("(?=[+-])");
        for (Marker marker : handler().getReplayFile().getMarkers().or(Set.of())) {
            if (parts[0].equals(marker.getName())) {
                return marker.getTime() + (parts.length > 1 ? Integer.parseInt(parts[1]) : 0);
            }
        }
        throw new IllegalArgumentException("no marker " + text);
    }

    private static ReplayHandler handler() {
        return ReplayModReplay.instance.getReplayHandler();
    }

    private static Path recordings() {
        return FMLPaths.GAMEDIR.get().resolve("replay_recordings");
    }

    private static File latest() throws Exception {
        try (Stream<Path> files = Files.list(recordings())) {
            return files.filter(p -> p.toString().endsWith(".mcpr")).map(Path::toFile).max(Comparator.comparingLong(File::lastModified)).orElseThrow();
        }
    }

    private static Path ffmpeg() throws Exception {
        try (Stream<Path> files = Files.walk(FMLPaths.GAMEDIR.get().resolve("ffmpeg"))) {
            return files.filter(p -> p.getFileName().toString().equals("ffmpeg.exe")).findFirst().orElseThrow();
        }
    }
}
