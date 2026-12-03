package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ABSORBING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Raising agents (GB 2760 D.6 膨松剂): additives/03 #6 sodium bicarbonate, #8 ammonium bicarbonate and #9 potassium
 * alum, and additives/15 §A 169–172.
 */
public final class Leavening extends Batch {
    private Leavening(RecipeGen.Output out) {
        super(out, "additive/leavening");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Leavening(out).generate());
    }

    private void generate() {
        bicarbonates();
        alum();
        raising();
    }

    // ---- 6 sodium bicarbonate, 8 ammonium bicarbonate ----

    private void bicarbonates() {
        // 6 A/B: soda solution carbonated (T1 steeping vat with CO2, T2 absorption tower)
        r(ABSORBING).in("chemicals/soda_ash", 1).fin("carbon_dioxide", B).fin("water", B).out("sodium_bicarbonate", 2)
            .add("sodium_bicarbonate");
        recrystallizing("sodium_bicarbonate");
        // baking powder: soda, acid salt and starch, all food grade (6, 10)
        r(MIXING).in("chemicals/sodium_bicarbonate", 1, "food").in("chemicals/sodium_acid_pyrophosphate", 1, "food")
            .in("chemicals/starch", 1, "food").out("baking_powder", 3).mode("blending").add("baking_powder");
        // 8 A: bones and horn distilled dry → hartshorn salt, bone ash left; carbonated to the bicarbonate
        r(KILN).in("materials/bone", 4).out("ammonium_carbonate", 1).src(60).out("hydroxyapatite", 2).src().mode("dry_distillation")
            .add("hartshorn_salt");
        r(KILN).in("materials/horn", 1).out("ammonium_carbonate", 1).src(60).mode("dry_distillation").add("hartshorn_salt_from_horn");
        r(ABSORBING).in("chemicals/ammonium_carbonate", 1).fin("carbon_dioxide", B).fin("water", B).out("ammonium_bicarbonate", 2)
            .add("ammonium_bicarbonate_from_carbonate");
        // 8 B: ammonia and carbon dioxide (T3)
        r(ABSORBING).fin("ammonia", B).fin("carbon_dioxide", B).out("ammonium_bicarbonate", 1).mode("carbonation")
            .add("ammonium_bicarbonate");
    }

    // ---- 9 potassium alum ----

    private void alum() {
        // A: alunite calcined (T1): 2 KAl3(SO4)2(OH)6 → K2SO4 + Al2(SO4)3 + 2 Al2O3 + 6 H2O
        r(GRINDING).in("materials/alunite", 1).out("alunite", 1).src().add("alunite");
        r(KILN).in("chemicals/alunite", 2).out("potassium_sulfate", 1).out("aluminium_sulfate", 1).out("alumina", 2).mode("calcining")
            .add("alunite_calcining");
        r(REACTING).in("chemicals/potassium_sulfate", 1).in("chemicals/aluminium_sulfate", 1).fin("water", B).out("potassium_alum", 2)
            .add("potassium_alum");
        // B: calcined clay in sulfuric acid (T2); C: aluminium hydroxide (T3)
        r(GRINDING).in("materials/clay", 4).out("kaolinite", 1).src().add("kaolinite");
        r(REACTING).in("chemicals/kaolinite", 1).fin("sulfuric_acid", 3 * B).out("aluminium_sulfate", 1).temp("heated").tier(2)
            .add("aluminium_sulfate_from_clay");
        r(REACTING).in("chemicals/aluminium_hydroxide", 2).fin("sulfuric_acid", 3 * B).out("aluminium_sulfate", 1)
            .add("aluminium_sulfate_from_hydroxide");
        recrystallizing("potassium_alum");
    }

    // ---- 169–172 raising agents ----

    private void raising() {
        // ammonium sulfate from hartshorn salt or ammonia and sulfuric acid
        r(REACTING).in("chemicals/ammonium_bicarbonate", 2).fin("sulfuric_acid", B).out("ammonium_sulfate", 1).fout("carbon_dioxide", 2 * B)
            .add("ammonium_sulfate");
        r(ABSORBING).fin("ammonia", 2 * B).fin("sulfuric_acid", B).out("ammonium_sulfate", 1).add("ammonium_sulfate_absorbing");
        // 169: Al2(SO4)3 + (NH4)2SO4 → 2 NH4Al(SO4)2·12H2O, cold crystallized
        r(REACTING).in("chemicals/aluminium_sulfate", 1).in("chemicals/ammonium_sulfate", 1).fin("water", B).out("ammonium_alum", 2)
            .temp("cooling").add("ammonium_alum");
        recrystallizing("ammonium_alum");
        // 170 B: H3PO4 + Ca(OH)2 → CaHPO4·2H2O, cold precipitation keeps the dihydrate
        r(REACTING).in("chemicals/slaked_lime", 1).fin("phosphoric_acid", B).out("dicalcium_phosphate", 1).temp("cooling").tier(2)
            .add("dicalcium_phosphate");
        // 171: phosphoric acid takes up ammonia to pH 8 in the tower
        // 171: monoammonium phosphate (454) ammoniated a second time (2026-11-12, 11 问题 41)
        r(ABSORBING).in("chemicals/monoammonium_phosphate", 1).fin("ammonia", B).out("diammonium_phosphate", 1).add("diammonium_phosphate");
        // 172 A: hartshorn salt resublimed (P20); B: ammonia, carbon dioxide and steam (carbamate mixture, as ammonium carbonate)
        r(DISTILLING).in("chemicals/ammonium_carbonate", 2).out("ammonium_carbonate", 1).mode("sublimation")
            .add("ammonium_carbonate_sublimation");
        r(ABSORBING).fin("ammonia", 2 * B).fin("carbon_dioxide", B).out("ammonium_carbonate", 1).mode("absorption")
            .add("ammonium_carbonate");
    }
}
