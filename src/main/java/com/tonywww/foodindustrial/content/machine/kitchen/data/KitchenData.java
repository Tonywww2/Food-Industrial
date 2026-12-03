package com.tonywww.foodindustrial.content.machine.kitchen.data;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import static com.tonywww.foodindustrial.core.datagen.Crafting.keys;
import static com.tonywww.foodindustrial.core.datagen.Crafting.shaped;

/**
 * Recipes of the food machines: T1 (I41) and the T2 lines with their casing and modules (I42); recipes drafted for
 * review. Machine models come from MachineData; the casing and the modules are made here. The mining tags are
 * declared by {@code KitchenMachines}.
 */
public final class KitchenData {
    private static final String NS = ModInfo.MOD_ID;

    private KitchenData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        String common = PlatformDatagen.commonTagNamespace();
        String iron = "#" + common + ":ingots/iron";
        String stick = "#" + common + ":rods/wooden";
        String planks = "#minecraft:planks";
        String tank = NS + ":wooden_tank";
        shaped(sink, "noodle_press", 1, keys('I', iron, 'S', stick, 'P', planks), "III", "PSP", "P P");
        shaped(sink, "mixing_churn", 1, keys('I', iron, 'S', stick, 'T', tank), " S ", "ISI", " T ");
        shaped(sink, "brick_oven", 1, keys('B', "minecraft:bricks", 'F', "minecraft:furnace"), "BBB", "BFB");
        shaped(sink, "meat_grinder", 1, keys('I', iron, 'H', "minecraft:hopper"), " H ", "III", " I ");
        shaped(sink, "candy_table", 1, keys('S', "minecraft:smooth_stone_slab", 'P', planks, 'F', "minecraft:furnace"), "SSS", "PFP", "P P");
        shaped(sink, "ice_salt_freezer", 1, keys('P', planks, 'I', iron, 'B', "minecraft:bucket"), "PIP", "PBP", "PPP");
        shaped(sink, "filling_sealer", 1, keys('I', iron, 'S', stick, 'X', "minecraft:piston"), "ISI", "IXI", "I I");
        // T2 lines (I42): the frame and the T1 machine each grows from, like the additive line's T2 machines
        String copper = "#" + common + ":ingots/copper";
        String redstone = "#" + common + ":dusts/redstone";
        String frame = NS + ":machine_frame";
        String[][] lines = {{"forming_line", "noodle_press"}, {"homogenizing_sterilizer", "mixing_churn"}, {"baking_line", "brick_oven"},
            {"cooker_fryer", "boiling_stove"}, {"aging_cellar", "fermentation_vat"}, {"cutting_station", "meat_grinder"},
            {"confectionery_line", "candy_table"}, {"freezing_unit", "ice_salt_freezer"}, {"filling_retort_line", "filling_sealer"}};
        for (String[] line : lines) {
            shaped(sink, line[0], 1, keys('I', iron, 'X', NS + ":" + line[1], 'R', redstone, 'F', frame), "IXI", "RFR", "IRI");
        }
        shaped(sink, "food_machine_casing", 8, keys('I', iron, 'G', "minecraft:glass", 'C', copper), "IGI", "GCG", "IGI");
        shaped(sink, "extrusion_section", 1, keys('I', iron, 'P', "minecraft:piston", 'R', redstone, 'E', NS + ":extrusion_die"),
            "IPI", "RER", "IPI");
        shaped(sink, "uht_section", 1, keys('C', copper, 'I', iron, 'B', "minecraft:blast_furnace"), "CIC", "IBI", "CIC");
        // the casing: block state, cube model, item model and self drop
        Models.simpleBlock(sink, "food_machine_casing", Models.cubeAll("food_machine_casing"));
        for (String module : new String[]{"extrusion_section", "uht_section"}) {
            Models.generatedItem(sink, module);
        }
    }
}
