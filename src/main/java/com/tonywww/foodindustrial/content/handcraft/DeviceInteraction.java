package com.tonywww.foodindustrial.content.handcraft;

import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.core.recipe.Catalyst;
import com.tonywww.foodindustrial.core.recipe.ProcessInput;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import com.tonywww.foodindustrial.core.recipe.RecipeIndex;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.platform.fluid.PlatformFluidContainers;
import com.tonywww.foodindustrial.platform.machine.PlatformEntityBlock.UseResult;
import com.tonywww.foodindustrial.platform.player.PlatformPlayers;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

/**
 * What a right click on a placed T0 device does (additives/07 §操作与实现规格, 2026-11-10): with an empty hand, take out
 * a stack (sneaking), stir a pot, open or seal the crock and show the contents; with a container, pour a liquid in or
 * fill the container (joined salt pans share); with anything else, put it in, a batch per position or as much as fits.
 * A part of {@link T0DeviceBlockEntity}.
 */
final class DeviceInteraction {
    private final T0DeviceBlockEntity device;

    DeviceInteraction(T0DeviceBlockEntity device) {
        this.device = device;
    }

    /** A right click on the block with {@code held} in the main hand. */
    UseResult use(Player player, InteractionHand hand, ItemStack held, BlockHitResult hit) {
        if (device.getLevel().isClientSide()) {
            return UseResult.SUCCESS;
        }
        if (held.isEmpty()) {
            if (player.isSecondaryUseActive()) {
                takeOut(player);
            } else if (device.kind.isPot()) {
                stir(player);
            } else {
                if (device.kind == T0Kind.CROCK) {
                    device.getLevel().setBlockAndUpdate(device.getBlockPos(), device.getBlockState().setValue(T0DeviceBlock.SEALED, !device.sealed()));
                    device.getLevel().playSound(null, device.getBlockPos(), device.sealed() ? SoundEvents.WOODEN_TRAPDOOR_CLOSE : SoundEvents.WOODEN_TRAPDOOR_OPEN,
                        SoundSource.BLOCKS, 0.6F, 1.0F);
                }
                PlatformPlayers.actionBar(player, device.describe());
            }
            return UseResult.SUCCESS;
        }
        if (device.contents.tankCount() > 0 && isFluidContainer(held)) {
            return useContainer(player, hand, held) ? UseResult.SUCCESS : UseResult.PASS_TO_ITEM;
        }
        if (insert(player, hand, held)) {
            device.getLevel().playSound(null, device.getBlockPos(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.5F, 1.0F);
            device.contentsChanged();
            return UseResult.SUCCESS;
        }
        PlatformPlayers.actionBar(player, Component.translatable(GuiText.key("manual", "cannot_hold")));
        return UseResult.CONSUME;
    }

    /** A bucket or another item that holds or can take a liquid. */
    private static boolean isFluidContainer(ItemStack held) {
        if (!PlatformFluidContainers.contained(held).isEmpty()) {
            return true;
        }
        for (int size : CONTAINER_SIZES) {
            if (!PlatformFluidContainers.filled(held.copyWithCount(1), FluidAmount.of(Fluids.WATER, size)).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** One stir of a pot. */
    private void stir(Player player) {
        if (!device.heated()) {
            PlatformPlayers.actionBar(player, Component.translatable(GuiText.key("manual", "not_heated")));
        }
        InPlaceProcess unit = device.units[0];
        InPlaceProcess.Step step = unit.act(device.getLevel(), device.kind.spec(), device.contents, device.capabilities());
        if (step == InPlaceProcess.Step.IDLE) {
            if (device.heated()) {
                PlatformPlayers.actionBar(player, device.describe());
            }
            return;
        }
        device.getLevel().playSound(null, device.getBlockPos(), SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.3F, 1.4F);
        if (step == InPlaceProcess.Step.DONE) {
            device.contentsChanged();
            PlatformPlayers.actionBar(player, Component.translatable(GuiText.key("manual", "done")));
        } else {
            device.markUnsaved();
            device.flush();
            PlatformPlayers.actionBar(player, Component.translatable(GuiText.key("manual", "stir"), unit.progress(),
                unit.current().recipe().manualActions()));
        }
    }

    /** Puts the held items in: catalysts into the catalyst slot, one batch per free position, else as many as fit. */
    private boolean insert(Player player, InteractionHand hand, ItemStack held) {
        if (device.contents.catalystSlots() > 0 && isCatalyst(held)) {
            for (int i = 0; i < device.contents.catalystSlots(); i++) {
                ItemStack here = device.contents.catalyst(i);
                if (here.isEmpty()) {
                    device.contents.setCatalyst(i, held.copyWithCount(held.getCount()));
                    consume(player, hand, held, held.getCount());
                    return true;
                }
            }
            // the catalyst slots are full: an item that is also an ingredient goes in with the others (I47.5)
            if (device.kind == T0Kind.FUMIGATION_BOX || !isInput(held)) {
                return false;
            }
        }
        if (device.kind == T0Kind.FUMIGATION_BOX ? !Fumigation.canFumigate(held) && !Fumigation.isMarked(held) : !isInput(held)) {
            return false;
        }
        if (device.kind.positions()) {
            int batch = batchSize(held);
            if (batch <= 0 || held.getCount() < batch) {
                return false;
            }
            for (int i = 0; i < device.contents.itemSlots(); i++) {
                if (device.contents.item(i).isEmpty()) {
                    device.contents.setItem(i, held.copyWithCount(batch));
                    consume(player, hand, held, batch);
                    return true;
                }
            }
            return false;
        }
        int[] all = new int[device.contents.itemSlots()];
        for (int i = 0; i < all.length; i++) {
            all[i] = i;
        }
        ItemStack rest = device.contents.insertItem(all, held);
        int moved = held.getCount() - rest.getCount();
        if (moved <= 0) {
            return false;
        }
        consume(player, hand, held, moved);
        return true;
    }

    private static void consume(Player player, InteractionHand hand, ItemStack held, int count) {
        if (!player.getAbilities().instabuild) {
            held.shrink(count);
            if (held.isEmpty()) {
                player.setItemInHand(hand, ItemStack.EMPTY);
            }
        }
    }

    /** Items of one batch on a position: the count of the most specific recipe the device runs on them. */
    private int batchSize(ItemStack held) {
        RecipeIndex index = RecipeIndex.get(device.getLevel());
        ProcessRecipe best = null;
        for (ProcessType type : device.kind.spec().types()) {
            for (RecipeIndex.Entry entry : index.candidates(type, held.getItem())) {
                ProcessRecipe recipe = entry.recipe();
                if (entry.runsOn(device.kind.spec()) && recipe.inputs().get(0) instanceof ProcessInput.ItemInput item && item.accepts(held)
                    && (best == null || recipe.specificity() > best.specificity())) {
                    best = recipe;
                }
            }
        }
        return best == null ? 0 : ((ProcessInput.ItemInput) best.inputs().get(0)).count();
    }

    /** Whether {@code stack} is an item input of a recipe the device runs: other items stay out. */
    private boolean isInput(ItemStack stack) {
        RecipeIndex index = RecipeIndex.get(device.getLevel());
        for (ProcessType type : device.kind.spec().types()) {
            for (RecipeIndex.Entry entry : index.all(type)) {
                if (!entry.runsOn(device.kind.spec())) {
                    continue;
                }
                for (ProcessInput input : entry.recipe().inputs()) {
                    if (input instanceof ProcessInput.ItemInput item && item.accepts(stack)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** Whether {@code stack} is a catalyst of a recipe the device runs (the fumigation box burns sulfur). */
    private boolean isCatalyst(ItemStack stack) {
        if (device.kind == T0Kind.FUMIGATION_BOX) {
            return Fumigation.isFuel(stack);
        }
        RecipeIndex index = RecipeIndex.get(device.getLevel());
        for (ProcessType type : device.kind.spec().types()) {
            for (RecipeIndex.Entry entry : index.all(type)) {
                for (Catalyst catalyst : entry.recipe().catalysts()) {
                    if (entry.runsOn(device.kind.spec()) && catalyst.test(stack)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** Takes out one stack: products and contents first (last slot first), then the catalyst. */
    private void takeOut(Player player) {
        if (device.kind == T0Kind.SALT_PAN) {
            boolean any = false;
            for (T0DeviceBlockEntity pan : device.group()) {
                ItemStack salt = pan.contents.item(0);
                if (!salt.isEmpty()) {
                    give(player, salt);
                    pan.contents.setItem(0, ItemStack.EMPTY);
                    pan.contentsChanged();
                    any = true;
                }
            }
            if (!any) {
                PlatformPlayers.actionBar(player, device.describe());
            }
            return;
        }
        for (int i = device.contents.itemSlots() - 1; i >= 0; i--) {
            if (!device.contents.item(i).isEmpty()) {
                give(player, device.contents.item(i));
                device.contents.setItem(i, ItemStack.EMPTY);
                device.contentsChanged();
                return;
            }
        }
        for (int i = 0; i < device.contents.catalystSlots(); i++) {
            if (!device.contents.catalyst(i).isEmpty()) {
                give(player, device.contents.catalyst(i));
                device.contents.setCatalyst(i, ItemStack.EMPTY);
                device.contentsChanged();
                return;
            }
        }
        PlatformPlayers.actionBar(player, device.describe());
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack.copy())) {
            player.drop(stack.copy(), false);
        }
    }

    /** A bucket pours into the inlet tank, an empty one takes from the outlet first. */
    private boolean useContainer(Player player, InteractionHand hand, ItemStack held) {
        FluidAmount inside = PlatformFluidContainers.contained(held);
        List<T0DeviceBlockEntity> group = device.kind == T0Kind.SALT_PAN ? device.group() : List.of(device);
        ItemStack result;
        if (!inside.isEmpty()) {
            boolean fits = device.kind == T0Kind.SALT_PAN ? pour(group, inside, true) : pourOwn(inside, true);
            if (!fits) {
                PlatformPlayers.actionBar(player, Component.translatable(GuiText.key("manual", "cannot_hold")));
                return true;
            }
            result = PlatformFluidContainers.drained(held);
            if (result.isEmpty() && held.getCount() > 1) {
                return false;
            }
            if (device.kind == T0Kind.SALT_PAN) {
                pour(group, inside, false);
            } else {
                pourOwn(inside, false);
            }
        } else {
            result = ItemStack.EMPTY;
            for (int unit : CONTAINER_SIZES) {
                FluidAmount taken = take(group, unit, true);
                if (taken.amount() == unit) {
                    result = PlatformFluidContainers.filled(held, taken);
                    if (!result.isEmpty()) {
                        take(group, unit, false);
                        break;
                    }
                }
            }
            if (result.isEmpty()) {
                return false;
            }
        }
        if (!player.getAbilities().instabuild) {
            if (held.getCount() == 1) {
                player.setItemInHand(hand, result);
            } else {
                held.shrink(1);
                player.getInventory().placeItemBackInInventory(result);
            }
        }
        device.getLevel().playSound(null, device.getBlockPos(), inside.isEmpty() ? SoundEvents.BUCKET_FILL : SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.6F, 1.0F);
        for (T0DeviceBlockEntity member : group) {
            member.contentsChanged();
        }
        return true;
    }

    /** Amounts a container takes: a bucket, then a liquid bottle. */
    private static final int[] CONTAINER_SIZES = {1000, 250};

    /**
     * Pours {@code fluid} into one tank of this device: the tank holding the same fluid, else an empty
     * one (the leaching barrel only into its inlet); whole or nothing.
     */
    private boolean pourOwn(FluidAmount fluid, boolean simulate) {
        int count = device.kind == T0Kind.LEACH_BARREL ? 1 : device.contents.tankCount();
        int target = -1;
        for (int i = 0; i < count && target < 0; i++) {
            FluidAmount here = device.contents.tank(i);
            if (!here.isEmpty() && here.joins(fluid) && here.amount() + fluid.amount() <= device.contents.tankCapacity()) {
                target = i;
            }
        }
        for (int i = 0; i < count && target < 0; i++) {
            if (device.contents.tank(i).isEmpty() && fluid.amount() <= device.contents.tankCapacity()) {
                target = i;
            }
        }
        if (target < 0) {
            return false;
        }
        if (!simulate) {
            FluidAmount here = device.contents.tank(target);
            device.contents.setTank(target, here.isEmpty() ? fluid : Purity.merge(here, fluid));
        }
        return true;
    }

    /** Pours {@code fluid} into the inlet tanks of joined salt pans, spread evenly; whole or nothing. */
    private static boolean pour(List<T0DeviceBlockEntity> group, FluidAmount fluid, boolean simulate) {
        List<T0DeviceBlockEntity> open = new ArrayList<>();
        int room = 0;
        for (T0DeviceBlockEntity member : group) {
            FluidAmount here = member.contents.tank(0);
            if (here.isEmpty() || here.joins(fluid)) {
                open.add(member);
                room += member.contents.tankCapacity() - here.amount();
            }
        }
        if (room < fluid.amount()) {
            return false;
        }
        if (simulate) {
            return true;
        }
        int left = fluid.amount();
        open.sort((a, b) -> Integer.compare(a.contents.tank(0).amount(), b.contents.tank(0).amount()));
        for (int i = 0; i < open.size() && left > 0; i++) {
            T0DeviceBlockEntity member = open.get(i);
            FluidAmount here = member.contents.tank(0);
            int share = Math.min(member.contents.tankCapacity() - here.amount(), (left + open.size() - i - 1) / (open.size() - i));
            FluidAmount added = fluid.withAmount(share);
            member.contents.setTank(0, here.isEmpty() ? added : Purity.merge(here, added));
            left -= share;
        }
        return left == 0;
    }

    /**
     * Takes up to {@code amount} of one fluid from the group: the leaching barrel's outlet first, then
     * the inlets; joined pans give from every pan holding the fluid of this one.
     */
    private FluidAmount take(List<T0DeviceBlockEntity> group, int amount, boolean simulate) {
        int[] order = device.kind.tankOrder();
        for (int tank : order) {
            FluidAmount first = FluidAmount.EMPTY;
            for (T0DeviceBlockEntity member : group) {
                if (!member.contents.tank(tank).isEmpty()) {
                    first = member.contents.tank(tank);
                    break;
                }
            }
            if (first.isEmpty()) {
                continue;
            }
            FluidAmount taken = FluidAmount.EMPTY;
            int left = amount;
            for (T0DeviceBlockEntity member : group) {
                FluidAmount here = member.contents.tank(tank);
                if (left <= 0 || here.isEmpty() || !here.joins(first)) {
                    continue;
                }
                int part = Math.min(left, here.amount());
                FluidAmount piece = here.withAmount(part);
                taken = taken.isEmpty() ? piece : Purity.merge(taken, piece);
                left -= part;
                if (!simulate) {
                    member.contents.setTank(tank, here.withAmount(here.amount() - part));
                }
            }
            return taken;
        }
        return FluidAmount.EMPTY;
    }
}
