package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Anticaking agents (GB 2760 D.2 抗结剂): additives/13 #49 tricalcium phosphate, #76 silicon dioxide and #77 potassium
 * ferrocyanide, and additives/15 §A 156–162.
 */
public final class Anticaking extends Batch {
    private Anticaking(RecipeGen.Output out) {
        super(out, "additive/anticaking");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Anticaking(out).generate());
    }

    private void generate() {
        tricalciumPhosphate();
        silicaAndFerrocyanide();
        anticaking();
    }

    // ---- 49 tricalcium phosphate ----

    private void tricalciumPhosphate() {
        // 49 A: phosphoric acid limed past the hydrogen phosphate (170) (T2, 11 问题 41): 2 CaHPO4 + Ca(OH)2 → Ca3(PO4)2 + 2 H2O;
        // B: bone ash dissolved and reprecipitated
        r(REACTING).in("chemicals/dicalcium_phosphate", 2).in("chemicals/slaked_lime", 1).fin("water", B).out("tricalcium_phosphate", 1)
            .tier(2).add("tricalcium_phosphate");
        r(REACTING).in("chemicals/hydroxyapatite", 1).in("chemicals/slaked_lime", 1).fin("hydrochloric_acid", 2 * B)
            .out("tricalcium_phosphate", 1).out("calcium_chloride", 1).tier(2).add("tricalcium_phosphate_from_bone_ash");
    }

    // ---- 76 silicon dioxide, 77 potassium ferrocyanide ----

    private void silicaAndFerrocyanide() {
        // 76 A: water glass (T3): SiO2 + Na2CO3 → Na2SiO3 + CO2; precipitated by sulfuric acid
        r(KILN).in("materials/quartz", 1).in("chemicals/soda_ash", 1).fout("sodium_silicate", B).mode("melting").add("sodium_silicate");
        r(REACTING).fin("sodium_silicate", B).fin("sulfuric_acid", B).out("silicon_dioxide", 1).out("sodium_sulfate", 1).add("silicon_dioxide");
        // 77 A: blood-lye fusion of bones, potash and iron (the earth kiln has two inputs: the rotary kiln, T2)
        r(KILN).in("materials/bone", 4).in("chemicals/potassium_carbonate", 2).in("materials/iron", 1).out("potassium_ferrocyanide", 1)
            .src(50).mode("melting").add("potassium_ferrocyanide_blood_lye");
        recrystallizing("potassium_ferrocyanide");
        // 77 B: cyanide route (T3, optional): FeSO4 + 6 HCN + 3 Ca(OH)2 → Ca2[Fe(CN)6] + CaSO4 + 6 H2O
        r(REACTING).in("materials/iron", 1).fin("sulfuric_acid", B).out("ferrous_sulfate", 1).fout("hydrogen", B).add("ferrous_sulfate");
        r(REACTING).in("chemicals/ferrous_sulfate", 1).in("chemicals/slaked_lime", 3).fin("hydrogen_cyanide", 6 * B)
            .fout("calcium_ferrocyanide", B).out("gypsum", 1).add("calcium_ferrocyanide");
        r(REACTING).in("chemicals/potassium_carbonate", 2).fin("calcium_ferrocyanide", B).out("potassium_ferrocyanide", 1)
            .out("calcium_carbonate", 2).add("potassium_ferrocyanide");
    }

    // ---- 156–162 anticaking agents ----

    private void anticaking() {
        // 156: dissolving pulp hydrolysed with dilute hydrochloric acid (P39), washed, spray dried
        r(REACTING).in("chemicals/cellulose", 4).fin("hydrochloric_acid", B).out("microcrystalline_cellulose", 3).temp("heated")
            .method("corrosion_resistant").add("microcrystalline_cellulose");
        // 157 A: double decomposition of soap: 2 C18H35NaO2 + MgCl2 → C36H70MgO4 + 2 NaCl; with Epsom salt likewise
        r(REACTING).in("chemicals/sodium_stearate", 2).in("chemicals/magnesium_chloride", 1).fin("water", B)
            .out("magnesium_stearate", 1).out("salt", 2).temp("heated").tier(2).add("magnesium_stearate");
        r(REACTING).in("chemicals/sodium_stearate", 2).in("chemicals/epsom_salt", 1).fin("water", B)
            .out("magnesium_stearate", 1).out("sodium_sulfate", 1).temp("heated").tier(2).add("magnesium_stearate_from_epsom_salt");
        // 157 B: direct fusion: 2 C18H36O2 + Mg(OH)2 → C36H70MgO4 + 2 H2O
        r(REACTING).in("chemicals/stearic_acid", 2).in("chemicals/magnesium_hydroxide", 1).out("magnesium_stearate", 1).temp("heated")
            .tier(2).add("magnesium_stearate_direct");
        // 158 (optional route, hydrogen cyanide): the calcium salt of 77 B turned over with soda ash
        r(REACTING).in("chemicals/soda_ash", 2).fin("calcium_ferrocyanide", B).out("sodium_ferrocyanide", 1).out("calcium_carbonate", 2)
            .add("sodium_ferrocyanide");
        recrystallizing("sodium_ferrocyanide");
        // 159: hydrothermal synthesis (P81): Ca(OH)2 + SiO2 → CaSiO3 + H2O; diatomite or precipitated silica
        r(REACTING).in("chemicals/slaked_lime", 1).in("catalysts/diatomite", 1).fin("water", B).out("calcium_silicate", 1)
            .pressure("pressurized").temp("heated").add("calcium_silicate");
        r(REACTING).in("chemicals/slaked_lime", 1).in("chemicals/silicon_dioxide", 1).fin("water", B).out("calcium_silicate", 1)
            .pressure("pressurized").temp("heated").add("calcium_silicate_from_silica");
        // 160: fresh ferric hydroxide (ammonia) dissolved in citric acid, ammonia added, vacuum concentrated, drum dried
        r(REACTING).in("chemicals/ferric_chloride", 1).fin("ammonia", 3 * B).fin("water", 3 * B).out("ferric_hydroxide", 1)
            .out("ammonium_chloride", 3).add("ferric_hydroxide_by_ammonia");
        r(REACTING).in("chemicals/ferric_hydroxide", 1).in("chemicals/citric_acid", 1).fin("water", B).fout("ferric_citrate", B)
            .add("ferric_citrate");
        r(REACTING).fin("ferric_citrate", B).fin("ammonia", B).out("ferric_ammonium_citrate", 1).pressure("vacuum")
            .add("ferric_ammonium_citrate");
        // 161: sodium tartrate isomerized by long alkaline heating, complexed with ferric chloride
        r(REACTING).in("chemicals/tartaric_acid", 1).in("chemicals/sodium_hydroxide", 2).fin("water", B).fout("sodium_tartrate", B)
            .temp("heated").add("sodium_tartrate");
        r(REACTING).in("chemicals/ferric_chloride", 1).fin("sodium_tartrate", B).fout("ferric_tartrate", B).add("ferric_tartrate");
        // 162 A: bamboo cooked in potash lye, pounded and dried (crude); B: the sulfite pulp of I18 bleached, hemicellulose leached
        r(BOILING).in("materials/bamboo", 4).fin("potash_lye", B).out("cellulose", 1).src().add("cellulose_from_bamboo");
        r(REACTING).in("chemicals/cellulose", 4).in("chemicals/sodium_hydroxide", 1).fin("sodium_hypochlorite", B).out("cellulose", 4)
            .tier(2).add("cellulose_bleaching");
    }
}
