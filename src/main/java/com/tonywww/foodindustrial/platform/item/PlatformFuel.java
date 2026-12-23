package com.tonywww.foodindustrial.platform.item;

import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
//? if forge {
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
//?}
//? if <26.4 {
import net.minecraft.world.item.crafting.RecipeType;
//?}
//? if >=26.4 {
/*import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.PlatformIdentifier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
*///?}

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Furnace fuel values of the running node (vanilla furnace burn times, modded fuels included), and the mod's own fuels
 * (coke, 2026-12-17): Forge 1.20.1 answers the burn time event; NeoForge (1.21 on) reads the data map
 * {@code neoforge:furnace_fuels}, which data generation writes; from 26.4 on the item carries the component
 * {@code minecraft:cooking_fuel}, whose burn time is a number provider of a data pack.
 */
public final class PlatformFuel {
    /** Vanilla's burn times of wooden things by their item tags, in ticks ({@link #registerTagged}). */
    public static final int WOOD_BLOCK = 300;
    public static final int WOOD_DOOR = 200;
    public static final int WOOD_SLAB = 150;
    public static final int WOOD_BUTTON = 100;
    public static final int SAPLING = 100;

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
     * Keeps {@code item} the fuel that its vanilla tag (logs, planks, wooden slabs, saplings and the like) makes it, with
     * the {@code ticks} of that tag ({@link #WOOD_BLOCK} and so on). Before 26.4 the furnace takes the tag and nothing is to
     * do; from then on it takes no tags, so the item is registered as a fuel of its own. Call during mod construction.
     */
    public static void registerTagged(Supplier<? extends Item> item, int ticks) {
        //? if >=26.4 {
        /*register(item, ticks);
        *///?}
    }

    /**
     * The data generator of the burn times where the node reads them from data: the data map
     * {@code neoforge:furnace_fuels} (1.21 to 26.1), or the number providers the fuel components name (26.4 on); none on
     * 1.20.1, where the burn time event gives them. The content catalogue adds it to its generators
     * ({@code furnace fuels}).
     */
    public static Optional<Consumer<PlatformDatagen.Sink>> generator() {
        //? if <1.21 {
        return Optional.empty();
        //?} else {
        /*return Optional.of(PlatformFuel::generate);
        *///?}
    }

    //? if >=26.4 {
    /*/^* Gives the fuels their {@code minecraft:cooking_fuel} component. Called by the mod entrypoint. ^/
    public static void bind(IEventBus modBus) {
        modBus.addListener((ModifyDefaultComponentsEvent event) -> BURN_TIMES.forEach((item, ticks) -> event.modify(item.get(),
            (components, context, owner) -> components.set(DataComponents.COOKING_FUEL,
                new CookingFuel(burnTimeKey(ticks), ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER)))));
    }

    private static ResourceKey<ContextIntProvider> burnTimeKey(int ticks) {
        return PlatformIdentifier.key(Registries.CONTEXT_INT_PROVIDER, "cooking/time_" + ticks);
    }

    /^* One provider for each burn time in use, written like vanilla's: blast furnaces and smokers burn twice as fast. ^/
    private static void generate(PlatformDatagen.Sink sink) {
        for (int ticks : new java.util.TreeSet<>(BURN_TIMES.values())) {
            JsonObject divisor = new JsonObject();
            divisor.addProperty("type", "minecraft:conditional");
            divisor.addProperty("condition", "minecraft:block/fast_cooking");
            divisor.addProperty("on_true", "minecraft:cooking/fast_burn_time_reduction_factor");
            divisor.addProperty("on_false", "minecraft:cooking/normal_burn_time_reduction_factor");
            JsonObject json = new JsonObject();
            json.addProperty("type", "minecraft:div");
            json.addProperty("left", ticks);
            json.add("right", divisor);
            sink.json(PlatformDatagen.Kind.DATA, ModInfo.MOD_ID, "context_int_provider/cooking/time_" + ticks, json);
        }
    }
    *///?} else {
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
    //?}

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

    /** Whether {@code stack} burns in a vanilla furnace, on either side. */
    public static boolean isFuel(Level level, ItemStack stack) {
        //? if >=26.4 {
        /*return stack.has(DataComponents.COOKING_FUEL);
        *///?} else {
        return furnaceTicks(level, stack) > 0;
        //?}
    }

    /**
     * Server only: how long one item burns in {@code device}, in ticks, as in a vanilla furnace there; {@code 0} for
     * non-fuels.
     */
    public static int burnTime(BlockEntity device, ItemStack stack) {
        //? if >=26.4 {
        /*if (stack.isEmpty() || !(device.getLevel() instanceof ServerLevel level)) {
            return 0;
        }
        LootContext context = new LootContext.Builder(new LootParams.Builder(level)
            .withParameter(LootContextParams.BLOCK_STATE, device.getBlockState())
            .withParameter(LootContextParams.BLOCK_ENTITY, device)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(device.getBlockPos()))
            .withParameter(LootContextParams.CONTAINER, new SimpleContainer(stack))
            .create(LootContextParamSets.CONTAINER_PROCESS)).create(Optional.empty());
        return ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
        *///?} else {
        return furnaceTicks(device.getLevel(), stack);
        //?}
    }

    //? if >=26.1 && <26.4 {
    /*private static int furnaceTicks(Level level, ItemStack stack) {
        return stack.isEmpty() ? 0 : stack.getBurnTime(RecipeType.SMELTING, level.fuelValues());
    }
    *///?}
    //? if neoforge && <26.1 {
    /*private static int furnaceTicks(Level level, ItemStack stack) {
        return stack.isEmpty() ? 0 : stack.getBurnTime(RecipeType.SMELTING);
    }
    *///?}
    //? if forge {
    private static int furnaceTicks(Level level, ItemStack stack) {
        return stack.isEmpty() ? 0 : ForgeHooks.getBurnTime(stack, RecipeType.SMELTING);
    }
    //?}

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
