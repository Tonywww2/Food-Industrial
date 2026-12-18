package com.tonywww.foodindustrial.core.machine.definition;

import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.recipe.Capabilities;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * A machine module (machines/01 §4.3) installed in a module slot (X): only adds capabilities (vacuum,
 * corrosion-resistant lining …) and may change energy use; never purity. Module items are content of
 * the machine plans; they register here.
 *
 * @param id             module id
 * @param capabilities   capabilities the module adds
 * @param energyPermille energy multiplier, 1000 = unchanged (multiple effect: 500)
 * @param tier           tier of the module item when it is above the machines it fits (a T3 or T4 module of a T2 machine,
 *                       additives/06), or {@code null} for the machines' own tier; a recipe that needs its capabilities on
 *                       such a machine is of that tier (the food-tier report)
 */
public record MachineModule(String id, Capabilities capabilities, int energyPermille, @Nullable Tier tier) {
    private static final Map<String, MachineModule> BY_ID = new ConcurrentHashMap<>();
    private static final Map<Supplier<? extends Item>, MachineModule> ITEMS = new ConcurrentHashMap<>();

    /** A module of the machines' own tier. */
    public MachineModule(String id, Capabilities capabilities, int energyPermille) {
        this(id, capabilities, energyPermille, null);
    }

    public static MachineModule register(MachineModule module, Supplier<? extends Item> item) {
        if (BY_ID.putIfAbsent(module.id, module) != null) {
            throw new IllegalStateException("Duplicate module " + module.id);
        }
        ITEMS.put(item, module);
        return module;
    }

    /** Module of an item in a module slot, or {@code null}. */
    @Nullable
    public static MachineModule of(Item item) {
        for (Map.Entry<Supplier<? extends Item>, MachineModule> entry : ITEMS.entrySet()) {
            if (entry.getKey().get() == item) {
                return entry.getValue();
            }
        }
        return null;
    }
}
