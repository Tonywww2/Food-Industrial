package com.tonywww.foodindustrial.core.gui;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.core.recipe.DeviceSpec;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import com.tonywww.foodindustrial.core.recipe.VanillaDevice;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Devices as JEI shows them (additives/10 §5): the item standing for each registered device, the
 * devices of a recipe type (catalysts) and how long a device takes for a recipe. Development devices
 * and devices without an item are left out.
 */
public final class RecipeDevices {
    /** Other mods' items that run a vanilla device's recipes, by item id (I54); shown when they exist. */
    private static final Map<VanillaDevice, List<String>> RUNNERS = new EnumMap<>(VanillaDevice.class);

    private RecipeDevices() {
    }

    /**
     * Adds item {@code id} of another mod as a device of the recipes vanilla {@code device} runs (I54: Farmer's Delight's
     * skillet and stove run the campfire's), a catalyst wherever {@code device} is one. Call during mod construction.
     */
    public static void addVanillaRunner(VanillaDevice device, String id) {
        RUNNERS.computeIfAbsent(device, key -> new ArrayList<>()).add(id);
    }

    /** Item standing for {@code spec}, or empty for devices JEI does not show. */
    public static ItemStack icon(DeviceSpec spec) {
        Item item = iconItem(spec);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    /**
     * The catalyst items of a device: its own, and the blocks that run what a vanilla one runs (the soul campfire, and the
     * other mods' devices added with {@link #addVanillaRunner}).
     */
    public static List<ItemStack> icons(DeviceSpec spec) {
        List<ItemStack> result = new ArrayList<>();
        for (Item item : iconItems(spec)) {
            result.add(new ItemStack(item));
        }
        return result;
    }

    /** The item of {@link #icon}, or {@code null}; no stacks, so the data run can ask too (26.1 binds no components there). */
    @Nullable
    public static Item iconItem(DeviceSpec spec) {
        if (spec.vanilla() != null) {
            return switch (spec.vanilla()) {
                case CAMPFIRE -> Items.CAMPFIRE;
                case FURNACE -> Items.FURNACE;
                case SMOKER -> Items.SMOKER;
                case BLAST_FURNACE -> Items.BLAST_FURNACE;
            };
        }
        MachineDefinition machine = machine(spec);
        if (machine != null && machine.development()) {
            return null;
        }
        return PlatformTags.item(spec.id()).orElse(null);
    }

    /** The items of {@link #icons}. */
    public static List<Item> iconItems(DeviceSpec spec) {
        List<Item> result = new ArrayList<>();
        Item icon = iconItem(spec);
        if (icon != null) {
            result.add(icon);
            if (spec.vanilla() == VanillaDevice.CAMPFIRE) {
                result.add(Items.SOUL_CAMPFIRE);
            }
            if (spec.vanilla() != null) {
                for (String id : RUNNERS.getOrDefault(spec.vanilla(), List.of())) {
                    PlatformTags.item(id).ifPresent(result::add);
                }
            }
        }
        return result;
    }

    /** The machine behind a device, or {@code null} for tools, passive devices and vanilla blocks. */
    @Nullable
    public static MachineDefinition machine(DeviceSpec spec) {
        String prefix = ModInfo.MOD_ID + ":";
        return spec.id().startsWith(prefix) ? MachineDefinition.byId(spec.id().substring(prefix.length())) : null;
    }

    /** Devices running recipes of {@code type} that JEI shows, lowest tier first. */
    public static List<DeviceSpec> of(ProcessType type) {
        List<DeviceSpec> result = new ArrayList<>();
        for (DeviceSpec spec : DeviceSpec.all()) {
            if (spec.types().contains(type) && iconItem(spec) != null) {
                result.add(spec);
            }
        }
        result.sort((a, b) -> Integer.compare(a.tier().ordinal(), b.tier().ordinal()));
        return result;
    }

    /** Devices that can run {@code recipe} and that JEI shows, lowest tier first. */
    public static List<DeviceSpec> runners(ProcessRecipe recipe) {
        List<DeviceSpec> result = new ArrayList<>();
        for (DeviceSpec spec : DeviceSpec.runnersOf(recipe)) {
            if (iconItem(spec) != null) {
                result.add(spec);
            }
        }
        return result;
    }

    /** Ticks a run takes on {@code spec}, or 0 when the device counts actions instead. */
    public static int ticks(DeviceSpec spec, ProcessRecipe recipe) {
        if (spec.vanilla() != null) {
            return spec.vanilla().cookingTime(recipe);
        }
        if (spec.manual() && !spec.timed()) {
            return 0;
        }
        return recipe.time() > 0 ? spec.profile().ticks(recipe) : 0;
    }

    /** Hand actions a run takes on {@code spec}, or 0. */
    public static int actions(DeviceSpec spec, ProcessRecipe recipe) {
        return spec.manual() ? recipe.manualActions() : 0;
    }

    /** FE per tick on {@code spec}, or 0 for devices without FE. */
    public static long energy(DeviceSpec spec, ProcessRecipe recipe) {
        MachineDefinition machine = machine(spec);
        return machine != null && machine.power() == PowerKind.ENERGY ? spec.profile().energyPerTick(recipe) : 0;
    }
}
