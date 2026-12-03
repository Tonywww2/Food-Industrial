package com.tonywww.foodindustrial.core.machine.entity;

import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.definition.Climate;
import com.tonywww.foodindustrial.core.machine.definition.GasSupply;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.MachineMode;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.machine.definition.TickPhase;
import com.tonywww.foodindustrial.core.recipe.Capabilities;
import com.tonywww.foodindustrial.core.recipe.Environment;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.item.PlatformFuel;
import com.tonywww.foodindustrial.platform.machine.PlatformKinetics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

import java.util.function.BooleanSupplier;

/**
 * What a machine has to run besides its contents (I14, I15): the air intake (machines/03 §1), a gas supply in an input
 * tank (M14 nitrogen), the environment of an outdoors mode, the climate of a fermentation room (M06), the hand crank's
 * stored power and Create's drive (I25), the fire of its fuel (furnace rules, 2026-11-04), and the capabilities all of
 * this gives together with the mode and the modules. A part of {@link MachineBlockEntity}, which keeps the public
 * methods and calls these.
 */
final class MachineConditions {
    /** The Create integration's switch: whether Create's shafts drive hand-cranked machines; set by the integration. */
    private static BooleanSupplier createDrive = () -> false;

    private final MachineBlockEntity machine;
    Capabilities capabilities;
    /** Running ticks stored by the hand crank (manual machines). */
    int manualPower;
    /** Environment of the position while in an outdoors mode, and when to look again. */
    private Capabilities environment = Capabilities.NONE;
    long environmentDue;
    /** Climate of a fermentation room while it runs (M06). */
    boolean warm;
    boolean humid;
    /** Running ticks since the room last used water. */
    private int climateTicks;
    /** The air intake is open (machines/03 §1): the back face of a single block, an intake of a multiblock. */
    boolean airOpen;
    /** An input tank holds the machine's gas supply (M14 nitrogen), and running ticks since the last use. */
    boolean gasPresent;
    private int gasTicks;

    MachineConditions(MachineBlockEntity machine) {
        this.machine = machine;
    }

    void recomputeCapabilities() {
        MachineDefinition definition = machine.definition;
        Capabilities result = definition.capabilities();
        MachineMode current = machine.mode();
        if (definition.airIntake() && airOpen && !MachineDefinition.sealed(current)) {
            result = result.with(Capabilities.of(MachineDefinition.AIR));
        }
        if (definition.gas() != null && gasPresent) {
            result = result.with(Capabilities.of(definition.gas().capability()));
        }
        if (current != null) {
            result = result.with(current.capabilities());
            if (current.outdoors()) {
                result = result.with(environment);
            }
        }
        capabilities = result.with(machine.upgrades.moduleCapabilities()).with(machine.extraCapabilities());
    }

    /**
     * In an outdoors mode, looks at the environment of the position again every 20 ticks (as the T0
     * passive devices); a change re-matches the recipe.
     */
    void refreshEnvironment(long time) {
        MachineMode current = machine.mode();
        if (current == null || !current.outdoors() || time < environmentDue) {
            return;
        }
        environmentDue = time + TickPhase.PASSIVE_BATCH;
        Capabilities now = Environment.at(machine.getLevel(), machine.getBlockPos());
        if (!now.equals(environment)) {
            environment = now;
            recomputeCapabilities();
            machine.inputsChanged();
        }
    }

    // ---- air, gas and speed (I15) ----

    int speedPermille() {
        return (int) Math.min(Integer.MAX_VALUE, (long) machine.upgrades.speedPermille() * machine.structureSpeedPermille() / 1000L);
    }

    void refreshAir() {
        if (!machine.definition.airIntake() || machine.getLevel() == null || machine.getLevel().isClientSide()) {
            return;
        }
        boolean now = machine.checkAir();
        if (now != airOpen) {
            airOpen = now;
            recomputeCapabilities();
            machine.inputsChanged();
            machine.markDirty();
            machine.wake();
        }
    }

