package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.core.recipe.gen.Workbench;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CHILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;

/**
 * Fats and oils (GB 2760 E 02 脂肪、油和乳化脂肪制品; foods.json {@code fats_oils}): foods/09 §3 – lard, tallow, the cooking
 * oils, margarine, shortening and non-dairy creamer.
 */
public final class FatsAndOils extends FoodSteps {
    /** Shortening's keeping also takes oxystearin, an antioxidant of fats in GB 2760 A.1 (I54, pending review). */
    private static final String OXYSTEARIN = "preservation+oxystearin";

    private FatsAndOils(RecipeGen.Output out) {
        super(out, "food/fats_oils");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new FatsAndOils(out).generate());
    }

    private void generate() {
        workbench(bench);
        fats();
    }

    /** foods/09 §3; lard and tallow replace the animal fat of chemical.Organics (§5). */
    private void fats() {
        // lard and tallow (§3.1, §3.2): rendered in the pot, cracklings strained off
        r(BOILING).in("materials/raw_pork", 4).out("lard", 1).temp("heated").manual(STIRS).tier(0).add("lard");
        r(BOILING).in("materials/raw_beef", 4).out("tallow", 1).temp("heated").manual(STIRS).tier(0).add("tallow");
        // lard melted in the pot, a liquid cooking oil from T0 in foods/cooking_oil (2026-12-16 user; one lard 250 mB as a jar;
        // pending review): lard as a general cooking oil and for deep-frying (Wikipedia: Lard)
        r(BOILING).in(LARD, 4).fout("lard_melted", B).temp("heated").manual(STIRS).tier(0).add("lard_melted");
        // edible oil and peanut oil: the existing refined soybean oil and crude peanut oil bottled (§3.3, §3.4)
        bottle("edible_oil", "refined_soybean_oil");
        bottle("peanut_oil", "crude_peanut_oil");
        // sesame oil by water substitution (§3.5): ground to the bulk sesame paste, hot water floats the oil
        r(GRINDING).in("materials/roasted_sesame", 4).fout("sesame_paste", B).add("sesame_paste");
        r(EXTRACTING).fin("sesame_paste", B).fin("water", BOTTLE).fout("sesame_oil", 400).temp("heated").add("sesame_oil");
        bottle("sesame_oil", "sesame_oil");
        // margarine (§3.6): emulsion whipped, quick-chilled and kneaded, jarred
        r(MIXING).fin("refined_soybean_oil", 500).in("chemicals/hardened_oil", 1).fin("water", BOTTLE).in(SALT, 1)
            .in("food_emulsifiers", 1).fout("margarine_emulsion", B).mode("whipping")
            .quality("food", "color", "taste:" + DAIRY, "preservation").add("margarine_emulsion");
        r(CHILLING).fin("margarine_emulsion", BOTTLE).sout("margarine|block", 1).mode("churn_freezing").temp("cooling")
            .add("margarine_block");
        jar("margarine", "margarine|block", GLASS_JAR);
        // shortening (§3.7): hydrogenated oil, or animal fat, blended into soybean oil
        r(MIXING).fin("refined_soybean_oil", 500).in("chemicals/hardened_oil", 2).fout("shortening_blend", B).mode("blending")
            .quality("food", "state", OXYSTEARIN).add("shortening_blend");
        r(MIXING).fin("refined_soybean_oil", 500).in("animal_fats", 2).fout("shortening_blend", B).mode("blending")
            .quality("food", "state", OXYSTEARIN).add("shortening_blend_from_animal_fat");
        r(CHILLING).fin("shortening_blend", BOTTLE).sout("shortening|block", 1).mode("churn_freezing").temp("cooling")
            .add("shortening_block");
        jar("shortening", "shortening|block", GLASS_JAR);
        // non-dairy creamer (§3.8): emulsified on the high-shear head, homogenized, spray dried (T3), bagged
        r(MIXING).in("chemicals/hardened_oil", 1).fin("glucose_syrup", 500).in("chemicals/sodium_caseinate", 1).fin("water", 500)
            .fout("non_dairy_creamer_emulsion", B).mode("blending").method("emulsifying").tier(2)
            .quality("food", "state", "taste:" + DAIRY).add("non_dairy_creamer_emulsion");
        r(MIXING).fin("non_dairy_creamer_emulsion", B).fout("non_dairy_creamer_homogenized", B).mode("high_pressure_homogenizing").tier(2)
            .add("non_dairy_creamer_homogenized");
        sprayDry().fin("non_dairy_creamer_homogenized", B).sout("non_dairy_creamer|powder", 4).add("non_dairy_creamer_powder");
        jar("non_dairy_creamer", "non_dairy_creamer|powder", PAPER_BAG);
    }

    // ---- the crafting table (T0 of R19, R20, R29) ----

    private static void workbench(Workbench w) {
        // R29 by hand: a bucket of the bulk fluid fills four bottles or jars; a solid stage one container
        String[][] liquids = {
            {"edible_oil", "refined_soybean_oil"}, {"peanut_oil", "crude_peanut_oil"}, {"sesame_oil", "sesame_oil"}};
        for (String[] liquid : liquids) {
            w.of(PACKAGING).in(NS + ":" + liquid[1] + "_bucket", 1).in(GLASS_BOTTLE, 4).out(liquid[0], 4).add(liquid[0] + "_packaging");
        }
        w.of(PACKAGING).semi("margarine|block", 1).in(GLASS_JAR, 1).out("margarine", 1).add("margarine_packaging");
        w.of(PACKAGING).semi("shortening|block", 1).in(GLASS_JAR, 1).out("shortening", 1).add("shortening_packaging");
        w.of(PACKAGING).semi("non_dairy_creamer|powder", 1).in(PAPER_BAG, 1).out("non_dairy_creamer", 1).add("non_dairy_creamer_packaging");
    }
}
