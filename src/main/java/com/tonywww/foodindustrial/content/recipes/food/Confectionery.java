package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.food.SemiFinished;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ABSORBING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CONFECTIONERY;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CUTTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FORMING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;

/**
 * Cocoa products, chocolate and confectionery (foods/20). Liqueur chocolate came with the liqueurs of batch 7 (I53, 2026-12-15
 * user: its filling takes the group {@code foods/liqueur}). The candy masses of hard candy are shared semi-finished stages: the plain one for throat lozenges and tanghulu, the
 * flavoured one for lollipops (2026-12-15 user); so is the bulk of chocolate chips for the coated beans.
 */
final class Confectionery extends FoodSteps {
    private static final String CANDY_MASS = "hard_candy|candy_mass";
    private static final String FLAVORED_MASS = "hard_candy|flavored_mass";

    private Confectionery(RecipeGen.Output out) {
        super(out, "food/cocoa_confectionery");
    }

    static void bootstrap() {
        SemiFinished.stage("chocolate_paste", "巧克力浆", "Chocolate Paste");
        SemiFinished.stage("tempered", "调温浆", "Tempered Chocolate");
        RecipeGen.register(out -> new Confectionery(out).generate());
    }

    private void generate() {
        chocolate("dark_chocolate", step(MIXING, "blending").in("materials/cocoa_mass", 2).in("materials/cocoa_butter", 1));
        chocolate("milk_chocolate", step(MIXING, "blending").in("materials/cocoa_mass", 1).in("materials/cocoa_butter", 1)
            .in("foods/milk_powder", 1));
        chocolate("white_chocolate", step(MIXING, "blending").in("materials/cocoa_butter", 2).in("foods/milk_powder", 1));
        chocolateProducts();
        liqueurChocolate();
        hardCandies();
        gums();
        aeratedCandies();
        boiledSlabs();
        chewingGums();
        stickCandies();
        brittles();
        logMachineOnly();
    }

    /** foods/20 §3.1–3.3: separate stages preserve the kind of chocolate through grinding, tempering and casting. */
    private void chocolate(String product, Step mix) {
        mix.in(SUGAR, 1).in("chemicals/lecithin", 1).sout(product + "|mix", 4)
            .quality("state:emulsifier", "taste:sweet_flavoring", "color").add(product + "_mix");
        r(GRINDING).semi(product + "|mix", 4).sout(product + "|chocolate_paste", 4).add(product + "_paste");
        r(CONFECTIONERY).mode("tempering").temp("heated", "cooling")
            .semi(product + "|chocolate_paste", 4).sout(product + "|tempered", 4).add(product + "_tempering");
        step(CONFECTIONERY, "depositing").semi(product + "|tempered", 1).tool(CHOCOLATE_MOLD).out(product, 1).add(product);
    }

    /** foods/20 §3.4–3.5: chips dropped from finished chocolate (already tempered); the coated beans carry no quality (no ingredient step). */
    private void chocolateProducts() {
        step(CONFECTIONERY, "depositing").in("foods/chocolate", 4).tool(CHOCOLATE_MOLD).sout("chocolate_chips|bulk", 4).add("chocolate_chips_bulk");
        pack("chocolate_chips", "chocolate_chips|bulk", 4, PLASTIC_BAG);
        step(CONFECTIONERY, "panning").semi("chocolate_chips|bulk", 4).in(SUGAR, 1).in("chemicals/gum_arabic", 1).tool(PANNING_DRUM)
            .sout("coated_chocolate_beans|bulk", 4).add("coated_chocolate_beans_bulk");
        pack("coated_chocolate_beans", "coated_chocolate_beans|bulk", 4, PLASTIC_BAG);
    }

