package com.tonywww.foodindustrial.content.recipes.chemical;

import com.tonywww.foodindustrial.content.material.tags.ModTags;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.recipe.gen.Batch;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CRYSTALLIZING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PRESSING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;

/**
 * Basic organic chemicals from farm raw materials that many routes share: starch and glucose, ethanol, animal fat and
 * soap (additives/04 §共用中间体与基础化学品), and the vegetable fats and fatty acids (coconut, palm, tallow, hardened
 * oil) that the emulsifiers and glazing agents of additives/15 §C share.
 */
public final class Organics extends Batch {
    private Organics(RecipeGen.Output out) {
        super(out, "chemical");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Organics(out).generate());
        // 09 counts hardened oil as tristearin, so the ester made from stearic acid and glycerol is hardened oil
        // (2026-12-17 user, review 2026-12 §3.10)
        ModTags.extra("chemicals/hardened_oil", ModInfo.MOD_ID + ":tristearin");
    }

    private void generate() {
        starchAndSugar();
        ethanol();
        oilsAndSoap();
        fatsAndAcids();
    }

    private void starchAndSugar() {
        r(GRINDING).in("materials/potato", 4).fin("water", B).out("starch", 1).src().mode("wet_grinding").add("starch_from_potatoes");
        // corn gluten meal, the by-product of corn wet milling (I30, 214 corn yellow)
        r(GRINDING).in("materials/corn", 4).fin("water", B).out("starch", 1).src().out("corn_gluten_meal", 1).mode("wet_grinding")
            .add("starch_from_corn");
        // washing wheat dough leaves starch and gluten (4 A)
        r(GRINDING).in("materials/wheat", 4).fin("water", B).out("starch", 1).src().out("gluten", 1).src().mode("wet_grinding")
            .add("starch_from_wheat");
        // malt saccharification (T1), acid hydrolysis (T2), liquefaction and saccharification by enzymes (T2)
        r(REACTING).in("chemicals/starch", 2).in("enzymes/malt", 1).fin("water", B).out("glucose", 2).temp("heated").add("glucose_by_malt");
        r(REACTING).in("chemicals/starch", 2).fin("water", B).fin("hydrochloric_acid", 100).out("glucose", 2).temp("heated").tier(2)
            .add("glucose_by_acid");
        r(REACTING).in("chemicals/starch", 4).fin("water", B).cat("enzymes/alpha_amylase", 16).fout("liquefied_starch", B).temp("heated")
            .tier(2).add("liquefied_starch");
        // the saccharified liquid is the glucose syrup's (foods/09 §4.7, §5, I47: food.Sweeteners); glucose crystallizes from the syrup,
        // half a bucket of syrup for the four glucose the liquefied starch gave before
        r(CRYSTALLIZING).fin("glucose_syrup", 500).out("glucose", 4).src(95).temp("cooling").add("glucose_from_syrup");
    }

    private void ethanol() {
        // yeast fermentation (T1–T2): a weak wash, distilled up
        r(FERMENTING).in("chemicals/glucose", 1).fin("water", B).cat("cultures/yeast", CULTURE_RUNS).fout("ethanol", 2 * B).src(8)
            .fout("carbon_dioxide", 2 * B).src().airtight().add("ethanol_from_glucose");
        r(FERMENTING).in("chemicals/sucrose", 1).fin("water", B).cat("cultures/yeast", CULTURE_RUNS).fout("ethanol", 4 * B).src(8)
            .fout("carbon_dioxide", 4 * B).src().airtight().add("ethanol_from_sucrose");
        // any fruit wine: the generic one, apple and berry wine (foods/08 §5, foods/22 §2.5, I53)
        r(DISTILLING).fin("fruit_wines", B).fout("ethanol", 250).src(40).add("ethanol_from_fruit_wine");
        r(DISTILLING).fin("wine", B).fout("ethanol", 250).src(40).add("ethanol_from_wine");
        // the pot still in its distillation mode; the column cuts fusel oil from the same wash (11 问题 41)
        r(DISTILLING).fin("ethanol", 2 * B).fout("ethanol", B).mode("distillation").add("ethanol_redistilling");
    }

    private void oilsAndSoap() {
        // pork and beef render to lard and tallow (foods/09 §5, I47: food.FatsAndOils); mutton still to animal fat
        r(BOILING).in("materials/raw_mutton", 4).out("animal_fat", 1).add("animal_fat_from_mutton");
        // saponification: C57H110O6 + 3 NaOH → 3 C18H35NaO2 + C3H8O3 (27)
        r(REACTING).in("animal_fats", 1).in("chemicals/sodium_hydroxide", 3).fin("water", B).out("sodium_stearate", 3).src()
            .fout("glycerol", B).src().temp("heated").add("saponification");
        r(REACTING).in("chemicals/sodium_stearate", 2).fin("sulfuric_acid", B).out("stearic_acid", 2).out("sodium_sulfate", 1)
            .add("stearic_acid");
    }

    // ---- fats and fatty acids ----

    private void fatsAndAcids() {
        // coconut and palm oil pressed, split under pressure (P42); the acids cut apart
        r(PRESSING).in("materials/copra", 4).fout("coconut_oil", 500).add("coconut_oil");
        r(PRESSING).in("materials/oil_palm_fruit", 4).fout("palm_oil", 500).add("palm_oil");
        r(REACTING).fin("coconut_oil", B).fin("water", 3 * B).fout("coconut_fatty_acids", 3 * B).fout("glycerol", B).src()
            .pressure("high").temp("high").add("coconut_oil_splitting");
        r(REACTING).fin("palm_oil", B).fin("water", 3 * B).fout("palm_fatty_acids", 3 * B).fout("glycerol", B).src()
            .pressure("high").temp("high").add("palm_oil_splitting");
        // coconut acids: C6, C8 and C10 by vacuum distillation; the C12 (lauric) crystallizes out cold
        r(DISTILLING).fin("coconut_fatty_acids", B).fout("hexanoic_acid", 50).src().fout("caprylic_acid", 100).src()
            .out("capric_acid", 1).src().mode("vacuum_distillation").add("coconut_fatty_acids_distillation");
        r(CRYSTALLIZING).fin("coconut_fatty_acids", 2 * B).out("lauric_acid", 1).src().fout("coconut_fatty_acids", B)
            .temp("cooling").add("lauric_acid");
        // palm acids: the C16 cut, the C18 cut as oleic acid
        r(DISTILLING).fin("palm_fatty_acids", B).out("palmitic_acid", 1).src().fout("oleic_acid", 400).src()
            .mode("vacuum_distillation").add("palm_fatty_acids_distillation");
        // 276 B, 248: tallow acids split by solvent crystallization into stearic, palmitic and oleic acid (the column takes
        // only fluids, game simplification for the C16 / C18 cuts)
        r(CRYSTALLIZING).in("chemicals/tallow_fatty_acids", 2).fin("acetone", B).out("stearic_acid", 1).src().out("palmitic_acid", 1)
            .src().fout("oleic_acid", 500).src().fout("acetone", 900).src().temp("cooling").add("tallow_fatty_acids_fractionation");
        // 246: vegetable oil split for oleic acid
        r(REACTING).fin("edible_oils", B).fin("water", 3 * B).fout("oleic_acid", 3 * B).src().fout("glycerol", B).src()
            .pressure("high").temp("high").add("vegetable_oil_splitting");
        // hardened oil (265, 276 B, 370): vegetable oil hydrogenated on nickel (P46)
        r(REACTING).fin("edible_oils", B).fin("hydrogen", 3 * B).out("hardened_oil", 1).mode("hydrogenation").pressure("high")
            .temp("heated").cat("catalysts/nickel", 64).add("hardened_oil");
        r(REACTING).in("chemicals/hardened_oil", 1).fin("water", 3 * B).out("stearic_acid", 3).src().fout("glycerol", B).src()
            .pressure("high").temp("high").add("hardened_oil_splitting");
        // tristearin, hardened oil's representative substance (09): stearic acid esterified with glycerol
        // (21 CFR 172.811), C3H8O3 + 3 C18H36O2 → C57H110O6 + 3 H2O; it joins the hardened oil tag (ModTags below)
        // the esterification runs hot, as 137's rosin glycerol ester does at 250 °C, so hardened oil stays a T3 material
        r(REACTING).in("chemicals/stearic_acid", 3).fin("glycerol", B).out("tristearin", 1).temp("high")
            .add("tristearin");
        // 324: lauryl alcohol by hydrogenating lauric acid (nickel, game simplification)
        r(REACTING).in("chemicals/lauric_acid", 1).fin("hydrogen", 2 * B).fout("lauryl_alcohol", B).mode("hydrogenation")
            .pressure("high").temp("heated").cat("catalysts/nickel", 64).add("lauryl_alcohol");
    }
}
