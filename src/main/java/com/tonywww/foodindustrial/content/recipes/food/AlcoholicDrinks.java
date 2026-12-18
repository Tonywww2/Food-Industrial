package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.ContentRecipe;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.ABSORBING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DISTILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SEPARATING;

/**
 * Alcoholic drinks (foods/22 §2; huangjiu came with the condiments, foods/22 §2.2). The wort, malt wash, baijiu mash and sweet
 * rice mash are shared intermediates ({@link Intermediates}). Spirits are distilled once on the pot still or rectified on the
 * column (R10 modes), aged in the oak barrel (a catalyst used {@link #MOLD} times, foods/22 §5 #7) and let down; alcoholic
 * fermentations run sealed, as the existing ones. Wine pours the existing wine fluid (foods/08 §5); every other drink has its own
 * bulk fluid (2026-12-15 user). Every drink has an ingredient step (R19) before bottling for its card's quality (2026-12-15 user:
 * beer, wine, red yeast rice wine and plum wine had none on their cards).
 */
final class AlcoholicDrinks extends FoodSteps {
    private static final String YEAST_CULTURE = "cultures/yeast";

    private AlcoholicDrinks(RecipeGen.Output out) {
        super(out, "food/alcoholic");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new AlcoholicDrinks(out).generate());
    }

    private void generate() {
        riceWines();
        beer();
        wines();
        spirits();
        infusedSpirits();
        logMachineOnly();
    }

    /** R10 distilling once on the pot still (M08, T1). */
    private ContentRecipe distil() {
        return r(DISTILLING).mode("distillation");
    }

    /** A spirit aged in the oak barrel, let down with water (the ingredient step), bottled. */
    private void agedSpirit(String product, String raw, String... quality) {
        age().fin(raw, B).cat(OAK_BARREL, MOLD).fout(product + "_aged", B).add(product + "_aged");
        blendFluid().fin(product + "_aged", 500).fin(WATER, BOTTLE).fout(product, 750).quality("food", quality).add(product + "_mix");
        fill(product, GLASS_BOTTLE);
    }

    /** foods/22 §2.1, §2.3, §2.17. */
    private void riceWines() {
        // 2.1 sweet rice wine: the sweet rice mash (two cultures in the koji room, I53) thinned, bottled, pasteurized
        blendFluid().in("materials/sweet_rice_mash", 4).fin(WATER, B).fout("sweet_rice_wine", B)
            .quality("food", "taste", "preservation:potassium_sorbate").add("sweet_rice_wine_mix");
        sealAndPasteurize("sweet_rice_wine", GLASS_BOTTLE);
        // 2.3 baijiu: the mash distilled in the still (vinasse off), aged, let down, bottled
        distil().in("materials/baijiu_mash", 4).fout("raw_baijiu", 500).out("vinasse", 1).add("raw_baijiu");
        age().fin("raw_baijiu", B).fout("baijiu_aged", B).add("baijiu_aged");
        blendFluid().fin("baijiu_aged", 500).fin(WATER, 500).fout("baijiu", B).quality("food", "taste").add("baijiu_mix");
        fill("baijiu", GLASS_BOTTLE);
        // 2.17 red yeast rice wine: steamed rice with red yeast rice fermented sealed, pressed, bottled, pasteurized
        r(FERMENTING).in("materials/steamed_rice", 4).in("chemicals/red_yeast_rice", 1).fin(WATER, B).cat(YEAST_CULTURE, CULTURE_RUNS)
            .fout("red_yeast_mash", B).airtight().tier(0).add("red_yeast_mash");
        r(SEPARATING).fin("red_yeast_mash", B).fout("red_yeast_wine_raw", 750).out("vinasse", 1).add("red_yeast_wine_pressing");
        // the ingredient step before bottling carries the card's quality (2026-12-15 user)
        blendFluid().fin("red_yeast_wine_raw", B).fout("red_yeast_wine", B).quality("food", "taste", "color:monascorubrin")
            .add("red_yeast_wine_mix");
        sealAndPasteurize("red_yeast_wine", GLASS_BOTTLE);
    }

    /** foods/22 §2.4: the wort boiled with hops, fermented (spent yeast off), filtered, bottled, pasteurized. */
    private void beer() {
        simmer().fin("wort", B).in("materials/hops", 1).fout("hopped_wort", B).add("hopped_wort");
        r(FERMENTING).fin("hopped_wort", B).cat(YEAST_CULTURE, CULTURE_RUNS).fout("beer_raw", B).out("spent_yeast", 1).airtight().tier(0)
            .add("beer_raw");
        r(SEPARATING).fin("beer_raw", B).fout("beer_bright", 950).add("beer_filtered");
        // the ingredient step before bottling carries the card's quality (2026-12-15 user)
        blendFluid().fin("beer_bright", B).fout("beer", B).quality("food", "taste", "preservation").add("beer_mix");
        sealAndPasteurize("beer", GLASS_BOTTLE);
    }

    /** foods/22 §2.5–2.9. The direct apple wine of the condiments stays (2026-12-15 user); metabisulfite is no input of wine. */
    private void wines() {
        fruitWine("apple_wine", "raw_apple_juice");
        fruitWine("berry_wine", "raw_berry_juice");
        // 2.7 wine: grape juice fermented sealed on brewer's yeast into the existing wine, aged, bottled (it pours wine)
        r(FERMENTING).fin("raw_grape_juice", B).cat(YEAST_CULTURE, CULTURE_RUNS).fout("wine", B).airtight().tier(0).add("wine_fermented");
        age().fin("wine", B).fout("wine_aged", B).add("wine_aged");
        // the ingredient step before bottling carries the card's quality (2026-12-15 user); the bottle still pours the wine
        blendFluid().fin("wine_aged", B).fout("wine_mix", B).quality("food", "taste").add("wine_mix");
        bottle("wine", "wine_mix", GLASS_BOTTLE);
        bench.of(PACKAGING).in(NS + ":wine_mix_bucket", 1).in(GLASS_BOTTLE, 4).out("wine", 4).add("wine_packaging");
        // 2.8 sparkling wine, in the bottle (T1): sugared with yeast, bottled, fermented in the bottle, disgorged
        blendFluid().fin("wine", B).in(SUGAR, 1).in(YEAST_CULTURE, 1).fout("sparkling_wine_base", B).quality("food", "taste")
            .add("sparkling_wine_base");
        r(PACKAGING).fin("sparkling_wine_base", BOTTLE).in(GLASS_BOTTLE, 1).sout("sparkling_wine|bottle_fermenting", 1)
            .add("sparkling_wine_bottled");
        bench.of(PACKAGING).in(NS + ":sparkling_wine_base_bucket", 1).in(GLASS_BOTTLE, 4).sout("sparkling_wine|bottle_fermenting", 4)
            .add("sparkling_wine_bottled");
        r(FERMENTING).semi("sparkling_wine|bottle_fermenting", 1).sout("sparkling_wine|on_lees", 1).airtight().tier(0)
            .add("sparkling_wine_on_lees");
        r(SEPARATING).semi("sparkling_wine|on_lees", 1).out("sparkling_wine", 1).add("sparkling_wine");
        // and in the tank (T2, 2026-12-15 user): wine carbonated in the absorption tower, bottled
        r(ABSORBING).mode("carbonation").pressure("pressurized").fin("wine", B).fin("carbon_dioxide", BOTTLE).fout("sparkling_wine", B)
            .add("sparkling_wine_carbonated");
        fill("sparkling_wine", GLASS_BOTTLE);
        // 2.9 mead: honey must (the ingredient step) fermented sealed, aged into the bulk mead, bottled
        blendFluid().in("materials/honey", 4).fin(WATER, B).fout("honey_must", B).quality("food", "taste").add("honey_must");
        r(FERMENTING).fin("honey_must", B).cat(YEAST_CULTURE, CULTURE_RUNS).fout("mead_young", B).airtight().tier(0).add("mead_young");
        age().fin("mead_young", B).fout("mead", B).add("mead_aged");
        fill("mead", GLASS_BOTTLE);
    }

    /** A fruit wine: the juice sugared with metabisulfite (the ingredient step), fermented sealed, bottled, pasteurized. */
    private void fruitWine(String product, String juice) {
        blendFluid().fin(juice, B).in(SUGAR, 1).in("chemicals/potassium_metabisulfite", 1).fout(product + "_must", B)
            .quality("food", "taste", "preservation").add(product + "_must");
        r(FERMENTING).fin(product + "_must", B).cat(YEAST_CULTURE, CULTURE_RUNS).fout(product, B).airtight().tier(0)
            .add(product + "_fermented");
        sealAndPasteurize(product, GLASS_BOTTLE);
    }

    /** foods/22 §2.10–2.13. Whisky and vodka distil the same malt wash, once on the still or rectified on the column (T3). */
    private void spirits() {
        distil().fin("wine", B).fout("raw_brandy", 350).add("raw_brandy");
        agedSpirit("brandy", "raw_brandy", "taste", "color:caramel");
        distil().fin("malt_wash", B).fout("new_make_spirit", 300).add("new_make_spirit");
        agedSpirit("whisky", "new_make_spirit", "taste");
        // 2.12 vodka: rectified to food ethanol (95% vol is 92.4% by mass), through activated carbon, let down; no quality item
        r(DISTILLING).mode("atmospheric_distillation").fin("malt_wash", B).fout("ethanol", 120).src(92.4).add("vodka_ethanol");
        r(SEPARATING).fin("ethanol", B, "food").in("chemicals/activated_carbon", 1).fout("vodka_spirit", B).add("vodka_spirit");
        blendFluid().fin("vodka_spirit", 400).fin(WATER, 600).fout("vodka", B).quality("food").add("vodka_mix");
        fill("vodka", GLASS_BOTTLE);
        // 2.13 rum: molasses fermented sealed (the dry yeast's broth takes ammonium sulfate as well), distilled, aged
        r(FERMENTING).fin("molasses", 500).fin(WATER, 500).cat(YEAST_CULTURE, CULTURE_RUNS).fout("molasses_wash", B).airtight().tier(0)
            .add("molasses_wash");
        distil().fin("molasses_wash", B).fout("raw_rum", 300).add("raw_rum");
        agedSpirit("rum", "raw_rum", "taste", "color:caramel");
    }

    /** foods/22 §2.14–2.16: fruit or herbs steeped in a spirit. */
    private void infusedSpirits() {
        // 2.14 plum wine: plums and rock sugar steeped in baijiu, aged, strained
        r(EXTRACTING).in("materials/plum", 4).in("foods/rock_sugar", 2).fin("baijiu", 500).fout("plum_wine_steep", 500).tier(0)
            .add("plum_wine_steep");
        age().fin("plum_wine_steep", B).fout("plum_wine_aged", B).add("plum_wine_aged");
        r(SEPARATING).fin("plum_wine_aged", B).fout("plum_wine_filtrate", 950).add("plum_wine_strained");
        // the ingredient step before bottling carries the card's quality (2026-12-15 user)
        blendFluid().fin("plum_wine_filtrate", B).fout("plum_wine", B).quality("food", "taste").add("plum_wine_mix");
        fill("plum_wine", GLASS_BOTTLE);
        // 2.15, 2.16 liqueurs: mint or herbs steeped in food-grade ethanol, sweetened (the colour of the quality column on colour)
        r(EXTRACTING).fin("ethanol", B, "food").in("materials/mint", 4).fout("mint_tincture", B).tier(0).add("mint_tincture");
        blendFluid().fin("mint_tincture", BOTTLE).in(SUGAR, 2).fin(WATER, 500).fout("mint_liqueur", 750).quality("food", "taste", "color")
            .add("mint_liqueur_mix");
        fill("mint_liqueur", GLASS_BOTTLE);
        r(EXTRACTING).fin("ethanol", B, "food").in("materials/herbs", 4).fout("herbal_tincture", B).tier(0).add("herbal_tincture");
        blendFluid().fin("herbal_tincture", 500).in(SUGAR, 1).fin(WATER, BOTTLE).fout("herbal_liqueur", 750).quality("food", "taste", "color")
            .add("herbal_liqueur_mix");
        fill("herbal_liqueur", GLASS_BOTTLE);
    }
}
