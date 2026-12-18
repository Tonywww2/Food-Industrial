package com.tonywww.foodindustrial.content.machine.chemical.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.core.recipe.ProcessTypes;
import com.tonywww.foodindustrial.core.recipe.gen.ContentRecipe;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.List;

import static com.tonywww.foodindustrial.core.datagen.Crafting.keys;
import static com.tonywww.foodindustrial.core.datagen.Crafting.shaped;

/**
 * Generated assets and data of the T3 members and items (I16): block states, models and loot of the
 * casings and the furnace tube, item models and the crafting recipes of the T3 machines, their members,
 * the electrode and the T3 modules (additives/06 §T3 化工, game settings). The machine blocks come from
 * {@code MachineData}; the mining tags are declared by {@code ChemicalMachines}.
 */
public final class ChemicalData {
    private static final String NS = ModInfo.MOD_ID;

    private ChemicalData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        Models.simpleBlock(sink, "chemical_tower_wall", Models.cubeAll("chemical_tower_wall"));
        Models.simpleBlock(sink, "refractory_bricks", Models.cubeAll("refractory_bricks"));
        JsonObject tube = new JsonObject();
        tube.addProperty("parent", "minecraft:block/cube_column");
        JsonObject textures = new JsonObject();
        textures.addProperty("end", NS + ":block/furnace_tube_top");
        textures.addProperty("side", NS + ":block/furnace_tube_side");
        tube.add("textures", textures);
        Models.simpleBlock(sink, "furnace_tube", tube);
        for (String item : List.of("chemical_frame", "graphite_electrode", "molecular_distillation")) {
            Models.generatedItem(sink, item);
        }
        recipes(sink);
        airSeparation(sink);
    }

    /**
     * M22 cryogenic separation of air (I56, 11 问题 83; additives/04 氮气 / 氧气, 15 第 373 项): with air from an intake and no
     * material, 780 mB of nitrogen and 210 mB of oxygen per batch (dry air 78.084 : 20.946 by volume, argon not taken), two
     * fractions, T3. Time as the distilling type's base.
     */
    private static void airSeparation(PlatformDatagen.Sink sink) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", NS + ":air_separation");
        recipe.addProperty("mode", "cryogenic_separation");
        JsonArray outputs = new JsonArray();
        outputs.add(gas("nitrogen", 780));
        outputs.add(gas("oxygen", 210));
        recipe.add("outputs", outputs);
        JsonObject requirements = new JsonObject();
        requirements.addProperty("atmosphere", "air");
        requirements.addProperty("min_tier", "t3");
        recipe.add("requirements", requirements);
        recipe.addProperty("time", ContentRecipe.BASE_TIME.get(ProcessTypes.DISTILLING));
        sink.json(PlatformDatagen.Kind.RECIPE, NS, "chemical/air_separation", recipe);
    }

    /** A gas product at its source purity. */
    private static JsonObject gas(String id, int amount) {
        JsonObject output = new JsonObject();
        output.addProperty("fluid", NS + ":" + id);
        output.addProperty("amount", amount);
        JsonObject purity = new JsonObject();
        purity.addProperty("mode", "source");
        output.add("purity", purity);
        return output;
    }

    // ---- recipes (additives/06 §T3 化工：操作与实现规格, game settings, 2026-11-11) ----

    private static void recipes(PlatformDatagen.Sink sink) {
        String common = PlatformDatagen.commonTagNamespace();
        String iron = "#" + common + ":ingots/iron";
        String copper = "#" + common + ":ingots/copper";
        String gold = "#" + common + ":ingots/gold";
        String redstone = "#" + common + ":dusts/redstone";
        String ironBlock = "#" + common + ":storage_blocks/iron";
        String copperBlock = "#" + common + ":storage_blocks/copper";
        String redstoneBlock = "#" + common + ":storage_blocks/redstone";
        String frame = NS + ":chemical_frame";
        String wall = NS + ":chemical_tower_wall";
        String bricks = NS + ":refractory_bricks";
        String electrode = NS + ":graphite_electrode";
        shaped(sink, "chemical_frame", 1, keys('I', ironBlock, 'G', gold, 'L', NS + ":corrosion_lining", 'M', NS + ":machine_frame",
            'R', redstoneBlock), "IGI", "LML", "RGR");
        shaped(sink, "chemical_tower_wall", 8, keys('W', NS + ":tower_wall", 'I', iron, 'G', gold), "IWI", "WGW", "IWI");
        shaped(sink, "refractory_bricks", 8, keys('K', NS + ":kiln_brick", 'N', "minecraft:nether_bricks", 'I', iron), "KNK", "NIN", "KNK");
        shaped(sink, "furnace_tube", 2, keys('I', iron, 'B', bricks), "I I", "IBI", "I I");
        shaped(sink, "graphite_electrode", 4, keys('C', "minecraft:coal_block", 'I', iron), "C", "I", "C");
        // machines: the frame and the machine they grow from
        shaped(sink, "distillation_column", 1, keys('W', wall, 'S', NS + ":pot_still", 'R', redstone, 'F', frame), "WSW", "RFR", "WRW");
        shaped(sink, "high_pressure_reactor", 1, keys('I', ironBlock, 'S', NS + ":stirred_reactor", 'R', redstone, 'F', frame),
            "ISI", "RFR", "IRI");
        shaped(sink, "electrolyzer", 1, keys('C', copperBlock, 'E', electrode, 'R', redstone, 'F', frame), "CEC", "RFR", "CEC");
        shaped(sink, "adsorption_column", 1, keys('G', "minecraft:glass", 'A', NS + ":activated_carbon", 'R', redstone, 'F', frame),
            "GAG", "RFR", "GAG");
        shaped(sink, "electric_arc_furnace", 1, keys('B', bricks, 'E', electrode, 'R', redstone, 'F', frame, 'K', NS + ":rotary_kiln"),
            "BEB", "RFK", "BEB");
        shaped(sink, "gas_phase_reactor", 1, keys('B', bricks, 'T', NS + ":furnace_tube", 'R', redstone, 'F', frame), "BTB", "RFR", "BTB");
        shaped(sink, "spray_dryer", 1, keys('W', wall, 'D', NS + ":dryer", 'R', redstone, 'F', frame), "WDW", "RFR", "WRW");
        // T3 modules of the T2 machines (I15 left them creative-only)
        shaped(sink, "cryo_jacket", 1, keys('I', iron, 'B', "minecraft:blue_ice", 'C', copper, 'R', redstone), "IBI", "CRC", "IBI");
        shaped(sink, "multi_effect", 1, keys('I', iron, 'G', "minecraft:glass", 'C', copperBlock, 'R', redstone), "IGI", "CRC", "IGI");
        shaped(sink, "internal_mixer", 1, keys('I', iron, 'P', "minecraft:piston", 'B', ironBlock, 'R', redstone), "IPI", "BRB", "IPI");
        // M19's high-pressure unit (I52, to review): the walls of the T3 tower hold the 600 psi of popping candy's carbonation
        shaped(sink, "high_pressure_unit", 1, keys('W', wall, 'P', "minecraft:piston", 'B', ironBlock, 'R', redstone), "WPW", "BRB", "WPW");
    }
}
