package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BAKING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.COOKING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CUTTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FORMING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PRESSING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.REACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SEPARATING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SOLID_FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.STERILIZING;

/**
 * The food intermediates the products share (foods/08 §4 共用食品中间体): those of the fats, sweeteners and condiments
 * (foods/09 §2, foods/10 §1), of the grain products (foods/13 §1.1, §2) and of the bakery with the dairy and egg
 * intermediates it takes first (foods/14 §2, foods/15 §2, foods/16 §2).
 */
public final class Intermediates extends FoodSteps {
    private Intermediates(RecipeGen.Output out) {
        super(out, "food/intermediate");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Intermediates(out).generate());
    }

    private void generate() {
        oilSugarCondimentIntermediates();
        grainIntermediates();
        bakeryIntermediates();
        logMachineOnly();
    }

    /** foods/09 §2, foods/10 §1 and the ginger juice of foods/15 §2 (first used by cooking wine). */
    private void oilSugarCondimentIntermediates() {
        r(PRESSING).in("materials/sugar_cane", 4).fout("cane_juice", B).add("cane_juice");
        // citric acid as a catalyst (the pots, M03 and M15 have a catalyst slot from I47.5); its runs are a game setting
        r(BOILING).in("chemicals/sucrose", 2).fin("water", B).cat("chemicals/citric_acid", ENZYME_RUNS).fout("invert_syrup", B)
            .temp("heated").manual(STIRS).tier(0).add("invert_syrup");
        r(REACTING).in("chemicals/sucrose", 2).fin("water", B).cat("enzymes/invertase", ENZYME_RUNS).fout("invert_syrup", B)
            .mode("enzymolysis").temp("heated").tier(2).add("invert_syrup_by_invertase");
        r(BAKING).in("materials/sesame", 4).out("roasted_sesame", 4).mode("pan_roasting").temp("heated").manual(STIRS).tier(0)
            .add("roasted_sesame");
        r(EXTRACTING).in("materials/soybean", 4).fin("water", B).out("soaked_soybean", 4).tier(0).add("soaked_soybean");
        r(COOKING).in("materials/soaked_soybean", 4).out("steamed_soybean", 4).mode("steaming").temp("heated").manual(STIRS).tier(0)
            .add("steamed_soybean");
        r(GRINDING).in("materials/wheat", 1).out("wheat_flour", 1).out("wheat_bran", 1).chance(0.25)
            .manual(GRIND).tier(0).add("wheat_flour");
        r(SOLID_FERMENTING).in("materials/steamed_soybean", 3).in("materials/wheat_bran", 2).cat("cultures/aspergillus_oryzae", CULTURE_RUNS)
            .out("soy_koji", 4).add("soy_koji");
        r(COOKING).in("materials/sorghum", 4).fin("water", BOTTLE).out("steamed_sorghum", 4).mode("steaming").temp("heated").manual(STIRS)
            .tier(0).add("steamed_sorghum");
        // 2026-11-19 (user): barley 3 + wheat 1 pressed with water into bricks, inoculated from the air (the koji room offers no
        // atmosphere: the solid fermentations of this batch leave it out)
        r(SOLID_FERMENTING).in("materials/barley", 3).in("materials/wheat", 1).fin("water", BOTTLE).out("daqu", 4).add("daqu");
        r(PRESSING).in("materials/apple", 4).fout("raw_apple_juice", B).add("raw_apple_juice");
        r(COOKING).in("stock_meats", 2).fin("water", B).fout("meat_stock", B).mode("water_boiling").temp("heated").manual(STIRS).tier(0)
            .add("meat_stock");
        r(PRESSING).in("materials/ginger", 4).fout("ginger_juice", 500).add("ginger_juice");
    }

    /** foods/13 §1.1, §2: the shared intermediates of the grain products. */
    private void grainIntermediates() {
        // 糯米: the glutinous paddy hulled like paddy (additive.Antioxidants), bran as by-product
        r(GRINDING).in("materials/glutinous_paddy", 4).out("glutinous_rice", 3).out("rice_bran", 1).add("glutinous_rice");
        r(GRINDING).in("materials/glutinous_rice", 1).out("glutinous_rice_flour", 1).manual(GRIND).tier(0).add("glutinous_rice_flour");
        r(GRINDING).in("materials/rice", 4).fin(WATER, B).fout("rice_slurry", B).mode("wet_grinding").add("rice_slurry");
        steam().in("materials/glutinous_rice", 4).fin(WATER, BOTTLE).out("steamed_glutinous_rice", 4).add("steamed_glutinous_rice");
        step(CUTTING, "chopping").in("materials/raw_pork", 1).tool(KNIFE).out("minced_pork", 1).add("minced_pork");
        step(MIXING, "blending").in("materials/minced_pork", 2).in("materials/leafy_greens", 2).fin("light_soy_sauce", BOTTLE).in(SALT, 1)
            .out("meat_filling", 4).quality("taste:flavor_enhancer", "state:thickener").add("meat_filling");
        step(FORMING, "sheeting").in(FLOUR, 4).fin(WATER, BOTTLE).out("dumpling_wrapper", 8).add("dumpling_wrapper");
        step(FORMING, "sheeting").in(FLOUR, 4).in("materials/egg_white", 2).out("wonton_wrapper", 8).add("wonton_wrapper");
        step(FORMING, "molding").in("materials/dumpling_wrapper", 2).in("materials/meat_filling", 1).tool(FILLING_MOLD)
            .out("raw_dumplings", 2).add("raw_dumplings");
        step(FORMING, "dough_mixing").in(FLOUR, 4).fin(WATER, BOTTLE).in(SALT, 1).out("wheat_dough", 4)
            .quality("state:thickener,flour_treatment").add("wheat_dough");
        step(FORMING, "dough_mixing").in(STARCH, 4).fin(WATER, BOTTLE).out("starch_dough", 4).quality("state").add("starch_dough");
        steam().fin("rice_slurry", B).out("steamed_rice_dough", 2).add("steamed_rice_dough");
        // 发面团: mixed with brewer's yeast, proofed
        step(FORMING, "dough_mixing").in(FLOUR, 4).fin(WATER, BOTTLE).yeast().sout("leavened_dough|dough", 4).quality()
            .add("leavened_dough_mixed");
        proof().semi("leavened_dough|dough", 4).out("leavened_dough", 4).add("leavened_dough");
        // 生汤圆: rice dough wrapped round the sesame filling
        step(FORMING, "dough_mixing").in("materials/glutinous_rice_flour", 4).fin(WATER, BOTTLE).sout("raw_tangyuan|rice_dough", 4)
            .quality().add("raw_tangyuan_dough");
        step(MIXING, "blending").in("materials/roasted_sesame", 2).in(SUGAR, 1).in(LARD, 1).sout("raw_tangyuan|sesame_filling", 4)
            .add("raw_tangyuan_filling");
        step(FORMING, "molding").semi("raw_tangyuan|rice_dough", 2).semi("raw_tangyuan|sesame_filling", 1).tool(FILLING_MOLD)
            .out("raw_tangyuan", 4).add("raw_tangyuan");
    }

    /** foods/14 §2, and the dairy and egg intermediates the bakery takes first (foods/15 §2, foods/16 §2). */
    private void bakeryIntermediates() {
        step(MIXING, "blending").in(FLOUR, 3).in("materials/wheat_bran", 1).out("whole_wheat_flour", 4).add("whole_wheat_flour");
        // pasteurized milk (foods/15 §2): first used by the cream (foods/08 §7 #4)
        r(STERILIZING).fin(MILK, B).fout("pasteurized_milk", B).mode("pasteurizing").temp("heated").manual(STIRS).tier(0)
            .add("pasteurized_milk");
        // cream: skimmed in the crock (T0) or spun off (T2); skim milk as by-product
        r(SEPARATING).fin("pasteurized_milk", B).fout("cream", 100).fout("skim_milk", 900).tier(0).add("cream");
        // red bean paste: boiled to a mash, fried with sugar and lard
        boil().in("materials/adzuki_bean", 4).fin(WATER, B).sout("red_bean_paste|bean_mash", 4).add("red_bean_paste_mash");
        r(BOILING).semi("red_bean_paste|bean_mash", 4).in(SUGAR, 1).in(LARD, 1).out("red_bean_paste", 4).temp("heated").manual(STIRS).tier(0)
            .add("red_bean_paste");
        step(FORMING, "dough_mixing").in(FLOUR, 4).fin("invert_syrup", 500).fin(OIL, BOTTLE).fin(KANSUI, BOTTLE).out("mooncake_dough", 4)
            .quality().add("mooncake_dough");
        step(FORMING, "dough_mixing").in(FLOUR, 4).in(BUTTER, 2).fin(WATER, BOTTLE).out("pie_crust", 4).add("pie_crust");
        // egg custard mix (foods/16 §2): first used by the egg tart
        r(MIXING).in(EGG, 2).in(SUGAR, 1).fin(MILK, BOTTLE).fout("egg_custard_mix", BOTTLE).mode("blending").quality("food", "state:thickener")
            .add("egg_custard_mix");
    }
}
