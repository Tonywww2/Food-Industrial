package com.tonywww.foodindustrial.dev.gametest;

import com.tonywww.foodindustrial.content.food.metabolism.Metabolism;
import com.tonywww.foodindustrial.content.food.metabolism.MetabolismState;
import com.tonywww.foodindustrial.content.food.metabolism.Substance;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.dev.GameTestContext;
import com.tonywww.foodindustrial.platform.dev.PlatformGameTests;
import net.minecraft.server.level.ServerPlayer;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;

/**
 * Allocation check of the metabolism's whole settlement path (I35: attribute modifiers, sync and view), with server players
 * logged in through connections made in code ({@link GameTestContext#connectedPlayer}). The test ticks them as the server
 * ticks a connected player, so the settlement runs from the player tick event every 20 ticks as in play; a loop also
 * settles them directly {@link #LOOP} times per tick, so that an allocation of the path stands out in a JFR allocation
 * recording made during the window. At the end the JVM's per-thread allocation counter measures {@link #COUNTED} direct
 * settlements of an idle player and of one with tiers. Six players are idle (a new player's state), two have caffeine,
 * alcohol and impurity in tiers that wear off during the run.
 * <p>
 * Declared only when the system property {@link #PROPERTY} is set, and then alone (it runs for about 110 s); the results go
 * to the log. Steps and results: I35, "整条结算路径" (2026-12-16).
 */
final class MetabolismBench {
    /** System property that declares this test instead of the normal ones. */
    static final String PROPERTY = "foodindustrial.bench.metabolism";
    private static final int IDLE = 6;
    private static final int BUSY = 2;
    /** Ticks before the window (log line "window start"): players settle, the code is compiled. */
    private static final int WARMUP = 600;
    /** Wall-clock length of the window for the JFR recording (the test server ticks as fast as it can). */
    private static final long WINDOW_NANOS = 70_000_000_000L;
    /** The test's time limit, far beyond the window at any tick rate seen. */
    private static final int MAX_TICKS = 400_000;
    /** Direct settlements per tick, spread over the players, from tick {@link #LOOP_FROM}. */
    private static final int LOOP = 4_000;
    private static final int LOOP_FROM = 100;
    /** Direct settlements per player measured with the allocation counter. */
    private static final int COUNTED = 200_000;

    private MetabolismBench() {
    }

    static boolean wanted() {
        return Boolean.getBoolean(PROPERTY);
    }

    static void register() {
        PlatformGameTests.register("i35/settlement_allocation", MAX_TICKS, MetabolismBench::run);
    }

    private static void run(GameTestContext context) {
        List<ServerPlayer> players = new ArrayList<>();
        for (int i = 0; i < IDLE + BUSY; i++) {
            ServerPlayer player = context.connectedPlayer("fi-bench-" + i, i, 0, 4);
            if (i >= IDLE) {
                MetabolismState state = Metabolism.state(player);
                state.set(Substance.CAFFEINE, 150);
                state.set(Substance.ALCOHOL, 0.08);
                state.set(Substance.IMPURITY, 40);
                Metabolism.changed(player);
            }
            players.add(player);
        }
        long start = context.tick();
        long[] window = {0, 0};
        // the idle players' first settlement in each tick of the window: time has passed since the last one (one tick), so
        // the clocks, the reserves and the sunlight check run as in a settlement of play. Measured per tick as one block,
        // less an empty pair of counter reads right after (the counter's own allocation, which varies by tens of bytes):
        // net bytes, settlements, ticks whose block came out more than 64 bytes over, and the most a block came out over
        long[] passing = {0, 0, 0, 0};
        boolean[] done = {false};
        context.everyTick(() -> {
            if (done[0]) {
                return;
            }
            long tick = context.tick() - start;
            for (ServerPlayer player : players) {
                player.doTick();
            }
            if (tick > WARMUP) {
                long before = allocated();
                for (int i = 0; i < IDLE; i++) {
                    ServerPlayer player = players.get(i);
                    Metabolism.settle(player, Metabolism.state(player), false);
                }
                long block = allocated() - before;
                long net = block - overhead();
                passing[0] += net;
                passing[1] += IDLE;
                if (net > 64) {
                    passing[2]++;
                    passing[3] = Math.max(passing[3], net);
                }
            }
            if (tick >= LOOP_FROM) {
                for (int i = 0; i < LOOP; i++) {
                    ServerPlayer player = players.get(i % players.size());
                    Metabolism.settle(player, Metabolism.state(player), false);
                }
            }
            if (tick == WARMUP) {
                window[0] = System.nanoTime();
                window[1] = tick;
                ModInfo.LOGGER.info("FI-BENCH metabolism window start ({} s)", WINDOW_NANOS / 1_000_000_000L);
            } else if (tick > WARMUP && System.nanoTime() - window[0] >= WINDOW_NANOS) {
                done[0] = true;
                ModInfo.LOGGER.info("FI-BENCH metabolism window end after {} ticks", tick - window[1]);
                ModInfo.LOGGER.info("FI-BENCH metabolism time passing: idle players {} bytes net over {} settlements; {} ticks over 64 bytes, at most {}",
                    passing[0], passing[1], passing[2], passing[3]);
                ModInfo.LOGGER.info("FI-BENCH metabolism counted: idle player {} bytes, player with tiers {} bytes, over {} settlements each",
                    counted(players.get(0)), counted(players.get(IDLE)), COUNTED);
                for (ServerPlayer player : players) {
                    context.level().getServer().getPlayerList().remove(player);
                }
                context.succeed();
            }
        });
    }

    /** The server thread's allocated bytes so far (−1 where the JVM cannot count). */
    private static long allocated() {
        java.lang.management.ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        if (!(bean instanceof com.sun.management.ThreadMXBean threads) || !threads.isThreadAllocatedMemorySupported()) {
            return -1;
        }
        threads.setThreadAllocatedMemoryEnabled(true);
        return threads.getThreadAllocatedBytes(Thread.currentThread().getId());
    }

    /** Bytes two reads of the counter in a row show (what {@link #allocated} itself costs). */
    private static long overhead() {
        long before = allocated();
        return allocated() - before;
    }

    /** Bytes the server thread allocates in {@link #COUNTED} direct settlements of {@code player} (after as many to warm up). */
    private static long counted(ServerPlayer player) {
        java.lang.management.ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        if (!(bean instanceof com.sun.management.ThreadMXBean threads) || !threads.isThreadAllocatedMemorySupported()) {
            return -1;
        }
        threads.setThreadAllocatedMemoryEnabled(true);
        MetabolismState state = Metabolism.state(player);
        for (int i = 0; i < COUNTED; i++) {
            Metabolism.settle(player, state, false);
        }
        long id = Thread.currentThread().getId();
        long before = threads.getThreadAllocatedBytes(id);
        long baseline = threads.getThreadAllocatedBytes(id) - before;
        long begin = threads.getThreadAllocatedBytes(id);
        for (int i = 0; i < COUNTED; i++) {
            Metabolism.settle(player, state, false);
        }
        return threads.getThreadAllocatedBytes(id) - begin - baseline;
    }
}
