package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CRYSTALLIZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Flavour enhancers (GB 2760 D.12 增味剂): additives/03 #4 monosodium glutamate, additives/13 #73 the nucleotides and
 * additives/15 §A 176–180.
 */
public final class FlavorEnhancers extends Batch {
    private FlavorEnhancers(RecipeGen.Output out) {
        super(out, "additive/flavor_enhancer");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new FlavorEnhancers(out).generate());
    }

    private void generate() {
        glutamate();
        nucleotides();
        flavourEnhancers();
    }

    // ---- 4 monosodium glutamate ----

    private void glutamate() {
        // A: gluten hydrolysed by hydrochloric acid (T2), neutralized to the isoelectric point
        r(REACTING).in("chemicals/gluten", 4).fin("hydrochloric_acid", 2 * B).out("glutamic_acid_hydrochloride", 1).temp("heated")
            .method("corrosion_resistant").add("glutamic_acid_hydrochloride");
        r(REACTING).in("chemicals/glutamic_acid_hydrochloride", 1).in("chemicals/sodium_hydroxide", 1).fin("water", B)
            .out("glutamic_acid", 1).out("salt", 1).tier(2).add("glutamic_acid_from_hydrochloride");
        // neutralized with soda: 2 C5H9NO4 + Na2CO3 → 2 C5H8NNaO4 + CO2 + H2O
        r(REACTING).in("chemicals/glutamic_acid", 2).in("chemicals/soda_ash", 1).fin("water", B).out("monosodium_glutamate", 2)
            .fout("carbon_dioxide", B).add("monosodium_glutamate");
        // B: aseptic fermentation with ammonia (T4), broth to isoelectric crystals
        r(FERMENTING).in("chemicals/glucose", 1).fin("ammonia", B).fin("water", B).cat("cultures/corynebacterium", CULTURE_RUNS, PURE)
            .fout("glutamate_broth", B).fout("carbon_dioxide", B).src().sterile().mode("aerated").add("glutamate_broth");
        r(CRYSTALLIZING).fin("glutamate_broth", B).fin("sulfuric_acid", 500).out("glutamic_acid", 1).src(95).mode("isoelectric")
            .add("glutamic_acid_isoelectric");
        recrystallizing("monosodium_glutamate");
        decolouring("monosodium_glutamate");
    }

    // ---- 73 nucleotides ----

    private void nucleotides() {
        // 73 A: yeast RNA cut by nuclease (T4); with deaminase the adenylic acid becomes inosinic acid
        // I31: the rest of the hydrolysate (cytidylic and uridylic acids) is kept for 551, 552
        r(FERMENTING).in("materials/spent_yeast", 4).in("chemicals/salt", 1).fin("water", B).cat("enzymes/nuclease", ENZYME_RUNS)
            .out("guanylic_acid", 1).src(60).fout("nucleotide_hydrolysate", 500).sterile().airtight().add("guanylic_acid");
        r(FERMENTING).in("materials/spent_yeast", 4).in("chemicals/salt", 1).fin("water", B).cat("enzymes/nuclease", ENZYME_RUNS)
            .cat("enzymes/deaminase", ENZYME_RUNS).out("inosinic_acid", 1).src(60).sterile().airtight().add("inosinic_acid");
        r(REACTING).in("chemicals/inosinic_acid", 1).in("chemicals/sodium_hydroxide", 2).fin("water", B).out("inosinic_disodium", 1)
            .add("inosinic_disodium");
        r(REACTING).in("chemicals/guanylic_acid", 1).in("chemicals/sodium_hydroxide", 2).fin("water", B).out("guanylic_disodium", 1)
            .add("guanylic_disodium");
        recrystallizing("inosinic_disodium");
        recrystallizing("guanylic_disodium");
    }

    // ---- 176–180 flavour enhancers ----

    private void flavourEnhancers() {
        // 178: maleic acid hydrogenated on nickel (P46), neutralized: C4H4O4 + H2 → C4H6O4; + 2 NaOH → C4H4Na2O4
        r(REACTING).in("chemicals/maleic_acid", 1).fin("hydrogen", B).out("succinic_acid", 1).mode("hydrogenation").pressure("high")
            .temp("heated").cat("catalysts/nickel", 64).add("succinic_acid");
        recrystallizing("succinic_acid");
        r(REACTING).in("chemicals/succinic_acid", 1).in("chemicals/sodium_hydroxide", 2).fin("water", B).out("disodium_succinate", 1)
            .tier(2).add("disodium_succinate");
        recrystallizing("disodium_succinate");
        // 179: L-aspartic acid decarboxylated by immobilized Pseudomonas dacunhae cells: C4H7NO4 → C3H7NO2 + CO2
        r(FERMENTING).in("chemicals/l_aspartic_acid", 1).fin("water", B).cat("catalysts/immobilized_aspartate_decarboxylase", IMMOBILIZED_RUNS)
            .out("l_alanine", 1).src(95).fout("carbon_dioxide", B).sterile().airtight().add("l_alanine");
        decolouring("l_alanine");
        recrystallizing("l_alanine");
        // 180 A: gelatin boiled with dilute sulfuric acid, limed, the glycine crystallized (crude, with other amino acids)
        r(REACTING).in("chemicals/gelatin", 4).in("chemicals/slaked_lime", 1).fin("sulfuric_acid", B).out("glycine", 1).src()
            .out("gypsum", 1).temp("heated").tier(2).add("glycine_from_gelatin");
        // 180 B: C2H3ClO2 + 2 NH3 → C2H5NO2 + NH4Cl, the ammonium chloride crystallized apart
        r(REACTING).in("chemicals/chloroacetic_acid", 1).fin("ammonia", 2 * B).fin("water", B).out("glycine", 1).out("ammonium_chloride", 1)
            .tier(2).add("glycine");
        recrystallizing("glycine");
    }
}
