package com.tonywww.foodindustrial.content.machine.workshop.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Crafting;
import com.tonywww.foodindustrial.core.datagen.Json;
import com.tonywww.foodindustrial.core.datagen.Loot;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.platform.machine.PlatformKinetics;
import com.tonywww.foodindustrial.platform.recipe.PlatformRecipeConditions;
import com.tonywww.foodindustrial.content.machine.workshop.HandCrankBlock;
import com.tonywww.foodindustrial.content.machine.workshop.WorkshopMachines;

import java.util.List;

import static com.tonywww.foodindustrial.core.datagen.Crafting.keys;
import static com.tonywww.foodindustrial.core.datagen.Crafting.shaped;

/**
 * Generated assets and data of the workshop members (I14): casing, condenser and hand crank block
 * states, models and loot, the module's item model and the crafting recipes of the ten machines, their
 * members and the multiblock ports (additives/06 §T1 作坊, game settings). The machine blocks themselves
 * come from {@code MachineData}; the mining tags are declared by {@code WorkshopMachines}.
 */
public final class WorkshopData {
    private static final String NS = ModInfo.MOD_ID;
    /**
     * Id of the Create integration's switch, which the transmission interface's recipe is conditional on: the id of
     * {@code compat.external.Integrations.CREATE} (the compatibility layer, which content does not use).
     */
    private static final String CREATE_INTEGRATION = "create";

