package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ABSORBING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CRYSTALLIZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Bleaching agents (GB 2760 D.5 漂白剂): additives/03 #25 sodium metabisulfite and additives/15 §A 164–168.
 */
public final class Bleaching extends Batch {
    private Bleaching(RecipeGen.Output out) {
        super(out, "additive/bleaching");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Bleaching(out).generate());
    }

    private void generate() {
        metabisulfite();
        bleaching();
    }

    // ---- 25 metabisulfite ----

    private void metabisulfite() {
        // 25 B: sulfur dioxide absorbed in soda to bisulfite, crystallized as metabisulfite (T2)
        r(ABSORBING).in("chemicals/soda_ash", 1).fin("sulfur_dioxide", 2 * B).fin("water", B).fout("sodium_bisulfite", 2 * B)
            .fout("carbon_dioxide", B).add("sodium_bisulfite");
        r(CRYSTALLIZING).fin("sodium_bisulfite", 2 * B).out("sodium_metabisulfite", 1).temp("cooling").add("sodium_metabisulfite");
    }

    // ---- 164–168 bleaching agents ----

    private void bleaching() {
        // 164: K2CO3 + 2 SO2 → K2S2O5 + CO2, absorbed to pH 4 and crystallized cold
        r(ABSORBING).in("chemicals/potassium_carbonate", 1).fin("sulfur_dioxide", 2 * B).out("potassium_metabisulfite", 1)
            .fout("carbon_dioxide", B).tier(2).add("potassium_metabisulfite");
        // 165: 2 NaHSO3 + Na2CO3 → 2 Na2SO3 + CO2 + H2O, hot crystallized anhydrous
        r(REACTING).in("chemicals/soda_ash", 1).fin("sodium_bisulfite", 2 * B).out("sodium_sulfite", 2).fout("carbon_dioxide", B)
            .temp("heated").tier(2).add("sodium_sulfite_from_bisulfite");
        recrystallizing("sodium_sulfite");
        // 166: the solution decoloured on activated carbon (P24)
        r(REACTING).in("chemicals/activated_carbon", 1).fin("sodium_bisulfite", 4 * B).fout("sodium_bisulfite", 4 * B).tier(2)
            .add("sodium_bisulfite_decolouring");
        // 167 A: zinc dust and sulfur dioxide, zinc thrown down with caustic soda, salted out, dried under nitrogen
        r(REACTING).in("materials/zinc", 1).fin("sulfur_dioxide", 2 * B).fin("water", B).fout("zinc_dithionite", B).tier(2)
            .add("zinc_dithionite");
        r(REACTING).in("chemicals/sodium_hydroxide", 2).in("chemicals/salt", 1).fin("zinc_dithionite", B)
            .out("sodium_dithionite", 1).out("zinc_hydroxide", 1).inert().add("sodium_dithionite");
        // 167 B: sodium formate from carbon monoxide, reduced with sulfur dioxide in aqueous methanol (inert)
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("carbon_monoxide", B).out("sodium_formate", 1).pressure("pressurized")
            .temp("heated").add("sodium_formate");
        r(REACTING).in("chemicals/sodium_formate", 1).in("chemicals/sodium_hydroxide", 1).fin("sulfur_dioxide", 2 * B)
            .fin("methanol", B).out("sodium_dithionite", 1).fout("methanol", 900).src().pressure("pressurized").temp("heated")
            .add("sodium_dithionite_formate");
        // 168 B: sublimed sulfur (P20)
        r(DISTILLING).in("chemicals/sulfur", 2).out("sulfur", 1).mode("sublimation").add("sulfur_sublimation");
    }
}
