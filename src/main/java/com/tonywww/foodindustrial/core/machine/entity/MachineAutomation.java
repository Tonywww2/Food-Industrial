package com.tonywww.foodindustrial.core.machine.entity;

import com.tonywww.foodindustrial.core.machine.component.Backoff;
import com.tonywww.foodindustrial.core.machine.component.SideConfig;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.processing.MachineStatus;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import com.tonywww.foodindustrial.core.recipe.RecipeIndex;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.storage.FluidTransfer;
import com.tonywww.foodindustrial.core.storage.ItemTransfer;
import com.tonywww.foodindustrial.platform.item.PlatformItems;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

/**
 * Automatic input and output of a machine (machines/02 §6.3 rule 7, machines/04 §3.3): at most one push or pull of
 * each kind per batch, only when something can move, with back-off (4 → 8 → … → 80 ticks) after a failed try; a
 * neighbour's storage changing resets the back-off. Pushing and pulling go through the machine's overridable methods
 * ({@link MachineBlockEntity#pushItems} …; multiblocks push through their ports); their default bodies, for a single
 * block and its side configuration, are here. A part of {@link MachineBlockEntity}.
 */
final class MachineAutomation {
    private final MachineBlockEntity machine;
    final Backoff pushItems = new Backoff();
    final Backoff pushFluids = new Backoff();
    final Backoff pullItems = new Backoff();
    final Backoff pullFluids = new Backoff();

    MachineAutomation(MachineBlockEntity machine) {
        this.machine = machine;
    }

    void autoIo(long time) {
        if (machine.autoOutputsItems() && machine.inventory.any(SlotRole.OUTPUT) && pushItems.due(time)) {
            if (machine.pushItems()) {
                pushItems.succeeded(time);
            } else {
                pushItems.failed(time);
            }
        }
        if (machine.autoOutputsFluids() && machine.tanks.any(SlotRole.OUTPUT) && pushFluids.due(time)) {
            if (machine.pushFluids()) {
                pushFluids.succeeded(time);
            } else {
                pushFluids.failed(time);
            }
        }
        if (machine.sides.autoInputItems() && machine.scheduler.status == MachineStatus.WAITING && pullItems.due(time)) {
            if (machine.pullItems()) {
                pullItems.succeeded(time);
            } else {
                pullItems.failed(time);
            }
        }
        if (machine.sides.autoInputFluids() && machine.scheduler.status == MachineStatus.WAITING && pullFluids.due(time)) {
            if (machine.pullFluids()) {
                pullFluids.succeeded(time);
            } else {
                pullFluids.failed(time);
            }
        }
    }

    void neighborStorageChanged() {
        if (machine.sides.autoInputItems() || machine.sides.autoInputFluids()) {
            pullItems.reset();
            pullFluids.reset();
            machine.wake();
        }
        if (machine.autoOutputsItems() || machine.autoOutputsFluids()) {
            pushItems.reset();
            pushFluids.reset();
            machine.wake();
        }
    }

    /** Pushes one output stack into a neighbour on an item output face; returns whether something moved. */
    boolean pushItems() {
        Direction facing = machine.facing();
        for (SideConfig.Face face : SideConfig.Face.values()) {
            if (!machine.sides.items(face).outputs()) {
                continue;
            }
            ItemTransfer target = machine.neighbors().items(face.toDirection(facing));
            if (target == null) {
                continue;
            }
            SideConfig.OutputScope scope = machine.sides.itemScope(face);
            for (int i = 0; i < machine.inventory.count(SlotRole.OUTPUT); i++) {
                int slot = machine.inventory.slot(SlotRole.OUTPUT, i);
                ItemStack stack = machine.inventory.get(slot);
                if (stack.isEmpty() || !machine.views.scopeAllows(scope, slot)) {
                    continue;
                }
                ItemStack rest = target.insert(stack, false);
                if (rest.getCount() != stack.getCount()) {
                    machine.inventory.set(slot, rest);
                    return true;
                }
            }
        }
        return false;
    }

    /** Pushes one output tank into a neighbour on a fluid output face. */
    boolean pushFluids() {
        Direction facing = machine.facing();
        for (SideConfig.Face face : SideConfig.Face.values()) {
            if (!machine.sides.fluids(face).outputs()) {
                continue;
            }
            FluidTransfer target = machine.neighbors().fluids(face.toDirection(facing));
            if (target == null) {
                continue;
            }
            int only = machine.sides.fluidOutputTank(face);
            for (int tank = machine.tanks.inputs(); tank < machine.tanks.size(); tank++) {
                FluidAmount fluid = machine.tanks.get(tank);
                if (fluid.isEmpty() || (only != SideConfig.ALL_TANKS && tank != machine.tanks.inputs() + only)) {
                    continue;
                }
                int filled = target.fill(fluid, false);
                if (filled > 0) {
                    machine.tanks.drain(tank, filled);
                    return true;
                }
            }
        }
        return false;
    }

