package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CRYSTALLIZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GAS_REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Emulsifiers (GB 2760 D.10 乳化剂): additives/03 #27 mono- and diglycerides, additives/13 #70–72, additives/15 §C
 * 244–270 and additives/17 §A #425–427. Molecular distillation of the solid monoesters runs on their melts: melted,
 * distilled and the distillate crystallized cold (2026-11-11, user).
 */
public final class Emulsifiers extends Batch {
    private Emulsifiers(RecipeGen.Output out) {
        super(out, "additive/emulsifier");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Emulsifiers(out).generate());
    }

    private void generate() {
        monoglycerides();
        emulsifiers70to72();
        sorbitanEsters();
        glycerolEsters();
        otherEmulsifiers();
        stearoylLactylateAndRosinEsters();
    }

    // ---- 27 mono- and diglycerides ----

    private void monoglycerides() {
        // A: glycerolysis under nitrogen (T2): C57H110O6 + 2 C3H8O3 → 3 C21H42O4; B: direct esterification
        r(REACTING).in("animal_fats", 1).in("chemicals/sodium_hydroxide", 1).fin("glycerol", 2 * B)
            .out("glyceryl_monostearate", 3).src(45).temp("heated").inert().add("glycerolysis");
        r(REACTING).in("chemicals/stearic_acid", 1).fin("glycerol", B).fin("sulfuric_acid", 100).out("glyceryl_monostearate", 1).src(50)
            .temp("heated").inert().add("monoglyceride_esterification");
    }

    // ---- 70–72 emulsifiers ----

    private void emulsifiers70to72() {
        // 70 A: fat methanolysis to the methyl ester, transesterified with sucrose under vacuum (T3)
        r(REACTING).in("animal_fats", 1).in("chemicals/sodium_methoxide", 1).fin("methanol", 3 * B).fout("methyl_stearate", 3 * B)
            .fout("glycerol", B).src().temp("heated").add("methyl_stearate");
        r(REACTING).in("chemicals/sucrose", 1).in("chemicals/potassium_carbonate", 1).fin("methyl_stearate", B)
            .out("sucrose_monostearate", 1).fout("methanol", B).src().temp("heated").pressure("vacuum").add("sucrose_esters");
        // 71 A: sorbitol and stearic acid dehydrated and esterified under nitrogen (T2); span 80 the same with oleic acid
        r(REACTING).in("chemicals/sorbitol", 1).in("chemicals/stearic_acid", 1).in("chemicals/sodium_hydroxide", 1)
            .out("sorbitan_monostearate", 1).temp("heated").inert().add("sorbitan_monostearate");
        r(REACTING).in("chemicals/sorbitol", 1).in("chemicals/sodium_hydroxide", 1).fin("oleic_acid", B)
            .fout("sorbitan_monooleate", B).temp("heated").inert().add("sorbitan_monooleate");
        // 72 A: ethylene oxide over silver, twenty of it on span 80 (T3)
        r(GAS_REACTING).fin("ethylene", 2 * B).fout("ethylene_oxide", 2 * B).mode("gas_catalysis").air().cat("catalysts/silver", 64)
            .add("ethylene_oxide");
        r(REACTING).fin("sorbitan_monooleate", 500).fin("ethylene_oxide", 10 * B).fout("polysorbate_80", 500).mode("ethoxylation")
            .pressure("high").temp("heated").add("polysorbate_80");
    }

    // ---- 245–258 sorbitan esters and polysorbates ----

    private void sorbitanEsters() {
        // as 71: sorbitol and the fatty acid, caustic soda (with phosphoric acid), dehydrated and esterified under nitrogen
        r(REACTING).in("chemicals/sorbitol", 1).in("chemicals/stearic_acid", 3).in("chemicals/sodium_hydroxide", 1)
            .fin("phosphoric_acid", 100).out("sorbitan_tristearate", 1).inert().temp("heated").add("sorbitan_tristearate");
        decolouring("sorbitan_tristearate");
        r(REACTING).in("chemicals/xylitol", 1).in("chemicals/stearic_acid", 1).in("chemicals/sodium_hydroxide", 1)
            .out("xylitan_monostearate", 1).inert().temp("heated").add("xylitan_monostearate");
        decolouring("xylitan_monostearate");
        r(REACTING).in("chemicals/sorbitol", 1).in("chemicals/palmitic_acid", 1).in("chemicals/sodium_hydroxide", 1)
            .out("sorbitan_monopalmitate", 1).inert().temp("heated").add("sorbitan_monopalmitate");
        r(REACTING).in("chemicals/sorbitol", 1).in("chemicals/lauric_acid", 1).in("chemicals/sodium_hydroxide", 1)
            .fout("sorbitan_monolaurate", B).inert().temp("heated").add("sorbitan_monolaurate");
        // as 72 (P60): twenty parts of ethylene oxide; for one portion of a solid Span half the coefficient is written,
        // the tank holds no more (additives/04 §实现约定)
        // 251, 258: halved as the equation (20 ethylene oxide to 1 span does not fit the tank), the solid span taken whole
        // (one half more than the equation, game simplification, 11 问题 43)
        r(REACTING).in("chemicals/sorbitan_monostearate", 1).fin("ethylene_oxide", 10 * B).fout("polysorbate_60", 500).mode("ethoxylation")
            .pressure("high").temp("heated").add("polysorbate_60");
        r(REACTING).in("chemicals/sorbitan_monopalmitate", 1).fin("ethylene_oxide", 10 * B).fout("polysorbate_40", 500)
            .mode("ethoxylation").pressure("high").temp("heated").add("polysorbate_40");
        r(REACTING).fin("sorbitan_monolaurate", 500).fin("ethylene_oxide", 10 * B).fout("polysorbate_20", 500).mode("ethoxylation")
            .pressure("high").temp("heated").add("polysorbate_20");
    }

    // ---- 249–266 glycerol and glycol esters ----

    private void glycerolEsters() {
        // 27 C, 254 A, 342 at T4: melted, molecular distillation of the melt, the distillate crystallized cold (2026-11-11, user)
        molecularDistillation("glyceryl_monostearate");
        molecularDistillation("propylene_glycol_monostearate");
        molecularDistillation("glyceryl_monocaprylate");
        // 249: diacetyltartaric anhydride, then on the melted monoglyceride in acetic acid; the acetic acid stripped
        r(REACTING).in("chemicals/tartaric_acid", 1).fin("acetic_anhydride", 3 * B).fin("sulfuric_acid", 50)
            .out("diacetyltartaric_anhydride", 1).fout("acetic_acid", 4 * B).src(50).add("diacetyltartaric_anhydride");
        r(REACTING).in("chemicals/glyceryl_monostearate", 1).in("chemicals/diacetyltartaric_anhydride", 1).fin("acetic_acid", B)
            .out("diacetyltartaric_monoglycerides", 1).fout("acetic_acid", 900).src().temp("heated").add("diacetyltartaric_monoglycerides");
        // 252: glycerol with caprylic and capric acid under nitrogen, alkali-refined, deodorized (P63)
        r(REACTING).in("chemicals/capric_acid", 1).fin("glycerol", B).fin("caprylic_acid", 2 * B).fout("caprylic_capric_triglyceride", B)
            .inert().temp("heated").add("caprylic_capric_triglyceride");
        r(DISTILLING).fin("caprylic_capric_triglyceride", B).fout("caprylic_capric_triglyceride", 950).mode("stripping")
            .add("caprylic_capric_triglyceride_deodorizing");
        // 254: A direct esterification; B interesterification with fat (as 27 A)
        r(REACTING).in("chemicals/stearic_acid", 1).fin("propylene_glycol", B).fin("sulfuric_acid", 50)
            .out("propylene_glycol_monostearate", 1).src(50).inert().temp("heated").add("propylene_glycol_monostearate");
        r(REACTING).in("animal_fats", 1).in("chemicals/sodium_hydroxide", 1).fin("propylene_glycol", 3 * B)
            .out("propylene_glycol_monostearate", 3).src(45).fout("glycerol", B).src().inert().temp("heated")
            .add("propylene_glycol_monostearate_interesterification");
        // 255, 261: polyglycerol (P58); polyricinoleic acid by self-condensation; their esters
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("glycerol", 3 * B).fout("polyglycerol", B).inert().temp("heated")
            .add("polyglycerol");
        r(REACTING).in("chemicals/stearic_acid", 1).fin("polyglycerol", B).out("polyglycerol_esters", 1).inert().temp("heated")
            .add("polyglycerol_esters");
        decolouring("polyglycerol_esters");
        r(REACTING).in("chemicals/sodium_hydroxide", 6).fin("castor_oil", 2 * B).fin("sulfuric_acid", 3 * B).fout("ricinoleic_acid", 6 * B)
            .src().fout("glycerol", 2 * B).src().out("sodium_sulfate", 3).temp("heated").add("ricinoleic_acid_by_saponification");
        r(REACTING).fin("ricinoleic_acid", 4 * B).fout("polyricinoleic_acid", B).inert().temp("heated").add("polyricinoleic_acid");
        r(REACTING).fin("polyglycerol", B).fin("polyricinoleic_acid", B).fout("polyglycerol_polyricinoleate", B).src().inert()
            .temp("heated").add("polyglycerol_polyricinoleate");
        // 259 A: triacetin, interesterified with fat; B: monoglyceride with acetic anhydride
        r(REACTING).fin("glycerol", B).fin("acetic_acid", 3 * B).fin("sulfuric_acid", 50).fout("triacetin", B).temp("heated")
            .add("triacetin");
        r(REACTING).in("animal_fats", 1).in("chemicals/sodium_hydroxide", 1).fin("triacetin", 2 * B)
            .fout("acetylated_monoglycerides", 3 * B).inert().temp("heated").add("acetylated_monoglycerides");
        r(REACTING).in("chemicals/glyceryl_monostearate", 1).fin("acetic_anhydride", 2 * B).fout("acetylated_monoglycerides", B)
            .fout("acetic_acid", 2 * B).src(30).add("acetylated_monoglycerides_by_anhydride");
        // 263, 264: the monoglyceride esterified with lactic or citric acid
        r(REACTING).in("chemicals/glyceryl_monostearate", 1).fin("lactic_acid", B).out("lactylated_monoglycerides", 1).inert()
            .temp("heated").add("lactylated_monoglycerides");
        r(REACTING).in("chemicals/glyceryl_monostearate", 1).in("chemicals/citric_acid", 1).out("citrated_monoglycerides", 1)
            .temp("heated").tier(2).add("citrated_monoglycerides");
        // 265: monoglycerides of hardened oil, phosphated with phosphorus pentoxide, neutralized with ammonia
        r(REACTING).in("chemicals/hardened_oil", 1).in("chemicals/sodium_hydroxide", 1).fin("glycerol", 2 * B)
            .out("glyceryl_monostearate", 3).src(45).inert().temp("heated").add("glycerolysis_of_hardened_oil");
        r(REACTING).in("chemicals/glyceryl_monostearate", 4).in("chemicals/phosphorus_pentoxide", 1).fin("ammonia", 4 * B)
            .out("ammonium_phosphatide", 4).temp("heated").add("ammonium_phosphatide");
        // 266: maleic anhydride hydrogenated to succinic anhydride (P46), the monoglyceride succinylated
        r(REACTING).in("chemicals/maleic_anhydride", 1).fin("hydrogen", B).out("succinic_anhydride", 1).mode("hydrogenation")
            .pressure("high").temp("heated").cat("catalysts/nickel", 64).add("succinic_anhydride");
        r(REACTING).in("chemicals/glyceryl_monostearate", 1).in("chemicals/succinic_anhydride", 1).out("succinylated_monoglycerides", 1)
            .temp("heated").tier(2).add("succinylated_monoglycerides");
    }

    /** Melted (no refining), molecularly distilled, the distillate crystallized cold (no refining). */
    private void molecularDistillation(String ester) {
        String melt = "molten_" + ester;
        r(BOILING).in("chemicals/" + ester, 1).fout(melt, B).keep().temp("heated").add(melt);
        r(DISTILLING).fin(melt, B).fout(melt, 600).method("molecular_distillation").add(ester + "_molecular_distillation");
        r(CRYSTALLIZING).fin(melt, B).out(ester, 1).keep().temp("cooling").add(melt + "_crystallizing");
    }

    // ---- 244, 250, 253, 260, 262, 267–270 ----

    private void otherEmulsifiers() {
        // 244 A: milk curdled with vinegar, casein filtered (the whey kept), dissolved with soda ash; B: with caustic soda
        r(REACTING).in("materials/milk", 4).fin("acetic_acid", 100).out("casein", 1).src().out("minecraft:bucket", 4).fout("whey", 3 * B)
            .temp("heated").add("casein");
        r(REACTING).in("chemicals/casein", 2).in("chemicals/soda_ash", 1).fin("water", B).out("sodium_caseinate", 2)
            .fout("carbon_dioxide", B).add("sodium_caseinate");
        r(REACTING).in("chemicals/casein", 1).in("chemicals/sodium_hydroxide", 1).fin("water", B).out("sodium_caseinate", 1).tier(2)
            .add("sodium_caseinate_by_caustic_soda");
        sprayDrying("sodium_caseinate");
        // 250: stearic acid with two lactic acid, part neutralized, under nitrogen
        r(REACTING).in("chemicals/stearic_acid", 1).in("chemicals/sodium_hydroxide", 1).fin("lactic_acid", 2 * B)
            .out("sodium_stearoyl_lactylate", 1).inert().temp("heated").add("sodium_stearoyl_lactylate");
        // 253 A: acetylated; B: hydroxylated with hydrogen peroxide and lactic acid; peroxide from persulfate hydrolysis
        r(REACTING).in("chemicals/lecithin", 1).fin("acetic_anhydride", B).out("modified_soy_lecithin", 1).fout("acetic_acid", B).src(30)
            .temp("heated").add("modified_soy_lecithin");
        r(REACTING).in("chemicals/lecithin", 1).in("chemicals/sodium_hydroxide", 1).fin("hydrogen_peroxide", 2 * B).fin("lactic_acid", 100)
            .out("modified_soy_lecithin", 1).temp("heated").add("modified_soy_lecithin_hydroxylated");
        r(REACTING).in("chemicals/ammonium_persulfate", 1).fin("water", 2 * B).fout("hydrogen_peroxide", B).out("ammonium_bisulfate", 2)
            .pressure("vacuum").temp("heated").add("hydrogen_peroxide_from_persulfate");
        // 260 A: fat boiled with potash lye (soft soap, crude); B: stearic acid neutralized
        r(REACTING).in("animal_fats", 1).in("chemicals/potassium_hydroxide", 3).fin("water", B).out("potassium_stearate", 3).src()
            .fout("glycerol", B).src().temp("heated").add("potassium_stearate_by_saponification");
        r(REACTING).in("chemicals/stearic_acid", 1).in("chemicals/potassium_hydroxide", 1).fin("water", B).out("potassium_stearate", 1)
            .tier(2).add("potassium_stearate");
        // 262: paraffin cracked (P57), 1-octene cut; ene reaction with maleic anhydride; the starch esterified at pH 8
        // I31: 1-butene and 1-decene (19 §2 `butene`, `decene`) are cut from the same cracked paraffin (联产)
        r(GAS_REACTING).in("chemicals/paraffin_wax", 1).fout("octene", 250).src().fout("butene", 150).src().fout("decene", 150).src()
            .mode("cracking").add("octene");
        r(DISTILLING).fin("octene", B).fout("octene", 900).add("octene_rectifying");
        r(REACTING).in("chemicals/maleic_anhydride", 1).fin("octene", B).fout("octenyl_succinic_anhydride", B).inert().temp("heated")
            .add("octenyl_succinic_anhydride");
        r(REACTING).in("chemicals/starch", 4).in("chemicals/sodium_hydroxide", 1).fin("octenyl_succinic_anhydride", 100)
            .fin("hydrochloric_acid", 100).out("starch_sodium_octenylsuccinate", 4).tier(2).add("starch_sodium_octenylsuccinate");
        // 267 A: stearic acid melted with quicklime; B: soap and calcium chloride
        r(REACTING).in("chemicals/stearic_acid", 2).in("chemicals/quicklime", 1).out("calcium_stearate", 1).temp("heated")
            .add("calcium_stearate");
        r(REACTING).in("chemicals/sodium_stearate", 2).in("chemicals/calcium_chloride", 1).fin("water", B).out("calcium_stearate", 1)
            .out("salt", 2).tier(2).add("calcium_stearate_by_double_decomposition");
        // 268: lecithin hydrolysed by phospholipase A2 (P65)
        r(REACTING).in("chemicals/lecithin", 1).fin("water", B).cat("enzymes/phospholipase_a2", ENZYME_RUNS).out("hydrolyzed_lecithin", 1)
            .temp("heated").tier(2).add("hydrolyzed_lecithin");
        // 269 A: bark in hot water, concentrated (crude); B: resin, spray dried
        r(EXTRACTING).in("materials/quillaja_bark", 4).fin("water", B).out("quillaja_extract", 1).src().temp("heated")
            .add("quillaja_extract");
        resin("quillaja_extract", "catalysts/macroporous_resin");
        sprayDrying("quillaja_extract");
    }

    // ---- 425 calcium stearoyl lactylate, 426, 427 rosin glycerol esters ----

    private void stearoylLactylateAndRosinEsters() {
        // 425: as 250 with slaked lime, under nitrogen
        m14inert().in("stearic_acid", 2).in("lactic_acid", 2).in("slaked_lime").out("calcium_stearoyl_lactylate").add("calcium_stearoyl_lactylate");
        // 426: rosin hydrogenated on palladium, esterified with glycerol under nitrogen (as 137)
        hydrogenation("catalysts/palladium").in("rosin", 2).in("hydrogen").out("hydrogenated_rosin", 2).add("hydrogenated_rosin");
        m14inert().in("hydrogenated_rosin", 3).in("glycerol").out("hydrogenated_rosin_glycerol_ester").add("hydrogenated_rosin_glycerol_ester");
        // 427: pine stumps steamed of turpentine and extracted with hexane, the dark rosin washed with furfural
        x(EXTRACTING).in("materials/pine_stump", 4).in("n_hexane").out("wood_rosin").outMb("turpentine", 250).outMb("n_hexane", 750)
            .mode("solvent_extraction").add("wood_rosin");
        m14inert().in("wood_rosin", 3).in("glycerol").in("furfural").out("wood_rosin_glycerol_ester").outMb("furfural", 800)
            .add("wood_rosin_glycerol_ester");
    }
}
