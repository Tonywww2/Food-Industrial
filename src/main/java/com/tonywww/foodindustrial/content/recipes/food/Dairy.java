package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CURING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FORMING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SEPARATING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.STERILIZING;

/**
 * Dairy products (GB 2760 E 01 乳及乳制品; foods.json {@code dairy}): foods/15 §3–6 – fermented milk and the cream
 * products, cheeses, condensed milk and the milk powders, and the Chinese milk desserts. Their dairy intermediates
 * (pasteurized milk, cream, skim milk) are in {@link Intermediates}.
 */
public final class Dairy extends FoodSteps {
    private static final String LACTOBACILLUS = "cultures/lactobacillus";
    private static final String LACTOCOCCUS = "cultures/lactococcus";
    private static final String CHYMOSIN = "enzymes/chymosin";
    private static final String PASTEURIZED_MILK = "pasteurized_milk";

    private Dairy(RecipeGen.Output out) {
        super(out, "food/dairy");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Dairy(out).generate());
    }

    private void generate() {
        fermentedAndCream();
        cheeses();
        milkPowders();
        desserts();
        logMachineOnly();
    }

    /** foods/15 §3. */
    private void fermentedAndCream() {
        // 3.1 yogurt: pasteurized milk soured on the lactic culture (cooling and inoculating merged in), jarred
        ferment().fin(PASTEURIZED_MILK, B).in(SUGAR, 1).cat(LACTOBACILLUS, CULTURE_RUNS).fout("yogurt", B).add("yogurt");
        fill("yogurt", GLASS_JAR);
        // 3.2 flavoured yogurt: a jam (batch 6's group) blended in
        r(MIXING).fin("yogurt", B).in("foods/jam", 1).fout("flavored_yogurt", B).mode("blending")
            .quality("food", "color", "state:thickener", FRUITY).add("flavored_yogurt");
        fill("flavored_yogurt", GLASS_JAR);
        // 3.3 fruit yogurt
        r(MIXING).fin("yogurt", B).in("materials/berries", 2).in(SUGAR, 1).fout("fruit_yogurt", B).mode("blending")
            .quality("food", "state:thickener", FRUITY).add("fruit_yogurt");
        fill("fruit_yogurt", GLASS_JAR);
        // 3.4 sour cream: the cream is pasteurized already (foods/15 §2)
        ferment().fin("cream", B).cat(LACTOCOCCUS, CULTURE_RUNS).fout("sour_cream", B).add("sour_cream");
        fill("sour_cream", GLASS_JAR);
        // 3.5 butter: churned, the buttermilk run off (washing and working merged in); unsalted (foods/15 §7 #12). The
        // crafting table makes items only, so churning by hand leaves no buttermilk
        r(MIXING).fin("cream", B).out("butter", 4).fout("buttermilk", 500).mode("churning").quality("food", "color").add("butter");
        bench.of(MIXING).fin("cream", B).out("butter", 4).quality("food", "color").add("butter");
        // 3.6 whipping cream: cream let down with milk, pasteurized or UHT-sterilized (the homogenizer-sterilizer homogenizes it
        // as well), bottled
        r(MIXING).fin("cream", B).fin(MILK, BOTTLE).fout("whipping_cream_raw", B).mode("blending")
            .quality("food", "state:emulsifier,thickener").add("whipping_cream_raw");
        pasteurize().fin("whipping_cream_raw", B).fout("whipping_cream", B).add("whipping_cream");
        r(STERILIZING).fin("whipping_cream_raw", B).fout("whipping_cream", B).mode("uht").temp("high").tier(2).add("whipping_cream_uht");
        fill("whipping_cream", GLASS_BOTTLE);
    }

    /** foods/15 §4. */
    private void cheeses() {
        // 4.1 mozzarella: curdled over heat with citric acid and chymosin (cutting and draining merged in), scalded, stretched
        curdle().fin(PASTEURIZED_MILK, 2 * B).in("chemicals/citric_acid", 1).in(CHYMOSIN, 1).sout("mozzarella|curd", 4).fout("whey", 1500)
            .add("mozzarella_curd");
        boil().semi("mozzarella|curd", 4).fin(WATER, BOTTLE).sout("mozzarella|hot_curd", 4).add("mozzarella_hot_curd");
        step(FORMING, "molding").semi("mozzarella|hot_curd", 4).in(SALT, 1).tool(STRETCHING_MOLD).out("mozzarella", 4).add("mozzarella");
        // 4.2 cheddar: curdled on the mesophilic culture, salted (the colour goes in here, the chain's only ingredient step),
        // pressed in the cheese mold, aged (no cooling: the vat and the cellar offer none; 2026-12-08 user, as I47)
        curdle().fin(PASTEURIZED_MILK, 2 * B).in(CHYMOSIN, 1).cat(LACTOCOCCUS, CULTURE_RUNS).sout("cheddar_cheese|curd", 4)
            .fout("whey", 1500).add("cheddar_cheese_curd");
        step(MIXING, "blending").semi("cheddar_cheese|curd", 4).in(SALT, 1).sout("cheddar_cheese|salted_curd", 4).quality("color")
            .add("cheddar_cheese_salted_curd");
        step(FORMING, "molding").semi("cheddar_cheese|salted_curd", 4).tool(CHEESE_MOLD).sout("cheddar_cheese|blank", 4)
            .add("cheddar_cheese_blank");
        r(CURING).semi("cheddar_cheese|blank", 4).out("cheddar_cheese", 4).mode("aging").tier(0).add("cheddar_cheese");
        // 4.3 cream cheese: the home route, no homogenizing (foods/15 §7 #1)
        ferment().fin(PASTEURIZED_MILK, B).fin("cream", BOTTLE).in(CHYMOSIN, 1).cat(LACTOCOCCUS, CULTURE_RUNS).fout("cream_cheese_curd", B)
            .add("cream_cheese_curd");
        r(SEPARATING).fin("cream_cheese_curd", B).sout("cream_cheese|curd_block", 2).fout("whey", 750).tier(0).add("cream_cheese_curd_block");
        step(MIXING, "blending").semi("cream_cheese|curd_block", 2).in(SALT, 1).sout("cream_cheese|final_mix", 2)
            .quality("state:thickener", "taste:acidity_regulator").add("cream_cheese_final_mix");
        pack("cream_cheese", "cream_cheese|final_mix", 1, GLASS_JAR);
        // 4.4 processed cheese slice: emulsifying salt as a required input, melted, set into slices
        step(MIXING, "blending").in("foods/cheese", 2).in("chemicals/sodium_acid_pyrophosphate", 1).fin(WATER, BOTTLE)
            .sout("processed_cheese_slice|raw_mix", 2).quality("color", "preservation:preservative").add("processed_cheese_slice_raw_mix");
        simmer().semi("processed_cheese_slice|raw_mix", 2).fout("processed_cheese_slice_melt", 500).add("processed_cheese_slice_melt");
        chill().fin("processed_cheese_slice_melt", BOTTLE).sout("processed_cheese_slice|slice", 1).add("processed_cheese_slice_slice");
        pack("processed_cheese_slice", "processed_cheese_slice|slice", 1, PLASTIC_BAG);
        // 4.5 milk tofu: skim milk soured, boiled to curd (whey run off, kneading merged in), pressed in the cheese mold
        ferment().fin("skim_milk", B).cat(LACTOCOCCUS, CULTURE_RUNS).fout("milk_tofu_sour_milk", B).add("milk_tofu_sour_milk");
        // and on its own in a sealed crock, slower, the traditional way (H13, 2026-12-08 user, as I49's brewer's yeast): the
        // mesophilic culture it raises comes off at source purity 20%, the T0 source of 乳酸乳球菌
        ferment().fin("skim_milk", B).fout("milk_tofu_sour_milk", B).out("lactococcus", 1).src(20).airtight().time(48000)
            .add("milk_tofu_sour_milk_wild");
        curdle().fin("milk_tofu_sour_milk", B).sout("milk_tofu|curd_mass", 2).fout("whey", 750).add("milk_tofu_curd_mass");
        step(FORMING, "molding").semi("milk_tofu|curd_mass", 2).tool(CHEESE_MOLD).out("milk_tofu", 2).add("milk_tofu");
    }

    /** foods/15 §5. */
    private void milkPowders() {
        // 5.1 condensed milk: milk boiled down with sugar (the sterilizing merged in)
        simmer().fin(MILK, B).in(SUGAR, 2).fout("condensed_milk", 500).add("condensed_milk");
        fill("condensed_milk", GLASS_JAR);
        // 5.2 milk powder: spray dried (T3), the concentrating merged in
        sprayDry().fin(PASTEURIZED_MILK, 2 * B).sout("milk_powder|powder", 2).add("milk_powder_powder");
        pack("milk_powder", "milk_powder|powder", 1, PAPER_BAG);
        // 5.3 formula milk powder: ascorbic acid is a nutrient fortifier here (foods/04 D.16: no quality item)
        step(MIXING, "blending").in("foods/milk_powder", 3).in(SUGAR, 1).in("chemicals/ascorbic_acid", 1).sout("formula_milk_powder|powder", 4)
            .quality().add("formula_milk_powder_powder");
        pack("formula_milk_powder", "formula_milk_powder|powder", 1, PAPER_BAG);
        // 5.4 milk tablet: mixed dry, pressed
        step(MIXING, "blending").in("foods/milk_powder", 4).in(SUGAR, 1).sout("milk_tablet|granules", 4).quality().add("milk_tablet_granules");
        step(FORMING, "molding").semi("milk_tablet|granules", 4).tool(TABLET_DIE).sout("milk_tablet|tablet", 4).add("milk_tablet_tablet");
        pack("milk_tablet", "milk_tablet|tablet", 1, PLASTIC_BAG);
    }

    /** foods/15 §6. */
    private void desserts() {
        // 6.1 double-skin milk: milk boiled and left to skin, mixed with egg white and sugar under the skin, steamed
        boil().fin(MILK, B).sout("double_skin_milk|skinned_milk", 4).add("double_skin_milk_skinned_milk");
        step(MIXING, "blending").semi("double_skin_milk|skinned_milk", 4).in("materials/egg_white", 2).in(SUGAR, 1)
            .sout("double_skin_milk|raw", 4).quality().add("double_skin_milk_raw");
        steam().semi("double_skin_milk|raw", 1).out("double_skin_milk", 1).add("double_skin_milk");
        // 6.2 ginger milk curd: hot sweet milk set by the ginger juice
        curdle().fin(MILK, B).in(SUGAR, 1).fin("ginger_juice", BOTTLE).out("ginger_milk_curd", 4).add("ginger_milk_curd");
    }
}
