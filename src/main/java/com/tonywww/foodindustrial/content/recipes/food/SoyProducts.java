package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FORMING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FUMIGATING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SOLID_FERMENTING;

/**
 * Bean products (foods/19 §5; food category fruits_vegetables, the prefix of {@link Produce}). The soy milks, soy whey, stinky
 * brine, salted pehtze and soy protein are shared intermediates ({@link Intermediates}). The tofu presses are R20 molding in the
 * tofu mold (2026-12-15 user): the crafting table, the noodle press and the forming line.
 */
final class SoyProducts extends FoodSteps {
    private static final String COOKED_SOY_MILK = "cooked_soy_milk";
    private static final String TOFU = "foods/tofu";
    private static final String DRIED_TOFU = "foods/dried_tofu";

    private SoyProducts(RecipeGen.Output out) {
        super(out, Produce.PREFIX);
    }

    static void bootstrap() {
        RecipeGen.register(out -> new SoyProducts(out).generate());
    }

    private void generate() {
        tofu();
        driedTofu();
        yuba();
        fermented();
        douchi();
        natto();
        texturedSoyProtein();
        logMachineOnly();
    }

    private Step mold() {
        return step(FORMING, "molding");
    }

    /** foods/19 §5.1–5.5: set with nigari, gypsum or GDL; the presses in the tofu mold. */
    private void tofu() {
        // 5.1 brine tofu: set with magnesium chloride, the soy whey run off, pressed in the mold
        coagulate().fin(COOKED_SOY_MILK, B).in("chemicals/magnesium_chloride", 1).sout("brine_tofu|curd_flower", 4).fout("soy_whey", 750)
            .add("brine_tofu_curd_flower");
        mold().semi("brine_tofu|curd_flower", 4).tool(TOFU_MOLD).out("brine_tofu", 4).add("brine_tofu");
        // 5.4 douhua: set with gypsum or plaster, not pressed; 5.2 gypsum tofu is douhua pressed lightly
        coagulate().fin(COOKED_SOY_MILK, B).in(GYPSUM_COAGULANTS, 1).out("douhua", 4).fout("soy_whey", 500).add("douhua");
        mold().in("foods/douhua", 4).tool(TOFU_MOLD).out("gypsum_tofu", 4).add("gypsum_tofu");
        // 5.3 lactone tofu: blended with GDL (its ingredient step), bagged, set in the bag by heat
        r(MIXING).fin(COOKED_SOY_MILK, B).in("chemicals/glucono_delta_lactone", 1).fout("lactone_tofu_mix", B).mode("blending")
            .quality("food", "state:stabilizer", "taste").add("lactone_tofu_mix");
        r(PACKAGING).fin("lactone_tofu_mix", BOTTLE).in(PLASTIC_BAG, 1).sout("lactone_tofu|sealed_box", 1).add("lactone_tofu_sealed");
        bench.of(PACKAGING).in(NS + ":lactone_tofu_mix_bucket", 1).in(PLASTIC_BAG, 4).sout("lactone_tofu|sealed_box", 4)
            .add("lactone_tofu_sealed");
        coagulate().semi("lactone_tofu|sealed_box", 1).out("lactone_tofu", 1).add("lactone_tofu");
        // 5.5 frozen tofu
        freeze().in(TOFU, 4).out("frozen_tofu", 4).add("frozen_tofu");
    }

    /** foods/19 §5.6–5.9: tofu pressed hard and boiled, then braised, smoked or spiced. */
    private void driedTofu() {
        mold().in(TOFU, 4).tool(TOFU_MOLD).sout("dried_tofu|white_blank", 4).add("dried_tofu_white_blank");
        boil().semi("dried_tofu|white_blank", 4).fin(WATER, BOTTLE).out("dried_tofu", 4).add("dried_tofu");
        // 5.7 spiced dried tofu: braised in soy sauce and five-spice (the alkali dip merged in), dried, dressed
        braise().in(DRIED_TOFU, 4).fin(SOY_SAUCE, BOTTLE).in("foods/five_spice_powder", 1).fin(WATER, 500)
            .sout("spiced_dried_tofu|brined", 4).add("spiced_dried_tofu_brined");
        dry().semi("spiced_dried_tofu|brined", 4).sout("spiced_dried_tofu|oven_dried", 4).add("spiced_dried_tofu_dried");
        step(MIXING, "blending").semi("spiced_dried_tofu|oven_dried", 4).fin(COOKING_OIL, BOTTLE).in(SUGAR, 1).in(SALT, 1)
            .out("spiced_dried_tofu", 4).quality("taste:flavor_enhancer", "preservation", "color").add("spiced_dried_tofu");
        // 5.8 braised dried tofu, in the master stock
        braise().in(DRIED_TOFU, 4).fin("master_stock", B).out("braised_dried_tofu", 4).add("braised_dried_tofu");
        // 5.9 smoked tofu: hot-smoked one in one out, the vanilla smoker as well (machines/01 §5)
        r(FUMIGATING).temp("heated").in(DRIED_TOFU, 1).out("smoked_tofu", 1).vanilla("smoker").tier(0).add("smoked_tofu");
    }

