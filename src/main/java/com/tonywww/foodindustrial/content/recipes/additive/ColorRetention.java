package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ABSORBING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Colour-retention agents (GB 2760 D.9 护色剂): additives/03 #24 sodium nitrite and saltpetre, and additives/15 §A
 * 173–175.
 */
public final class ColorRetention extends Batch {
    private ColorRetention(RecipeGen.Output out) {
        super(out, "additive/color_retention");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new ColorRetention(out).generate());
    }

    private void generate() {
        nitriteAndSaltpetre();
        colourRetention();
    }

    // ---- 24 nitrite and saltpetre ----

    private void nitriteAndSaltpetre() {
        // 24 C: potassium nitrate by double decomposition, cooled (T2)
        r(REACTING).in("chemicals/sodium_nitrate", 1).in("chemicals/potassium_chloride", 1).fin("water", B).out("potassium_nitrate", 1)
            .out("salt", 1).temp("cooling").add("potassium_nitrate_conversion");
        // calcium nitrate (2026-12-17 user): limestone dissolved in nitric acid, CaCO3 + 2 HNO3 → Ca(NO3)2 + CO2 + H2O
        r(REACTING).in("chemicals/calcium_carbonate", 1).fin("nitric_acid", 2 * B).out("calcium_nitrate", 1)
            .fout("carbon_dioxide", B).method("corrosion_resistant").tier(2).add("calcium_nitrate_from_limestone");
        // and converted to saltpetre with potash, as a nitre bed's liquor was: Ca(NO3)2 + K2CO3 → 2 KNO3 + CaCO3
        r(REACTING).in("chemicals/calcium_nitrate", 1).in("chemicals/potassium_carbonate", 1).fin("water", B)
            .out("potassium_nitrate", 2).out("calcium_carbonate", 1).add("potassium_nitrate_from_calcium_nitrate");
        // 24 D: nitrous gases absorbed in soda (T3): Na2CO3 + NO + NO2 → 2 NaNO2 + CO2
        r(ABSORBING).in("chemicals/soda_ash", 1).fin("nitric_oxide", B).fin("nitrogen_dioxide", B).out("sodium_nitrite", 2)
            .fout("carbon_dioxide", B).add("sodium_nitrite");
        recrystallizing("sodium_nitrite");
    }

    // ---- 173–175 colour-retention agents ----

    private void colourRetention() {
        // 173: sodium nitrate recrystallized to food grade
        recrystallizing("sodium_nitrate");
        // 174 A: saltpetre melted and partly decomposed (P33): 2 KNO3 → 2 KNO2 + O2, leached and fractionally crystallized
        r(KILN).in("chemicals/potassium_nitrate", 2).out("potassium_nitrite", 2).fout("oxygen", B).mode("melting").add("potassium_nitrite");
        // 174 B: nitrous gases absorbed in potassium carbonate: K2CO3 + NO + NO2 → 2 KNO2 + CO2
        r(ABSORBING).in("chemicals/potassium_carbonate", 1).fin("nitric_oxide", B).fin("nitrogen_dioxide", B).out("potassium_nitrite", 2)
            .fout("carbon_dioxide", B).add("potassium_nitrite_absorbing");
        recrystallizing("potassium_nitrite");
        // 175: C12H22CaO14 + FeSO4 → C12H22FeO14 + CaSO4, under nitrogen
        r(REACTING).in("chemicals/calcium_gluconate", 1).in("chemicals/ferrous_sulfate", 1).fin("water", B)
            .out("ferrous_gluconate", 1).out("gypsum", 1).inert().add("ferrous_gluconate");
        recrystallizing("ferrous_gluconate");
    }
}
