package com.tonywww.foodindustrial.core.machine.entity;

import com.tonywww.foodindustrial.core.machine.MachinePerf;
import com.tonywww.foodindustrial.core.machine.block.MachineBlock;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.component.VentMode;
import com.tonywww.foodindustrial.core.machine.definition.MachineMode;
import com.tonywww.foodindustrial.core.machine.definition.TickPhase;
import com.tonywww.foodindustrial.core.machine.processing.MachineStatus;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.platform.fluid.PlatformFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * When a machine works (machines/02 §6.1, §6.2): a batch every 4 ticks on its type's phase, asleep until an event wakes
 * it or the next timer is due, and the block's {@code active} state with its 40-tick linger. A batch runs the machine's
 * work ({@link MachineBlockEntity#tickBatch}), vents gas, burns fuel and moves items and fluids automatically. A part of
 * {@link MachineBlockEntity}, which keeps the public methods and calls these.
 */
final class MachineScheduler {
    /** Ticks the block stays {@code active} after the last running batch. */
    private static final int ACTIVE_LINGER = 40;

    private final MachineBlockEntity machine;
    MachineStatus status = MachineStatus.WAITING;
    boolean sleeping;
    private long wakeAt = Long.MAX_VALUE;
    private long lastRunning = Long.MIN_VALUE / 2;

    MachineScheduler(MachineBlockEntity machine) {
        this.machine = machine;
    }

    void wake() {
        sleeping = false;
    }

    void serverTick() {
        long time = machine.getLevel().getGameTime();
        if ((time & 3) != machine.definition.phase().tick()) {
            return;
        }
        if (sleeping && time < wakeAt) {
            return;
        }
        if (MachinePerf.enabled()) {
            long start = System.nanoTime();
            batch(time);
            MachinePerf.record(machine.definition.id(), System.nanoTime() - start, sleeping);
        } else {
            batch(time);
        }
    }

    private void batch(long time) {
        sleeping = false;
        machine.conditions.refreshEnvironment(time);
        boolean vented = machine.settings.redstone.allows(machine.isPowered()) && vent(VentMode.ALL, time);
        status = machine.tickBatch(TickPhase.BATCH, time);
        if (status.running()) {
            lastRunning = time;
        } else if (machine.conditions.warm || machine.conditions.humid) {
            // the climate of a fermentation room counts only while it runs
            machine.conditions.warm = false;
            machine.conditions.humid = false;
            machine.markDirty();
        }
        if (status == MachineStatus.OUTPUT_FULL && machine.outputFluidsBlocked()) {
            vented |= vent(VentMode.OVERFLOW, time);
        }
        if (machine.heat != null && machine.heat.lit()) {
            machine.heat.burn(TickPhase.BATCH);
            machine.markUnsaved();
        }
        machine.toxicVenting.settle(time);
        machine.automation.autoIo(time);
        updateActive(time);
        machine.flushDirty();
        if (status.sleeps() && (machine.heat == null || !machine.heat.lit()) && !vented) {
            sleeping = true;
            wakeAt = nextTimer(time);
        }
    }

    void runBatches(int count) {
        long time = machine.getLevel().getGameTime();
        for (int i = 0; i < count; i++) {
            batch(time);
        }
    }

    /**
     * Vents up to {@link VentMode#PER_BATCH} mB of gas from each output tank switched to {@code mode}
     * (machines/03 §4) and notes a toxic gas for its harm (§4.1); returns whether anything was vented.
     */
    private boolean vent(VentMode mode, long time) {
        if (!machine.tanks.hasVents()) {
            return false;
        }
        boolean vented = false;
        for (int tank = machine.tanks.inputs(); tank < machine.tanks.size(); tank++) {
            FluidAmount fluid = machine.tanks.get(tank);
            if (machine.tanks.vent(tank) == mode && !fluid.isEmpty() && PlatformFluids.isGas(fluid.fluid())) {
                machine.tanks.drain(tank, Math.min(fluid.amount(), VentMode.PER_BATCH));
                machine.toxicVenting.vented(fluid.fluid(), time);
                vented = true;
            }
        }
        if (vented && machine.getLevel() instanceof ServerLevel server) {
            BlockPos pos = machine.ventPos();
            server.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 3, 0.2, 0.05, 0.2, 0.01);
        }
        return vented;
    }

    private long nextTimer(long time) {
        long next = Long.MAX_VALUE;
        MachineMode current = machine.mode();
        if (current != null && current.outdoors() && status == MachineStatus.MISSING) {
            next = Math.min(next, machine.conditions.environmentDue);
        }
        if (machine.getBlockState().getValue(MachineBlock.ACTIVE)) {
            next = Math.min(next, lastRunning + ACTIVE_LINGER);
        }
        if (machine.autoOutputsItems() && machine.inventory.any(SlotRole.OUTPUT)) {
            next = Math.min(next, machine.automation.pushItems.next());
        }
        if (machine.autoOutputsFluids() && machine.tanks.any(SlotRole.OUTPUT)) {
            next = Math.min(next, machine.automation.pushFluids.next());
        }
        return Math.max(next, time + 1);
    }

    private void updateActive(long time) {
        BlockState state = machine.getBlockState();
        if (!state.hasProperty(MachineBlock.ACTIVE)) {
            return;
        }
        boolean active = state.getValue(MachineBlock.ACTIVE);
        boolean running = status.running() || (machine.heat != null && machine.heat.lit());
        if (running && !active) {
            machine.getLevel().setBlock(machine.getBlockPos(), state.setValue(MachineBlock.ACTIVE, true), 3);
        } else if (!running && active && time - lastRunning >= ACTIVE_LINGER) {
            machine.getLevel().setBlock(machine.getBlockPos(), state.setValue(MachineBlock.ACTIVE, false), 3);
        }
    }
}