    /** Pulls one stack a recipe of this machine can use from a neighbour on an item input face. */
    boolean pullItems() {
        RecipeIndex index = RecipeIndex.get(machine.getLevel());
        Direction facing = machine.facing();
        for (SideConfig.Face face : SideConfig.Face.values()) {
            if (!machine.sides.items(face).inputs()) {
                continue;
            }
            ItemTransfer source = machine.neighbors().items(face.toDirection(facing));
            if (source == null) {
                continue;
            }
            ItemStack pulled = source.extract(64, stack -> wantsItem(index, stack), true);
            if (pulled.isEmpty()) {
                continue;
            }
            int room = roomFor(pulled);
            if (room <= 0) {
                continue;
            }
            ItemStack taken = source.extract(Math.min(room, pulled.getCount()), stack -> PlatformItems.sameItemSameData(stack, pulled), false);
            if (!taken.isEmpty()) {
                insertInput(taken);
                return true;
            }
        }
        return false;
    }

    /** Pulls fluid a recipe of this machine can use from a neighbour on a fluid input face. */
    boolean pullFluids() {
        RecipeIndex index = RecipeIndex.get(machine.getLevel());
        Direction facing = machine.facing();
        for (SideConfig.Face face : SideConfig.Face.values()) {
            if (!machine.sides.fluids(face).inputs()) {
                continue;
            }
            FluidTransfer source = machine.neighbors().fluids(face.toDirection(facing));
            if (source == null) {
                continue;
            }
            FluidAmount offered = source.drain(machine.tanks.capacity(), true);
            if (offered.isEmpty() || !usesFluid(index, offered)) {
                continue;
            }
            int only = machine.sides.fluidInputTank(face);
            for (int tank = 0; tank < machine.tanks.inputs(); tank++) {
                if ((only == SideConfig.ALL_TANKS || tank == only) && machine.tanks.allows(tank, offered) && machine.tanks.joins(tank, offered)) {
                    int room = machine.tanks.space(tank, offered);
                    if (room > 0) {
                        FluidAmount drained = source.drain(offered.withAmount(Math.min(room, offered.amount())), false);
                        if (!drained.isEmpty()) {
                            machine.tanks.set(tank, machine.tanks.joined(tank, drained, drained.amount()));
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean usesFluid(RecipeIndex index, FluidAmount fluid) {
        for (ProcessType type : machine.definition.types()) {
            if (machine.allows(type) && index.usesFluid(type, fluid.fluid())) {
                return true;
            }
        }
        return false;
    }

    /** Whether automatic input should take {@code stack}: a locked slot wants it, or a recipe of this machine uses it. */
    private boolean wantsItem(RecipeIndex index, ItemStack stack) {
        boolean locked = false;
        for (int i = 0; i < machine.inventory.count(SlotRole.INPUT); i++) {
            ItemStack lock = machine.inventory.lock(machine.inventory.slot(SlotRole.INPUT, i));
            if (!lock.isEmpty()) {
                locked = true;
                if (PlatformItems.sameItemSameData(lock, stack)) {
                    return roomFor(stack) > 0;
                }
            }
        }
        if (locked && roomFor(stack) <= 0) {
            return false;
        }
        for (ProcessType type : machine.definition.types()) {
            if (machine.allows(type) && index.usesItem(type, stack.getItem())) {
                return roomFor(stack) > 0;
            }
        }
        return false;
    }

    boolean fuelOnly(ItemStack stack) {
        boolean fuel = false;
        for (int i = 0; i < machine.inventory.count(SlotRole.FUEL) && !fuel; i++) {
            fuel = machine.definition.fuelAccepts(machine.getLevel(), i, stack);
        }
        if (!fuel) {
            return false;
        }
        RecipeIndex index = RecipeIndex.get(machine.getLevel());
        for (ProcessType type : machine.definition.types()) {
            if (index.usesItem(type, stack.getItem())) {
                return false;
            }
        }
        return true;
    }

    /** Room for {@code stack} in the input slots. */
    private int roomFor(ItemStack stack) {
        int room = 0;
        for (int i = 0; i < machine.inventory.count(SlotRole.INPUT); i++) {
            int slot = machine.inventory.slot(SlotRole.INPUT, i);
            if (!machine.inventory.allowedByLock(slot, stack)) {
                continue;
            }
            ItemStack current = machine.inventory.get(slot);
            if (current.isEmpty()) {
                room += Math.min(64, stack.getMaxStackSize());
            } else if (PlatformItems.sameItemSameData(current, stack)) {
                room += Math.min(64, stack.getMaxStackSize()) - current.getCount();
            }
        }
        return room;
    }

    /** Puts a stack into the input slots (equal stacks first). */
    private void insertInput(ItemStack stack) {
        ItemStack rest = stack;
        for (int pass = 0; pass < 2 && !rest.isEmpty(); pass++) {
            for (int i = 0; i < machine.inventory.count(SlotRole.INPUT) && !rest.isEmpty(); i++) {
                int slot = machine.inventory.slot(SlotRole.INPUT, i);
                ItemStack current = machine.inventory.get(slot);
                if (!machine.inventory.allowedByLock(slot, rest) || (pass == 0) == current.isEmpty()
                    || (!current.isEmpty() && !PlatformItems.sameItemSameData(current, rest))) {
                    continue;
                }
                int moved = Math.min(Math.min(64, rest.getMaxStackSize()) - current.getCount(), rest.getCount());
                if (moved > 0) {
                    machine.inventory.set(slot, current.isEmpty() ? rest.copyWithCount(moved) : current.copyWithCount(current.getCount() + moved));
                    rest = rest.getCount() == moved ? ItemStack.EMPTY : rest.copyWithCount(rest.getCount() - moved);
                }
            }
        }
    }
}
