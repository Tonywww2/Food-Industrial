package com.tonywww.foodindustrial.platform.item;

import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.platform.PlatformEvents;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import net.minecraft.world.level.ItemLike;
//? if <1.21 {
import net.minecraft.world.level.block.ComposterBlock;
//?}
//? if >=26.4 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
*///?}

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Items the vanilla composter takes and their chance of adding a layer (I07). Forge 1.20.1 fills the
 * composter's table at common setup; NeoForge (1.21 on) reads the data map {@code neoforge:compostables},
 * which data generation writes; from 26.4 on the item carries the component {@code minecraft:compostable}.
 */
public final class PlatformCompost {
    private static final Map<Supplier<? extends ItemLike>, Float> CHANCES = new LinkedHashMap<>();

    static {
        //? if <1.21 {
        PlatformEvents.onCommonSetup(() -> CHANCES.forEach((item, chance) -> ComposterBlock.COMPOSTABLES.put(item.get().asItem(), (float) chance)));
        //?}
    }

    private PlatformCompost() {
    }

    /** Lets the composter take {@code item} with {@code chance} (0–1) per item, as the vanilla table. */
    public static void register(Supplier<? extends ItemLike> item, float chance) {
        if (chance <= 0 || chance > 1) {
            throw new IllegalArgumentException("Compost chance " + chance + " out of (0, 1]");
        }
        CHANCES.put(item, chance);
    }

    /**
     * The data generator of the chances where the node reads them from data, the data map {@code neoforge:compostables}
     * (1.21 to 26.1); none on 1.20.1, where common setup fills the vanilla table, and from 26.4 on, where they are item
     * components. The content catalogue adds it to its generators ({@code compostables}).
     */
    public static Optional<Consumer<PlatformDatagen.Sink>> generator() {
        //? if >=1.21 && <26.4 {
        /*return Optional.of(PlatformCompost::generate);
        *///?} else {
        return Optional.empty();
        //?}
    }

    //? if >=26.4 {
    /*/^* Gives the items their {@code minecraft:compostable} component. Called by the mod entrypoint. ^/
    public static void bind(IEventBus modBus) {
        modBus.addListener((ModifyDefaultComponentsEvent event) -> CHANCES.forEach((item, chance) ->
            event.modify(item.get(), (components, context, owner) -> components.set(DataComponents.COMPOSTABLE, new Compostable(layers(chance))))));
    }

    /^* The vanilla provider that adds a layer with {@code chance}: vanilla has one for each chance its composter knew. ^/
    private static ResourceKey<ContextIntProvider> layers(float chance) {
        return switch (Math.round(chance * 100)) {
            case 30 -> ContextIntProviders.COMPOSTABLE_LOW;
            case 50 -> ContextIntProviders.COMPOSTABLE_LOW_MEDIUM;
            case 65 -> ContextIntProviders.COMPOSTABLE_MEDIUM;
            case 85 -> ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH;
            case 100 -> ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE;
            default -> throw new IllegalArgumentException("No vanilla provider for the compost chance " + chance);
        };
    }
    *///?}

    private static void generate(PlatformDatagen.Sink sink) {
        JsonObject values = new JsonObject();
        CHANCES.forEach((item, chance) -> {
            JsonObject entry = new JsonObject();
            entry.addProperty("chance", chance);
            values.add(PlatformTags.itemId(item.get().asItem()), entry);
        });
        JsonObject json = new JsonObject();
        json.add("values", values);
        sink.json(PlatformDatagen.Kind.DATA, "neoforge", "data_maps/item/compostables", json);
    }
}
