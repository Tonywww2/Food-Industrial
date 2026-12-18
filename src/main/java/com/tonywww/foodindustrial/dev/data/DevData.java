package com.tonywww.foodindustrial.dev.data;

import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.core.machine.data.MachineData;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

/**
 * Models of the development test content (registered only in a development environment, so also in the data run): the
 * test casing, the test machines, the platform test block, the purity test item and fluid with its bucket. Vanilla
 * textures stand in for their own, so the dev runs log no missing models (2026-12-16).
 */
public final class DevData {
    private static final String NS = ModInfo.MOD_ID;

    private DevData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        block(sink, "dev_casing", "minecraft:block/iron_block");
        block(sink, "platform_test", "minecraft:block/command_block_back");
        for (MachineDefinition definition : MachineDefinition.all()) {
            if (definition.development()) {
                machine(sink, definition.id());
            }
        }
        JsonObject item = new JsonObject();
        item.addProperty("parent", "minecraft:item/generated");
        JsonObject layers = new JsonObject();
        layers.addProperty("layer0", "minecraft:item/gunpowder");
        item.add("textures", layers);
        sink.json(PlatformDatagen.Kind.MODEL, NS, "item/purity_test", item);
        Models.itemDefinition(sink, "purity_test");
        Models.fluidBlock(sink, "purity_test_fluid");
    }

    /** A plain block with one vanilla texture, and its item. */
    private static void block(PlatformDatagen.Sink sink, String id, String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cube_all");
        JsonObject textures = new JsonObject();
        textures.addProperty("all", texture);
        model.add("textures", textures);
        Models.blockState(sink, id);
        sink.json(PlatformDatagen.Kind.MODEL, NS, "block/" + id, model);
        Models.blockItem(sink, id);
    }

    /** A test machine: the machines' block state with the furnace's faces, lit while active. */
    private static void machine(PlatformDatagen.Sink sink, String id) {
        MachineData.blockState(sink, id);
        for (boolean active : new boolean[]{false, true}) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:block/orientable");
            JsonObject textures = new JsonObject();
            textures.addProperty("front", active ? "minecraft:block/furnace_front_on" : "minecraft:block/furnace_front");
            textures.addProperty("side", "minecraft:block/furnace_side");
            textures.addProperty("top", "minecraft:block/furnace_top");
            model.add("textures", textures);
            sink.json(PlatformDatagen.Kind.MODEL, NS, "block/" + id + (active ? "_active" : ""), model);
        }
        Models.blockItem(sink, id);
    }
}
