package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.BOILING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CHILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CONFECTIONERY;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CURING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CUTTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FORMING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;

/**
 * Bakery products (GB 2760 E 07 焙烤食品; foods.json {@code bakery}): foods/14 §3–6 – breads, cakes, Chinese pastries,
 * biscuits, pastries and pies.
 */
public final class Bakery extends FoodSteps {
    /** The cards' quality items (foods/04 §2): the classes each card names, so that no other step's input passes as an additive. */
    private static final String SWEET = "taste:sweet_flavoring";

    private Bakery(RecipeGen.Output out) {
        super(out, "food/bakery");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Bakery(out).generate());
    }

    private void generate() {
        breads();
        cakes();
        chinesePastries();
        biscuitsAndPastries();
        logMachineOnly();
    }

    /** foods/14 §3. */
    private void breads() {
        // 3.1 white bread
        step(FORMING, "dough_mixing").in(FLOUR, 4).fin(MILK, BOTTLE).in(SUGAR, 1).fin(COOKING_OIL, BOTTLE).yeast().sout("white_bread|dough", 4)
            .quality("state:emulsifier,flour_treatment,ascorbic_acid").add("white_bread_dough");
        proof().semi("white_bread|dough", 4).sout("white_bread|blank", 4).add("white_bread_blank");
        oven("white_bread|blank", "white_bread", 2);
        // 3.2 whole wheat bread
        step(FORMING, "dough_mixing").in("materials/whole_wheat_flour", 4).fin(MILK, BOTTLE).in(SUGAR, 1).yeast()
            .sout("whole_wheat_bread|dough", 4).quality("state:emulsifier").add("whole_wheat_bread_dough");
        proof().semi("whole_wheat_bread|dough", 4).sout("whole_wheat_bread|blank", 4).add("whole_wheat_bread_blank");
        oven("whole_wheat_bread|blank", "whole_wheat_bread", 2);
        // 3.3 toast loaf: baked in the loaf pan, sliced
        step(FORMING, "dough_mixing").in(FLOUR, 4).fin(MILK, BOTTLE).in(BUTTER, 1).in(SUGAR, 1).yeast().sout("toast_loaf|dough", 4)
            .quality("state:emulsifier,flour_treatment,ascorbic_acid").add("toast_loaf_dough");
        proof().semi("toast_loaf|dough", 4).sout("toast_loaf|blank", 4).add("toast_loaf_blank");
        bake().semi("toast_loaf|blank", 2).cat(LOAF_PAN, MOLD).sout("toast_loaf|loaf", 1).add("toast_loaf_loaf");
        step(CUTTING, "slicing").semi("toast_loaf|loaf", 1).tool(KNIFE).out("toast_loaf", 8).add("toast_loaf");
        // 3.4 baguette: the poolish first
        proof().in(FLOUR, 1).fin(WATER, BOTTLE).cat(YEAST, CULTURE_RUNS).sout("baguette|poolish", 1).add("baguette_poolish");
        step(FORMING, "dough_mixing").semi("baguette|poolish", 1).in(FLOUR, 3).fin(WATER, BOTTLE).in(SALT, 1).sout("baguette|dough", 4)
            .quality("state:flour_treatment,ascorbic_acid").add("baguette_dough");
        proof().semi("baguette|dough", 4).sout("baguette|blank", 4).add("baguette_blank");
        oven("baguette|blank", "baguette", 2);
        // 3.5 croissant: laminated with butter
        step(FORMING, "dough_mixing").in(FLOUR, 4).in(EGG, 1).in(SUGAR, 1).fin(WATER, BOTTLE).yeast().sout("croissant|dough", 4)
            .quality("state:emulsifier").add("croissant_dough");
        step(FORMING, "sheeting").semi("croissant|dough", 2).in(BUTTER, 2).sout("croissant|laminated", 4).add("croissant_laminated");
        proof().semi("croissant|laminated", 4).sout("croissant|blank", 4).add("croissant_blank");
        oven("croissant|blank", "croissant", 1);
        // 3.6 bagel: boiled before baking
        step(FORMING, "dough_mixing").in(FLOUR, 4).fin(WATER, BOTTLE).in(SALT, 1).in("enzymes/malt", 1).yeast().sout("bagel|dough", 4)
            .quality("preservation:preservative").add("bagel_dough");
        proof().semi("bagel|dough", 4).sout("bagel|blank", 4).add("bagel_blank");
        boil().semi("bagel|blank", 1).fin(WATER, BOTTLE).sout("bagel|boiled", 1).add("bagel_boiled");
        oven("bagel|boiled", "bagel", 1);
        // 3.7 pretzel: dipped in lye, salted
        step(FORMING, "dough_mixing").in(FLOUR, 4).fin(WATER, BOTTLE).in(BUTTER, 1).yeast().sout("pretzel|dough", 4).quality()
            .add("pretzel_dough");
        step(FORMING, "molding").semi("pretzel|dough", 1).tool(STRETCHING_MOLD).sout("pretzel|blank", 1).add("pretzel_blank");
        r(CURING).semi("pretzel|blank", 4).fin("soda_lye", BOTTLE).sout("pretzel|lye_dipped", 4).mode("marinating").tier(0)
            .add("pretzel_lye_dipped");
        bake().semi("pretzel|lye_dipped", 1).in(SALT, 1).out("pretzel", 1).add("pretzel");
        // 3.8 donut: fried, glazed
        step(FORMING, "dough_mixing").in(FLOUR, 4).fin(MILK, BOTTLE).in(SUGAR, 1).in(EGG, 1).yeast().sout("donut|dough", 4)
            .quality(LEAVENED).add("donut_dough");
        proof().semi("donut|dough", 4).sout("donut|blank", 4).add("donut_blank");
        fry().semi("donut|blank", 1).fin(COOKING_OIL, FRY_OIL).sout("donut|fried", 1).add("donut_fried");
        step(CONFECTIONERY, "panning").semi("donut|fried", 4).in(SUGAR, 1).out("donut", 4).add("donut");
    }

    /** foods/14 §4. */
    private void cakes() {
        // 4.1 sponge cake, 4.2 chiffon cake: baked in the cake mold
        step(MIXING, "whipping").in(EGG, 4).in(SUGAR, 2).in(FLOUR, 2).sout("sponge_cake|batter", 4)
            .quality("state:emulsifier,leavening,sodium_acid_pyrophosphate").add("sponge_cake_batter");
        bake().semi("sponge_cake|batter", 4).cat(CAKE_MOLD, MOLD).out("sponge_cake", 4).add("sponge_cake");
        step(MIXING, "whipping").in("materials/egg_yolk", 2).in("materials/egg_white", 2).in(SUGAR, 2).in(FLOUR, 2).fin(COOKING_OIL, BOTTLE)
            .fin(MILK, BOTTLE).in(SODA, 1).sout("chiffon_cake|batter", 4).quality(LEAVENED).add("chiffon_cake_batter");
        bake().semi("chiffon_cake|batter", 4).cat(CAKE_MOLD, MOLD).out("chiffon_cake", 4).add("chiffon_cake");
        // 4.3 cheesecake: on a biscuit base, chilled
        step(MIXING, "blending").in("foods/cream_cheese", 4).in(SUGAR, 1).in(EGG, 1)
            .sout("cheesecake|filling", 4).quality("state:thickener", SWEET).add("cheesecake_filling");
        bake().semi("cheesecake|filling", 4).in("foods/biscuits", 1).cat(CAKE_MOLD, MOLD).sout("cheesecake|baked", 4).add("cheesecake_baked");
        r(CHILLING).semi("cheesecake|baked", 4).out("cheesecake", 4).mode("chilling").temp("cooling").tier(0).add("cheesecake");
        // 4.4 mousse cake: gelatin sets it in the cake mold at any temperature (machines/05 §1.1)
        r(MIXING).fin("cream", B).in(SUGAR, 1).in("materials/berries", 2).in("chemicals/gelatin", 1).fout("mousse_cake_mix", B).mode("whipping")
            .quality("food", FRUITY).add("mousse_cake_mix");
        r(CHILLING).fin("mousse_cake_mix", B).in("foods/cake_base", 1).cat(CAKE_MOLD, MOLD).out("mousse_cake", 4).mode("chilling").tier(0)
            .add("mousse_cake");
        // 4.5 cream cake
        step(MIXING, "whipping").fin("whipping_cream", B).in(SUGAR, 1).sout("cream_cake|whipped_cream", 4).quality("color", "state:emulsifier")
            .add("cream_cake_whipped");
        step(CONFECTIONERY, "panning").in("foods/cake_base", 1).semi("cream_cake|whipped_cream", 1).out("cream_cake", 1).add("cream_cake");
    }

    /** foods/14 §5. */
    private void chinesePastries() {
        // 5.1 Cantonese mooncake
        step(FORMING, "molding").in("materials/mooncake_dough", 2).in("materials/red_bean_paste", 3).tool(MOONCAKE_MOLD)
            .sout("cantonese_mooncake|blank", 4).add("cantonese_mooncake_blank");
        bake().semi("cantonese_mooncake|blank", 1).in(EGG, 1).out("cantonese_mooncake", 4).add("cantonese_mooncake");
        // 5.2 five-nut mooncake
        step(MIXING, "blending").in("materials/nuts", 2).in("materials/roasted_sesame", 1).in("materials/glutinous_rice_flour", 1).in(SUGAR, 1)
            .sout("wuren_mooncake|nut_filling", 4).add("wuren_mooncake_filling");
        step(FORMING, "molding").in("materials/mooncake_dough", 2).semi("wuren_mooncake|nut_filling", 3).tool(MOONCAKE_MOLD)
            .sout("wuren_mooncake|blank", 4).add("wuren_mooncake_blank");
        bake().semi("wuren_mooncake|blank", 1).in(EGG, 1).out("wuren_mooncake", 4).add("wuren_mooncake");
        // 5.3 egg yolk pastry
        step(FORMING, "sheeting").in(FLOUR, 4).in(SHORTENING, 1).in(LARD, 1).fin(WATER, BOTTLE).sout("egg_yolk_pastry|pastry", 4)
            .add("egg_yolk_pastry_pastry");
        step(FORMING, "molding").semi("egg_yolk_pastry|pastry", 2).in("materials/red_bean_paste", 1).in("materials/salted_egg_yolk", 1)
            .tool(FILLING_MOLD).sout("egg_yolk_pastry|blank", 2).add("egg_yolk_pastry_blank");
        bake().semi("egg_yolk_pastry|blank", 1).in(EGG, 1).out("egg_yolk_pastry", 1).add("egg_yolk_pastry");
        // 5.4 taosu
        step(FORMING, "dough_mixing").in(FLOUR, 4).in(LARD, 2).in(SUGAR, 1).in(EGG, 1).in("materials/nuts", 1).in(SODA, 1)
            .sout("taosu|dough", 4).quality("state:leavening").add("taosu_dough");
        oven("taosu|dough", "taosu", 4);
        // 5.5 dorayaki
        step(MIXING, "blending").in(EGG, 2).in(SUGAR, 2).in(FLOUR, 2).in("materials/honey", 1).in(SODA, 1).sout("dorayaki|batter", 4)
            .quality(LEAVENED).add("dorayaki_batter");
        bake().semi("dorayaki|batter", 1).sout("dorayaki|pancake", 2).vanilla("campfire", "furnace", "smoker").tier(0).add("dorayaki_pancake");
        step(FORMING, "molding").semi("dorayaki|pancake", 2).in("materials/red_bean_paste", 1).tool(FILLING_MOLD).out("dorayaki", 1)
            .add("dorayaki");
    }

    /** foods/14 §6. */
    private void biscuitsAndPastries() {
        // 6.1 soda cracker: soda in at the proofing
        step(FORMING, "dough_mixing").in(FLOUR, 4).in(SHORTENING, 1).fin(WATER, BOTTLE).yeast().sout("soda_cracker|dough", 4).quality()
            .add("soda_cracker_dough");
        proof().semi("soda_cracker|dough", 4).in(SODA, 1).sout("soda_cracker|risen_dough", 4).add("soda_cracker_risen");
        step(FORMING, "sheeting").semi("soda_cracker|risen_dough", 1).sout("soda_cracker|blank", 1).add("soda_cracker_blank");
        oven("soda_cracker|blank", "soda_cracker", 4);
        // 6.2 butter cookie
        step(MIXING, "whipping").in(BUTTER, 2).in(SUGAR, 1).in(EGG, 1).in(FLOUR, 2).sout("butter_cookie|batter", 4).quality(SWEET)
            .add("butter_cookie_batter");
        oven("butter_cookie|batter", "butter_cookie", 4);
        // 6.3 wafer: a batter fluid, baked in the iron, filled
        r(MIXING).in(FLOUR, 2).fin(WATER, B).in(SODA, 1).fout("wafer_batter", B).mode("blending")
            .quality("food", "state:emulsifier", SWEET, "color").add("wafer_batter");
        bake().fin("wafer_batter", BOTTLE).cat(BAKING_IRON, MOLD).sout("wafer|wafer_sheet", 2).add("wafer_sheet");
        step(FORMING, "molding").semi("wafer|wafer_sheet", 2).in(SUGAR, 1).in(SHORTENING, 1).tool(FILLING_MOLD).out("wafer", 4).add("wafer");
        // 6.4 sandwich biscuit
        step(FORMING, "dough_mixing").in(FLOUR, 4).in(SUGAR, 1).in(SHORTENING, 1).in(SODA, 1).sout("sandwich_biscuit|dough", 4)
            .quality("color", FRUITY, "state:emulsifier").add("sandwich_biscuit_dough");
        step(FORMING, "sheeting").semi("sandwich_biscuit|dough", 1).sout("sandwich_biscuit|blank", 1).add("sandwich_biscuit_blank");
        bake().semi("sandwich_biscuit|blank", 1).sout("sandwich_biscuit|biscuit", 4).vanilla("campfire", "furnace", "smoker").tier(0)
            .add("sandwich_biscuit_biscuit");
        step(FORMING, "molding").semi("sandwich_biscuit|biscuit", 2).in(SUGAR, 1).in(SHORTENING, 1).tool(FILLING_MOLD)
            .out("sandwich_biscuit", 4).add("sandwich_biscuit");
        // 6.5 egg roll: baked and rolled in the iron
        step(MIXING, "blending").in(BUTTER, 1).in(SUGAR, 1).in(EGG, 2).in(FLOUR, 1).in("materials/roasted_sesame", 1).sout("egg_roll|batter", 4)
            .quality("color").add("egg_roll_batter");
        bake().semi("egg_roll|batter", 1).cat(BAKING_IRON, MOLD).out("egg_roll", 4).add("egg_roll");
        // 6.6 cream puff
        r(BOILING).fin(WATER, B).in(BUTTER, 1).in(FLOUR, 2).sout("cream_puff|choux_paste", 4).temp("heated").manual(STIRS).tier(0)
            .add("cream_puff_choux");
        step(MIXING, "whipping").semi("cream_puff|choux_paste", 4).in(EGG, 2).sout("cream_puff|batter", 4).quality("state:leavening")
            .add("cream_puff_batter");
        bake().semi("cream_puff|batter", 1).sout("cream_puff|shell", 2).vanilla("campfire", "furnace", "smoker").tier(0).add("cream_puff_shell");
        step(FORMING, "molding").semi("cream_puff|shell", 2).fin("cream", BOTTLE).in(SUGAR, 1).tool(FILLING_MOLD).out("cream_puff", 2)
            .add("cream_puff");
        // 6.7 egg tart: the Hong Kong shell, the custard from batch 4's shared mix
        step(FORMING, "sheeting").in(FLOUR, 4).in(BUTTER, 2).in(SUGAR, 1).in(EGG, 1).sout("egg_tart|tart_shell", 4).add("egg_tart_shell");
        bake().semi("egg_tart|tart_shell", 1).fin("egg_custard_mix", BOTTLE).cat(TART_PAN, MOLD).out("egg_tart", 2).add("egg_tart");
        // 6.8 apple pie, 6.9 berry pie
        pie("apple_pie", "materials/apple");
        pie("berry_pie", "materials/berries");
        // 6.10 muffin
        step(MIXING, "blending").in(FLOUR, 2).in(SUGAR, 1).in(EGG, 1).fin(MILK, BOTTLE).fin(COOKING_OIL, BOTTLE).in(SODA, 1).sout("muffin|batter", 4)
            .quality(LEAVENED).add("muffin_batter");
        bake().semi("muffin|batter", 4).cat(CAKE_MOLD, MOLD).out("muffin", 4).add("muffin");
        // 6.11 scone
        step(FORMING, "dough_mixing").in(FLOUR, 4).in(BUTTER, 1).fin("buttermilk", BOTTLE).in(SODA, 1).sout("scone|dough", 4)
            .quality(LEAVENED).add("scone_dough");
        oven("scone|dough", "scone", 2);
        // 6.12 waffle
        step(MIXING, "blending").in(FLOUR, 2).in(EGG, 1).fin("buttermilk", BOTTLE).in(BUTTER, 1).in(SODA, 1).sout("waffle|batter", 4)
            .quality(LEAVENED).add("waffle_batter");
        bake().semi("waffle|batter", 1).cat(BAKING_IRON, MOLD).out("waffle", 1).add("waffle");
        // 6.13 gingerbread
        step(FORMING, "dough_mixing").in(FLOUR, 4).in(BUTTER, 1).in("materials/honey", 1).in("materials/ginger", 1).in(SODA, 1)
            .sout("gingerbread|dough", 4).quality("state:leavening").add("gingerbread_dough");
        step(FORMING, "sheeting").semi("gingerbread|dough", 1).sout("gingerbread|blank", 2).add("gingerbread_blank");
        oven("gingerbread|blank", "gingerbread", 4);
    }

    /** foods/14 §6.8, §6.9: the filling mixed raw, wrapped in the crust, baked in the tart pan. */
    private void pie(String product, String fruit) {
        step(MIXING, "blending").in(fruit, 4).in(SUGAR, 1).in(FLOUR, 1).sout(product + "|filling", 4).quality("state:thickener")
            .add(product + "_filling");
        step(FORMING, "molding").in("materials/pie_crust", 2).semi(product + "|filling", 2).tool(FILLING_MOLD).sout(product + "|blank", 1)
            .add(product + "_blank");
        bake().semi(product + "|blank", 1).cat(TART_PAN, MOLD).out(product, 4).add(product);
    }
}
