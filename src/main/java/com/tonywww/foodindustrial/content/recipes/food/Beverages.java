package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.ContentRecipe;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.COOKING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DRYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FERMENTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PRESSING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SEPARATING;

/**
 * Beverages (foods/21 §2–4): juices, sodas and functional drinks, tea, coffee and plant milks. Every liquid product has its
 * own bulk fluid, the last fluid before filling, and fills at {@link #BOTTLE} mB (2026-12-15 user); sparkling water pours the
 * shared carbonated water. The tea infusion, coffee extract and carbonated water are shared intermediates
 * ({@link Intermediates}). Ascorbic acid in the juices and the green tea drink is a quality additive (2026-12-15 user).
 */
final class Beverages extends FoodSteps {
    static final String PREFIX = "food/beverages";
    private static final String CITRIC = "chemicals/citric_acid";
    private static final String ASCORBIC = "chemicals/ascorbic_acid";
    private static final String CAFFEINE = "chemicals/caffeine";
    private static final String PECTIN = "chemicals/pectin";
    private static final String LEMON = "materials/lemon";
    private static final String GINGER = "materials/ginger";
    private static final String TEA = "black_tea_infusion";
    private static final String COFFEE = "coffee_extract";
    private static final String SODA_WATER = "carbonated_water";
    private static final String EMULSIFIERS = "food_emulsifiers";
    /** The juices' quality (foods/21 §2.1): flavouring, colour kept by ascorbic acid, keeping by potassium sorbate. */
    private static final String[] JUICE = {"taste", "color:ascorbic_acid", "preservation:potassium_sorbate"};

