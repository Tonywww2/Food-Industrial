package com.tonywww.foodindustrial.dev.gametest;

/**
 * The mod's GameTests (D9, 2026-12-15): the T2 food lines of I42, the automation of the T1 food machines of I41, the
 * toxic venting and the drinking animation of I56, and what vanilla does with the mod's blocks, items and fluids, declared
 * here and run by {@code platform.dev.PlatformGameTests} on every node ({@code runGameTestServer}). With the system
 * property {@code foodindustrial.bench.metabolism} the allocation check of I35's settlement path runs instead, alone
 * ({@link MetabolismBench}).
 */
public final class GameTests {
    private GameTests() {
    }

    /** Declares the tests; called by the development content during mod construction. */
    public static void bootstrap() {
        if (MetabolismBench.wanted()) {
            // the allocation check of I35's settlement path runs alone, only when asked for
            MetabolismBench.register();
            return;
        }
        KitchenLineTests.register();
        KitchenMachineTests.register();
        HazardTests.register();
        WorldTests.register();
    }
}
