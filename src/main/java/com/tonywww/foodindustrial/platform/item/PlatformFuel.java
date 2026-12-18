package com.tonywww.foodindustrial.platform.item;

import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
//? if forge {
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
//?}

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Furnace fuel values of the running node (vanilla furnace burn times, modded fuels included), and the mod's own fuels
 * (coke, 2026-12-17): Forge 1.20.1 answers the burn time event; NeoForge (1.21 on) reads the data map
 * {@code neoforge:furnace_fuels}, which data generation writes.
 */
public final class PlatformFuel {
    private static final Map<Supplier<? extends Item>, Integer> BURN_TIMES = new LinkedHashMap<>();

    static {
        //? if forge {
        MinecraftForge.EVENT_BUS.addListener(PlatformFuel::onBurnTime);
        //?}
    }

    private PlatformFuel() {
    }

    /** Makes {@code item} a furnace fuel that burns {@code ticks} ticks (coal burns 1,600). Call during mod construction. */
    public static void register(Supplier<? extends Item> item, int ticks) {
        if (ticks <= 0) {
            throw new IllegalArgumentException("Burn time " + ticks + " must be positive");
        }
        BURN_TIMES.put(item, ticks);
    }

    /**
     * The data generator of the burn times where the node reads them from data, the data map
     * {@code neoforge:furnace_fuels} (1.21 on); none on 1.20.1, where the burn time event gives them. The content
     * catalogue adds it to its generators ({@code furnace fuels}).
     */
    public static Optional<Consumer<PlatformDatagen.Sink>> generator() {
        //? if <1.21 {
        return Optional.empty();
        //?} else {
        /*return Optional.of(PlatformFuel::generate);
        *///?}
    }

    private static void generate(PlatformDatagen.Sink sink) {
        JsonObject values = new JsonObject();
        BURN_TIMES.forEach((item, ticks) -> {
            JsonObject entry = new JsonObject();
            entry.addProperty("burn_time", ticks);
            values.add(PlatformTags.itemId(item.get()), entry);
        });
        JsonObject json = new JsonObject();
        json.add("values", values);
        sink.json(PlatformDatagen.Kind.DATA, "neoforge", "data_maps/item/furnace_fuels", json);
    }

    //? if forge {
    private static void onBurnTime(FurnaceFuelBurnTimeEvent event) {
        Item item = event.getItemStack().getItem();
        BURN_TIMES.forEach((registered, ticks) -> {
            if (registered.get() == item) {
                event.setBurnTime(ticks);
            }
        });
    }
    //?}

    /** Burn time of one item in ticks, as in a vanilla furnace; {@code 0} for non-fuels. */
    public static int burnTime(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        //? if >=26.1 {
        /*return stack.getBurnTime(RecipeType.SMELTING, level.fuelValues());
        *///?}
        //? if neoforge && <26.1 {
        /*return stack.getBurnTime(RecipeType.SMELTING);
        *///?}
        //? if forge {
        return ForgeHooks.getBurnTime(stack, RecipeType.SMELTING);
        //?}
    }

    /**
     * The fuel slot after one item of {@code stack} was burnt, as a furnace leaves it: one fewer, or
     * the container (a lava bucket leaves a bucket) when it was the last. Never mutates {@code stack}.
     */
    public static ItemStack afterBurning(ItemStack stack) {
        if (stack.getCount() > 1) {
            return stack.copyWithCount(stack.getCount() - 1);
        }
        //? if >=26.1 {
        /*var remainder = stack.getCraftingRemainder();
        return remainder != null ? remainder.create() : ItemStack.EMPTY;
        *///?} else {
        return stack.hasCraftingRemainingItem() ? stack.getCraftingRemainingItem() : ItemStack.EMPTY;
        //?}
    }
}
