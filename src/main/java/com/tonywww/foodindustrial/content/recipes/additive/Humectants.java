package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GAS_REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Humectants (GB 2760 D.15 水分保持剂): additives/03 #10 sodium acid pyrophosphate with the phosphoric acid line,
 * additives/13 #50–53 the sodium phosphates and #78 glycerol, and additives/15 §A 183–193.
 */
public final class Humectants extends Batch {
    private Humectants(RecipeGen.Output out) {
        super(out, "additive/humectant");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Humectants(out).generate());
    }

    private void generate() {
        phosphates();
        sodiumPhosphates();
        glycerol();
        humectants();
    }

    // ---- 10 sodium acid pyrophosphate, the phosphoric acid line ----

    private void phosphates() {
        // A: bone ash and sulfuric acid (T2): Ca5(PO4)3OH + 5 H2SO4 → 3 H3PO4 + 5 CaSO4 + H2O
        r(KILN).in("materials/bone", 4).out("hydroxyapatite", 1).src().mode("calcining").add("bone_ash");
        r(REACTING).in("chemicals/hydroxyapatite", 1).fin("sulfuric_acid", 5 * B).fout("phosphoric_acid", 3 * B).out("gypsum", 5)
            .tier(2).add("phosphoric_acid_from_bone_ash");
        r(BOILING).fin("phosphoric_acid", 2 * B).fout("phosphoric_acid", B).add("phosphoric_acid_concentrating");
        // B: wet process from apatite, purified by solvent extraction (T3)
        r(GRINDING).in("materials/apatite", 1).out("fluorapatite", 1).src().add("fluorapatite");
        r(REACTING).in("chemicals/fluorapatite", 1).fin("sulfuric_acid", 5 * B).fout("phosphoric_acid", 3 * B).out("gypsum", 5)
            .fout("hydrogen_fluoride", B).method("corrosion_resistant").tier(2).add("wet_process_phosphoric_acid");
        r(EXTRACTING).fin("phosphoric_acid", B).fout("phosphoric_acid", 900).mode("liquid_extraction").add("phosphoric_acid_extraction");
        // C: thermal process (T3): electric furnace, phosphorus burnt and hydrated
        r(KILN).in("chemicals/fluorapatite", 2).in("materials/quartz", 6).in("materials/coal", 5).out("white_phosphorus", 1)
            .out("phosphorus_slag", 6).fout("carbon_monoxide", 5 * B).src().temp("extreme").cat("catalysts/electrode", 16)
            .add("white_phosphorus");
        r(GAS_REACTING).in("chemicals/white_phosphorus", 1).out("phosphorus_pentoxide", 1).mode("burning").air().add("phosphorus_pentoxide");
        r(REACTING).in("chemicals/phosphorus_pentoxide", 1).fin("water", 6 * B).fout("phosphoric_acid", 4 * B).tier(2)
            .add("phosphoric_acid_thermal");
        // D: neutralized and condensed (T2): 2 NaH2PO4 → Na2H2P2O7 + H2O
        r(REACTING).in("chemicals/soda_ash", 1).fin("phosphoric_acid", 2 * B).out("monosodium_phosphate", 2).fout("carbon_dioxide", B)
            .add("monosodium_phosphate");
        r(KILN).in("chemicals/monosodium_phosphate", 2).out("sodium_acid_pyrophosphate", 1).mode("condensation")
            .add("sodium_acid_pyrophosphate");
    }

    // ---- 50–53 sodium phosphates ----

    private void sodiumPhosphates() {
        // 50 A: to pH 9 with soda (T2): 2 NaH2PO4 + Na2CO3 → 2 Na2HPO4 + CO2 + H2O
        r(REACTING).in("chemicals/monosodium_phosphate", 2).in("chemicals/soda_ash", 1).fin("water", B).out("disodium_phosphate", 2)
            .fout("carbon_dioxide", B).tier(2).add("disodium_phosphate");
        // 51 A: mixed salts condensed (T3): 2 Na2HPO4 + NaH2PO4 → Na5P3O10 + 2 H2O; 53 A: 2 Na2HPO4 → Na4P2O7 + H2O
        r(KILN).in("chemicals/disodium_phosphate", 2).in("chemicals/monosodium_phosphate", 1).out("sodium_tripolyphosphate", 1)
            .mode("condensation").add("sodium_tripolyphosphate");
        r(KILN).in("chemicals/disodium_phosphate", 2).out("tetrasodium_pyrophosphate", 1).mode("condensation")
            .add("tetrasodium_pyrophosphate");
        // 52 A: monosodium phosphate melted and quenched to a glass (T2; the chill roll step is collapsed)
        r(KILN).in("chemicals/monosodium_phosphate", 1).out("sodium_hexametaphosphate", 1).mode("melting").add("sodium_hexametaphosphate");
    }

    // ---- 78 glycerol: from the soap lye distilled (T2) ----

    private void glycerol() {
        r(DISTILLING).fin("glycerol", B).fout("glycerol", 900).add("glycerol_distilling");
    }

    // ---- 183–193 humectants ----

    private void humectants() {
        // 183: Na2HPO4 + NaOH → Na3PO4 + H2O, crystallized as the dodecahydrate
        r(REACTING).in("chemicals/disodium_phosphate", 1).in("chemicals/sodium_hydroxide", 1).fin("water", B).out("trisodium_phosphate", 1)
            .tier(2).add("trisodium_phosphate");
        recrystallizing("trisodium_phosphate");
        // 184: crystallized at 40–95 °C
        recrystallizing("monosodium_phosphate");
        // 185: 2 H3PO4 + CaCO3 → Ca(H2PO4)2·H2O + CO2
        r(REACTING).in("chemicals/calcium_carbonate", 1).fin("phosphoric_acid", 2 * B).out("monocalcium_phosphate", 1)
            .fout("carbon_dioxide", B).tier(2).add("monocalcium_phosphate");
        // 187: H3PO4 + KCl → KH2PO4 + HCl (the hydrogen chloride to the absorption tower); 186: 2 KH2PO4 + K2CO3 →
        // 2 K2HPO4 + CO2 + H2O (2026-11-12, 11 问题 41)
        r(REACTING).in("chemicals/potassium_chloride", 1).fin("phosphoric_acid", B).out("monopotassium_phosphate", 1)
            .fout("hydrogen_chloride", B).temp("heated").tier(2).add("monopotassium_phosphate");
        recrystallizing("monopotassium_phosphate");
        r(REACTING).in("chemicals/monopotassium_phosphate", 2).in("chemicals/potassium_carbonate", 1).fin("water", B).out("dipotassium_phosphate", 2)
            .fout("carbon_dioxide", B).tier(2).add("dipotassium_phosphate");
        recrystallizing("dipotassium_phosphate");
        // 188, 189: lactic acid neutralized, decoloured (P24), concentrated to a 60 % solution
        r(REACTING).in("chemicals/potassium_carbonate", 1).fin("lactic_acid", 2 * B).fout("potassium_lactate", 2 * B)
            .fout("carbon_dioxide", B).tier(2).add("potassium_lactate");
        r(REACTING).in("chemicals/soda_ash", 1).fin("lactic_acid", 2 * B).fout("sodium_lactate", 2 * B).fout("carbon_dioxide", B)
            .tier(2).add("sodium_lactate");
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("lactic_acid", B).fout("sodium_lactate", B).tier(2)
            .add("sodium_lactate_from_caustic_soda");
        for (String lactate : new String[]{"potassium_lactate", "sodium_lactate"}) {
            r(REACTING).in("chemicals/activated_carbon", 1).fin(lactate, 4 * B).fout(lactate, 4 * B).tier(2).add(lactate + "_decolouring");
        }
        // 190: the acid pyrophosphate and the tetrasodium salt (53) dissolved together in the stirred reactor and dried below
        // 170 °C, where the trisodium salt splits back into the two (11 问题 41: the 1 : 1 orthophosphates in the kiln are 51's
        // inputs): Na2H2P2O7 + Na4P2O7 → 2 Na3HP2O7; 191–193 condensed in the rotary kiln (P43)
        r(REACTING).in("chemicals/sodium_acid_pyrophosphate", 1).in("chemicals/tetrasodium_pyrophosphate", 1).fin("water", B)
            .out("trisodium_pyrophosphate", 2).tier(2).add("trisodium_pyrophosphate");
        r(KILN).in("chemicals/monopotassium_phosphate", 1).out("potassium_polymetaphosphate", 1).mode("melting").temp("high")
            .add("potassium_polymetaphosphate");
        r(KILN).in("chemicals/monocalcium_phosphate", 1).out("calcium_acid_pyrophosphate", 1).mode("condensation")
            .add("calcium_acid_pyrophosphate");
        r(KILN).in("chemicals/dipotassium_phosphate", 2).out("tetrapotassium_pyrophosphate", 1).mode("condensation")
            .add("tetrapotassium_pyrophosphate");
    }
}
