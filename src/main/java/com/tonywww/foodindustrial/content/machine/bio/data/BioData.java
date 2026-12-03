package com.tonywww.foodindustrial.content.machine.bio.data;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.List;

import static com.tonywww.foodindustrial.core.datagen.Crafting.keys;
import static com.tonywww.foodindustrial.core.datagen.Crafting.shaped;

/**
 * Generated assets and data of the T4 members and items (I17): the sterile vessel wall, item models and
 * the crafting recipes of the T4 machines, their members, the membrane module and the T4 modules
 * (additives/06 §T4 生物 / 精细, game settings). The machine blocks come from {@code MachineData}; the
 * mining tag is declared by {@code BioMachines}.
 */
public final class BioData {
    private static final String NS = ModInfo.MOD_ID;

    private BioData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        Models.simpleBlock(sink, "sterile_vessel_wall", Models.cubeAll("sterile_vessel_wall"));
        for (String item : List.of("clean_frame", "membrane_module")) {
            Models.generatedItem(sink, item);
        }
        recipes(sink);
    }

    // ---- recipes (additives/06 §T4 生物 / 精细：操作与实现规格, game settings, 2026-11-11) ----

    private static void recipes(PlatformDatagen.Sink sink) {
        String common = PlatformDatagen.commonTagNamespace();
        String iron = "#" + common + ":ingots/iron";
        String copper = "#" + common + ":ingots/copper";
        String redstone = "#" + common + ":dusts/redstone";
        String diamond = "#" + common + ":gems/diamond";
        String quartz = "#" + common + ":gems/quartz";
        String ironBlock = "#" + common + ":storage_blocks/iron";
        String glass = "minecraft:glass";
        String frame = NS + ":clean_frame";
        String wall = NS + ":sterile_vessel_wall";
        String membrane = NS + ":membrane_module";
        String vacuum = NS + ":vacuum_pump";
        shaped(sink, "clean_frame", 1, keys('Q', quartz, 'D', diamond, 'G', glass, 'F', NS + ":chemical_frame"), "QDQ", "GFG", "QDQ");
        shaped(sink, "sterile_vessel_wall", 8, keys('I', iron, 'Q', "minecraft:quartz_block", 'W', NS + ":chemical_tower_wall"),
            "IQI", "QWQ", "IQI");
        shaped(sink, "membrane_module", 2, keys('P', "minecraft:paper", 'G', "minecraft:glass_pane", 'S', "minecraft:slime_ball"),
            "PGP", "GSG", "PGP");
        // machines
        shaped(sink, "sterile_fermenter", 1, keys('V', wall, 'T', NS + ":fermentation_vat", 'R', redstone, 'F', frame), "VTV", "RFR", "VRV");
        shaped(sink, "culture_bench", 1, keys('G', glass, 'S', "minecraft:spyglass", 'C', "minecraft:crafting_table", 'R', redstone, 'F', frame),
            "GSG", "RFR", "GCG");
        shaped(sink, "membrane_separator", 1, keys('M', membrane, 'C', NS + ":adsorption_column", 'R', redstone, 'F', frame,
            'P', "minecraft:piston"), "MCM", "RFR", "MPM");
        // T4 modules (I15, I16 left them creative-only)
        shaped(sink, "uv_lamp", 1, keys('G', glass, 'A', "minecraft:amethyst_shard", 'I', iron, 'O', "minecraft:glowstone"), "GAG", "IOI", "GAG");
        shaped(sink, "freeze_dryer", 1, keys('I', iron, 'C', NS + ":cryo_jacket", 'D', diamond, 'V', vacuum), "III", "CDV", "III");
        shaped(sink, "supercritical_unit", 1, keys('B', ironBlock, 'G', glass, 'P', "minecraft:piston", 'D', diamond), "BGB", "PDP", "BGB");
        shaped(sink, "molecular_distillation", 1, keys('G', glass, 'V', vacuum, 'C', copper, 'D', diamond), "GVG", "CDC", "GVG");
    }
}