    private Beverages(RecipeGen.Output out) {
        super(out, PREFIX);
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Beverages(out).generate());
    }

    private void generate() {
        juices();
        sodas();
        functionalDrinks();
        teas();
        coffeeAndPlantMilks();
        logMachineOnly();
    }

    // ---- §2 juices ----

    /**
     * foods/21 §2: pressed (the existing raw juices, the pomace off), blended, bottled, pasteurized in the bottle (high acid,
     * the pots from T0). The direct bottling of the raw grape and citrus juices (additives, I20) gives way to these.
     */
    private void juices() {
        juice("apple_juice", "raw_apple_juice");
        juice("berry_juice", "raw_berry_juice");
        juice("grape_juice", "raw_grape_juice");
        juice("citrus_juice", "raw_citrus_juice");
        // 2.3 carrot juice: the carrot puree's boiled carrots pressed (the same boil), acidified, canned, retorted (low acid, T2)
        r(PRESSING).semi("carrot_puree|cooked_carrot", 4).fout("carrot_juice_raw", B).out(POMACE, 1).add("carrot_juice_raw");
        blendFluid().fin("carrot_juice_raw", B).in(CITRIC, 1).fout("carrot_juice", B)
            .quality("food", "color:beta_carotene", "taste", "preservation").add("carrot_juice_mix");
        sealAndRetort("carrot_juice", ALUMINUM_CAN);
        // 2.4 beet juice: the beetroot juice of the additives (its pressing gives the pomace now) acidified
        blendFluid().fin("beetroot_juice", B).in(CITRIC, 1).fout("beet_juice", B).quality("food", "color:betanin", "taste", "preservation")
            .add("beet_juice_mix");
        sealAndPasteurize("beet_juice", GLASS_BOTTLE);
        // 2.5 watermelon juice: pressed fresh into the bulk juice and poured into paper cups, no heat
        r(PRESSING).in("materials/melon", 4).fout("watermelon_juice", B).out(POMACE, 1).add("watermelon_juice");
        fill("watermelon_juice", PAPER_CUP);
    }

    private void juice(String product, String raw) {
        blendFluid().fin(raw, B).fout(product, B).quality("food", JUICE).add(product + "_mix");
        sealAndPasteurize(product, GLASS_BOTTLE);
    }

    // ---- §3 sodas and functional drinks ----

    /**
     * foods/21 §3.1–3.7: syrup blended, mixed with carbonated water in the absorption tower, canned (no heat after carbonation).
     * Lemonade leaves out the citric acid, which would give it the lemon soda syrup's inputs (2026-12-15 user).
     */
    private void sodas() {
        blendFluid().in(LEMON, 1).in(SUGAR, 1).fin(WATER, B).fout("lemonade", B).quality("food", "taste", "preservation:potassium_sorbate")
            .add("lemonade_mix");
        fill("lemonade", PAPER_CUP);
        soda("lemon_soda", blendFluid().in(SUGAR, 2).in(LEMON, 1).in(CITRIC, 1).fin(WATER, BOTTLE), "taste", "color", "preservation");
        soda("cola", blendFluid().in(SUGAR, 2).fin("phosphoric_acid", 100).fin("caramel", BOTTLE).in(CAFFEINE, 1).fin(WATER, BOTTLE),
            "taste", "color:caramel", "preservation");
        r(EXTRACTING).in(GINGER, 2).fin(WATER, B).fout("ginger_ale_infusion", B).tier(0).add("ginger_ale_infusion");
        soda("ginger_ale", blendFluid().fin("ginger_ale_infusion", BOTTLE).in(SUGAR, 2).in(CITRIC, 1), "taste", "preservation");
        soda("orange_soda", blendFluid().in(SUGAR, 3).in(CITRIC, 1).in("chemicals/sunset_yellow", 1).fin(WATER, BOTTLE),
            "color:sunset_yellow,beta_carotene", "taste", "preservation");
        // 3.6 soda water: water with sodium bicarbonate (no quality item, the card's ingredient step), carbonated
        blendFluid().fin(WATER, B).in(SODA, 1).fout("soda_water_base", B).quality("food").add("soda_water_base");
        carbonate().fin("soda_water_base", B).fin("carbon_dioxide", B).fout("soda_water", B).add("soda_water_carbonated");
        fill("soda_water", ALUMINUM_CAN);
        // 3.7 sparkling water: the carbonated water canned as it is
        bottle("sparkling_water", SODA_WATER, ALUMINUM_CAN);
        bench.of(PACKAGING).in(NS + ":" + SODA_WATER + "_bucket", 1).in(ALUMINUM_CAN, 4).out("sparkling_water", 4).add("sparkling_water_packaging");
    }

    /** A soda: its syrup (the ingredient step), a quarter of it with three quarters of carbonated water, canned. */
    private void soda(String product, ContentRecipe syrup, String... quality) {
        syrup.fout(product + "_syrup", B).quality("food", quality).add(product + "_syrup");
        carbonate().fin(product + "_syrup", BOTTLE).fin(SODA_WATER, 750).fout(product, B).add(product + "_carbonated");
        fill(product, ALUMINUM_CAN);
    }

    /** foods/21 §3.8–3.13. The fortified fruit drink and the drink powder keep ascorbic acid as an input (2026-12-15 user). */
    private void functionalDrinks() {
        blendFluid().fin(WATER, B).in("chemicals/glucose", 2).in(SALT, 1).in(CITRIC, 1).fout("sports_drink", B)
            .quality("food", "taste", "color", "preservation").add("sports_drink_mix");
        sealAndPasteurize("sports_drink", ALUMINUM_CAN);
        blendFluid().fin(WATER, B).in(SUGAR, 3).in(CAFFEINE, 1).in("premix_vitamin_b", 1).fout("energy_drink_base", B)
            .quality("food", "taste", "color", "preservation").add("energy_drink_base");
        carbonate().fin("energy_drink_base", B).fin("carbon_dioxide", BOTTLE).fout("energy_drink", B).add("energy_drink_carbonated");
        fill("energy_drink", ALUMINUM_CAN);
        blendFluid().fin(WATER, B).in(SUGAR, 1).in("premix_vitamin_mineral", 1).in(CITRIC, 1).fout("vitamin_water", B)
            .quality("food", "taste", "preservation").add("vitamin_water_mix");
        sealAndPasteurize("vitamin_water", PET_BOTTLE);
        blendFluid().fin(WATER, B).in(SUGAR, 2).fin("raw_berry_juice", BOTTLE).in(CITRIC, 1).in(ASCORBIC, 1).fout("fruit_flavored_drink", B)
            .quality("food", "taste", "color", "preservation").add("fruit_flavored_drink_mix");
        sealAndPasteurize("fruit_flavored_drink", ALUMINUM_CAN);
        // 3.12 mint drink: mint steeped (mint is out of the herbs tag, 2026-12-15 user), sweetened with menthol
        r(EXTRACTING).in("materials/mint", 2).fin(WATER, B).fout("mint_drink_infusion", B).tier(0).add("mint_drink_infusion");
        blendFluid().fin("mint_drink_infusion", B).in(SUGAR, 2).in("chemicals/menthol", 1).fout("mint_drink", B)
            .quality("food", "taste:menthol", "color:sodium_copper_chlorophyllin").add("mint_drink_mix");
        sealAndPasteurize("mint_drink", PET_BOTTLE);
        // 3.13 fruit drink powder: the juice dried to a powder (plain R07, from T2, 2026-12-15 user), dry-blended, bagged
        r(DRYING).fin("raw_berry_juice", B).sout("fruit_drink_powder|fruit_powder", 1).tier(2).add("fruit_drink_powder_fruit_powder");
        step(MIXING, "blending").semi("fruit_drink_powder|fruit_powder", 1).in(SUGAR, 3).in(CITRIC, 1).in(ASCORBIC, 1)
            .sout("fruit_drink_powder|bulk", 4).quality("taste", "color", "state:anticaking").add("fruit_drink_powder_bulk");
        pack("fruit_drink_powder", "fruit_drink_powder|bulk", 4, PAPER_BAG);
    }

    // ---- §4 tea, coffee and plant milks ----

    /** foods/21 §4.1–4.6, §4.13–4.14. The green tea drink brews matcha (2026-12-15 user; see {@link Intermediates}). */
    private void teas() {
        // 4.1 sour plum drink: boiled, strained (the herb dregs as the one residue), bottled, pasteurized
        simmer().in("materials/smoked_plum", 2).in("materials/hawthorn", 1).in("foods/rock_sugar", 2).fin(WATER, B)
            .fout("sour_plum_drink_broth", B).add("sour_plum_drink_broth");
        r(SEPARATING).fin("sour_plum_drink_broth", B).fout("sour_plum_drink", B).out(RESIDUE, 1).add("sour_plum_drink_strained");
        sealAndPasteurize("sour_plum_drink", GLASS_BOTTLE);
        // 4.2 herbal tea: the herbs steeped in hot water, the infusion being the drink's bulk form
        r(EXTRACTING).in("materials/herbs", 2).fin(WATER, B).fout("herbal_tea_drink", B).temp("heated").manual(STIRS).tier(0)
            .add("herbal_tea_drink_infusion");
        sealAndPasteurize("herbal_tea_drink", GLASS_BOTTLE);
        blendFluid().fin(TEA, B).in(SUGAR, 2).in(CITRIC, 1).fout("iced_black_tea", B).quality("food", "taste", "color", "preservation")
            .add("iced_black_tea_mix");
        sealAndPasteurize("iced_black_tea", PET_BOTTLE);
        blendFluid().fin(TEA, B).fout("green_tea_drink", B).quality("food", "color:ascorbic_acid", "taste").add("green_tea_drink_mix");
        sealAndPasteurize("green_tea_drink", PET_BOTTLE);
        // 4.5 milk tea: the emulsifier of the card's quality column is a quality additive (2026-12-15 user)
        blendFluid().fin(TEA, 500).fin(MILK, 250).in(SUGAR, 1).fout("milk_tea", B).quality("food", "taste", "state:emulsifier,thickener")
            .add("milk_tea_mix");
        fill("milk_tea", PAPER_CUP);
        // 4.6 bubble tea: the pearls boiled, filled with the milk tea in one step (no bulk form of its own)
        r(COOKING).mode("water_boiling").temp("heated").manual(STIRS).tier(0).in("foods/tapioca_pearls", 1).fin(WATER, BOTTLE)
            .sout("bubble_tea|cooked_pearls", 1).add("bubble_tea_cooked_pearls");
        r(PACKAGING).fin("milk_tea", BOTTLE).semi("bubble_tea|cooked_pearls", 1).in(PAPER_CUP, 1).out("bubble_tea", 1).add("bubble_tea");
        bench.of(PACKAGING).in(NS + ":milk_tea_bucket", 1).semi("bubble_tea|cooked_pearls", 4).in(PAPER_CUP, 4).out("bubble_tea", 4)
            .add("bubble_tea");
        // 4.13 honey lemon tea, not heated
        blendFluid().fin(TEA, 750).in("materials/honey", 1).in(LEMON, 1).fout("honey_lemon_tea", B).quality("food", "taste", "preservation")
            .add("honey_lemon_tea_mix");
        fill("honey_lemon_tea", GLASS_JAR);
        // 4.14 ginger tea: ginger boiled with brown sugar
        simmer().in(GINGER, 1).in("foods/brown_sugar", 1).fin(WATER, B).fout("ginger_tea", B).add("ginger_tea_broth");
        fill("ginger_tea", GLASS_JAR);
    }

    /** foods/21 §4.7–4.12. */
    private void coffeeAndPlantMilks() {
        // 4.7 canned coffee: the shared extract with milk and sugar, the emulsifier required; canned, retorted (low acid with milk)
        blendFluid().fin(COFFEE, 750).fin(MILK, 250).in(SUGAR, 1).in(EMULSIFIERS, 1).fout("canned_coffee", B)
            .quality("food", "taste", "state:emulsifier", "preservation").add("canned_coffee_mix");
        sealAndRetort("canned_coffee", ALUMINUM_CAN);
        // 4.8 instant coffee: the shared one-bean extract (2026-12-15 user) boiled down, dried (plain R07, from T2), blended (the
        // ingredient step for the card's quality, 2026-12-15 user), bagged
        simmer().fin(COFFEE, B).fout("instant_coffee_concentrate", 250).add("instant_coffee_concentrate");
        r(DRYING).fin("instant_coffee_concentrate", 250).sout("instant_coffee|powder", 1).tier(2).add("instant_coffee_powder");
        step(MIXING, "blending").semi("instant_coffee|powder", 4).sout("instant_coffee|bulk", 4).quality("taste", "state:anticaking")
            .add("instant_coffee_bulk");
        pack("instant_coffee", "instant_coffee|bulk", 4, PAPER_BAG);
        // 4.9 soy milk: batch 6's cooked soy milk sweetened, jarred, retorted
        blendFluid().fin("cooked_soy_milk", B).in(SUGAR, 1).in(SODA, 1).fout("soy_milk", B)
            .quality("food", "taste", "state:emulsifier", "preservation").add("soy_milk_mix");
        sealAndRetort("soy_milk", GLASS_JAR);
        // 4.10 walnut milk: walnuts wet-ground (the residue off), blended, jarred, retorted
        r(GRINDING).mode("wet_grinding").in("materials/walnut", 4).fin(WATER, B).fout("walnut_milk_slurry", B).out(RESIDUE, 1)
            .add("walnut_milk_slurry");
        blendFluid().fin("walnut_milk_slurry", B).in(SUGAR, 2).in(EMULSIFIERS, 1).fout("walnut_milk", B)
            .quality("food", "taste", "state:emulsifier", "color").add("walnut_milk_mix");
        sealAndRetort("walnut_milk", GLASS_JAR);
        // 4.11 probiotic milk drink: milk soured on the lactic culture, diluted and sweetened, not heated
        r(FERMENTING).fin(MILK, B).cat(LACTIC_CULTURE, CULTURE_RUNS).fout("probiotic_milk_drink_ferment", B).tier(0)
            .add("probiotic_milk_drink_ferment");
        blendFluid().fin("probiotic_milk_drink_ferment", 400).fin(WATER, 600).in(SUGAR, 2).in(PECTIN, 1).fout("probiotic_milk_drink", B)
            .quality("food", "taste+lactulose_syrup", "state:stabilizer", "preservation").add("probiotic_milk_drink_mix");
        fill("probiotic_milk_drink", PET_BOTTLE);
        // 4.12 yogurt drink: batch 4's yogurt whipped with sugar and pectin
        r(MIXING).mode("whipping").fin("yogurt", B).in(SUGAR, 1).in(PECTIN, 1).fout("yogurt_drink", B)
            .quality("food", "taste", "state:pectin,gelatin", "color").add("yogurt_drink_mix");
        fill("yogurt_drink", PET_BOTTLE);
    }
}