    /** foods/19 §5.10–5.11: the wet film lifted off the hot soy milk, dried or fried. */
    private void yuba() {
        simmer().fin(COOKED_SOY_MILK, B).sout("yuba|wet_film", 4).add("yuba_wet_film");
        dry().semi("yuba|wet_film", 4).out("yuba", 4).add("yuba");
        fry().semi("yuba|wet_film", 4).fin(COOKING_OIL, BOTTLE).out("tofu_skin", 4).add("tofu_skin");
    }

    /** foods/19 §5.12–5.14: the salted pehtze jarred in cooking wine and aged; tofu steeped in stinky brine and fried. */
    private void fermented() {
        step(PACKAGING, null).in("materials/salted_pehtze", 4).fin("cooking_wine", BOTTLE).in(GLASS_JAR, 1)
            .sout("white_fermented_tofu|jarred", 1).add("white_fermented_tofu_jarred");
        age().semi("white_fermented_tofu|jarred", 1).out("white_fermented_tofu", 1).add("white_fermented_tofu");
        step(PACKAGING, null).in("materials/salted_pehtze", 4).fin("cooking_wine", BOTTLE).in("chemicals/red_yeast_rice", 1).in(GLASS_JAR, 1)
            .sout("red_fermented_tofu|jarred", 1).add("red_fermented_tofu_jarred");
        age().semi("red_fermented_tofu|jarred", 1).out("red_fermented_tofu", 1).add("red_fermented_tofu");
        marinate().in(TOFU, 4).fin("stinky_brine", 500).sout("stinky_tofu|stinky_blank", 4).add("stinky_tofu_blank");
        fry().semi("stinky_tofu|stinky_blank", 4).fin(COOKING_OIL, BOTTLE).out("stinky_tofu", 4).add("stinky_tofu");
    }

    /** foods/19 §5.15, brought forward for the canned fish of foods/18 §4.8. */
    private void douchi() {
        // the seed coats slip off while the beans steam (08 §C 黑豆种皮, 2026-12-17 user, review 2026-12 §3.6 row 14)
        steam().in("materials/black_soybean", 4).fin(WATER, BOTTLE).out("steamed_black_soybean", 4).out("black_soybean_hull", 1)
            .add("steamed_black_soybean");
        r(SOLID_FERMENTING).in("materials/steamed_black_soybean", 4).cat("cultures/aspergillus_oryzae", CULTURE_RUNS)
            .sout("douchi|black_bean_koji", 4).tier(0).add("douchi_koji");
        marinate().semi("douchi|black_bean_koji", 4).in(SALT, 1).sout("douchi|salted_mash", 4).add("douchi_salted_mash");
        age().semi("douchi|salted_mash", 4).sout("douchi|wet_douchi", 4).add("douchi_wet");
        dry().semi("douchi|wet_douchi", 4).sout("douchi|bulk", 1).add("douchi_bulk");
        pack("douchi", "douchi|bulk", 4, PAPER_BAG);
    }

    /**
     * foods/19 §5.16. Bacillus natto has no other source: steamed beans on rice straw ferment without it, slower, and raise it at
     * source purity 20% (H13, 2026-12-15 user, as I50's lactococcus). With the straw the step takes two inputs, so only the
     * koji room (T1) runs it.
     */
    private void natto() {
        r(SOLID_FERMENTING).in("materials/steamed_soybean", 4).cat("cultures/bacillus_natto", CULTURE_RUNS).out("natto", 4).add("natto");
        r(SOLID_FERMENTING).in("materials/steamed_soybean", 4).in("materials/straw", 1).out("natto", 4).out("bacillus_natto", 1).src(20)
            .time(48000).add("natto_wild");
    }

    /** foods/19 §5.17: soy protein conditioned, extruded hot on the forming line's extrusion section (T2), dried, bagged. */
    private void texturedSoyProtein() {
        step(MIXING, "blending").in("materials/soy_protein", 4).fin(WATER, BOTTLE).sout("textured_soy_protein|conditioned", 4)
            .quality("taste:flavor_enhancer", "color").add("textured_soy_protein_conditioned");
        r(FORMING).mode("molding").temp("high").tier(2).semi("textured_soy_protein|conditioned", 4).sout("textured_soy_protein|extruded", 4)
            .add("textured_soy_protein_extruded");
        dry().semi("textured_soy_protein|extruded", 4).sout("textured_soy_protein|bulk", 1).add("textured_soy_protein_bulk");
        pack("textured_soy_protein", "textured_soy_protein|bulk", 4, PAPER_BAG);
    }
}
