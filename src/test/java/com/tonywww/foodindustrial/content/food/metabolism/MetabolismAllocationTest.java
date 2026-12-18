package com.tonywww.foodindustrial.content.food.metabolism;

import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;

import static com.tonywww.foodindustrial.content.food.metabolism.MetabolismRules.HOUR;
import static com.tonywww.foodindustrial.content.food.metabolism.MetabolismState.ALL_NUTRIENTS;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * The settlement path allocates nothing (I35: "结算路径不分配对象", machines/02 §6): the state's part of a player's
 * settlement every 20 ticks, measured with the JVM's per-thread allocation counter instead of a JFR recording. One object
 * per call would show as megabytes over the calls made here.
 */
class MetabolismAllocationTest {
    private static final int CALLS = 200_000;
    /** Bytes the measurement may show beyond its own baseline: far below one object per call. */
    private static final long SLACK = 4_096;

    private static long settle(MetabolismState state, Substance[] substances, long[] time) {
        long sum = 0;
        time[0] += 20;
        // what Metabolism.settle and the view ask of the state for one player
        long elapsed = state.elapsed(time[0], time[0]);
        state.advance(elapsed, 1.05, true, ALL_NUTRIENTS);
        state.advance(elapsed, true, ALL_NUTRIENTS);
        state.addSunlight(20);
        for (Substance substance : substances) {
            int tier = state.tier(substance, true, ALL_NUTRIENTS);
            sum += tier;
            if (substance.nutrient()) {
                sum += state.deficientFor(substance) + state.excessLeft(substance, tier);
            }
        }
        return sum + (long) state.sugarInWindow() + state.sugarEnduranceLeft();
    }

    @Test
    void settlingAllocatesNothing() {
        java.lang.management.ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        assumeTrue(bean instanceof com.sun.management.ThreadMXBean, "no per-thread allocation counter in this JVM");
        com.sun.management.ThreadMXBean threads = (com.sun.management.ThreadMXBean) bean;
        assumeTrue(threads.isThreadAllocatedMemorySupported(), "per-thread allocation counting is not supported");
        threads.setThreadAllocatedMemoryEnabled(true);

        MetabolismState state = new MetabolismState();
        // something in every part the settlement touches: the caffeine, alcohol and nitrite decay, the sugar window with
        // expiring servings, the impurity, nutrients running out
        double[] nutrients = new double[MetabolismState.NUTRIENTS];
        nutrients[Substance.VITAMIN_C.nutrientIndex()] = 50;
        for (int i = 0; i < 40; i++) {
            state.intake(80, 2, 12, 1, nutrients, 0, 5, true, ALL_NUTRIENTS);
            state.advance(HOUR / 8, true, ALL_NUTRIENTS);
        }
        state.startTiming(0, 0);
        Substance[] substances = Substance.values();
        long[] time = {0};
        long sink = 0;
        // warm up, so the measured calls run compiled
        for (int i = 0; i < CALLS; i++) {
            sink += settle(state, substances, time);
        }

        long id = Thread.currentThread().getId();
        long before = threads.getThreadAllocatedBytes(id);
        long baseline = threads.getThreadAllocatedBytes(id) - before;
        long start = threads.getThreadAllocatedBytes(id);
        for (int i = 0; i < CALLS; i++) {
            sink += settle(state, substances, time);
        }
        long allocated = threads.getThreadAllocatedBytes(id) - start - baseline;
        assertTrue(allocated <= SLACK, CALLS + " settlements allocated " + allocated + " bytes (" + sink + ")");
    }
}
