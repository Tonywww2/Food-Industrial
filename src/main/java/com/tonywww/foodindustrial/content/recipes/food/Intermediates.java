package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BAKING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.COOKING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CUTTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DRYING;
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
 * (foods/09 §2, foods/10 §1), of the grain products (foods/13 §1.1, §2), of the bakery with the dairy and egg
 * intermediates it takes first (foods/14 §2, foods/15 §2, foods/16 §2), the rest of batch 4's (foods/15 §2,
 * foods/16 §2), cocoa products (foods/20 §2) and the packaging and premixes of foods/21.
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
        dairyEggIntermediates();
        // foods/20 §2: the two solid outputs fit the solid-liquid separator (M12).
        r(GRINDING).in("materials/cocoa_nibs", 4).out("cocoa_mass", 4).add("cocoa_mass");
        r(PRESSING).in("materials/cocoa_mass", 4).out("cocoa_butter", 2).out("cocoa_powder", 2).add("cocoa_butter");
        beverageSupplies();
        logMachineOnly();
    }

    /** Machine-only steps. The T3 requirement is on the PET feed, the hot M39 supplies the forming step. */
    private void beverageSupplies() {
        r(FORMING).mode("molding").temp("high").tier(2).in("chemicals/pet", 1).cat("molds/blow_mold", MOLD)
            .out("pet_bottle", 4).add("pet_bottle");
        x(MIXING).mode("blending").in("riboflavin").in("pyridoxine_hydrochloride").in("cyanocobalamin")
            .in("nicotinamide").in("calcium_d_pantothenate").in("maltodextrin")
            .out("premix_vitamin_b", 8).add("premix_vitamin_b");
        x(MIXING).mode("blending").in("retinyl_acetate").in("cholecalciferol").in("thiamine_hydrochloride")
            .in("ascorbic_acid").in("calcium_lactate").in("ferrous_sulfate").in("zinc_sulfate").in("maltodextrin")
            .out("premix_vitamin_mineral", 8).add("premix_vitamin_mineral");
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

    /** foods/15 §2 and foods/16 §2: the rest of batch 4's dairy, frozen and egg intermediates. */
    private void dairyEggIntermediates() {
        // ice cream mix: milk, cream and sugar (the ingredient step: emulsifier, thickener), pasteurized; aging goes into the
        // churn freezing downstream
        r(MIXING).fin(MILK, 500).fin("cream", 500).in(SUGAR, 2).fout("ice_cream_mix_raw", B).mode("blending")
            .quality("food", "state:emulsifier,thickener").add("ice_cream_mix_raw");
        pasteurize().fin("ice_cream_mix_raw", B).fout("ice_cream_mix", B).add("ice_cream_mix");
        // Route 30 A (additives/08 §C): blanch the pods, then sweat and dry them together on H07.
        boil().in("materials/vanilla", 4).fin(WATER, B).sout("vanilla_pod|blanched", 4).add("vanilla_pod_blanched");
        dry().semi("vanilla_pod|blanched", 4).out("cured_vanilla_bean", 4).add("cured_vanilla_bean");
        // matcha: tea steamed, dried to tencha (cutting and destemming merged in), ground
        steam().in("materials/tea", 4).sout("matcha|steamed_leaves", 4).add("matcha_steamed_leaves");
        dry().semi("matcha|steamed_leaves", 4).sout("matcha|tencha", 4).add("matcha_tencha");
        r(GRINDING).semi("matcha|tencha", 4).out("matcha", 4).manual(GRIND).tier(0).add("matcha");
        // black tea (additives/08 §C, 2026-12-08 user): withered, rolled and oxidized in the open crock (the front part of
        // route 329 A; the theaflavins take water as well, so the two stay apart), then dried with heat (drying room T1,
        // dryer T2; not the drying rack); four fresh leaves give one black tea, the weight going with the moisture in the drying
        ferment().in("materials/tea", 4).sout("black_tea|fermented_leaves", 4).air().time(2400).add("black_tea_fermented_leaves");
        r(DRYING).semi("black_tea|fermented_leaves", 4).out("black_tea", 1).temp("heated").add("black_tea");
        // berry juice: pressed like the apple juice (crushing merged in)
        r(PRESSING).in("materials/berries", 4).fout("raw_berry_juice", B).add("raw_berry_juice");
        // ice shavings: ice shaved (R01)
        r(GRINDING).in("materials/ice", 1).out("ice_shavings", 2).manual(GRIND).tier(0).add("ice_shavings");
        // boiled egg (the ramen egg is boiled on its own, with ice)
        boil().in(EGG, 4).fin(WATER, B).out("boiled_egg", 4).add("boiled_egg");
        // raw salted egg: duck or hen eggs in brine (not sealed: 2026-12-08 user, so the vat and the cellar run it too)
        marinate().in(POULTRY_EGGS, 8).in(SALT, 2).fin(WATER, B).out("raw_salted_egg", 8).add("raw_salted_egg");
        // salted egg yolk: separated like the fresh yolk (manual egg separating), the salted white not kept
        r(SEPARATING).in("materials/raw_salted_egg", 1).out("salted_egg_yolk", 1).method("filtration").manual(4).tier(0).add("salted_egg_yolk");
    }
}