    private WorkshopData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        for (String casing : WorkshopMachines.casings()) {
            Models.simpleBlock(sink, casing, Models.cubeAll(casing));
        }
        JsonObject condenser = new JsonObject();
        condenser.addProperty("parent", "minecraft:block/cube_column");
        JsonObject textures = new JsonObject();
        textures.addProperty("end", NS + ":block/condenser_top");
        textures.addProperty("side", NS + ":block/condenser_side");
        condenser.add("textures", textures);
        Models.simpleBlock(sink, "condenser", condenser);
        crank(sink);
        transmission(sink);
        Models.generatedItem(sink, "essential_oil_separator");
        recipes(sink);
    }

    // ---- blocks ----

    /** Hand crank: base, axle, arm and grip of oak; a quarter turn per {@code turn}. */
    private static void crank(PlatformDatagen.Sink sink) {
        String id = HandCrankBlock.ID;
        JsonObject variants = new JsonObject();
        for (int turn = 0; turn < 4; turn++) {
            variants.add("turn=" + turn, variant(NS + ":block/" + id, turn * 90));
        }
        JsonObject state = new JsonObject();
        state.add("variants", variants);
        sink.json(PlatformDatagen.Kind.BLOCKSTATE, NS, id, state);
        JsonArray elements = new JsonArray();
        elements.add(Models.box(5, 0, 5, 11, 2, 11, "planks"));
        elements.add(Models.box(7, 2, 7, 9, 12, 9, "log"));
        elements.add(Models.box(7, 10, 7, 14, 12, 9, "log"));
        elements.add(Models.box(12, 12, 7, 14, 15, 9, "log"));
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");
        JsonObject textures = new JsonObject();
        textures.addProperty("planks", "minecraft:block/oak_planks");
        textures.addProperty("log", "minecraft:block/stripped_oak_log");
        textures.addProperty("particle", "minecraft:block/oak_planks");
        model.add("textures", textures);
        model.add("elements", elements);
        sink.json(PlatformDatagen.Kind.MODEL, NS, "block/" + id, model);
        Models.blockItem(sink, id);
        sink.json(PlatformDatagen.Kind.BLOCK_LOOT, NS, id, Loot.dropSelf(NS + ":" + id));
    }

    /**
     * Create's transmission interface (I25): a low andesite casing; the half shaft on top is drawn by
     * Create. The model is written on every node, used where Create registers the block; the recipe is written where
     * a Create version exists and loads only with Create installed and the integration enabled.
     */
    private static void transmission(PlatformDatagen.Sink sink) {
        String id = PlatformKinetics.INTERFACE_ID;
        Models.blockState(sink, id);
        JsonObject element = Models.box(0, 0, 0, 16, 12, 16, "side");
        element.getAsJsonObject("faces").getAsJsonObject("up").addProperty("texture", "#top");
        for (String face : new String[]{"north", "south", "west", "east"}) {
            element.getAsJsonObject("faces").getAsJsonObject(face).add("uv", Json.array(0, 4, 16, 16));
        }
        JsonArray elements = new JsonArray();
        elements.add(element);
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");
        JsonObject textures = new JsonObject();
        // a node without Create (26.1) never registers the block, but loads its model: vanilla andesite instead of Create's
        // missing textures there (2026-12-16)
        boolean create = PlatformKinetics.createOnNode();
        String side = create ? "create:block/andesite_casing" : "minecraft:block/polished_andesite";
        textures.addProperty("side", side);
        textures.addProperty("top", create ? "create:block/gearbox_top" : "minecraft:block/polished_andesite");
        textures.addProperty("particle", side);
        model.add("textures", textures);
        model.add("elements", elements);
        sink.json(PlatformDatagen.Kind.MODEL, NS, "block/" + id, model);
        Models.blockItem(sink, id);
        // No loot table: the block drops itself in code (a table would name a block missing without Create).
        // No recipe on a node without Create (26.1, 2026-12-18): it could never load there.
        if (create) {
            JsonObject recipe = Crafting.shapeless("misc", id, 1, "create:andesite_casing", "create:shaft");
            sink.json(PlatformDatagen.Kind.RECIPE, NS, id, PlatformRecipeConditions.conditional(
                recipe, "create", CREATE_INTEGRATION, List.of()));
        }
    }

    private static JsonObject variant(String model, int y) {
        JsonObject variant = new JsonObject();
        variant.addProperty("model", model);
        if (y != 0) {
            variant.addProperty("y", y);
        }
        return variant;
    }

    // ---- recipes (additives/06 §T1 作坊 合成, game settings, 2026-11-10) ----

    private static void recipes(PlatformDatagen.Sink sink) {
        String common = PlatformDatagen.commonTagNamespace();
        String stick = "#" + common + ":rods/wooden";
        String iron = "#" + common + ":ingots/iron";
        String copper = "#" + common + ":ingots/copper";
        String planks = "#minecraft:planks";
        String brick = "minecraft:brick";
        String furnace = "minecraft:furnace";
        String tank = NS + ":wooden_tank";
        shaped(sink, "stone_mill", 1, keys('P', planks, 'K', stick, 'S', "minecraft:stone"), "PKP", "SSS", "SSS");
        shaped(sink, "screw_press", 1, keys('P', planks, 'I', iron, 'X', "minecraft:piston"), "PPP", "IXI", "P P");
        shaped(sink, "boiling_stove", 1, keys('B', brick, 'O', NS + ":iron_pot", 'F', furnace), "BOB", "BFB", " B ");
        shaped(sink, "steeping_vat", 1, keys('P', planks, 'T', tank), " P ", "PTP", " P ");
        shaped(sink, "fermentation_vat", 1, keys('I', iron, 'C', NS + ":crock", 'T', tank), "ICI", " T ");
        shaped(sink, "koji_room", 1, keys('W', NS + ":koji_room_wall", 'K', NS + ":koji_tray", 'F', furnace), "WKW", "KFK", "WKW");
        shaped(sink, "earth_kiln", 1, keys('B', NS + ":kiln_brick", 'F', furnace), "BBB", "BFB", "BBB");
        shaped(sink, "pot_still", 1, keys('C', copper, 'T', tank, 'F', furnace), "CTC", "CFC", " C ");
        shaped(sink, "crystallizing_tank", 1, keys('B', brick, 'T', tank), "BTB", "BBB");
        shaped(sink, "drying_room", 1, keys('W', NS + ":drying_room_wall", 'R', NS + ":drying_rack", 'F', furnace), "WRW", "WFW", " R ");
        // M54 (I43, additives/06): iron ingot ×4 + piston ×1 + wooden tank ×1
        shaped(sink, "seawater_pump", 1, keys('I', iron, 'P', "minecraft:piston", 'T', NS + ":wooden_tank"), " P ", "ITI", "I I");
        shaped(sink, HandCrankBlock.ID, 1, keys('K', stick, 'P', planks), "KK", "K ", "P ");
        shaped(sink, "condenser", 1, keys('C', copper, 'T', tank), " C ", "CTC", " C ");
        shaped(sink, "essential_oil_separator", 1, keys('G', "minecraft:glass", 'C', copper), "GCG", "GCG");
        shaped(sink, "koji_room_wall", 8, keys('P', planks, 'C', "minecraft:clay_ball", 'H', "minecraft:hay_block"), "PCP", "CHC", "PCP");
        shaped(sink, "kiln_brick", 8, keys('B', brick, 'C', "minecraft:clay"), "BBB", "BCB", "BBB");
        shaped(sink, "drying_room_wall", 8, keys('B', brick, 'P', planks, 'I', iron), "BPB", "PIP", "BPB");
        // ports of every multiblock (I14 adds them for the T1 rooms; pending review)
        shaped(sink, "item_port", 1, keys('I', iron, 'C', "minecraft:chest"), " I ", "ICI", " I ");
        shaped(sink, "fluid_port", 1, keys('I', iron, 'U', "minecraft:bucket"), " I ", "IUI", " I ");
    }
}
