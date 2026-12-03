package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ELECTROLYZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PURIFYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Other additives (GB 2760 D.23 其他): additives/13 #75 potassium chloride and additives/15 §E 364–372. Nitrogen (373) is
 * made with the gases ({@code chemical.Inorganics}).
 */
public final class Others extends Batch {
    private Others(RecipeGen.Output out) {
        super(out, "additive/other");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Others(out).generate());
    }

    private void generate() {
        potassiumChloride();
        others();
    }

    // ---- 75 potassium chloride, recrystallized (made from carnallite, additive.Stabilizers) ----

    private void potassiumChloride() {
        recrystallizing("potassium_chloride");
    }

    // ---- 364–372 others ----

    private void others() {
        // 364: pyrolusite fused with potash in air (P33), A disproportionated with carbon dioxide, B oxidized at the anode
        r(GRINDING).in("materials/pyrolusite", 1).out("manganese_dioxide", 1).src().add("manganese_dioxide");
        r(KILN).in("chemicals/manganese_dioxide", 2).in("chemicals/potassium_hydroxide", 4).out("potassium_manganate", 2).mode("roasting")
            .add("potassium_manganate");
        r(REACTING).in("chemicals/potassium_manganate", 3).fin("carbon_dioxide", 2 * B).fin("water", B).out("potassium_permanganate", 2)
            .out("manganese_dioxide", 1).tier(2).add("potassium_permanganate");
        r(ELECTROLYZING).in("chemicals/potassium_manganate", 2).fin("water", 2 * B).out("potassium_permanganate", 2).fout("hydrogen", B)
            .mode("electrooxidation").cat("catalysts/electrode", 64).add("potassium_permanganate_electrolytic");
        recrystallizing("potassium_permanganate");
        // 366 A: tea dust sublimed (crude); B (optional route, hydrogen cyanide): urea, methylamine, dimethylurea, cyanoacetic acid,
        // the uracil, theophylline in one pot, methylated; C: supercritical decaffeination of green coffee
        r(DISTILLING).in("materials/tea", 8).out("caffeine", 1).src().mode("sublimation").add("caffeine_sublimation");
        r(REACTING).fin("methanol", B).fin("ammonia", B).fout("methylamine", B).pressure("pressurized").temp("heated").add("methylamine");
        r(REACTING).in("chemicals/urea", 1).fin("methylamine", 2 * B).out("dimethylurea", 1).fout("ammonia", 2 * B).temp("heated")
            .add("dimethylurea");
        r(REACTING).in("chemicals/chloroacetic_acid", 1).in("chemicals/sodium_hydroxide", 1).fin("hydrogen_cyanide", B)
            .out("cyanoacetic_acid", 1).out("salt", 1).add("cyanoacetic_acid");
        r(REACTING).in("chemicals/dimethylurea", 1).in("chemicals/cyanoacetic_acid", 1).fin("acetic_anhydride", B)
            .out("aminodimethyluracil", 1).fout("acetic_acid", 2 * B).src(30).add("aminodimethyluracil");
        r(REACTING).in("chemicals/sodium_methoxide", 1).fin("carbon_monoxide", 4 * B).fin("water", 4 * B).fin("methanol", 100)
            .fout("formic_acid", 4 * B).pressure("pressurized").temp("heated").add("formic_acid");
        r(REACTING).in("chemicals/aminodimethyluracil", 1).in("chemicals/sodium_nitrite", 1).fin("hydrochloric_acid", B)
            .fin("formic_acid", B).fin("hydrogen", 2 * B).out("theophylline", 1).out("salt", 1).mode("hydrogenation").pressure("high")
            .cat("catalysts/palladium", 64).add("theophylline");
        r(REACTING).in("chemicals/theophylline", 1).in("chemicals/sodium_hydroxide", 1).fin("methyl_chloride", B).out("caffeine", 1)
            .out("salt", 1).add("caffeine");
        r(EXTRACTING).in("materials/coffee_bean", 8).fin("carbon_dioxide", B).out("caffeine", 1).src(60).fout("carbon_dioxide", 900).src()
            .method("supercritical").add("caffeine_from_decaffeination");
        recrystallizing("caffeine");
        // 367: chili powder in ethanol (the oleoresin of 60 B)
        r(EXTRACTING).in("materials/chili_powder", 4).fin("ethanol", B).fout("paprika_oleoresin", 250).fout("ethanol", 750).src()
            .mode("solvent_extraction").add("paprika_oleoresin_by_ethanol");
        // 368: with caustic soda (T2)
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("acetic_acid", B).out("sodium_acetate", 1).tier(2)
            .add("sodium_acetate_by_caustic_soda");
        recrystallizing("sodium_acetate");
        // 369: guar gum partly hydrolysed with hemicellulase (mannanase) and papain (P56), decoloured, spray dried
        r(REACTING).in("chemicals/guar_gum", 4).in("enzymes/papain", 1).fin("water", B).cat("enzymes/hemicellulase", ENZYME_RUNS)
            .out("galactomannan", 4).temp("heated").tier(2).add("galactomannan");
        decolouring("galactomannan");
        sprayDrying("galactomannan");
        // 370: hardened oil oxidized warm in air
        r(REACTING).in("chemicals/hardened_oil", 1).fin("oxygen", B).out("oxystearin", 1).src().mode("pressure_oxidation")
            .pressure("pressurized").temp("heated").add("oxystearin");
        // 371: the recombinant yeast induced with galactose (lactose as its source), ultrafiltered
        r(FERMENTING).in("chemicals/glucose", 2).in("chemicals/lactose", 1).fin("water", 2 * B).cat("cultures/yeast_isp", CULTURE_RUNS, PURE)
            .fout("ice_structuring_protein", B).src(0.2).sterile().mode("aerated").add("ice_structuring_protein");
        r(PURIFYING).fin("ice_structuring_protein", B).fout("ice_structuring_protein", 500).mode("ultrafiltration")
            .add("ice_structuring_protein_ultrafiltration");
        // 372 B: magnesite and dilute sulfuric acid; A recrystallized from the bittern salt
        r(GRINDING).in("materials/magnesite", 1).out("magnesite", 1).src().add("magnesite");
        r(REACTING).in("chemicals/magnesite", 1).fin("sulfuric_acid", B).out("epsom_salt", 1).fout("carbon_dioxide", B).tier(2)
            .add("epsom_salt");
        recrystallizing("epsom_salt");
    }
}
