package com.tonywww.foodindustrial.content.recipes.chemical;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ABSORBING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * The aromatic chain of the synthetic colours (additives/14 §A, P66–P70): benzene and naphthalene nitrated, reduced
 * and sulfonated to the diazo and coupling components, and the aluminium hydroxide of the lakes.
 */
public final class Aromatics extends Batch {
    private Aromatics(RecipeGen.Output out) {
        super(out, "chemical");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Aromatics(out).generate());
    }

    private void generate() {
        aromatics();
    }

    // ---- the aromatic chain (P66–P70) ----

    private void aromatics() {
        // nitration, reduction, sulfonation: benzene → nitrobenzene → aniline → sulfanilic acid
        r(REACTING).fin("benzene", B).fin("nitric_acid", B).fin("sulfuric_acid", 200).fout("nitrobenzene", B).temp("cooling")
            .method("corrosion_resistant").add("nitrobenzene");
        r(REACTING).fin("nitrobenzene", B).fin("hydrogen", 3 * B).fout("aniline", B).mode("hydrogenation").pressure("high").temp("heated")
            .cat("catalysts/nickel", 64).add("aniline");
        r(REACTING).in("materials/iron", 3).fin("nitrobenzene", B).fin("hydrochloric_acid", 200).fout("aniline", B).temp("heated")
            .add("aniline_by_iron");
        r(REACTING).fin("aniline", B).fin("sulfuric_acid", B).out("sulfanilic_acid", 1).temp("heated").add("sulfanilic_acid");
        // diazotization at 0–5 °C (P68): C6H7NO3S + NaNO2 + HCl → C6H4N2O3S + NaCl + 2 H2O
        r(REACTING).in("chemicals/sulfanilic_acid", 1).in("chemicals/sodium_nitrite", 1).fin("hydrochloric_acid", B)
            .fout("sulfanilic_diazonium", B).out("salt", 1).temp("cooling").add("sulfanilic_diazonium");
        // sodium sulfite (reductions, P67): Na2CO3 + SO2 → Na2SO3 + CO2
        r(ABSORBING).in("chemicals/soda_ash", 1).fin("sulfur_dioxide", B).out("sodium_sulfite", 1).fout("carbon_dioxide", B)
            .add("sodium_sulfite");
        r(REACTING).in("chemicals/sodium_sulfite", 2).fin("sulfanilic_diazonium", B).out("hydrazinobenzenesulfonic_acid", 1)
            .out("sodium_sulfate", 1).add("hydrazinobenzenesulfonic_acid");
        // naphthalene: sulfonated hot, alkali fusion (P70) to 2-naphthol; Schaeffer's and G acid
        r(REACTING).in("chemicals/naphthalene", 1).fin("sulfuric_acid", B).out("naphthalene_sulfonic_acid", 1).temp("heated")
            .add("naphthalene_sulfonic_acid");
        // the fusion gives the naphtholate, acidified in water in the stirred reactor (the kiln takes no fluid, 11 问题 42):
        // C10H8O3S + 3 NaOH → C10H7NaO + Na2SO3 + 2 H2O; 2 C10H7NaO + H2SO4 → 2 C10H8O + Na2SO4
        r(KILN).in("chemicals/naphthalene_sulfonic_acid", 1).in("chemicals/sodium_hydroxide", 3).out("sodium_2_naphtholate", 1)
            .out("sodium_sulfite", 1).mode("alkali_fusion").add("sodium_2_naphtholate");
        r(REACTING).in("chemicals/sodium_2_naphtholate", 2).fin("water", B).fin("sulfuric_acid", B).out("beta_naphthol", 2)
            .out("sodium_sulfate", 1).tier(2).add("beta_naphthol");
        r(REACTING).in("chemicals/beta_naphthol", 1).fin("sulfuric_acid", B).out("schaeffer_acid", 1).add("schaeffer_acid");
        // G acid: co-produced with R acid since I30 (additive.Colorants, 2026-11-11, user)
        r(REACTING).in("chemicals/naphthalene", 1).fin("nitric_acid", B).fin("sulfuric_acid", 200).out("nitronaphthalene", 1)
            .temp("cooling").method("corrosion_resistant").add("nitronaphthalene");
        r(REACTING).in("chemicals/nitronaphthalene", 1).fin("hydrogen", 3 * B).out("naphthylamine", 1).mode("hydrogenation")
            .pressure("high").temp("heated").cat("catalysts/nickel", 64).add("naphthylamine");
        // naphthionic acid sulfonated and diazotized in one charge
        r(REACTING).in("chemicals/naphthylamine", 1).in("chemicals/sodium_nitrite", 1).fin("sulfuric_acid", B)
            .fin("hydrochloric_acid", B).fout("naphthionic_diazonium", B).temp("cooling").add("naphthionic_diazonium");
        // tar acids washed out of coal tar with caustic soda (90–92)
        r(EXTRACTING).in("chemicals/sodium_hydroxide", 1).fin("coal_tar", B).out("phenol", 1).src(80).out("p_cresol", 1).src(80)
            .mode("liquid_extraction").add("tar_acids");
        // aluminium hydroxide, freshly made (P71): Al2(SO4)3 + 3 Na2CO3 + 3 H2O → 2 Al(OH)3 + 3 Na2SO4 + 3 CO2
        r(REACTING).in("chemicals/aluminium_sulfate", 1).in("chemicals/soda_ash", 3).fin("water", B).out("aluminium_hydroxide", 2)
            .out("sodium_sulfate", 3).fout("carbon_dioxide", 3 * B).add("aluminium_hydroxide");
    }
}
