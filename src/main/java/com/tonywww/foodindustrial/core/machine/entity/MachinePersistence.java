package com.tonywww.foodindustrial.core.machine.entity;

import com.tonywww.foodindustrial.core.data.DataReader;
import com.tonywww.foodindustrial.core.data.DataWriter;
import com.tonywww.foodindustrial.core.machine.component.RedstoneControl;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.quality.FlavorType;

/**
 * How a machine is saved and loaded: the contents of its components, the hand crank's stored power and the settings a
 * player made (machines/04 §4), which a dismantled machine's item and a redprint carry too. Settings are written only
 * when not default, so dismantled machines with default settings still stack. A part of {@link MachineBlockEntity};
 * processing machines add their recipe progress on top.
 */
final class MachinePersistence {
    private final MachineBlockEntity machine;

    MachinePersistence(MachineBlockEntity machine) {
        this.machine = machine;
    }

    void save(DataWriter out) {
        machine.inventory.save(out);
        machine.tanks.save(out);
        if (machine.energy != null) {
            machine.energy.save(out);
        }
        if (machine.heat != null) {
            machine.heat.save(out);
        }
        if (machine.conditions.manualPower > 0) {
            out.putInt("ManualPower", machine.conditions.manualPower);
        }
        machine.catalysts.save(out);
        machine.saveConfig(out);
    }

    void load(DataReader in) {
        machine.inventory.load(in);
        machine.tanks.load(in);
        if (machine.energy != null) {
            machine.energy.load(in);
        }
        if (machine.heat != null) {
            machine.heat.load(in);
        }
        machine.conditions.manualPower = Math.max(0, Math.min(PowerKind.MANUAL_MAX, in.getInt("ManualPower", 0)));
        machine.catalysts.load(in);
        machine.loadConfig(in);
        machine.views.clear();
    }

    void saveConfig(DataWriter out) {
        MachineSettings settings = machine.settings;
        machine.sides.save(out);
        if (settings.redstone != RedstoneControl.IGNORE) {
            out.putByte("Redstone", (byte) settings.redstone.ordinal());
        }
        if (settings.mode != 0) {
            out.putInt("Mode", machine.definition.savedModes().save(settings.mode));
        }
        if (settings.flavorTarget >= 0) {
            out.putInt("FlavorTarget", settings.flavorTarget);
        }
        machine.inventory.saveLocks(out);
        machine.tanks.saveLocks(out);
        machine.tanks.saveVents(out);
    }

    void loadConfig(DataReader in) {
        MachineSettings settings = machine.settings;
        machine.sides.load(in);
        machine.sides.clampTanks(machine.tanks.inputs(), machine.tanks.outputs());
        settings.redstone = RedstoneControl.byIndex(in.getByte("Redstone", (byte) 0));
        // by saved number: a retired mode reads back as the first one (I56)
        settings.mode = machine.definition.savedModes().load(in.getInt("Mode", 0));
        int target = in.getInt("FlavorTarget", -1);
        settings.flavorTarget = machine.definition.choosesFlavor() && target >= 0 && target < FlavorType.values().length ? target : -1;
        machine.inventory.loadLocks(in);
        machine.tanks.loadLocks(in);
        machine.tanks.loadVents(in);
        machine.recomputeCapabilities();
    }

    boolean hasDefaultConfig() {
        MachineSettings settings = machine.settings;
        return machine.sides.isDefault() && settings.redstone == RedstoneControl.IGNORE && settings.mode == 0 && settings.flavorTarget < 0
            && !machine.inventory.hasLocks() && !machine.tanks.hasLocks() && !machine.tanks.hasVents();
    }
}
