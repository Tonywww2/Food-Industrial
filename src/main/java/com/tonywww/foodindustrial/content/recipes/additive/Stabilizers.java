package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CRYSTALLIZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DRYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ELECTROLYZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GAS_REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SEPARATING;

/**
 * Stabilizers and firming agents (GB 2760 D.18 稳定剂和凝固剂): additives/03 #11 magnesium chloride, #12 calcium sulfate
 * and #13 glucono-δ-lactone, additives/13 #74 calcium chloride and #78 propylene glycol, and additives/15 §D 281–286.
 */
public final class Stabilizers extends Batch {
    private Stabilizers(RecipeGen.Output out) {
        super(out, "additive/stabilizer");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Stabilizers(out).generate());
    }

    private void generate() {
        magnesium();
        gypsum();
        gluconoLactone();
        calciumChloride();
        propyleneGlycol();
        stabilizers();
    }

    // ---- 11 magnesium chloride ----

    private void magnesium() {
        // B: bittern boiled down: salt and Epsom salt first; cooled, carnallite and magnesium chloride (T1)
        r(CRYSTALLIZING).fin("bittern", 2 * B).out("salt", 1).src().out("epsom_salt", 1).src().temp("heated").add("bittern_evaporating");
        r(CRYSTALLIZING).fin("bittern", 2 * B).out("carnallite", 1).src().temp("cooling").add("bittern_cooling");
        r(CRYSTALLIZING).in("chemicals/carnallite", 1).fin("water", B).out("potassium_chloride", 1).out("magnesium_chloride", 1)
            .temp("heated").add("carnallite_dissolving");
        // C: magnesia precipitated from sea water by lime, dissolved in hydrochloric acid (T3)
        r(REACTING).in("chemicals/slaked_lime", 1).fin("seawater", 4 * B).out("magnesium_hydroxide", 1).src().add("magnesium_hydroxide");
        r(REACTING).in("chemicals/magnesium_hydroxide", 1).fin("hydrochloric_acid", 2 * B).out("magnesium_chloride", 1)
            .add("magnesium_chloride");
        // calcium chloride: limestone in hydrochloric acid (15, 17), also left by the ammonia recovery (5 D)
        r(REACTING).in("chemicals/calcium_carbonate", 1).fin("hydrochloric_acid", 2 * B).out("calcium_chloride", 1)
            .fout("carbon_dioxide", B).add("calcium_chloride");
        recrystallizing("magnesium_chloride");
    }

    // ---- 12 calcium sulfate ----

    private void gypsum() {
        // B: limestone in dilute sulfuric acid (T2); C: the calcium-salt filter cakes washed
        r(REACTING).in("chemicals/calcium_carbonate", 1).fin("sulfuric_acid", B).out("gypsum", 1).fout("carbon_dioxide", B).tier(2)
            .add("gypsum_precipitated");
        r(SEPARATING).in("chemicals/gypsum", 4).fin("water", B).out("gypsum", 4).method("filtration").add("gypsum_washing");
    }

    // ---- 13 glucono-δ-lactone ----

    private void gluconoLactone() {
        // B: glucose oxidized at the anode or by air over gold / palladium (T3)
        r(ELECTROLYZING).in("chemicals/glucose", 1).fin("water", B).fout("gluconic_acid", B).fout("hydrogen", B).src()
            .mode("electrooxidation").cat("catalysts/electrode", 64).add("gluconic_acid_electrolysis");
        r(REACTING).in("chemicals/glucose", 2).fin("oxygen", B).fin("water", B).fout("gluconic_acid", 2 * B).mode("pressure_oxidation")
            .pressure("pressurized").cat("catalysts/noble_metal", 64).add("gluconic_acid_catalytic");
        // A: glucose oxidase with air in the stirred reactor (I56, 11 问题 86), the acid's purity as the catalytic oxidation
        r(REACTING).in("chemicals/glucose", 2).fin("water", B).cat("enzymes/glucose_oxidase", ENZYME_RUNS).fout("gluconic_acid", 2 * B)
            .air().add("gluconic_acid_enzymatic");
        // A: aseptic aerated fermentation (T4), freed by ion exchange
        // the pH held by chalk: calcium gluconate (113), split with sulfuric acid
        r(FERMENTING).in("chemicals/glucose", 2).in("chemicals/calcium_carbonate", 1).fin("water", 2 * B)
            .cat("cultures/aspergillus_niger", CULTURE_RUNS, PURE).out("calcium_gluconate", 1).src(90).fout("carbon_dioxide", B).src()
            .sterile().mode("aerated").add("calcium_gluconate_aseptic");
        r(REACTING).in("chemicals/calcium_gluconate", 1).fin("sulfuric_acid", B).fout("gluconic_acid", 2 * B).out("gypsum", 1)
            .add("gluconic_acid_from_calcium_gluconate");
        adsorbing("gluconic_acid", "catalysts/ion_exchange_resin", "ion_exchange");
        // concentrated under vacuum, crystallized as the lactone: C6H12O7 → C6H10O6 + H2O
        r(CRYSTALLIZING).fin("gluconic_acid", B).out("glucono_delta_lactone", 1).mode("evaporative_crystallization").pressure("vacuum")
            .add("glucono_delta_lactone");
        recrystallizing("glucono_delta_lactone");
    }

    // ---- 74 calcium chloride, recrystallized (made with magnesium chloride, above) ----

    private void calciumChloride() {
        recrystallizing("calcium_chloride");
    }

    // ---- 78 propylene glycol: propylene oxide hydrated (T3) ----

    private void propyleneGlycol() {
        r(REACTING).fin("propylene_oxide", B).fin("water", B).fout("propylene_glycol", B).pressure("pressurized").add("propylene_glycol");
        r(DISTILLING).fin("propylene_glycol", B).fout("propylene_glycol", 900).method("multi_fraction").add("propylene_glycol_rectifying");
    }

    // ---- 281–286 stabilizers and firming agents ----

    private void stabilizers() {
        // 281 A (optional route, hydrogen cyanide): formaldehyde over silver (P35), cyanomethylation of ethylenediamine;
        // B is I20's chloroacetate route; the acid of I20, then the disodium salt crystallized cold as the dihydrate
        r(GAS_REACTING).fin("methanol", 2 * B).fout("formaldehyde", 2 * B).mode("gas_catalysis").air().cat("catalysts/silver", 64)
            .add("formaldehyde");
        r(REACTING).in("chemicals/sodium_hydroxide", 4).fin("ethylenediamine", B).fin("formaldehyde", 4 * B).fin("hydrogen_cyanide", 4 * B)
            .fout("tetrasodium_edta", B).fout("ammonia", 4 * B).add("tetrasodium_edta_cyanomethylation");
        r(REACTING).in("chemicals/edta", 1).in("chemicals/sodium_hydroxide", 2).fin("water", B).out("disodium_edta", 1).temp("cooling")
            .add("disodium_edta");
        recrystallizing("disodium_edta");
        // 282: stannous chloride from tin and hydrochloric acid; distannous citrate; the disodium salt in ethanol
        r(REACTING).in("materials/tin", 1).fin("hydrochloric_acid", 2 * B).out("stannous_chloride", 1).fout("hydrogen", B)
            .method("corrosion_resistant").add("stannous_chloride");
        r(REACTING).in("chemicals/stannous_chloride", 2).in("chemicals/sodium_hydroxide", 4).in("chemicals/citric_acid", 1).fin("water", B)
            .out("distannous_citrate", 1).out("salt", 4).temp("heated").tier(2).add("distannous_citrate");
        r(REACTING).in("chemicals/distannous_citrate", 1).in("chemicals/citric_acid", 1).in("chemicals/sodium_hydroxide", 4)
            .fin("ethanol", B).out("disodium_stannous_citrate", 2).fout("ethanol", 900).src().temp("heated").tier(2)
            .add("disodium_stannous_citrate");
        // 284, 301: cyclodextrin glucanotransferase on liquefied starch with a guest that precipitates the complex (P88);
        // the guest steam-stripped back; 285: without guest, the leftover dextrin split to glucose by glucoamylase
        r(REACTING).fin("liquefied_starch", B).fin("cyclohexane", 200).cat("enzymes/cgtase", ENZYME_RUNS)
            .out("alpha_cd_cyclohexane_complex", 1).temp("heated").tier(2).add("alpha_cd_cyclohexane_complex");
        r(DISTILLING).in("chemicals/alpha_cd_cyclohexane_complex", 1).fin("water", B).out("alpha_cyclodextrin", 1).src()
            .fout("cyclohexane", 150).src().mode("steam_distillation").add("alpha_cyclodextrin");
        r(REACTING).fin("liquefied_starch", B).fin("toluene", 200).cat("enzymes/cgtase", ENZYME_RUNS)
            .out("beta_cd_toluene_complex", 1).temp("heated").tier(2).add("beta_cd_toluene_complex");
        r(DISTILLING).in("chemicals/beta_cd_toluene_complex", 1).fin("water", B).out("beta_cyclodextrin", 1).src()
            .fout("toluene", 150).src().mode("steam_distillation").add("beta_cyclodextrin");
        r(REACTING).fin("liquefied_starch", B).fin("water", B).cat("enzymes/cgtase", ENZYME_RUNS).out("gamma_cyclodextrin", 1).src(30)
            .out("glucose", 2).src().temp("heated").tier(2).add("gamma_cyclodextrin");
        resin("gamma_cyclodextrin", "catalysts/macroporous_resin");
        for (String cd : new String[]{"alpha_cyclodextrin", "beta_cyclodextrin", "gamma_cyclodextrin"}) {
            decolouring(cd);
            recrystallizing(cd);
        }
        // maltodextrin (carrier of the water-soluble colour line): starch liquefied to DE 10–20, spray dried
        r(DRYING).fin("liquefied_starch", B).out("maltodextrin", 1).src().tier(2).add("maltodextrin");
        // 286: L-aspartic acid polycondensed solid-state in the kiln (P43), ring opened with potash, spray dried
        r(KILN).in("chemicals/l_aspartic_acid", 1).out("polysuccinimide", 1).mode("condensation").add("polysuccinimide");
        r(REACTING).in("chemicals/polysuccinimide", 1).in("chemicals/potassium_hydroxide", 1).fin("water", B)
            .out("potassium_polyaspartate", 1).tier(2).add("potassium_polyaspartate");
        sprayDrying("potassium_polyaspartate");
    }
}
