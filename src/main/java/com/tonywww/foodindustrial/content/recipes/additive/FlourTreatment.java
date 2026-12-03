package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CRYSTALLIZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ELECTROLYZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Flour-treatment agents (GB 2760 D.13 面粉处理剂): additives/15 §A 181, 182.
 */
public final class FlourTreatment extends Batch {
    private FlourTreatment(RecipeGen.Output out) {
        super(out, "additive/flour_treatment");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new FlourTreatment(out).generate());
    }

    private void generate() {
        flourTreatment();
    }

    // ---- 181, 182 flour-treatment agents ----

    private void flourTreatment() {
        // 181 A: keratin refluxed in hydrochloric acid (P39), cystine at its isoelectric point, reduced at the cathode (P48)
        r(REACTING).in("materials/feather", 8).fin("hydrochloric_acid", 2 * B).out("l_cystine", 1).src().temp("heated")
            .method("corrosion_resistant").add("l_cystine");
        r(REACTING).in("materials/wool", 8).fin("hydrochloric_acid", 2 * B).out("l_cystine", 1).src().temp("heated")
            .method("corrosion_resistant").add("l_cystine_from_wool");
        decolouring("l_cystine");
        recrystallizing("l_cystine");
        r(ELECTROLYZING).in("chemicals/l_cystine", 1).fin("hydrochloric_acid", B).out("l_cysteine", 2).mode("electroreduction")
            .cat("catalysts/electrode", 64).add("l_cysteine");
        // 181 B: the engineered E. coli on glucose and ammonium sulfate
        r(FERMENTING).in("chemicals/glucose", 2).in("chemicals/ammonium_sulfate", 1).fin("water", B)
            .cat("cultures/e_coli_cysteine", CULTURE_RUNS, PURE).out("l_cysteine", 1).src(90).sterile().mode("aerated")
            .add("l_cysteine_fermentation");
        // the hydrochloride, crystallized as the monohydrate: C3H7NO2S + HCl + H2O → C3H8ClNO2S·H2O
        r(CRYSTALLIZING).in("chemicals/l_cysteine", 1).fin("hydrochloric_acid", B).out("l_cysteine_hydrochloride", 1).temp("cooling")
            .add("l_cysteine_hydrochloride");
        recrystallizing("l_cysteine_hydrochloride");
        // 182 A: basic carbonate thrown down from magnesium chloride and soda ash
        r(REACTING).in("chemicals/magnesium_chloride", 5).in("chemicals/soda_ash", 5).fin("water", B).out("magnesium_carbonate", 1)
            .out("salt", 10).fout("carbon_dioxide", B).add("magnesium_carbonate");
        // 182 B: magnesium hydroxide carbonated under pressure, the bicarbonate solution boiled
        r(REACTING).in("chemicals/magnesium_hydroxide", 1).fin("carbon_dioxide", 2 * B).fin("water", B).fout("magnesium_bicarbonate", B)
            .pressure("pressurized").add("magnesium_bicarbonate");
        r(CRYSTALLIZING).fin("magnesium_bicarbonate", 5 * B).out("magnesium_carbonate", 1).fout("carbon_dioxide", 6 * B)
            .temp("heated").tier(2).add("magnesium_carbonate_from_bicarbonate");
    }
}
