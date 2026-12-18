package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ABSORBING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CRYSTALLIZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DRYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ELECTROLYZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GAS_REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Sweeteners (GB 2760 D.19 甜味剂): additives/03 #26 sorbitol, additives/13 #36–41, the intense sweeteners of
 * additives/14 §B (85–89) and additives/15 §E 350–363, with the intermediates of their routes. Routes the earlier
 * batches already make (351 sorbitol, 359 maltitol syrup, 360 sorbitol syrup) are not written again.
 */
public final class Sweeteners extends Batch {
    private Sweeteners(RecipeGen.Output out) {
        super(out, "additive/sweetener");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Sweeteners(out).generate());
    }

    private void generate() {
        sorbitol();
        sweeteners36to41();
        sweeteners85to89();
        sweeteners350to363();
    }

    // ---- 26 sorbitol ----

    private void sorbitol() {
        // 26 A: electroreduction (T3); B: hydrogenation over nickel (T3), nickel taken out, decoloured, crystallized
        r(ELECTROLYZING).in("chemicals/glucose", 1).fin("water", B).fout("sorbitol_syrup", B).fout("oxygen", 500).src()
            .mode("electroreduction").cat("catalysts/electrode", 64).add("sorbitol_electrolysis");
        r(REACTING).in("chemicals/glucose", 1).fin("hydrogen", B).fin("water", B).fout("sorbitol_syrup", B).mode("hydrogenation")
            .pressure("high").temp("heated").cat("catalysts/nickel", 64).add("sorbitol_hydrogenation");
        adsorbing("sorbitol_syrup", "catalysts/ion_exchange_resin", "ion_exchange");
        adsorbing("sorbitol_syrup", "catalysts/activated_carbon", null);
        r(CRYSTALLIZING).fin("sorbitol_syrup", 2 * B).out("sorbitol", 1).mode("evaporative_crystallization").add("sorbitol");
    }

    // ---- 36–41 sweeteners ----

    private void sweeteners36to41() {
        // 36 B: stevia leaves extracted, flocculated with lime, on macroporous resin (T2)
        r(EXTRACTING).in("materials/dried_stevia", 4).in("chemicals/slaked_lime", 1).fin("water", 2 * B).out("steviol_glycosides", 1).src(10)
            .temp("heated").add("steviol_glycosides_extract");
        resin("steviol_glycosides", "catalysts/macroporous_resin");
        r(DRYING).in("chemicals/steviol_glycosides", 2).out("steviol_glycosides", 1).heat("sensitive").add("steviol_glycosides_spray_drying");
        // 37 A: hemicellulose hydrolysed (T3), xylose decoloured, hydrogenated: C5H10O5 + H2 → C5H12O5
        // the acid hydrolysis leaves the bark's lignin behind, as in 124 (2026-12-17 user; Wikipedia 'Black liquor')
        r(REACTING).in("materials/hemicellulose", 4).fin("sulfuric_acid", 500).fin("water", 2 * B).out("xylose", 2).src()
            .out("lignin", 1).temp("heated").tier(2).add("xylose");
        decolouring("xylose");
        recrystallizing("xylose");
        r(REACTING).in("chemicals/xylose", 1).fin("hydrogen", B).fin("water", B).out("xylitol", 1).mode("hydrogenation").pressure("high")
            .temp("heated").cat("catalysts/nickel", 64).add("xylitol");
        recrystallizing("xylitol");
        // 38 A: osmophilic yeast (T4)
        r(FERMENTING).in("chemicals/glucose", 2).fin("water", B).cat("cultures/moniliella", CULTURE_RUNS, PURE).out("erythritol", 1)
            .src(90).sterile().mode("aerated").add("erythritol");
        recrystallizing("erythritol");
        // 39 A: maltose by β-amylase, hydrogenated (T3): C12H22O11 + H2 → C12H24O11
        r(REACTING).fin("liquefied_starch", B).cat("enzymes/beta_amylase", ENZYME_RUNS).out("maltose", 4).src(90).temp("heated")
            .tier(2).add("maltose");
        r(REACTING).in("chemicals/maltose", 1).fin("hydrogen", B).fin("water", B).fout("maltitol_syrup", B).mode("hydrogenation")
            .pressure("high").temp("heated").cat("catalysts/nickel", 64).add("maltitol_syrup");
        adsorbing("maltitol_syrup", "catalysts/ion_exchange_resin", "ion_exchange");
        r(CRYSTALLIZING).fin("maltitol_syrup", 2 * B).out("maltitol", 1).mode("evaporative_crystallization").add("maltitol");
        // 40 A: kelp steep water (the kelp extract, N203) concentrated, desalted with ethanol, crystallized (T2, 11 问题 41);
        // B: fructose hydrogenated (T3)
        r(CRYSTALLIZING).fin("kelp_extract", B).fin("ethanol", 250).out("mannitol", 1).src(60).out("iodine", 1).src().chance(0.25)
            .fout("ethanol", 200).temp("heated").tier(2).add("mannitol_from_kelp");
        r(REACTING).in("chemicals/fructose", 2).fin("hydrogen", 2 * B).fin("water", B).out("mannitol", 1).fout("sorbitol_syrup", B)
            .mode("hydrogenation").pressure("high").temp("heated").cat("catalysts/nickel", 64).add("mannitol_from_fructose");
        r(CRYSTALLIZING).in("chemicals/mannitol", 4).fin("ethanol", B).out("mannitol", 3).temp("cooling").add("mannitol_recrystallizing");
        // 41 A: Remsen–Fahlberg (T3): chlorosulfonic acid from SO3 and HCl; sulfonyl chloride, amide, oxidized, neutralized
        r(ABSORBING).fin("sulfur_trioxide", B).fin("hydrogen_chloride", B).fout("chlorosulfonic_acid", B).add("chlorosulfonic_acid");
        r(REACTING).fin("toluene", B).fin("chlorosulfonic_acid", 2 * B).fout("o_toluenesulfonyl_chloride", B).fout("sulfuric_acid", B)
            .temp("cooling").method("corrosion_resistant").add("o_toluenesulfonyl_chloride");
        r(REACTING).fin("o_toluenesulfonyl_chloride", B).fin("ammonia", 2 * B).out("o_toluenesulfonamide", 1).out("ammonium_chloride", 1)
            .add("o_toluenesulfonamide");
        r(REACTING).in("chemicals/o_toluenesulfonamide", 2).in("chemicals/potassium_permanganate", 2).fin("water", B).out("saccharin", 2)
            .add("saccharin");
        r(REACTING).in("chemicals/o_toluenesulfonamide", 2).fin("oxygen", 3 * B).out("saccharin", 2).mode("pressure_oxidation")
            .pressure("pressurized").temp("heated").cat("catalysts/cobalt", 64).add("saccharin_by_air");
        r(REACTING).in("chemicals/saccharin", 1).in("chemicals/sodium_hydroxide", 1).fin("water", B).out("sodium_saccharin", 1)
            .add("sodium_saccharin");
        recrystallizing("sodium_saccharin");
    }

    // ---- 85–89 intense sweeteners ----

    private void sweeteners85to89() {
        // 85: L-aspartic acid by aspartase, L-phenylalanine by fermentation (sucrose medium), methyl ester, thermolysin coupling
        r(FERMENTING).in("chemicals/fumaric_acid", 1).fin("ammonia", B).fin("water", B).cat("enzymes/aspartase", ENZYME_RUNS)
            .out("l_aspartic_acid", 1).src(99).sterile().airtight().add("l_aspartic_acid");
        r(FERMENTING).in("chemicals/sucrose", 1).fin("ammonia", B).fin("water", B).cat("cultures/corynebacterium", CULTURE_RUNS, PURE)
            .out("l_phenylalanine", 1).src(90).sterile().mode("aerated").add("l_phenylalanine");
        r(REACTING).in("chemicals/l_phenylalanine", 1).fin("methanol", B).fin("hydrochloric_acid", 100).fout("phenylalanine_methyl_ester", B)
            .temp("heated").add("phenylalanine_methyl_ester");
        r(FERMENTING).in("chemicals/l_aspartic_acid", 1).fin("phenylalanine_methyl_ester", B).cat("enzymes/thermolysin", ENZYME_RUNS)
            .out("aspartame", 1).src(95).sterile().airtight().add("aspartame");
        recrystallizing("aspartame");
        // 86: diketene, sulfamic acid (urea, SO3, H2SO4), adduct cyclized by SO3, neutralized by potash
        r(REACTING).fin("ammonia", 2 * B).fin("carbon_dioxide", B).out("urea", 1).pressure("high").temp("heated").add("urea");
        r(REACTING).fin("ketene", 2 * B).fout("diketene", B).temp("cooling").add("diketene");
        r(REACTING).in("chemicals/urea", 1).fin("sulfur_trioxide", B).fin("sulfuric_acid", B).out("sulfamic_acid", 2)
            .fout("carbon_dioxide", B).method("corrosion_resistant").add("sulfamic_acid");
        r(REACTING).in("chemicals/sulfamic_acid", 1).fin("diketene", B).fout("acetoacetamide_n_sulfonic_acid", B).temp("cooling")
            .add("acetoacetamide_n_sulfonic_acid");
        r(REACTING).fin("acetoacetamide_n_sulfonic_acid", B).fin("sulfur_trioxide", B).out("acesulfame_acid", 1).fout("sulfuric_acid", B)
            .temp("cooling").method("corrosion_resistant").add("acesulfame_acid");
        r(REACTING).in("chemicals/acesulfame_acid", 1).in("chemicals/potassium_hydroxide", 1).fin("water", B)
            .out("acesulfame_potassium", 1).add("acesulfame_potassium");
        recrystallizing("acesulfame_potassium");
        // 87: sucrose-6-acetate over organotin, chlorinated by thionyl chloride and deacetylated in one charge (T3 here)
        r(REACTING).in("materials/tin", 1).fin("butane", 2 * B).fin("chlorine", B).out("dibutyltin_oxide", 1).temp("heated")
            .add("dibutyltin_oxide");
        r(REACTING).fin("methanol", 2 * B).fin("ammonia", B).fin("carbon_monoxide", B).fout("dimethylformamide", B).pressure("high")
            .temp("heated").add("dimethylformamide");
        r(REACTING).in("chemicals/sulfur", 1).fin("chlorine", B).fout("sulfur_dichloride", B).add("sulfur_dichloride");
        r(REACTING).fin("sulfur_dichloride", B).fin("sulfur_dioxide", B).fin("chlorine", B).fout("thionyl_chloride", 2 * B)
            .method("corrosion_resistant").add("thionyl_chloride");
        r(REACTING).in("chemicals/sucrose", 1).fin("acetic_anhydride", B).cat("catalysts/organotin", 64).out("sucrose_6_acetate", 1)
            .fout("acetic_acid", B).src(50).add("sucrose_6_acetate");
        r(REACTING).in("chemicals/sucrose_6_acetate", 1).in("chemicals/sodium_methoxide", 1).fin("thionyl_chloride", 3 * B)
            .fin("dimethylformamide", 100).out("sucralose", 1).fout("sulfur_dioxide", 3 * B).fout("hydrogen_chloride", 3 * B)
            .temp("cooling").method("corrosion_resistant").add("sucralose");
        recrystallizing("sucralose");
        // 88: tert-butyl chloride + ethylene → 1-chloro-3,3-dimethylbutane → aldehyde; reductive amination of aspartame
        r(GAS_REACTING).fin("butane", B).fout("isobutylene", B).fout("hydrogen", B).mode("cracking").add("isobutylene");
        r(REACTING).fin("isobutylene", B).fin("hydrogen_chloride", B).fout("tert_butyl_chloride", B).add("tert_butyl_chloride");
        // aluminium chloride (catalyst, 135): alumina and coal chlorinated in the fluidized bed (P93; I56, 11 问题 82)
        r(GAS_REACTING).in("chemicals/alumina", 1).in("materials/coal", 3).fin("chlorine", 3 * B).out("aluminium_chloride", 2)
            .fout("carbon_monoxide", 3 * B).mode("fluidized_bed").temp("high").add("aluminium_chloride");
        r(REACTING).fin("tert_butyl_chloride", B).fin("ethylene", B).cat("catalysts/aluminium_chloride", 64)
            .fout("chlorodimethylbutane", B).temp("cooling").add("chlorodimethylbutane");
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("chlorodimethylbutane", B).fin("oxygen", B).fout("dimethylbutanal", B)
            .out("salt", 1).temp("heated").add("dimethylbutanal");
        r(REACTING).in("catalysts/noble_metal", 1).in("chemicals/activated_carbon", 1).out("palladium_on_carbon", 2)
            .temp("heated").add("palladium_on_carbon");
        r(REACTING).in("chemicals/aspartame", 1).fin("dimethylbutanal", B).fin("hydrogen", B).cat("catalysts/palladium", 64)
            .out("neotame", 1).mode("hydrogenation").pressure("pressurized").add("neotame");
        recrystallizing("neotame");
        // 89: aniline hydrogenated to cyclohexylamine, with sulfamic acid, neutralized
        r(REACTING).fin("aniline", B).fin("hydrogen", 3 * B).fout("cyclohexylamine", B).mode("hydrogenation").pressure("high")
            .temp("high").cat("catalysts/nickel", 64).add("cyclohexylamine");
        r(REACTING).in("chemicals/sulfamic_acid", 1).fin("cyclohexylamine", B).out("cyclamic_acid", 1).fout("ammonia", B)
            .temp("heated").add("cyclamic_acid");
        r(REACTING).in("chemicals/cyclamic_acid", 1).in("chemicals/sodium_hydroxide", 1).fin("water", B).out("sodium_cyclamate", 1)
            .add("sodium_cyclamate");
        recrystallizing("sodium_cyclamate");
    }

    // ---- 350–363 sweeteners ----

    private void sweeteners350to363() {
        // 350: Protaminobacter cells (the culture) set in calcium alginate (P96); sucrose run over the beads, crystallized cold
        r(REACTING).in("cultures/protaminobacter", 2).in("chemicals/sodium_alginate", 1).in("chemicals/calcium_chloride", 1).fin("water", B)
            .out("immobilized_sucrose_isomerase", 2).tier(2).add("immobilized_sucrose_isomerase");
        r(REACTING).in("chemicals/sucrose", 4).fin("water", B).cat("catalysts/immobilized_sucrose_isomerase", IMMOBILIZED_RUNS)
            .out("isomaltulose", 3).temp("heated").add("isomaltulose");
        recrystallizing("isomaltulose");
        // 352, 353, 362: licorice root in hot water, crude glycyrrhizic acid at pH 2, the marc kept for 321 (联产, 11 问题 43);
        // its potassium and ammonium salts in ethanol
        r(EXTRACTING).in("materials/licorice_root", 4).fin("water", B).fin("sulfuric_acid", 100).out("glycyrrhizic_acid", 1).src()
            .out("licorice_residue", 3).temp("heated").tier(2).add("glycyrrhizic_acid");
        r(REACTING).in("chemicals/glycyrrhizic_acid", 1).in("chemicals/potassium_hydroxide", 1).fin("ethanol", B)
            .out("monopotassium_glycyrrhizinate", 1).fout("ethanol", 900).src().temp("cooling").add("monopotassium_glycyrrhizinate");
        r(REACTING).in("chemicals/glycyrrhizic_acid", 1).fin("ammonia", B).fin("ethanol", B).out("ammonium_glycyrrhizinate", 1)
            .fout("ethanol", 900).src().temp("cooling").add("ammonium_glycyrrhizinate");
        r(REACTING).in("chemicals/glycyrrhizic_acid", 1).in("chemicals/potassium_hydroxide", 3).fin("water", B)
            .out("tripotassium_glycyrrhizinate", 1).tier(2).add("tripotassium_glycyrrhizinate");
        for (String salt : new String[]{"monopotassium_glycyrrhizinate", "ammonium_glycyrrhizinate"}) {
            decolouring(salt);
            recrystallizing(salt);
        }
        sprayDrying("tripotassium_glycyrrhizinate");
        // 354: Koch carbonylation to isobutyric acid, calcium salt dry-distilled to diisopropyl ketone, the thietanone and amine;
        // D-alanine by Arthrobacter D-amidase; condensed with L-aspartic acid (protection merged)
        r(REACTING).fin("propene", B).fin("carbon_monoxide", B).fin("water", B).fout("isobutyric_acid", B).mode("carbonylation")
            .pressure("high").temp("heated").add("isobutyric_acid");
        r(REACTING).in("chemicals/slaked_lime", 1).fin("isobutyric_acid", 2 * B).out("calcium_isobutyrate", 1).add("calcium_isobutyrate");
        r(KILN).in("chemicals/calcium_isobutyrate", 1).out("calcium_carbonate", 1).fout("diisopropyl_ketone", B).mode("dry_distillation")
            .add("diisopropyl_ketone");
        r(REACTING).in("chemicals/sodium_hydroxide", 2).fin("diisopropyl_ketone", B).fin("sulfur_dichloride", B)
            .fout("tetramethylthietanone", B).out("salt", 2).add("tetramethylthietanone");
        r(REACTING).fin("tetramethylthietanone", B).fin("ammonia", B).fin("hydrogen", B).fout("tetramethylthietanamine", B)
            .mode("hydrogenation").pressure("high").temp("heated").cat("catalysts/nickel", 64).add("tetramethylthietanamine");
        r(REACTING).fin("acetaldehyde", B).fin("hydrogen_cyanide", B).fin("ammonia", B).out("alaninamide", 1).add("alaninamide");
        r(FERMENTING).in("chemicals/alaninamide", 2).fin("water", B).cat("cultures/arthrobacter", CULTURE_RUNS, PURE).out("d_alanine", 1)
            .src(90).fout("ammonia", B).sterile().airtight().add("d_alanine");
        r(REACTING).in("chemicals/l_aspartic_acid", 1).in("chemicals/d_alanine", 1).fin("tetramethylthietanamine", B).out("alitame", 1)
            .temp("heated").add("alitame");
        recrystallizing("alitame");
        // 355: whey heated and filtered, lactose crystallized; hydrogenated on nickel (P46)
        r(CRYSTALLIZING).fin("whey", 4 * B).out("lactose", 1).src().temp("cooling").add("lactose");
        recrystallizing("lactose");
        r(REACTING).in("chemicals/lactose", 1).fin("hydrogen", B).fin("water", B).out("lactitol", 1).mode("hydrogenation").pressure("high")
            .temp("heated").cat("catalysts/nickel", 64).add("lactitol");
        recrystallizing("lactitol");
        // 365: lactose isomerized at pH 13, neutralized, desalted on resin
        r(REACTING).in("chemicals/lactose", 2).in("chemicals/sodium_hydroxide", 1).fin("hydrochloric_acid", 100).fin("water", B)
            .fout("lactulose_syrup", B).temp("heated").tier(2).add("lactulose_syrup");
        adsorbing("lactulose_syrup", "catalysts/ion_exchange_resin", "ion_exchange");
        // 356 B: monk fruit in hot water, resin, spray dried (A is a hand recipe)
        r(EXTRACTING).in("materials/monk_fruit", 4).fin("water", B).out("mogroside", 1).src(20).temp("heated").tier(2)
            .add("mogroside_extract");
        resin("mogroside", "catalysts/macroporous_resin");
        sprayDrying("mogroside");
        // 357: the arils in acidified water at 40 °C, ultrafiltered, freeze dried
        r(EXTRACTING).in("materials/katemfe_fruit", 4).fin("water", B).fin("hydrochloric_acid", 50).out("thaumatin", 1).src().tier(2)
            .add("thaumatin");
        r(DRYING).in("chemicals/thaumatin", 2).out("thaumatin", 1).temp("freezing").heat("very_sensitive").add("thaumatin_freeze_drying");
        // 358: aspartame and acesulfame K with hydrochloric acid
        r(REACTING).in("chemicals/aspartame", 1).in("chemicals/acesulfame_potassium", 1).fin("hydrochloric_acid", B).fin("water", B)
            .out("aspartame_acesulfame", 1).out("potassium_chloride", 1).tier(2).add("aspartame_acesulfame");
        // 361: 2 C6H13NO3S + Ca(OH)2 → C12H24CaN2O6S2
        r(REACTING).in("chemicals/cyclamic_acid", 2).in("chemicals/slaked_lime", 1).fin("water", B).out("calcium_cyclamate", 1).tier(2)
            .add("calcium_cyclamate");
        recrystallizing("calcium_cyclamate");
        // 363: ethyl vanillin O-methylated, de-ethylated to isovanillin, aldol with acetaldehyde, hydrogenated (palladium),
        // reductive alkylation of aspartame
        r(REACTING).in("chemicals/ethyl_vanillin", 1).in("chemicals/sodium_hydroxide", 1).fin("methyl_chloride", B)
            .out("ethoxy_methoxybenzaldehyde", 1).out("salt", 1).add("ethoxy_methoxybenzaldehyde");
        r(REACTING).in("chemicals/ethoxy_methoxybenzaldehyde", 1).fin("sulfuric_acid", B).out("isovanillin", 1).fout("ethanol", B).src()
            .temp("heated").method("corrosion_resistant").add("isovanillin");
        r(REACTING).in("chemicals/isovanillin", 1).fin("acetaldehyde", B).fin("methanol", B).out("hydroxymethoxycinnamaldehyde", 1)
            .fout("methanol", 900).src().add("hydroxymethoxycinnamaldehyde");
        r(REACTING).in("chemicals/hydroxymethoxycinnamaldehyde", 1).fin("hydrogen", B).fout("hydroxymethoxyphenylpropanal", B)
            .mode("hydrogenation").pressure("high").temp("heated").cat("catalysts/palladium", 64).add("hydroxymethoxyphenylpropanal");
        r(REACTING).in("chemicals/aspartame", 1).fin("hydroxymethoxyphenylpropanal", B).fin("hydrogen", B).out("advantame", 1)
            .mode("hydrogenation").pressure("high").temp("heated").cat("catalysts/palladium", 64).add("advantame");
        recrystallizing("advantame");
    }
}