    /**
     * foods/20 §3.6 (I53): finished chocolate re-melted and tempered, cast into shells, filled with a liqueur (mint or herbal,
     * {@code foods/liqueur}) in the filling mold, sealed with a last cast of the tempered chocolate. The quality comes with the
     * chocolate (no ingredient step).
     */
    private void liqueurChocolate() {
        r(CONFECTIONERY).mode("tempering").temp("heated", "cooling").in("foods/chocolate", 4).sout("liqueur_chocolate|tempered", 4)
            .add("liqueur_chocolate_tempering");
        step(CONFECTIONERY, "depositing").semi("liqueur_chocolate|tempered", 4).tool(CHOCOLATE_MOLD).sout("liqueur_chocolate|hollow_shell", 4)
            .add("liqueur_chocolate_shell");
        step(FORMING, "molding").semi("liqueur_chocolate|hollow_shell", 4).fin("foods/liqueur", BOTTLE).tool(FILLING_MOLD)
            .sout("liqueur_chocolate|filled", 4).add("liqueur_chocolate_filled");
        step(CONFECTIONERY, "depositing").semi("liqueur_chocolate|filled", 4).semi("liqueur_chocolate|tempered", 1).tool(CHOCOLATE_MOLD)
            .out("liqueur_chocolate", 4).add("liqueur_chocolate");
    }

    /** foods/20 §4.1–4.3: hard candy boiled to the hard crack (149 ℃); mint candy pressed, not boiled. */
    private void hardCandies() {
        simmer().in(SUGAR, 4).fin(CORN_SYRUP, BOTTLE).fin(WATER, BOTTLE).sout(CANDY_MASS, 4).add("hard_candy_mass");
        step(MIXING, "blending").semi(CANDY_MASS, 4).in("chemicals/citric_acid", 1).sout(FLAVORED_MASS, 4).quality("taste", "color:colorant")
            .add("hard_candy_flavored_mass");
        step(CONFECTIONERY, "depositing").semi(FLAVORED_MASS, 4).tool(HARD_CANDY_MOLD).sout("hard_candy|bulk", 4).add("hard_candy_bulk");
        pack("hard_candy", "hard_candy|bulk", 4, PAPER_BAG);
        step(MIXING, "blending").in("foods/icing_sugar", 4).in("chemicals/gum_arabic", 1).in("chemicals/menthol", 1)
            .sout("mint_candy|tablet_mix", 4).quality("taste:menthol", "state").add("mint_candy_tablet_mix");
        step(FORMING, "molding").semi("mint_candy|tablet_mix", 4).tool(TABLET_DIE).sout("mint_candy|bulk", 4).add("mint_candy_bulk");
        pack("mint_candy", "mint_candy|bulk", 4, PAPER_BAG);
        step(MIXING, "blending").semi(CANDY_MASS, 4).in("chemicals/menthol", 1).sout("throat_lozenge|lozenge_mix", 4).quality("taste:menthol")
            .add("throat_lozenge_mix");
        step(CONFECTIONERY, "depositing").semi("throat_lozenge|lozenge_mix", 4).tool(HARD_CANDY_MOLD).sout("throat_lozenge|bulk", 4)
            .add("throat_lozenge_bulk");
        pack("throat_lozenge", "throat_lozenge|bulk", 4, PAPER_BAG);
    }

    /** foods/20 §4.4–4.5: gel boiled down, cast in starch, dried, oiled or sugared. */
    private void gums() {
        step(MIXING, "blending").in("chemicals/gelatin", 1).in(SUGAR, 2).fin(CORN_SYRUP, BOTTLE).in("chemicals/citric_acid", 1)
            .sout("gummy_candy|gelatin_stock", 4).quality("state:thickener", "taste", "color", "preservation").add("gummy_candy_gel");
        castGum("gummy_candy");
        step(CONFECTIONERY, "panning").semi("gummy_candy|bulk", 4).fin(COOKING_OIL, BOTTLE).sout("gummy_candy|oiled", 4).add("gummy_candy_oiled");
        pack("gummy_candy", "gummy_candy|oiled", 4, PAPER_BAG);
        step(MIXING, "blending").fin("raw_berry_juice", BOTTLE).in(SUGAR, 2).in("chemicals/pectin", 1).sout("pectin_jelly_candy|gelatin_stock", 4)
            .quality("state:pectin", "taste", "color").add("pectin_jelly_candy_gel");
        castGum("pectin_jelly_candy");
        step(CONFECTIONERY, "panning").semi("pectin_jelly_candy|bulk", 4).in(SUGAR, 1).sout("pectin_jelly_candy|sugar_rolled", 4)
            .add("pectin_jelly_candy_sugar_rolled");
        pack("pectin_jelly_candy", "pectin_jelly_candy|sugar_rolled", 4, PAPER_BAG);
    }

