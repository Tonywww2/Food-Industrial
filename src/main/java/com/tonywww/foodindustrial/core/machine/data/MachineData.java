package com.tonywww.foodindustrial.core.machine.data;

import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Crafting;
import com.tonywww.foodindustrial.core.datagen.DamageTypes;
import com.tonywww.foodindustrial.core.datagen.Tags;
import com.tonywww.foodindustrial.core.machine.component.ToxicGas;
import com.tonywww.foodindustrial.core.datagen.Loot;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.tool.DeviceWrenchItem;
import com.tonywww.foodindustrial.core.machine.tool.RedprintItem;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.core.machine.ModMachines;

import java.util.List;

/**
 * Generated assets and data of machines, ports and the machine tools: block states (facing × active),
 * orientable block models, item models, loot tables (the block drops itself) and the tools' crafting
 * recipes; the pickaxe tag is declared by {@code ModMachines}. Textures are
 * {@code block/<id>_front}, {@code _front_active}, {@code _side}, {@code _top}; ports use one
 * {@code block/<id>} texture. A shaped machine's block models take its shape ({@code block/<id>_shape},
 * tools/models) as parent, with the same textures.
 */
public final class MachineData {
    private static final String NS = ModInfo.MOD_ID;
    private static final String[] FACINGS = {"north", "east", "south", "west"};

    private MachineData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        tools(sink);
        toxicGas(sink);
        for (MachineDefinition definition : MachineDefinition.all()) {
            if (definition.development()) {
                continue;
            }
            String id = definition.id();
            blockState(sink, id);
            sink.json(PlatformDatagen.Kind.MODEL, NS, "block/" + id, orientable(definition, false));
            sink.json(PlatformDatagen.Kind.MODEL, NS, "block/" + id + "_active", orientable(definition, true));
            Models.blockItem(sink, id);
            sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, id, Loot.dropSelf(NS + ":" + id));
        }
        for (ModMachines.Port port : ModMachines.ports()) {
            String id = port.id();
            Models.simpleBlock(sink, id, Models.cubeAll(id));
        }
    }

    /**
     * The harm of vented toxic gases (machines/03 §4.1, I56): its damage type, and the entity tag of the immune: the undead
     * (the vanilla tag of 1.21 on; 1.20.1 has none and goes by the mob type, {@code PlatformHazards}) and the golems (the
     * copper golem where it exists). The two lists of gases are the materials' data ({@code content.material.data}).
     */
    private static void toxicGas(PlatformDatagen.Sink sink) {
        DamageTypes.write(sink, ToxicGas.DAMAGE_TYPE);
        Tags.write(sink, PlatformDatagen.Kind.ENTITY_TAG, ToxicGas.IMMUNE_TAG,
            List.of("?#minecraft:undead", "minecraft:iron_golem", "minecraft:snow_golem", "?minecraft:copper_golem"));
    }

    /**
     * The block state of machine {@code id}: facing × active, the models {@code block/<id>} and {@code block/<id>_active}
     * turned to the facing.
     */
    public static void blockState(PlatformDatagen.Sink sink, String id) {
        JsonObject variants = new JsonObject();
        for (int i = 0; i < FACINGS.length; i++) {
            for (boolean active : new boolean[]{false, true}) {
                JsonObject variant = new JsonObject();
                variant.addProperty("model", NS + ":block/" + id + (active ? "_active" : ""));
                int rotation = ((i + 2) % 4) * 90 - 180;
                if (Math.floorMod(rotation, 360) != 0) {
                    variant.addProperty("y", Math.floorMod(rotation, 360));
                }
                variants.add("active=" + active + ",facing=" + FACINGS[i], variant);
            }
        }
        JsonObject state = new JsonObject();
        state.add("variants", variants);
        sink.json(PlatformDatagen.Kind.BLOCKSTATE, NS, id, state);
    }

    /** Item models and crafting recipes of the device wrench and redprint (machines/04 §4). */
    private static void tools(PlatformDatagen.Sink sink) {
        for (String id : ModMachines.tools()) {
            Models.handheldItem(sink, id);
        }
        String common = PlatformDatagen.commonTagNamespace();
        sink.json(PlatformDatagen.Kind.RECIPE, NS, DeviceWrenchItem.ID, Crafting.shaped("equipment", DeviceWrenchItem.ID, 1,
            Crafting.keys('I', "#" + common + ":ingots/iron", 'C', "#" + common + ":ingots/copper"), "I I", " C ", " I "));
        sink.json(PlatformDatagen.Kind.RECIPE, NS, RedprintItem.ID, Crafting.shapeless("misc", RedprintItem.ID, 1,
            "#" + common + ":dusts/redstone", "minecraft:paper", "minecraft:map"));
    }

    private static JsonObject orientable(MachineDefinition definition, boolean active) {
        String id = definition.id();
        JsonObject model = new JsonObject();
        model.addProperty("parent", definition.shaped() ? NS + ":block/" + id + "_shape" : "minecraft:block/orientable");
        JsonObject textures = new JsonObject();
        textures.addProperty("front", NS + ":block/" + id + (active ? "_front_active" : "_front"));
        textures.addProperty("side", NS + ":block/" + id + "_side");
        textures.addProperty("top", NS + ":block/" + id + "_top");
        model.add("textures", textures);
        return model;
    }
}
