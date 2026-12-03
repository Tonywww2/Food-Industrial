package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DRYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ELECTROLYZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GAS_REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SEPARATING;

/**
 * Antioxidants (GB 2760 D.4 抗氧化剂): additives/03 #28 ascorbic acid, additives/13 #65–69, the synthetic antioxidants of
 * additives/14 §C (90–93), additives/15 §E 319–331 and additives/17 §A #424 tea polyphenol palmitate, with the
 * intermediates of their routes.
 */
public final class Antioxidants extends Batch {
    private Antioxidants(RecipeGen.Output out) {
        super(out, "additive/antioxidant");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Antioxidants(out).generate());
    }

    private void generate() {
        ascorbicAcid();
        antioxidants65to69();
        antioxidants90to93();
        antioxidants319to331();
        teaPolyphenolPalmitate();
    }

    // ---- 28 ascorbic acid ----

    private void ascorbicAcid() {
        // 28 A (Reichstein) and B (two-step fermentation): sorbitol → L-sorbose (Gluconobacter)
        r(FERMENTING).in("chemicals/sorbitol", 2).fin("water", B).cat("cultures/gluconobacter", CULTURE_RUNS, PURE).out("l_sorbose", 2)
            .src(95).sterile().mode("aerated").add("l_sorbose");
        r(REACTING).in("chemicals/l_sorbose", 1).fin("acetone", 2 * B).fin("sulfuric_acid", 100).out("diacetone_sorbose", 1)
            .tier(2).add("diacetone_sorbose");
        r(REACTING).in("chemicals/diacetone_sorbose", 1).fin("sodium_hypochlorite", B).fin("hydrochloric_acid", B)
            .out("ketogulonic_acid", 1).out("salt", 1).fout("acetone", 2 * B).src().tier(2).add("ketogulonic_acid_chemical");
        r(FERMENTING).in("chemicals/l_sorbose", 1).fin("water", B).cat("cultures/ketogulonicigenium", CULTURE_RUNS, PURE)
            .cat("cultures/bacillus_megaterium", CULTURE_RUNS, PURE).out("ketogulonic_acid", 1).src(95).sterile().mode("aerated")
            .add("ketogulonic_acid_fermentation");
        r(REACTING).in("chemicals/ketogulonic_acid", 1).fin("methanol", B).fin("sulfuric_acid", 100).out("methyl_ketogulonate", 1)
            .temp("heated").add("methyl_ketogulonate");
        r(REACTING).in("chemicals/methyl_ketogulonate", 2).in("chemicals/soda_ash", 1).out("sodium_ascorbate", 2).fout("methanol", 2 * B)
            .keep().fout("carbon_dioxide", B).add("sodium_ascorbate");
        r(REACTING).in("chemicals/sodium_ascorbate", 2).fin("sulfuric_acid", B).out("ascorbic_acid", 2).out("sodium_sulfate", 1)
            .add("ascorbic_acid");
        recrystallizing("ascorbic_acid");
    }

    // ---- 65–69 antioxidants ----

    private void antioxidants65to69() {
        // 69 B, 65 A: soybean oil degummed (lecithin from the gums), deodorized by stripping (tocopherol in the distillate)
        r(SEPARATING).fin("crude_soybean_oil", B).fout("refined_soybean_oil", 900).out("lecithin", 1).src(60).method("centrifuge")
            .add("soybean_oil_degumming");
        r(EXTRACTING).in("chemicals/lecithin", 2).fin("acetone", B).out("lecithin", 1).fout("acetone", 900).src()
            .mode("solvent_extraction").add("lecithin_deoiling");
        r(DISTILLING).fin("refined_soybean_oil", B).fout("refined_soybean_oil", 980).fout("alpha_tocopherol", 20).src(10)
            .mode("stripping").add("soybean_oil_deodorizing");
        r(DISTILLING).fin("alpha_tocopherol", B).fout("alpha_tocopherol", 500).method("molecular_distillation").add("tocopherol_concentrate");
        // 66 A: tea brewed and boiled down (T1); B: extracted with ethyl acetate, spray dried (T2)
        r(EXTRACTING).in("materials/tea", 4).fin("water", B).out("epigallocatechin_gallate", 1).src(5).temp("heated").add("tea_polyphenols");
        r(EXTRACTING).in("chemicals/epigallocatechin_gallate", 2).fin("ethyl_acetate", B).out("epigallocatechin_gallate", 1)
            .fout("ethyl_acetate", 900).src().mode("liquid_extraction").add("tea_polyphenols_extraction");
        r(DRYING).in("chemicals/epigallocatechin_gallate", 2).out("epigallocatechin_gallate", 1).heat("sensitive")
            .add("tea_polyphenols_spray_drying");
        // 67 A: rosemary in ethanol (T2); B: supercritical carbon dioxide (T4)
        r(EXTRACTING).in("materials/rosemary", 4).fin("ethanol", B).out("carnosic_acid", 1).src(10).fout("ethanol", 750).src()
            .mode("solvent_extraction").add("rosemary_extract");
        r(EXTRACTING).in("materials/rosemary", 4).fin("carbon_dioxide", B).out("carnosic_acid", 1).src(30).fout("carbon_dioxide", 900).src()
            .method("supercritical").add("rosemary_extract_supercritical");
        resin("carnosic_acid", "catalysts/macroporous_resin");
        // 68 A: ascorbic acid on bicarbonate, crystallized from ethanol (T2)
        r(REACTING).in("chemicals/ascorbic_acid", 1).in("chemicals/sodium_bicarbonate", 1).fin("ethanol", B).out("sodium_ascorbate", 1)
            .fout("carbon_dioxide", B).fout("ethanol", 900).src().tier(2).add("sodium_ascorbate_from_ascorbic_acid");
        recrystallizing("sodium_ascorbate");
        recrystallizing("lecithin");
    }

    // ---- 90–93 synthetic antioxidants (P72 alkylation) ----

    private void antioxidants90to93() {
        // 90: p-cresol + 2 isobutylene → BHT
        r(REACTING).in("chemicals/p_cresol", 1).fin("isobutylene", 2 * B).fin("sulfuric_acid", 100).out("bht", 1)
            .method("corrosion_resistant").add("bht");
        recrystallizing("bht");
        // hydrogen peroxide by electrolysing sulfuric acid (the persulfate route) for the hydroquinone of 91 and 92
        r(ELECTROLYZING).fin("sulfuric_acid", 2 * B).fin("water", B).fout("hydrogen_peroxide", B).fout("hydrogen", B).src()
            .mode("electrooxidation").cat("catalysts/electrode", 64).add("hydrogen_peroxide");
        // I31: catechol is the coproduct of the hydroxylation (19 §2 `catechol`, 联产)
        r(REACTING).in("chemicals/phenol", 2).fin("hydrogen_peroxide", 2 * B).out("hydroquinone", 1).out("catechol", 1).src().temp("heated")
            .add("hydroquinone");
        // 92 (historic): aniline oxidized by manganese dioxide to benzoquinone, reduced by sulfur dioxide
        r(REACTING).in("chemicals/manganese_dioxide", 4).fin("aniline", 2 * B).fin("sulfuric_acid", 5 * B).out("p_benzoquinone", 2)
            .out("ammonium_sulfate", 1).add("p_benzoquinone");
        r(REACTING).in("chemicals/p_benzoquinone", 1).fin("sulfur_dioxide", B).fin("water", 2 * B).out("hydroquinone", 1)
            .fout("sulfuric_acid", B).add("hydroquinone_by_reduction");
        // 91: hydroquinone methylated, then alkylated
        r(REACTING).in("chemicals/hydroquinone", 1).fin("methanol", B).fin("sulfuric_acid", 100).out("p_methoxyphenol", 1)
            .temp("heated").add("p_methoxyphenol");
        r(REACTING).in("chemicals/p_methoxyphenol", 1).fin("isobutylene", B).fin("phosphoric_acid", 100).out("bha", 1).add("bha");
        r(REACTING).in("chemicals/hydroquinone", 1).fin("isobutylene", B).fin("phosphoric_acid", 100).fin("water", 100).out("tbhq", 1)
            .add("tbhq");
        recrystallizing("tbhq");
        // 93: tannin split by tannase (Aspergillus oryzae), gallic acid esterified with n-propanol (fusel oil)
        r(REACTING).in("materials/tannin_source", 4).fin("water", B).cat("enzymes/tannase", ENZYME_RUNS).out("gallic_acid", 1).src()
            .temp("heated").tier(2).add("gallic_acid");
        // I31 (18 §5): the crude fusel oil of the side draw kept as well (N402)
        r(DISTILLING).fin("ethanol", 2 * B).fout("ethanol", B).fout("n_propanol", 20).src(60).fout("isoamyl_alcohol", 30).src(60)
            .fout("crude_fusel_oil", 50).method("multi_fraction").add("fusel_oil");
        r(REACTING).in("chemicals/gallic_acid", 1).fin("n_propanol", B).fin("sulfuric_acid", 100).out("propyl_gallate", 1)
            .temp("heated").add("propyl_gallate");
        recrystallizing("propyl_gallate");
    }

    // ---- 319–331 antioxidants ----

    private void antioxidants319to331() {
        // 319, 326: Pseudomonas fluorescens to 2-keto-D-gluconic acid, methyl ester, lactonized with methoxide, acidified
        r(FERMENTING).in("chemicals/glucose", 2).fin("water", 2 * B).cat("cultures/pseudomonas_fluorescens", CULTURE_RUNS, PURE)
            .fout("ketogluconic_acid", 2 * B).sterile().mode("aerated").add("ketogluconic_acid");
        r(REACTING).fin("ketogluconic_acid", B).fin("methanol", B).fin("sulfuric_acid", 100).out("methyl_ketogluconate", 1).src()
            .temp("heated").add("methyl_ketogluconate");
        r(REACTING).in("chemicals/methyl_ketogluconate", 1).in("chemicals/sodium_methoxide", 1).out("sodium_erythorbate", 1)
            .fout("methanol", 2 * B).src().temp("heated").add("sodium_erythorbate");
        recrystallizing("sodium_erythorbate");
        r(REACTING).in("chemicals/sodium_erythorbate", 2).fin("sulfuric_acid", B).out("erythorbic_acid", 2).out("sodium_sulfate", 1)
            .add("erythorbic_acid");
        recrystallizing("erythorbic_acid");
        // 320, 331: rice bran in dilute sulfuric acid, taken up on anion resin and eluted with caustic soda (sodium phytate),
        // stripped of sodium on cation resin (phytic acid), concentrated and decoloured
        // paddy milled: the rice and the bran (11 问题 43: paddy apart from the milled rice)
        r(GRINDING).in("materials/paddy", 4).out("rice", 3).out("rice_bran", 1).add("rice_bran");
        r(REACTING).in("materials/rice_bran", 4).in("chemicals/sodium_hydroxide", 1).fin("sulfuric_acid", 100).fin("water", B)
            .cat("catalysts/ion_exchange_resin", ENZYME_RUNS).out("sodium_phytate", 1).src().tier(2).add("sodium_phytate");
        r(REACTING).in("chemicals/sodium_phytate", 1).fin("water", B).cat("catalysts/ion_exchange_resin", ENZYME_RUNS)
            .fout("phytic_acid", B).tier(2).add("phytic_acid");
        adsorbing("phytic_acid", "catalysts/activated_carbon", null);
        r(REACTING).in("chemicals/sodium_hydroxide", 12).fin("phytic_acid", B).out("sodium_phytate", 1).tier(2)
            .add("sodium_phytate_by_neutralizing");
        // 321: the licorice marc left by 352 (dried, merged) in ethanol: the oil-soluble flavonoids (11 问题 43)
        r(EXTRACTING).in("materials/licorice_residue", 4).fin("ethanol", B).out("licorice_antioxidant", 1).src(20).fout("ethanol", 750).src()
            .mode("solvent_extraction").add("licorice_antioxidant");
        // 322: 2 C6H8O6 + CaCO3 → C12H14CaO12 + CO2, crystallized with ethanol
        r(REACTING).in("chemicals/ascorbic_acid", 2).in("chemicals/calcium_carbonate", 1).fin("water", B).out("calcium_ascorbate", 1)
            .fout("carbon_dioxide", B).tier(2).add("calcium_ascorbate");
        recrystallizing("calcium_ascorbate");
        // 323: in concentrated sulfuric acid (lined); 330: immobilized lipase in acetone at 70 °C (P96)
        r(REACTING).in("chemicals/ascorbic_acid", 1).in("chemicals/palmitic_acid", 1).fin("sulfuric_acid", B).out("ascorbyl_palmitate", 1)
            .method("corrosion_resistant").add("ascorbyl_palmitate");
        r(REACTING).in("chemicals/ascorbic_acid", 1).in("chemicals/palmitic_acid", 1).fin("acetone", B)
            .cat("catalysts/immobilized_lipase", IMMOBILIZED_RUNS).out("ascorbyl_palmitate", 1).fout("acetone", 900).src().temp("heated")
            .add("ascorbyl_palmitate_enzymatic");
        recrystallizing("ascorbyl_palmitate");
        // 324: acrylonitrile (ammoxidation on bismuth molybdate), sodium sulfide addition, hydrolysis, esterified with lauryl
        // alcohol under vacuum
        // I31: acetonitrile is cut from the crude nitrile (19 §2 `acetonitrile`, 联产)
        r(GAS_REACTING).fin("propene", 2 * B).fin("ammonia", 2 * B).fout("acrylonitrile", 2 * B).fout("acetonitrile", 100).src()
            .mode("gas_catalysis").air().temp("heated").cat("catalysts/bismuth_molybdate", 64).add("acrylonitrile");
        r(REACTING).in("chemicals/sodium_sulfide", 1).fin("acrylonitrile", 2 * B).fin("water", 2 * B).fout("thiodipropionitrile", B)
            .out("sodium_hydroxide", 2).add("thiodipropionitrile");
        r(REACTING).fin("thiodipropionitrile", B).fin("sulfuric_acid", B).fin("water", 4 * B).out("thiodipropionic_acid", 1)
            .out("ammonium_sulfate", 1).temp("heated").add("thiodipropionic_acid");
        r(REACTING).in("chemicals/thiodipropionic_acid", 1).fin("lauryl_alcohol", 2 * B).fin("sulfuric_acid", 50)
            .out("dilauryl_thiodipropionate", 1).pressure("vacuum").temp("heated").add("dilauryl_thiodipropionate");
        recrystallizing("dilauryl_thiodipropionate");
        // 325: benzene dialkylated with propene (P72), Hock cleavage to resorcinol and acetone, acylated with hexanoic acid on
        // zinc chloride, the ketone hydrogenated (palladium, game simplification)
        // 1,3-diisopropylbenzene by alkylating cumene once more (2026-11-12, 11 问题 41)
        r(REACTING).fin("cumene", B).fin("propene", B).fout("diisopropylbenzene", B).cat("catalysts/aluminium_chloride", 64)
            .add("diisopropylbenzene");
        r(REACTING).fin("diisopropylbenzene", B).fin("oxygen", 2 * B).fin("sulfuric_acid", 50).out("resorcinol", 1).fout("acetone", 2 * B)
            .src().mode("pressure_oxidation").pressure("pressurized").temp("heated").add("resorcinol_by_hock");
        r(REACTING).in("chemicals/resorcinol", 1).fin("hexanoic_acid", B).cat("catalysts/zinc_chloride", 64).out("hexanoylresorcinol", 1)
            .temp("heated").method("corrosion_resistant").add("hexanoylresorcinol");
        r(REACTING).in("chemicals/hexanoylresorcinol", 1).fin("hydrogen", 2 * B).out("hexylresorcinol", 1).mode("hydrogenation")
            .pressure("high").temp("heated").cat("catalysts/palladium", 64).add("hexylresorcinol");
        recrystallizing("hexylresorcinol");
        // 327: bamboo leaves in aqueous ethanol (T2), resin and spray drying (T3)
        r(EXTRACTING).in("materials/bamboo", 8).fin("ethanol", B).out("bamboo_leaf_antioxidant", 1).src(20).fout("ethanol", 750).src()
            .mode("solvent_extraction").add("bamboo_leaf_antioxidant");
        resin("bamboo_leaf_antioxidant", "catalysts/macroporous_resin");
        sprayDrying("bamboo_leaf_antioxidant");
        // 328: EDTA, caustic soda and calcium acetate
        r(REACTING).in("chemicals/edta", 1).in("chemicals/sodium_hydroxide", 2).in("chemicals/calcium_acetate", 1).fin("water", B)
            .out("calcium_disodium_edta", 1).fout("acetic_acid", 2 * B).src().tier(2).add("calcium_disodium_edta");
        recrystallizing("calcium_disodium_edta");
        // 329 A: fresh tea leaves fermented open (polyphenol oxidase), extracted hot (crude); B: tannase under nitrogen, then
        // aerated, ethyl acetate and resin, spray dried
        r(FERMENTING).in("materials/tea", 8).fin("water", B).out("theaflavins", 1).src().air().time(2400).add("theaflavins");
        r(REACTING).in("materials/tea", 8).fin("water", B).cat("enzymes/tannase", ENZYME_RUNS).out("theaflavins", 1).src(20).air().tier(2)
            .add("theaflavins_enzymatic");
        resin("theaflavins", "catalysts/macroporous_resin");
        sprayDrying("theaflavins");
    }

    // ---- 424 tea polyphenol palmitate ----

    private void teaPolyphenolPalmitate() {
        // 424: palmitoyl chloride, then the tea polyphenols (as EGCG) esterified in ethyl acetate
        m14acid().in("palmitic_acid").in("thionyl_chloride").out("palmitoyl_chloride").outMb("hydrogen_chloride", 500).add("palmitoyl_chloride");
        m14().in("epigallocatechin_gallate").in("palmitoyl_chloride").in("ethyl_acetate").out("tea_polyphenol_palmitate")
            .outMb("ethyl_acetate", 750).add("tea_polyphenol_palmitate");
    }
}
