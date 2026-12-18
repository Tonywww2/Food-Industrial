package com.tonywww.foodindustrial.core.machine.entity;

import com.tonywww.foodindustrial.core.machine.component.SideConfig;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.storage.EnergyStore;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.storage.FluidTanks;
import com.tonywww.foodindustrial.core.storage.ItemSlots;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/**
 * The slots and tanks of a machine as automation sees them through each face ({@code StorageHost}, exposed by
 * {@code platform.machine.PlatformMachineCapabilities}): the face's mode decides what goes in and out, its output scope
 * which output slots it serves, its tank choice which tanks. One view per face (and one for no face), made on first use
 * and dropped when the sides change or the machine loads. A part of {@link MachineBlockEntity}; multiblock controllers
 * make their port views here too.
 */
final class MachineViews {
    private final MachineBlockEntity machine;
    private final ItemSlots[] itemViews = new ItemSlots[7];
    private final FluidTanks[] fluidViews = new FluidTanks[7];

    MachineViews(MachineBlockEntity machine) {
        this.machine = machine;
    }

    /** Drops the views made so far (the sides changed, or the machine loaded). */
    void clear() {
        Arrays.fill(itemViews, null);
        Arrays.fill(fluidViews, null);
    }

    @Nullable
    ItemSlots itemsFor(@Nullable Direction side) {
        int index = side == null ? 6 : side.ordinal();
        SideConfig.Face face = side == null ? null : SideConfig.Face.of(side, machine.facing());
        SideConfig.Mode mode = face == null ? SideConfig.Mode.BOTH : machine.sides.items(face);
        if (mode == SideConfig.Mode.OFF || machine.inventory.size() == 0) {
            return null;
        }
        ItemSlots view = itemViews[index];
        if (view == null) {
            view = new ItemView(mode, face == null ? SideConfig.OutputScope.ALL : machine.sides.itemScope(face));
            itemViews[index] = view;
        }
        return view;
    }

    @Nullable
    FluidTanks fluidsFor(@Nullable Direction side) {
        int index = side == null ? 6 : side.ordinal();
        SideConfig.Face face = side == null ? null : SideConfig.Face.of(side, machine.facing());
        SideConfig.Mode mode = face == null ? SideConfig.Mode.BOTH : machine.sides.fluids(face);
        if (mode == SideConfig.Mode.OFF || machine.tanks.size() == 0) {
            return null;
        }
        FluidTanks view = fluidViews[index];
        if (view == null) {
            view = new FluidView(mode, face == null ? SideConfig.ALL_TANKS : machine.sides.fluidInputTank(face),
                face == null ? SideConfig.ALL_TANKS : machine.sides.fluidOutputTank(face));
            fluidViews[index] = view;
        }
        return view;
    }

    @Nullable
    EnergyStore energyFor(@Nullable Direction side) {
        if (machine.energy == null || (side != null && machine.sides.closed(SideConfig.Face.of(side, machine.facing())))) {
            return null;
        }
        return machine.energy;
    }

    /** Item slots as a face (or a multiblock's port) in {@code mode} with output scope {@code scope} shows them. */
    ItemSlots itemView(SideConfig.Mode mode, SideConfig.OutputScope scope) {
        return new ItemView(mode, scope);
    }

    /** Tanks as a face (or a multiblock's port) in {@code mode} shows them; {@code SideConfig.ALL_TANKS} for every tank. */
    FluidTanks fluidView(SideConfig.Mode mode, int inputTank, int outputTank) {
        return new FluidView(mode, inputTank, outputTank);
    }

    /** Whether an output face with {@code scope} serves output slot {@code slot}. */
    boolean scopeAllows(SideConfig.OutputScope scope, int slot) {
        return switch (scope) {
            case ALL -> true;
            case MAIN -> machine.inventory.outputServes(slot, true);
            case BYPRODUCT -> machine.inventory.outputServes(slot, false);
        };
    }

    /** Item slots as one face of automation sees them. */
    private final class ItemView implements ItemSlots {
        private final SideConfig.Mode mode;
        private final SideConfig.OutputScope scope;

        ItemView(SideConfig.Mode mode, SideConfig.OutputScope scope) {
            this.mode = mode;
            this.scope = scope;
        }

        @Override
        public int slots() {
            return machine.inventory.size();
        }

        @Override
        public ItemStack getStack(int slot) {
            return machine.inventory.get(slot);
        }

        @Override
        public void setStack(int slot, ItemStack stack) {
            machine.inventory.set(slot, stack);
        }

        @Override
        public boolean canInsert(int slot, ItemStack stack) {
            SlotRole role = machine.inventory.role(slot);
            if (!mode.inputs() || !role.automationInserts()) {
                return false;
            }
            if (!machine.definition.slotAccepts(role, slot - machine.definition.layout().start(role), stack)) {
                return false;
            }
            // additives come in only through faces and ports set to "additive", and those feed nothing else
            // (foods/05 §3, I41, I42)
            if ((mode == SideConfig.Mode.ADDITIVE) != (role == SlotRole.ADDITIVE)) {
                return false;
            }
            return switch (role) {
                case INPUT -> machine.inventory.allowedByLock(slot, stack) && (!machine.inventory.lock(slot).isEmpty() || !machine.fuelOnly(stack));
                case FUEL -> machine.definition.fuelAccepts(machine.getLevel(), slot - machine.definition.layout().start(role), stack);
                // fuel that no recipe uses goes only to the fuel slots, as with shift-click (I14); a catalyst slot without a
                // filter took the coal a hopper brought, which then never burned (GameTest of I41, 2026-12-16)
                case CATALYST -> !machine.fuelOnly(stack);
                default -> true;
            };
        }

        @Override
        public boolean canExtract(int slot) {
            return mode.outputs() && machine.inventory.role(slot).automationExtracts() && scopeAllows(scope, slot);
        }
    }

    /** Tanks as one face of automation sees them. */
    private final class FluidView implements FluidTanks {
        private final SideConfig.Mode mode;
        private final int inputTank;
        private final int outputTank;

        FluidView(SideConfig.Mode mode, int inputTank, int outputTank) {
            this.mode = mode;
            this.inputTank = inputTank;
            this.outputTank = outputTank;
        }

        @Override
        public int tanks() {
            return machine.tanks.size();
        }

        @Override
        public FluidAmount getFluid(int tank) {
            return machine.tanks.get(tank);
        }

        @Override
        public void setFluid(int tank, FluidAmount fluid) {
            machine.tanks.set(tank, fluid);
        }

        @Override
        public int getCapacity(int tank) {
            return machine.tanks.capacity();
        }

        @Override
        public boolean canFill(int tank, FluidAmount fluid) {
            return mode.inputs() && machine.tanks.role(tank) == SlotRole.INPUT && (inputTank == SideConfig.ALL_TANKS || tank == inputTank)
                && machine.tanks.allows(tank, fluid);
        }

        @Override
        public boolean canDrain(int tank) {
            return mode.outputs() && machine.tanks.role(tank) == SlotRole.OUTPUT
                && (outputTank == SideConfig.ALL_TANKS || tank == machine.tanks.inputs() + outputTank);
        }

        @Override
        public boolean joins(int tank, FluidAmount current, FluidAmount offered) {
            return current.fluid() == offered.fluid();
        }

        @Override
        public FluidAmount joined(int tank, FluidAmount current, FluidAmount offered, int filled) {
            return machine.tanks.joined(tank, offered, filled);
        }
    }
}
