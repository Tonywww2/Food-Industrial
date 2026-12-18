package com.tonywww.foodindustrial.dev.gametest;

import com.tonywww.foodindustrial.platform.dev.GameTestContext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * The steps of a GameTest, run one after another on the game's ticks: an action runs once, a wait holds until its
 * condition is true and fails the test with what it waited for when that takes longer than its limit. After the last
 * step the test passes.
 */
final class Steps {
    private record Step(String what, Runnable action, BooleanSupplier until, int limit, Supplier<String> detail) {
    }

    private final GameTestContext context;
    private final List<Step> steps = new ArrayList<>();
    private int index;
    private long waitingSince = -1;
    private boolean done;

    Steps(GameTestContext context) {
        this.context = context;
    }

    /** An action, run once. */
    Steps run(Runnable action) {
        steps.add(new Step("", action, null, 0, () -> ""));
        return this;
    }

    /** Waits until {@code condition} holds, at most {@code limit} ticks. */
    Steps waitUntil(String what, int limit, BooleanSupplier condition) {
        return waitUntil(what, limit, condition, () -> "");
    }

    /** Waits like {@link #waitUntil(String, int, BooleanSupplier)}; a failure adds {@code detail} (the machine's state). */
    Steps waitUntil(String what, int limit, BooleanSupplier condition, Supplier<String> detail) {
        steps.add(new Step(what, null, condition, limit, detail));
        return this;
    }

    /** Lets {@code ticks} ticks pass. */
    Steps idle(int ticks) {
        long[] until = {-1};
        steps.add(new Step("", () -> until[0] = context.tick() + ticks, null, 0, () -> ""));
        return waitUntil(ticks + " ticks", ticks + 1, () -> context.tick() >= until[0]);
    }

    /** Starts running the steps on the test's ticks. */
    void start() {
        context.everyTick(this::tick);
    }

    private void tick() {
        if (done) {
            return;
        }
        while (index < steps.size()) {
            Step step = steps.get(index);
            if (step.action() != null) {
                step.action().run();
                index++;
                continue;
            }
            if (waitingSince < 0) {
                waitingSince = context.tick();
            }
            if (step.until().getAsBoolean()) {
                index++;
                waitingSince = -1;
                continue;
            }
            if (context.tick() - waitingSince > step.limit()) {
                done = true;
                String detail = step.detail().get();
                throw context.fail("waited " + step.limit() + " ticks for: " + step.what() + (detail.isEmpty() ? "" : "; " + detail));
            }
            return;
        }
        done = true;
        context.succeed();
    }
}
