package com.tonywww.foodindustrial.content.machine.mechanical.data;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.content.machine.mechanical.MechanicalMachines;

import java.util.ArrayList;
import java.util.List;

import static com.tonywww.foodindustrial.core.datagen.Crafting.keys;
import static com.tonywww.foodindustrial.core.datagen.Crafting.shaped;

/**
 * Generated assets and data of the T2 members and items (I15): casing and air intake block states,
 * models and loot, item models of the frame, upgrades and modules, and the crafting recipes of the
 * machines, members, energy port, upgrades and T2 modules (additives/06 §T2 机械化, game settings). T3
 * and T4 modules get recipes with I16 and I17. The machine blocks come from {@code MachineData}; the
 * mining tags are declared by {@code MechanicalMachines}.
 */
public final class MechanicalData {
    private static final String NS = ModInfo.MOD_ID;

    private MechanicalData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        List<String> blocks = new ArrayList<>(MechanicalMachines.casings());
        blocks.add("air_intake");
        for (String block : blocks) {
            Models.simpleBlock(sink, block, Models.cubeAll(block));
        }
        List<String> items = new ArrayList<>();
        items.add("machine_frame");
        items.addAll(MechanicalMachines.upgrades());
        items.addAll(MechanicalMachines.modules());
        for (String item : items) {
            Models.generatedItem(sink, item);
        }
        recipes(sink);
    }

    // ---- recipes (additives/06 §T2 机械化：操作与实现规格, game settings, 2026-11-11) ----

    private static void recipes(PlatformDatagen.Sink sink) {
        String common = PlatformDatagen.commonTagNamespace();
        String iron = "#" + common + ":ingots/iron";
        String copper = "#" + common + ":ingots/copper";
        String gold = "#" + common + ":ingots/gold";
        String redstone = "#" + common + ":dusts/redstone";
        String frame = NS + ":machine_frame";
        shaped(sink, "machine_frame", 1, keys('I', iron, 'R', redstone, 'C', copper), "IRI", "ICI", "IRI");
        // machines: the frame and the T1 machine they grow from
        shaped(sink, "crusher", 1, keys('L', "minecraft:flint", 'M', NS + ":stone_mill", 'F', frame, 'I', iron), "LML", "LFL", "III");
        shaped(sink, "solid_liquid_separator", 1, keys('I', iron, 'P', NS + ":screw_press", 'R', redstone, 'F', frame), "IPI", "RFR", "IRI");
        shaped(sink, "stirred_reactor", 1, keys('I', iron, 'B', NS + ":boiling_stove", 'R', redstone, 'F', frame), "IBI", "RFR", "IRI");
        shaped(sink, "evaporating_crystallizer", 1, keys('I', iron, 'T', NS + ":crystallizing_tank", 'R', redstone, 'F', frame),
            "ITI", "RFR", "IRI");
        shaped(sink, "dryer", 1, keys('I', iron, 'D', NS + ":drying_rack", 'R', redstone, 'F', frame), "IDI", "RFR", "IDI");
        shaped(sink, "extraction_tank", 1, keys('C', copper, 'V', NS + ":steeping_vat", 'R', redstone, 'F', frame), "CVC", "RFR", "CRC");
        shaped(sink, "absorption_tower", 1, keys('W', NS + ":tower_wall", 'T', NS + ":metal_tank", 'R', redstone, 'F', frame),
            "WTW", "RFR", "WRW");
        shaped(sink, "rotary_kiln", 1, keys('S', NS + ":kiln_shell", 'B', "minecraft:blast_furnace", 'R', redstone, 'F', frame),
            "SBS", "RFR", "SRS");
        shaped(sink, "mixer", 1, keys('I', iron, 'P', "minecraft:piston", 'R', redstone, 'F', frame), "IPI", "RFR", "IPI");
        // members and ports
        shaped(sink, "tower_wall", 8, keys('I', iron, 'B', "minecraft:brick", 'C', copper), "IBI", "BCB", "IBI");
        shaped(sink, "kiln_shell", 8, keys('I', iron, 'K', NS + ":kiln_brick", 'C', copper), "IKI", "KCK", "IKI");
        shaped(sink, "air_intake", 1, keys('I', iron, 'B', "minecraft:iron_bars"), " I ", "IBI", " I ");
        shaped(sink, "energy_port", 1, keys('I', iron, 'R', "#" + common + ":storage_blocks/redstone"), " I ", "IRI", " I ");
        // upgrades
        shaped(sink, "speed_upgrade", 1, keys('I', iron, 'R', redstone, 'G', gold), "IRI", "RGR", "IRI");
        shaped(sink, "efficiency_upgrade", 1, keys('I', iron, 'R', redstone, 'C', copper), "IRI", "RCR", "IRI");
        shaped(sink, "parallel_upgrade", 1, keys('I', iron, 'R', redstone, 'C', "minecraft:chest"), "IRI", "RCR", "IRI");
        shaped(sink, "standardization_module", 1, keys('I', iron, 'R', redstone, 'C', "minecraft:comparator"), "IRI", "RCR", "IRI");
        // T2 modules
        shaped(sink, "filter_plates", 1, keys('I', iron, 'P', "minecraft:paper", 'R', redstone), "IPI", "PRP", "IPI");
        shaped(sink, "centrifuge_drum", 1, keys('I', iron, 'R', redstone, 'C', copper), "III", "RCR", "III");
        shaped(sink, "corrosion_lining", 1, keys('I', iron, 'C', "minecraft:clay_ball", 'G', "minecraft:glass"), "ICI", "CGC", "ICI");
        shaped(sink, "vacuum_pump", 1, keys('I', iron, 'P', "minecraft:piston", 'G', "minecraft:glass"), "IPI", "IGI", " P ");
        shaped(sink, "chill_roll", 1, keys('I', iron, 'E', "minecraft:ice", 'R', redstone), "III", "ERE", "III");
        shaped(sink, "lead_chamber", 1, keys('I', iron, 'C', copper, 'B', "minecraft:brick"), "ICI", "CBC", "ICI");
        shaped(sink, "emulsifying_head", 1, keys('I', iron, 'R', redstone, 'S', "minecraft:shears"), " I ", "RSR", "III");
    }
}