    private void castGum(String product) {
        simmer().semi(product + "|gelatin_stock", 4).sout(product + "|thick_gel", 4).add(product + "_thick_gel");
        step(CONFECTIONERY, "depositing").semi(product + "|thick_gel", 4).tool(STARCH_MOGUL).sout(product + "|wet_candy", 4)
            .add(product + "_wet_candy");
        dry().semi(product + "|wet_candy", 4).sout(product + "|bulk", 4).add(product + "_bulk");
    }

    /**
     * foods/20 §4.6–4.7: syrup whipped with gelatin or egg white. Nougat has two R19 steps; its quality goes on the last one,
     * where the nuts and milk powder go in (one ingredient step per product).
     */
    private void aeratedCandies() {
        simmer().in(SUGAR, 4).fin("invert_syrup", BOTTLE).fin(WATER, BOTTLE).sout("marshmallow|syrup", 4).add("marshmallow_syrup");
        step(MIXING, "whipping").semi("marshmallow|syrup", 4).in("chemicals/gelatin", 1).sout("marshmallow|sugar_paste", 4)
            .quality("state", "taste", "color").add("marshmallow_sugar_paste");
        step(CONFECTIONERY, "depositing").semi("marshmallow|sugar_paste", 4).tool(STARCH_MOGUL).sout("marshmallow|wet_cube", 4)
            .add("marshmallow_wet_cube");
        dry().semi("marshmallow|wet_cube", 4).sout("marshmallow|bulk", 4).add("marshmallow_bulk");
        pack("marshmallow", "marshmallow|bulk", 4, PAPER_BAG);
        simmer().in(SUGAR, 4).fin("maltose_syrup", BOTTLE).sout("nougat|syrup", 4).add("nougat_syrup");
        step(MIXING, "whipping").semi("nougat|syrup", 4).in("materials/egg_white", 1).sout("nougat|sugar_paste", 4).add("nougat_sugar_paste");
        step(MIXING, "blending").semi("nougat|sugar_paste", 4).in("materials/roasted_peanut", 1).in("foods/milk_powder", 1)
            .sout("nougat|candy_blank", 4).quality("taste", "state", "color").add("nougat_candy_blank");
        cut("nougat", "candy_blank");
    }

    /** foods/20 §4.8–4.10: boiled to a mass, poured in a slab (no mold) and cut, or whipped and cut. */
    private void boiledSlabs() {
        simmer().in(SUGAR, 4).in(BUTTER, 1).fin(CORN_SYRUP, BOTTLE).in(SALT, 1).sout("toffee|candy_mass", 4).add("toffee_mass");
        slab("toffee");
        simmer().in(SUGAR, 4).fin(CORN_SYRUP, BOTTLE).in(BUTTER, 1).fin("cream", BOTTLE).sout("caramel_candy|candy_mass", 4)
            .add("caramel_candy_mass");
        slab("caramel_candy");
        simmer().in(SUGAR, 4).fin(CORN_SYRUP, BOTTLE).in("foods/milk_powder", 1).sout("milk_candy|candy_mass", 4).add("milk_candy_mass");
        step(MIXING, "whipping").semi("milk_candy|candy_mass", 4).in(BUTTER, 1).sout("milk_candy|sugar_paste", 4).quality("taste", "state")
            .add("milk_candy_sugar_paste");
        cut("milk_candy", "sugar_paste");
    }

    private void slab(String product) {
        step(CONFECTIONERY, "depositing").semi(product + "|candy_mass", 4).sout(product + "|candy_slab", 4).add(product + "_slab");
        cut(product, "candy_slab");
    }

    /** R26 cut into pieces with the knife, then bagged. */
    private void cut(String product, String stage) {
        step(CUTTING, "slicing").semi(product + "|" + stage, 4).tool(KNIFE).sout(product + "|bulk", 4).add(product + "_bulk");
        pack(product, product + "|bulk", 4, PAPER_BAG);
    }

