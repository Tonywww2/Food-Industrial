package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ABSORBING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CRYSTALLIZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ELECTROLYZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GAS_REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PURIFYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SOLID_FERMENTING;

/**
 * Acidity regulators (GB 2760 D.1 酸度调节剂): additives/03 #1 glacial acetic acid, #2 lactic acid, #3 citric acid, #5 soda
 * ash and #7 potassium carbonate, additives/13 #54–58 and additives/15 §A 140–155, with the intermediates of their
 * routes. Routes the first three batches already make are not written again in §A; their missing steps are.
 */
public final class AcidityRegulators extends Batch {
    private AcidityRegulators(RecipeGen.Output out) {
        super(out, "additive/acidity_regulator");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new AcidityRegulators(out).generate());
    }

    private void generate() {
        aceticAcid();
        lacticAcid();
        citricAcid();
        sodaAsh();
        potassium();
        acidityRegulators54to58();
        acidityRegulators140to155();
    }

    // ---- 1 glacial acetic acid ----

    private void aceticAcid() {
        // B: vinegar → sodium acetate → distilled with sulfuric acid (T1–T2)
        r(REACTING).in("chemicals/soda_ash", 1).fin("acetic_acid", 2 * B).out("sodium_acetate", 2).fout("carbon_dioxide", B)
            .add("sodium_acetate");
        r(DISTILLING).in("chemicals/sodium_acetate", 2).fin("sulfuric_acid", B).fout("acetic_acid", 2 * B).out("sodium_sulfate", 1)
            .add("acetic_acid_from_sodium_acetate");
        // C: wood distilled dry → wood vinegar → methanol and acid; lime → calcium acetate → sulfuric acid
        r(KILN).in("materials/logs", 4).out("minecraft:charcoal", 2).fout("wood_vinegar", B).fout("wood_tar", 250)
            .mode("dry_distillation").add("wood_dry_distillation");
        r(DISTILLING).fin("wood_vinegar", B).fout("methanol", 100).src(60).fout("acetic_acid", 800).src(5).mode("distillation")
            .add("wood_vinegar");
        r(DISTILLING).fin("wood_vinegar", B).fout("methanol", 100).src(60).fout("acetic_acid", 800).src(5).fout("acetone", 50).src(60)
            .method("multi_fraction").add("wood_vinegar_rectifying");
        r(REACTING).in("chemicals/slaked_lime", 1).fin("acetic_acid", 2 * B).out("calcium_acetate", 1).add("calcium_acetate");
        r(DISTILLING).in("chemicals/calcium_acetate", 1).fin("sulfuric_acid", B).fout("acetic_acid", 2 * B).out("gypsum", 1)
            .add("acetic_acid_from_calcium_acetate");
        // calcium acetate gives acetone when heated (the old acetone route): Ca(C2H3O2)2 → CaCO3 + C3H6O
        r(KILN).in("chemicals/calcium_acetate", 1).out("calcium_carbonate", 1).fout("acetone", B).mode("dry_distillation")
            .add("acetone_from_calcium_acetate");
        // D: methanol carbonylation (T3), rectified
        r(REACTING).fin("methanol", B).fin("carbon_monoxide", B).fout("acetic_acid", B).mode("carbonylation").pressure("pressurized")
            .temp("heated").cat("catalysts/carbonylation", 64).add("methanol_carbonylation");
        r(DISTILLING).fin("acetic_acid", B).fout("acetic_acid", 900).method("multi_fraction").add("acetic_acid_rectifying");
    }

    // ---- 2 lactic acid ----

    private void lacticAcid() {
        // B: calcium salt process (T2): fermented with chalk, acid split, decoloured
        r(FERMENTING).in("chemicals/glucose", 1).in("chemicals/calcium_carbonate", 1).fin("water", B)
            .cat("cultures/lactobacillus", CULTURE_RUNS).out("calcium_lactate", 1).src(80).fout("carbon_dioxide", B).src().airtight()
            .add("calcium_lactate");
        r(REACTING).in("chemicals/calcium_lactate", 1).fin("sulfuric_acid", B).fout("lactic_acid", 2 * B).out("gypsum", 1)
            .add("lactic_acid_from_calcium_lactate");
        r(BOILING).fin("lactic_acid", 2 * B).fout("lactic_acid", B).add("lactic_acid_concentrating");
        adsorbing("lactic_acid", "catalysts/activated_carbon", null);
        // C: aseptic fermentation with ammonia, electrodialysis, molecular distillation (T4)
        r(FERMENTING).in("chemicals/glucose", 1).fin("ammonia", B).fin("water", B).cat("cultures/lactobacillus", CULTURE_RUNS, PURE)
            .fout("lactic_acid", 2 * B).src(20).fout("ammonia", 500).src().sterile().airtight().add("lactic_acid_aseptic");
        r(PURIFYING).fin("lactic_acid", B).fout("lactic_acid", B).fout("ammonia", 100).src().mode("bipolar_electrodialysis")
            .method("membrane", "electrodialysis").cat("catalysts/membrane", 16).add("lactic_acid_electrodialysis");
        r(DISTILLING).fin("lactic_acid", B).fout("lactic_acid", 900).method("molecular_distillation").add("lactic_acid_molecular_distillation");
        // D: lactonitrile route (T3, optional)
        r(REACTING).fin("acetaldehyde", B).fin("hydrogen_cyanide", B).fout("lactonitrile", B).add("lactonitrile");
        r(REACTING).fin("lactonitrile", B).fin("sulfuric_acid", B).fin("water", 2 * B).fout("lactic_acid", B).out("ammonium_bisulfate", 1)
            .temp("heated").method("corrosion_resistant").add("lactic_acid_from_lactonitrile");
    }

    // ---- 3 citric acid ----

    private void citricAcid() {
        // A: lemon juice limed (Scheele): 2 C6H8O7 + 3 CaCO3 → Ca3(C6H5O7)2 + 3 CO2 + 3 H2O
        r(REACTING).in("materials/lemon", 8).in("chemicals/calcium_carbonate", 3).out("calcium_citrate", 1).src(80)
            .fout("carbon_dioxide", 3 * B).src().temp("heated").add("calcium_citrate_from_lemons");
        r(REACTING).in("chemicals/calcium_citrate", 1).fin("sulfuric_acid", 3 * B).out("citric_acid", 2).out("gypsum", 3)
            .add("citric_acid_from_calcium_citrate");
        // B: shallow tray fermentation with chalk (T1 koji room), same acid split
        r(SOLID_FERMENTING).in("chemicals/glucose", 2).in("chemicals/calcium_carbonate", 3).fin("water", B)
            .cat("cultures/aspergillus_niger", CULTURE_RUNS).out("calcium_citrate", 1).src(85).out("fungal_mycelium", 1)
            .mode("shallow_tray").add("calcium_citrate_shallow_tray");
        // C: aseptic aerated fermentation (T4)
        r(FERMENTING).in("chemicals/glucose", 2).fin("water", 2 * B).cat("cultures/aspergillus_niger", CULTURE_RUNS, PURE)
            .out("citric_acid", 2).src(95).sterile().mode("aerated").add("citric_acid_aseptic");
        recrystallizing("citric_acid");
        decolouring("citric_acid");
    }

    // ---- 5 sodium carbonate ----

    private void sodaAsh() {
        // B: trona calcined (T0–T1): 2 Na3H(CO3)2·2H2O → 3 Na2CO3 + CO2 + 5 H2O
        r(GRINDING).in("materials/trona", 1).out("trona", 1).src().add("trona");
        r(KILN).in("chemicals/trona", 2).out("soda_ash", 3).fout("carbon_dioxide", B).mode("calcining").add("soda_ash_from_trona");
        // C: Leblanc (T2): salt cake, black ash fused in the rotary kiln
        r(REACTING).in("chemicals/salt", 2).fin("sulfuric_acid", B).out("sodium_sulfate", 1).fout("hydrogen_chloride", 2 * B)
            .temp("heated").tier(2).add("salt_cake");
        r(KILN).in("chemicals/sodium_sulfate", 1).in("chemicals/calcium_carbonate", 1).in("materials/coal", 2).out("soda_ash", 1)
            .out("calcium_sulfide", 1).fout("carbon_dioxide", 2 * B).mode("melting").add("leblanc_process");
        // D, E: ammonia-soda (Solvay; Hou leaves the ammonium chloride as a product): T3
        r(REACTING).in("chemicals/salt", 1).fin("ammonia", B).fin("carbon_dioxide", B).fin("water", B).out("sodium_bicarbonate", 1)
            .out("ammonium_chloride", 1).temp("cooling").add("solvay_carbonation");
        r(KILN).in("chemicals/sodium_bicarbonate", 2).out("soda_ash", 1).fout("carbon_dioxide", B).mode("calcining")
            .add("soda_ash_from_bicarbonate");
        r(REACTING).in("chemicals/ammonium_chloride", 2).in("chemicals/quicklime", 1).out("calcium_chloride", 1).fout("ammonia", 2 * B)
            .temp("heated").add("ammonia_recovery");
        // dissolved hot like the T0 recrystallization, so a heated machine takes this one (11 问题 41)
        r(CRYSTALLIZING).in("chemicals/soda_ash", 4).fin("water", B).out("soda_ash", 3).temp("heated").add("soda_ash_recrystallizing");
    }

    // ---- 7 potassium carbonate; potassium salts ----

    private void potassium() {
        // C: potassium chloride electrolysed, the hydroxide carbonated (T3)
        r(ELECTROLYZING).in("chemicals/potassium_chloride", 2).fin("water", 2 * B).out("potassium_hydroxide", 2).fout("hydrogen", B)
            .fout("chlorine", B).mode("chlor_alkali").cat("catalysts/electrode", 64).add("potassium_hydroxide");
        r(ABSORBING).in("chemicals/potassium_hydroxide", 2).fin("carbon_dioxide", B).out("potassium_carbonate", 1)
            .add("potassium_carbonate_from_hydroxide");
        // potassium sulfate from potash (9)
        r(REACTING).in("chemicals/potassium_carbonate", 1).fin("sulfuric_acid", B).out("potassium_sulfate", 1).fout("carbon_dioxide", B)
            .add("potassium_sulfate");
    }

    // ---- 54–58 acidity regulators ----

    private void acidityRegulators54to58() {
        // 54 A: tartar to calcium tartrate (T1; with calcium chloride from T2), split with sulfuric acid
        r(REACTING).in("chemicals/potassium_bitartrate", 2).in("chemicals/calcium_carbonate", 1).fin("water", B).out("calcium_tartrate", 1)
            .fout("carbon_dioxide", B).add("calcium_tartrate");
        r(REACTING).in("chemicals/potassium_bitartrate", 2).in("chemicals/calcium_carbonate", 1).in("chemicals/calcium_chloride", 1)
            .fin("water", B).out("calcium_tartrate", 2).out("potassium_chloride", 2).fout("carbon_dioxide", B)
            .add("calcium_tartrate_with_calcium_chloride");
        r(REACTING).in("chemicals/calcium_tartrate", 1).fin("sulfuric_acid", B).out("tartaric_acid", 1).out("gypsum", 1).add("tartaric_acid");
        recrystallizing("tartaric_acid");
        // dissolved hot like the T0 recrystallization, so a heated machine takes this one (11 问题 41)
        r(CRYSTALLIZING).in("chemicals/potassium_bitartrate", 4).fin("water", B).out("potassium_bitartrate", 3).temp("heated")
            .add("potassium_bitartrate_recrystallizing");
        // 54 B: maleic anhydride epoxidized over tungstate, hydrolysed by the enzyme (T4)
        r(REACTING).in("chemicals/maleic_anhydride", 1).fin("hydrogen_peroxide", B).cat("catalysts/tungstate", 64)
            .out("epoxysuccinic_acid", 1).add("epoxysuccinic_acid");
        r(FERMENTING).in("chemicals/epoxysuccinic_acid", 1).fin("water", B).cat("enzymes/epoxysuccinate_hydrolase", ENZYME_RUNS)
            .out("tartaric_acid", 1).src(99).sterile().airtight().add("tartaric_acid_enzymatic");
        // 56 A: maleic anhydride from butane (VPO) or benzene (V2O5), hydrated to DL-malic acid (T3)
        r(GAS_REACTING).fin("butane", 2 * B).out("maleic_anhydride", 2).mode("gas_catalysis").air().cat("catalysts/vpo", 64)
            .add("maleic_anhydride");
        r(GAS_REACTING).fin("benzene", B).out("maleic_anhydride", 1).fout("carbon_dioxide", 2 * B).mode("gas_catalysis").air()
            .cat("catalysts/vanadium", 64).add("maleic_anhydride_from_benzene");
        r(REACTING).in("chemicals/maleic_anhydride", 1).fin("water", B).out("maleic_acid", 1).add("maleic_acid");
        r(REACTING).in("chemicals/maleic_acid", 1).fin("water", B).out("malic_acid", 1).pressure("pressurized").temp("high")
            .add("malic_acid");
        recrystallizing("malic_acid");
        // 56 B: fumarase on fumaric acid (T4) → L-malic acid
        r(FERMENTING).in("chemicals/fumaric_acid", 1).fin("water", B).cat("enzymes/fumarase", ENZYME_RUNS).out("l_malic_acid", 1)
            .src(99).sterile().airtight().add("l_malic_acid");
        // 57 A: maleic acid isomerized (T3); B: Rhizopus fermentation (T4)
        r(REACTING).in("chemicals/maleic_acid", 1).fin("hydrochloric_acid", 100).out("fumaric_acid", 1).temp("heated").add("fumaric_acid");
        r(FERMENTING).in("chemicals/glucose", 1).in("chemicals/calcium_carbonate", 1).fin("water", B)
            .cat("cultures/rhizopus", CULTURE_RUNS, PURE).out("fumaric_acid", 1).src(90).sterile().mode("aerated")
            .add("fumaric_acid_fermentation");
        recrystallizing("fumaric_acid");
        // 58 A: citric acid on soda (T2): 2 C6H8O7 + 3 Na2CO3 → 2 C6H5Na3O7 + 3 CO2 + 3 H2O
        r(REACTING).in("chemicals/citric_acid", 2).in("chemicals/soda_ash", 3).fin("water", B).out("trisodium_citrate", 2)
            .fout("carbon_dioxide", 3 * B).tier(2).add("trisodium_citrate");
        recrystallizing("trisodium_citrate");
    }

    // ---- 140–155 acidity regulators ----

    private void acidityRegulators140to155() {
        // 141: tartaric acid melted and dehydrated in the kiln (P43); as the dimer ester 2 C4H6O6 → C8H10O11 + H2O
        r(KILN).in("chemicals/tartaric_acid", 2).out("metatartaric_acid", 1).mode("condensation").add("metatartaric_acid");
        // 142 B: extracted wet-process acid freed of arsenic with sodium sulfide, then on activated carbon
        r(REACTING).in("chemicals/sodium_sulfide", 1).fin("phosphoric_acid", 4 * B).fout("phosphoric_acid", 4 * B).tier(2)
            .add("phosphoric_acid_dearsenic");
        adsorbing("phosphoric_acid", "catalysts/activated_carbon", null);
        // sodium sulfide by reducing salt cake with coal (black-ash process): Na2SO4 + 2 C → Na2S + 2 CO2
        r(KILN).in("chemicals/sodium_sulfate", 1).in("materials/coal", 2).out("sodium_sulfide", 1).fout("carbon_dioxide", 2 * B)
            .mode("melting").add("sodium_sulfide");
        // 143 B: distilled water for the food-grade absorption (pot still or column)
        r(DISTILLING).fin("water", B).fout("distilled_water", 900).add("distilled_water");
        r(ABSORBING).fin("hydrogen_chloride", B).fin("distilled_water", B).fout("hydrochloric_acid", B).tier(2)
            .add("hydrochloric_acid_distilled");
        // 144: benzene to cyclohexane, air oxidation to KA oil (counted as cyclohexanol, 09), nitric acid oxidation (P44, P45)
        r(REACTING).fin("benzene", B).fin("hydrogen", 3 * B).fout("cyclohexane", B).mode("hydrogenation").pressure("high")
            .temp("heated").cat("catalysts/nickel", 64).add("cyclohexane");
        r(REACTING).fin("cyclohexane", 2 * B).fin("oxygen", B).fout("cyclohexanol", 2 * B).mode("pressure_oxidation")
            .pressure("pressurized").temp("heated").cat("catalysts/cobalt", 64).add("cyclohexanol");
        r(REACTING).in("chemicals/phenol", 1).fin("hydrogen", 3 * B).fout("cyclohexanol", B).mode("hydrogenation").pressure("high")
            .temp("heated").cat("catalysts/nickel", 64).add("cyclohexanol_from_phenol");
        // I31: glutaric acid crystallizes from the mother liquor (19 §2 `glutaric_acid`, 联产)
        r(REACTING).fin("cyclohexanol", B).fin("nitric_acid", 2 * B).out("adipic_acid", 1).out("glutaric_acid", 1).src().chance(0.2)
            .fout("nitrous_oxide", B).temp("heated").method("corrosion_resistant").add("adipic_acid");
        recrystallizing("adipic_acid");
        // 146 A: causticizing potassium carbonate with slaked lime: K2CO3 + Ca(OH)2 → 2 KOH + CaCO3
        r(REACTING).in("chemicals/potassium_carbonate", 1).in("chemicals/slaked_lime", 1).fin("water", B).out("potassium_hydroxide", 2)
            .out("calcium_carbonate", 1).add("potassium_hydroxide_causticizing");
        // 147: 2 C6H8O7 + 3 K2CO3 → 2 C6H5K3O7 + 3 CO2 + 3 H2O
        r(REACTING).in("chemicals/citric_acid", 2).in("chemicals/potassium_carbonate", 3).fin("water", B).out("potassium_citrate", 2)
            .fout("carbon_dioxide", 3 * B).tier(2).add("potassium_citrate");
        decolouring("potassium_citrate");
        recrystallizing("potassium_citrate");
        // 148: the ground ore dissolved in hot mother liquor, clarified and crystallized
        recrystallizing("trona");
        decolouring("trona");
        // 149: half neutralization 2 : 1
        // 149 with sodium bicarbonate (2026-11-12, apart from 58 with soda ash, 11 问题 41)
        r(REACTING).in("chemicals/citric_acid", 1).in("chemicals/sodium_bicarbonate", 1).fin("water", B).out("monosodium_citrate", 1)
            .fout("carbon_dioxide", B).tier(2).add("monosodium_citrate");
        recrystallizing("monosodium_citrate");
        // 150 A: fermenter carbon dioxide into potassium carbonate solution (steeping vat); B: absorption tower
        r(ABSORBING).in("chemicals/potassium_carbonate", 1).fin("carbon_dioxide", B).fin("water", B).out("potassium_bicarbonate", 2)
            .add("potassium_bicarbonate");
        r(ABSORBING).in("chemicals/potassium_carbonate", 1).fin("carbon_dioxide", B).fin("water", B).out("potassium_bicarbonate", 2)
            .mode("carbonation").add("potassium_bicarbonate_tower");
        // 151: H3PO4 + 3 KOH → K3PO4 + 3 H2O, calcined anhydrous
        r(REACTING).in("chemicals/potassium_hydroxide", 3).fin("phosphoric_acid", B).out("tripotassium_phosphate", 1).tier(2)
            .add("tripotassium_phosphate");
        recrystallizing("tripotassium_phosphate");
        // 152: 2 C4H4O4 + Na2CO3 → 2 C4H3NaO4 + CO2 + H2O, warm
        r(REACTING).in("chemicals/fumaric_acid", 2).in("chemicals/soda_ash", 1).fin("water", B).out("monosodium_fumarate", 2)
            .fout("carbon_dioxide", B).temp("heated").add("monosodium_fumarate");
        recrystallizing("monosodium_fumarate");
        // 153 A: Aspergillus niger on glucose, pH held with caustic soda; B: gluconic acid neutralized
        r(FERMENTING).in("chemicals/glucose", 2).in("chemicals/sodium_hydroxide", 2).fin("water", 2 * B)
            .cat("cultures/aspergillus_niger", CULTURE_RUNS, PURE).out("sodium_gluconate", 2).src(90).sterile().mode("aerated")
            .add("sodium_gluconate_fermentation");
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("gluconic_acid", B).out("sodium_gluconate", 1).tier(2).add("sodium_gluconate");
        decolouring("sodium_gluconate");
        recrystallizing("sodium_gluconate");
        // 154, 155: C4H6O5 + Na2CO3 → C4H4Na2O5 + CO2 + H2O
        r(REACTING).in("chemicals/malic_acid", 1).in("chemicals/soda_ash", 1).fin("water", B).out("sodium_dl_malate", 1)
            .fout("carbon_dioxide", B).tier(2).add("sodium_dl_malate");
        decolouring("sodium_dl_malate");
        r(REACTING).in("chemicals/l_malic_acid", 1).in("chemicals/soda_ash", 1).fin("water", B).out("sodium_l_malate", 1)
            .fout("carbon_dioxide", B).tier(2).add("sodium_l_malate");
        decolouring("sodium_l_malate");
    }
}
