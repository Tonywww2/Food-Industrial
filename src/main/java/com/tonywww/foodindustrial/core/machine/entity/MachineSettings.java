package com.tonywww.foodindustrial.core.machine.entity;

import com.tonywww.foodindustrial.core.data.DataReader;
import com.tonywww.foodindustrial.core.machine.component.RedstoneControl;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.component.VentMode;
import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.core.quality.FlavorType;
import com.tonywww.foodindustrial.core.quality.Flavors;
import com.tonywww.foodindustrial.core.quality.QualityRules;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The settings a player makes on a machine (machines/04 §1, §4, also used by the configuration screens, I10):
 * redstone control, mode, the flavour type of the machines that choose one (I48, 2026-11-19, user), side and
 * automation changes, venting switches, slot and tank locks, and the device wrench's turn. A part of
 * {@link MachineBlockEntity}, which keeps the public methods and calls these; {@link MachinePersistence} saves and
 * loads the settings.
 */
final class MachineSettings {
    private final MachineBlockEntity machine;
    RedstoneControl redstone = RedstoneControl.IGNORE;
    int mode;
    /** Flavour type the machine makes: {@code -1} automatic, else a {@link FlavorType} ordinal. */
    int flavorTarget = -1;

    MachineSettings(MachineBlockEntity machine) {
        this.machine = machine;
    }

    void setRedstone(RedstoneControl value) {
        redstone = value;
        machine.settingsChanged();
    }

    void setMode(int index) {
        if (machine.definition.modes().isEmpty()) {
            return;
        }
        mode = Math.floorMod(index, machine.definition.modes().size());
        machine.conditions.environmentDue = 0;
        machine.recomputeCapabilities();
        machine.modeChanged();
        machine.settingsChanged();
    }

    void sidesChanged() {
        machine.invalidateStorage();
        machine.views.clear();
        machine.automation.pushItems.reset();
        machine.automation.pushFluids.reset();
        machine.automation.pullItems.reset();
        machine.automation.pullFluids.reset();
        machine.settingsChanged();
    }

    void setFlavorTarget(int target) {
        if (!machine.definition.choosesFlavor()) {
            return;
        }
        flavorTarget = target < 0 || target >= FlavorType.values().length ? -1 : target;
        machine.inputsChanged();
        machine.settingsChanged();
    }

    /**
     * Why the machine does not run a flavouring recipe: it makes a flavouring (or the coarse emulsion of one) of another
     * type than the one set, or on "automatic" than the first group of the first flavouring material in the inputs.
     */
    @Nullable
    String flavorLacking(ProcessRecipe recipe) {
        if (!machine.definition.choosesFlavor() || recipe.outputs().isEmpty()) {
            return null;
        }
        ProcessOutput main = recipe.outputs().get(0);
        FlavorType made = main.isFluid() ? Flavors.typeOfPremix(main.fluid()) : Flavors.type(main.item());
        if (made == null) {
            return null;
        }
        FlavorType wanted = flavorTarget >= 0 ? FlavorType.values()[flavorTarget] : Flavors.autoType(inputMaterials());
        return made == wanted ? null : "gui.foodindustrial.need.flavor_target";
    }

    /** Materials (plain ids) of the input slots, then the input tanks, in order. */
    private List<String> inputMaterials() {
        List<String> materials = new ArrayList<>();
        for (int i = 0; i < machine.inventory.count(SlotRole.INPUT); i++) {
            String material = QualityRules.material(machine.inventory.get(SlotRole.INPUT, i));
            if (material != null) {
                materials.add(material);
            }
        }
        for (int i = 0; i < machine.tanks.inputs(); i++) {
            FluidAmount fluid = machine.tanks.get(i);
            if (!fluid.isEmpty()) {
                String material = QualityRules.plain(Purity.materialOf(fluid.fluid()));
                if (material != null) {
                    materials.add(material);
                }
            }
        }
        return materials;
    }

    void setVent(int tank, VentMode mode) {
        if (tank >= machine.tanks.inputs() && tank < machine.tanks.size()) {
            machine.tanks.setVent(tank, mode);
            machine.settingsChanged();
        }
    }

    void applyConfig(DataReader in) {
        machine.loadConfig(in);
        machine.modeChanged();
        machine.inputsChanged();
        machine.sidesChanged();
    }

    // ---- player actions (machines/04 §1, §4) ----

    void toggleSlotLock(int slot, ItemStack carried) {
        if (slot < 0 || slot >= machine.inventory.size() || machine.inventory.role(slot) != SlotRole.INPUT) {
            return;
        }
        if (!machine.inventory.lock(slot).isEmpty()) {
            machine.inventory.setLock(slot, ItemStack.EMPTY);
        } else {
            ItemStack current = machine.inventory.get(slot);
            machine.inventory.setLock(slot, current.isEmpty() ? carried : current);
        }
        machine.flushDirty();
    }

    void lockSlotTo(int slot, ItemStack item) {
        if (slot < 0 || slot >= machine.inventory.size() || machine.inventory.role(slot) != SlotRole.INPUT || item.isEmpty()) {
            return;
        }
        ItemStack lock = item.copy();
        lock.setCount(1);
        machine.inventory.setLock(slot, lock);
        machine.flushDirty();
    }

    void lockTankTo(int tank, FluidAmount fluid) {
        if (tank < 0 || tank >= machine.tanks.size() || fluid.isEmpty()) {
            return;
        }
        machine.tanks.setLock(tank, fluid);
        machine.flushDirty();
    }

    void toggleTankLock(int tank, FluidAmount carried) {
        if (tank < 0 || tank >= machine.tanks.size()) {
            return;
        }
        if (!machine.tanks.lock(tank).isEmpty()) {
            machine.tanks.setLock(tank, FluidAmount.EMPTY);
        } else {
            FluidAmount current = machine.tanks.get(tank);
            machine.tanks.setLock(tank, current.isEmpty() ? carried : current);
        }
        machine.flushDirty();
    }

    void rotate() {
        BlockState state = machine.getBlockState();
        if (!state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return;
        }
        machine.getLevel().setBlock(machine.getBlockPos(), state.rotate(Rotation.CLOCKWISE_90), 3);
        machine.refreshAir();
        machine.sidesChanged();
        machine.flushDirty();
    }
}
