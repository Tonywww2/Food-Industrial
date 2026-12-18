package com.tonywww.foodindustrial.content.recipes.additive;

import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CRYSTALLIZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.KILN;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Flavourings made on the additive lines (GB 2760 D.21 食品用香料): additives/03 #29 l-menthol and #30 vanillin, and
 * additives/14 §F 122–133. The flavour materials of the fifth batch are {@code flavor.FlavorRecipes}.
 */
public final class Flavorings extends Batch {
    private Flavorings(RecipeGen.Output out) {
        super(out, "additive/flavoring");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Flavorings(out).generate());
    }

    private void generate() {
        mentholAndVanillin();
        flavourings();
    }

    // ---- 29 menthol, 30 vanillin ----

    private void mentholAndVanillin() {
        // 29 A: mint steam-distilled, the oil separated (T1), frozen out (T1 with cold, T2 crystallizer)
        r(DISTILLING).in("materials/mint", 8).fin("water", B).fout("mint_oil", 100).mode("steam_distillation").method("oil_separation")
            .add("mint_oil");
        r(CRYSTALLIZING).fin("mint_oil", B).out("menthol", 1).src(90).temp("cooling").add("menthol_freezing");
        recrystallizing("menthol");
        // 29 B (additives/04): m-cresol alkylated with propene to thymol, a Friedel-Crafts step like S0107 (ST15, aluminium chloride;
        // one to one, 2026-12-16 reading), then thymol hydrogenated (T3)
        r(REACTING).fin("m_cresol", B).fin("propene", B).out("thymol", 1).src().cat("catalysts/aluminium_chloride", 64).temp("heated")
            .tier(2).add("thymol");
        // I31: the racemate cut on the column is dl-menthol (19 §2 `dl_menthol`, 联产)
        r(REACTING).in("chemicals/thymol", 2).fin("hydrogen", 6 * B).out("menthol", 1).out("dl_menthol", 1).src().mode("hydrogenation")
            .pressure("high").temp("heated").cat("catalysts/nickel", 64).add("menthol_from_thymol");
        // 30 A: vanilla pods extracted with ethanol (T1 tincture)
        r(EXTRACTING).in("materials/vanilla", 4).fin("ethanol", B).out("vanillin", 1).src(2).fout("ethanol", 750).src().add("vanilla_tincture");
        // 30 B: lignin from sulfite pulping oxidized by air over copper (T3)
        r(REACTING).in("materials/logs", 4).fin("sodium_bisulfite", 2 * B).fout("sulfite_spent_liquor", 2 * B).out("cellulose", 2).src()
            .pressure("pressurized").temp("heated").add("sulfite_pulping");
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("sulfite_spent_liquor", 2 * B).fin("oxygen", B).out("vanillin", 1).src(80)
            .mode("pressure_oxidation").pressure("pressurized").cat("catalysts/copper", 64).add("vanillin_from_lignin");
        // 30 C: guaiacol (wood tar) and glyoxylic acid condensed, oxidized and decarboxylated (T3)
        // I31: creosol (S0100 A) and the pine tar oil (N352) are further cuts of the same column (18 §1.1 联产)
        r(DISTILLING).fin("wood_tar", B).fout("guaiacol", 200).src(70).fout("m_cresol", 100).src(60).fout("creosol", 100).src()
            .fout("pine_tar_oil", 150).method("multi_fraction").add("wood_tar_rectifying");
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("guaiacol", B).fin("glyoxylic_acid", B).out("vanillylmandelic_acid", 1)
            .add("vanillylmandelic_acid");
        r(REACTING).in("chemicals/vanillylmandelic_acid", 2).out("vanillin", 2).fout("carbon_dioxide", 2 * B).temp("heated").air()
            .add("vanillin_from_guaiacol");
        recrystallizing("vanillin");
    }

    // ---- 122–133 flavourings ----

    private void flavourings() {
        // 122: guaethol (collapsed from phenol) + glyoxylic acid, oxidized and decarboxylated
        r(REACTING).in("chemicals/phenol", 1).fin("ethanol", B).fin("sulfuric_acid", 100).fout("guaethol", B).temp("heated").add("guaethol");
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("guaethol", B).fin("glyoxylic_acid", B).fout("ethyl_vanillylmandelic_acid", B)
            .add("ethyl_vanillylmandelic_acid");
        r(REACTING).fin("ethyl_vanillylmandelic_acid", 2 * B).out("ethyl_vanillin", 2).fout("carbon_dioxide", 2 * B).temp("heated").air()
            .add("ethyl_vanillin");
        recrystallizing("ethyl_vanillin");
        // 123: bark distilled dry, maltol sublimed (T2)
        r(KILN).in("materials/tannin_source", 4).out("maltol", 1).src(20).out("minecraft:charcoal", 1).fout("wood_vinegar", 500)
            .mode("dry_distillation").add("maltol");
        r(DISTILLING).in("chemicals/maltol", 2).out("maltol", 1).mode("sublimation").add("maltol_sublimation");
        // 124: furfural from pentosans, ethyl maltol (Grignard, ring expansion collapsed; T3 reactor)
        // the acid hydrolysis leaves the bark's lignin behind (2026-12-17 user; Wikipedia 'Black liquor')
        r(REACTING).in("materials/hemicellulose", 4).fin("sulfuric_acid", B).fout("furfural", B).out("lignin", 1).temp("heated")
            .add("furfural");
        // galacturonic acid heated in dilute sulfuric acid also gives furfural: C6H10O7 → C5H4O2 + CO2 + 3 H2O
        // (Cárdenas-Galindo et al. 2024, Bioresources and Bioprocessing; the water it gives is not written)
        r(REACTING).in("chemicals/galacturonic_acid", 1).fin("sulfuric_acid", 100).fout("furfural", B)
            .fout("carbon_dioxide", B).temp("heated").tier(2).add("furfural_from_galacturonic_acid");
        r(REACTING).fin("furfural", B).fin("ethanol", B).fin("chlorine", B).out("ethyl_maltol", 1).src(80).temp("heated").tier(3)
            .add("ethyl_maltol");
        recrystallizing("ethyl_maltol");
        // 125, 126 A: steam-distilled oils (T1); the peel limonene also feeds S0224 B (the former 133 B)
        r(DISTILLING).in("materials/citrus", 8).fin("water", B).fout("citral", 50).src(60).fout("limonene", 100).src(70)
            .mode("steam_distillation").method("oil_separation").add("citral");
        r(DISTILLING).in("materials/citrus_peel", 8).fin("water", B).fout("limonene", 200).src(80).mode("steam_distillation")
            .method("oil_separation").add("limonene");
        r(DISTILLING).in("materials/cinnamon", 8).fin("water", B).fout("cinnamaldehyde", 100).src(70).fout("cassia_oil", 100)
            .mode("steam_distillation")
            .method("oil_separation").add("cinnamon_oil");  // I31: cassia oil N039 is the same distillate
        for (String oil : new String[]{"citral", "limonene", "cinnamaldehyde"}) {
            r(DISTILLING).fin(oil, B).fout(oil, 900).method("multi_fraction").add(oil + "_rectifying");
        }
        // 126 B and 127: benzaldehyde and acetaldehyde condensed; cinnamaldehyde split; benzal chloride hydrolysed
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("benzaldehyde", B).fin("acetaldehyde", B).fout("cinnamaldehyde", B)
            .add("cinnamaldehyde");
        r(REACTING).in("chemicals/sodium_hydroxide", 1).fin("cinnamaldehyde", B).fin("water", B).fout("benzaldehyde", B)
            .fout("acetaldehyde", B).temp("heated").add("benzaldehyde_natural");
        // side-chain chlorination goes on from benzyl chloride (the 19 §2 intermediate, 11 问题 41)
        r(REACTING).fin("benzyl_chloride", B).fin("chlorine", B).fout("benzal_chloride", B).fout("hydrogen_chloride", B)
            .method("ultraviolet").add("benzal_chloride");
        r(REACTING).fin("benzal_chloride", B).fin("water", B).fout("benzaldehyde", B).fout("hydrogen_chloride", 2 * B).temp("heated")
            .add("benzaldehyde");
        // 128, 129: esters of fusel isoamyl alcohol and of fermented butyric acid
        r(REACTING).fin("isoamyl_alcohol", B).fin("acetic_acid", B).fin("sulfuric_acid", 100).fout("isoamyl_acetate", B).temp("heated")
            .add("isoamyl_acetate");
        r(DISTILLING).fin("isoamyl_acetate", B).fout("isoamyl_acetate", 900).method("multi_fraction").add("isoamyl_acetate_rectifying");
        r(FERMENTING).in("chemicals/glucose", 1).fin("water", B).cat("cultures/clostridium_butyricum", CULTURE_RUNS)
            .fout("butyric_acid", B).src(10).fout("carbon_dioxide", 2 * B).src().mode("anaerobic").add("butyric_acid");
        r(DISTILLING).fin("butyric_acid", 2 * B).fout("butyric_acid", B).add("butyric_acid_distilling");
        r(REACTING).fin("butyric_acid", B).fin("ethanol", B).fin("sulfuric_acid", 100).fout("ethyl_butyrate", B).temp("heated")
            .add("ethyl_butyrate");
        // 130: castor oil split, ricinoleic acid β-oxidized by Yarrowia (P76), lactonized
        r(REACTING).fin("castor_oil", B).fin("water", 3 * B).fout("ricinoleic_acid", 3 * B).src().fout("glycerol", B).src()
            .pressure("high").temp("high").add("castor_oil_splitting");
        r(FERMENTING).in("chemicals/glucose", 1).fin("ricinoleic_acid", B).fin("water", B).cat("cultures/yarrowia", CULTURE_RUNS, PURE)
            .fout("gamma_decalactone", 200).src(60).sterile().mode("aerated").add("gamma_decalactone");
        r(DISTILLING).fin("gamma_decalactone", B).fout("gamma_decalactone", 900).method("multi_fraction").add("gamma_decalactone_rectifying");
        // 131, 132 A: Maillard reaction flavour (P75), the products separated
        r(REACTING).in("chemicals/glucose", 2).in("chemicals/glutamic_acid", 1).fin("water", B).out("furaneol", 1).src(20)
            .fout("trimethylpyrazine", 50).src(20).temp("heated").add("maillard_flavour");
        recrystallizing("furaneol");
        // 132 B: diacetyl and 1,2-propylenediamine condensed and dehydrogenated
        // isopropanolamine (propylene oxide and ammonia) aminated over nickel (11 问题 41: the second step from the first)
        r(REACTING).fin("isopropanolamine", B).fin("ammonia", B).fout("propylenediamine", B).fout("minecraft:water", B).pressure("pressurized")
            .temp("heated").cat("catalysts/nickel", 64).add("propylenediamine");
        r(REACTING).fin("diacetyl", B).fin("propylenediamine", B).fout("trimethylpyrazine", B).fout("hydrogen", B).temp("heated")
            .add("trimethylpyrazine");
        r(DISTILLING).fin("trimethylpyrazine", B).fout("trimethylpyrazine", 900).method("multi_fraction").add("trimethylpyrazine_rectifying");
        // 133: cut from caraway seed oil (N216) and dill herb oil (N205, the whole herb; no dill seed oil) of I31; the limonene route gives
        // l-carvone and moved to S0224 B (2026-11-11, 11 问题 32)
        r(DISTILLING).fin("caraway_seed_oil", B).fout("d_carvone", 500).src().fout("limonene", 300).src(70).add("d_carvone");
        r(DISTILLING).fin("dill_herb_oil", B).fout("d_carvone", 300).src().fout("alpha_phellandrene", 300).src()
            .add("d_carvone_from_dill");
        r(DISTILLING).fin("d_carvone", B).fout("d_carvone", 900).method("multi_fraction").add("d_carvone_rectifying");
    }
}