    /** foods/20 §4.11–4.12: gum base blended with sweetener and glycerol (one item is 250 mB, 2026-12-15 user), sheeted, bagged. */
    private void chewingGums() {
        gum("chewing_gum", step(MIXING, "blending").in("chemicals/gum_base", 1).in(SUGAR, 2).fin(CORN_SYRUP, BOTTLE));
        gum("sugar_free_gum", step(MIXING, "blending").in("chemicals/gum_base", 1).in("chemicals/sorbitol", 2).fin(WATER, BOTTLE));
    }

    private void gum(String product, Step mix) {
        mix.fin("glycerol", BOTTLE).sout(product + "|gum_mix", 4).quality("taste", "state").add(product + "_gum_mix");
        step(FORMING, "sheeting").semi(product + "|gum_mix", 4).sout(product + "|gum_strips", 4).add(product + "_gum_strips");
        pack(product, product + "|gum_strips", 4, PAPER_BAG);
    }

    /**
     * foods/20 §4.13–4.15: lollipops cast from the flavoured hard-candy mass; tanghulu dipped in the plain one (2026-12-15 user,
     * not a sugar syrup of its own, which would be the T0 caramel colour's recipe), hawthorn or apple; dragon beard candy pulled
     * from maltose syrup.
     */
    private void stickCandies() {
        step(CONFECTIONERY, "depositing").semi(FLAVORED_MASS, 4).in(STICK, 4).tool(LOLLIPOP_MOLD).out("lollipop", 4).add("lollipop");
        step(CONFECTIONERY, "panning").in("materials/hawthorn", 4).in(STICK, 4).semi(CANDY_MASS, 1).out("tanghulu", 4).add("tanghulu");
        step(CONFECTIONERY, "panning").in("materials/apple", 4).in(STICK, 4).semi(CANDY_MASS, 1).out("tanghulu", 4).add("tanghulu_apple");
        simmer().fin("maltose_syrup", B).sout("dragon_beard_candy|sugar_lump", 4).add("dragon_beard_candy_lump");
        step(FORMING, "molding").semi("dragon_beard_candy|sugar_lump", 4).in(FLOUR, 1).tool(STRETCHING_MOLD)
            .sout("dragon_beard_candy|sugar_threads", 4).add("dragon_beard_candy_threads");
        step(FORMING, "molding").semi("dragon_beard_candy|sugar_threads", 4).in("materials/nuts", 1).tool(FILLING_MOLD)
            .sout("dragon_beard_candy|bulk", 4).add("dragon_beard_candy_bulk");
        pack("dragon_beard_candy", "dragon_beard_candy|bulk", 4, PAPER_BAG);
    }

    /**
     * foods/20 §4.16–4.18. Popping candy is carbonated at 600 psi in the absorption tower with the T3 high-pressure unit
     * (2026-12-15 user), cooled and broken up.
     */
    private void brittles() {
        simmer().fin("maltose_syrup", B).in("materials/roasted_sesame", 2).sout("sesame_brittle|candy_blank", 4).add("sesame_brittle_blank");
        cut("sesame_brittle", "candy_blank");
        simmer().in(SUGAR, 4).fin(CORN_SYRUP, BOTTLE).in("materials/roasted_peanut", 2).sout("peanut_brittle|candy_mass", 4)
            .add("peanut_brittle_mass");
        step(MIXING, "blending").semi("peanut_brittle|candy_mass", 4).in(SODA, 1).sout("peanut_brittle|candy_blank", 4)
            .quality("taste", "state:leavening").add("peanut_brittle_blank");
        cut("peanut_brittle", "candy_blank");
        simmer().in(SUGAR, 4).fin(CORN_SYRUP, BOTTLE).sout("popping_candy|candy_mass", 4).add("popping_candy_mass");
        r(ABSORBING).mode("carbonation").pressure("high").semi("popping_candy|candy_mass", 4).fin("carbon_dioxide", B)
            .sout("popping_candy|carbonated", 4).add("popping_candy_carbonated");
        chill().semi("popping_candy|carbonated", 4).sout("popping_candy|cooled", 4).add("popping_candy_cooled");
        r(GRINDING).semi("popping_candy|cooled", 4).sout("popping_candy|bulk", 4).manual(GRIND).tier(0).add("popping_candy_bulk");
        pack("popping_candy", "popping_candy|bulk", 4, PAPER_BAG);
    }
}