    void refreshGas() {
        GasSupply supply = machine.definition.gas();
        if (supply == null) {
            return;
        }
        boolean now = gasTank(supply) >= 0;
        if (now != gasPresent) {
            gasPresent = now;
            recomputeCapabilities();
        }
    }

    int gasTank(GasSupply supply) {
        for (int tank = 0; tank < machine.tanks.inputs(); tank++) {
            FluidAmount fluid = machine.tanks.get(tank);
            if (!fluid.isEmpty() && fluid.amount() >= supply.amount()
                && PlatformTags.fluidId(fluid.fluid()).equals(supply.fluid())) {
                return tank;
            }
        }
        return -1;
    }

    void gasBatch(int delta) {
        GasSupply supply = machine.definition.gas();
        if (supply == null) {
            return;
        }
        gasTicks += delta;
        if (gasTicks >= supply.interval()) {
            gasTicks -= supply.interval();
            int tank = gasTank(supply);
            if (tank >= 0) {
                machine.tanks.drain(tank, supply.amount());
            }
        }
    }

    // ---- manual power and climate (I14) ----

    boolean crank() {
        if (machine.definition.power() != PowerKind.MANUAL || manualPower >= PowerKind.MANUAL_MAX) {
            return false;
        }
        manualPower = Math.min(PowerKind.MANUAL_MAX, manualPower + PowerKind.MANUAL_PER_TURN);
        machine.markDirty();
        machine.wake();
        machine.flushDirty();
        return true;
    }

    static void setCreateDrive(BooleanSupplier enabled) {
        createDrive = enabled;
    }

    int drivePermille() {
        if (machine.definition.power() != PowerKind.MANUAL || machine.getLevel() == null || !createDrive.getAsBoolean()) {
            return 0;
        }
        float rpm = PlatformKinetics.speedAt(machine.getLevel(), machine.getBlockPos().above());
        return rpm <= 0 ? 0 : (int) Math.min(4000L, Math.round(rpm * 1000.0 / 32.0));
    }

    int takeManualPower(int ticks) {
        int taken = Math.min(ticks, manualPower);
        if (taken > 0) {
            manualPower -= taken;
            machine.markUnsaved();
        }
        return taken;
    }

    boolean climateBatch(int delta) {
        Climate climate = machine.definition.climate();
        if (climate == null) {
            return false;
        }
        boolean wasWarm = warm;
        boolean wasHumid = humid;
        warm = fireForRecipe();
        int waterTank = -1;
        for (int tank = 0; tank < machine.tanks.inputs() && waterTank < 0; tank++) {
            FluidAmount fluid = machine.tanks.get(tank);
            if (!fluid.isEmpty() && fluid.fluid() == Fluids.WATER && fluid.amount() >= climate.water()) {
                waterTank = tank;
            }
        }
        humid = waterTank >= 0;
        climateTicks += delta;
        if (climateTicks >= climate.interval()) {
            climateTicks -= climate.interval();
            if (humid) {
                machine.tanks.drain(waterTank, climate.water());
            }
        }
        if (warm != wasWarm || humid != wasHumid) {
            machine.markDirty();
        }
        return warm && humid;
    }

    // ---- fuel ----

    boolean fireForRecipe() {
        if (machine.heat == null || machine.heat.lit()) {
            return machine.heat != null;
        }
        for (int i = 0; i < machine.inventory.count(SlotRole.FUEL); i++) {
            int slot = machine.inventory.slot(SlotRole.FUEL, i);
            ItemStack fuel = machine.inventory.get(slot);
            int ticks = PlatformFuel.burnTime(machine.getLevel(), fuel);
            if (ticks > 0) {
                machine.inventory.set(slot, PlatformFuel.afterBurning(fuel));
                machine.heat.light(ticks);
                return true;
            }
        }
        return false;
    }
}
