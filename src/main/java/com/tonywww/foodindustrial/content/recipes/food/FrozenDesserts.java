package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.ContentRecipe;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CHILLING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CONFECTIONERY;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;

/**
 * Frozen desserts (GB 2760 E 03 冷冻饮品; foods.json {@code frozen_desserts}): foods/16 §3–4 – the ice creams on the shared
 * mix, the ice cream bar, popsicles, sorbet and the shaved ices. Churn freezing starts at the ice-salt freezer (T1) on ice
 * and salt; the shared mix, berry juice and ice shavings are in {@link Intermediates}.
 */
public final class FrozenDesserts extends FoodSteps {
    private FrozenDesserts(RecipeGen.Output out) {
        super(out, "food/frozen_desserts");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new FrozenDesserts(out).generate());
    }

    private void generate() {
        iceCreams();
        barsAndPopsicles();
        ices();
        logMachineOnly();
    }

    /** foods/16 §3: the state comes in with the mix, each flavour's step judges its own items. */
    private void iceCreams() {
        iceCream("vanilla_ice_cream", "materials/cured_vanilla_bean", 1, "taste:sweet_flavoring");
        // cocoa powder: batch 6's intermediate (foods/08 §4.5), its tag empty until then
        iceCream("chocolate_ice_cream", "materials/cocoa_powder", 1, "taste:nutty_roasted_flavoring");
        iceCream("mint_ice_cream", "materials/mint", 2, "color", "taste:cooling_flavoring");
        iceCream("berry_ice_cream", "materials/berries", 2, "color", FRUITY);
        iceCream("matcha_ice_cream", "materials/matcha", 1, "taste:green_flavoring");
    }

    /** Flavoured (steeping or crushing merged in), churn-frozen (aging and hardening merged in), cupped. */
    private void iceCream(String product, String flavor, int count, String... quality) {
        r(MIXING).fin("ice_cream_mix", B).in(flavor, count).fout(product + "_base", B).mode("blending").quality("food", quality)
            .add(product + "_base");
        churnFreeze().fin(product + "_base", BOTTLE).sout(product + "|soft", 1).add(product + "_soft");
        pack(product, product + "|soft", 1, PAPER_CUP);
    }

    /** foods/16 §4.1–4.3: frozen in the popsicle mold, one stick each. */
    private void barsAndPopsicles() {
        // 4.1 ice cream bar: from the mix (foods/15 §7 #7), churn-frozen in the mold with sticks, dipped in chocolate (batch 6)
        churnFreeze().fin("ice_cream_mix", B).in(STICK, 4).cat(POPSICLE_MOLD, MOLD).sout("ice_cream_bar|ice_cream_stick", 4)
            .add("ice_cream_bar_stick");
        step(CONFECTIONERY, "panning").semi("ice_cream_bar|ice_cream_stick", 4).in("foods/chocolate", 1).sout("ice_cream_bar|dipped", 4)
            .add("ice_cream_bar_dipped");
        pack("ice_cream_bar", "ice_cream_bar|dipped", 1, PLASTIC_BAG);
        // 4.2 popsicle: the syrup base pasteurized, quick-frozen in the mold
        r(MIXING).fin("raw_berry_juice", BOTTLE).in(SUGAR, 1).fin(WATER, 750).fout("popsicle_raw", B).mode("blending")
            .quality("food", "taste:acidity_regulator", "color").add("popsicle_raw");
        pasteurize().fin("popsicle_raw", B).fout("popsicle_base", B).add("popsicle_base");
        moldFreeze().fin("popsicle_base", B).in(STICK, 4).cat(POPSICLE_MOLD, MOLD).sout("popsicle|frozen", 4).add("popsicle_frozen");
        pack("popsicle", "popsicle|frozen", 1, PLASTIC_BAG);
        // 4.3 mung bean popsicle: the beans boiled (soaking merged in), blended with milk and condensed milk
        boil().in("materials/mung_bean", 4).fin(WATER, B).sout("mung_bean_popsicle|cooked_beans", 4).add("mung_bean_popsicle_cooked_beans");
        r(MIXING).semi("mung_bean_popsicle|cooked_beans", 2).fin(MILK, 500).fin("condensed_milk", BOTTLE).fout("mung_bean_popsicle_slurry", B)
            .mode("blending").quality("food").add("mung_bean_popsicle_slurry");
        moldFreeze().fin("mung_bean_popsicle_slurry", B).in(STICK, 4).cat(POPSICLE_MOLD, MOLD).sout("mung_bean_popsicle|frozen", 4)
            .add("mung_bean_popsicle_frozen");
        pack("mung_bean_popsicle", "mung_bean_popsicle|frozen", 1, PLASTIC_BAG);
    }

    /** foods/16 §4.4–4.6. */
    private void ices() {
        // 4.4 sorbet: whole berries (crushing and sieving merged in), pasteurized, churn-frozen
        r(MIXING).in("materials/berries", 4).in(SUGAR, 2).fin(WATER, 500).fout("sorbet_raw", B).mode("blending")
            .quality("food", "taste:acidity_regulator,fruity_flavoring", "state:thickener").add("sorbet_raw");
        pasteurize().fin("sorbet_raw", B).fout("sorbet_base", B).add("sorbet_base");
        churnFreeze().fin("sorbet_base", BOTTLE).sout("sorbet|soft", 1).add("sorbet_soft");
        pack("sorbet", "sorbet|soft", 1, PAPER_CUP);
        // 4.5 shaved ice: the syrup's colour and flavour on the ingredient step
        step(MIXING, "blending").in("materials/ice_shavings", 4).in(SUGAR, 1).fin(WATER, BOTTLE).out("shaved_ice", 4).quality("color", FRUITY)
            .add("shaved_ice");
        // 4.6 red bean ice: adzuki beans boiled with sugar (the red bean paste's beans go without), on shaved ice with milk
        boil().in("materials/adzuki_bean", 4).in(SUGAR, 1).fin(WATER, B).sout("red_bean_ice|sweet_beans", 4).add("red_bean_ice_sweet_beans");
        step(MIXING, "blending").semi("red_bean_ice|sweet_beans", 1).in("materials/ice_shavings", 2).fin(MILK, BOTTLE).out("red_bean_ice", 2)
            .quality().add("red_bean_ice");
    }

    /**
     * R28 quick freezing in the popsicle mold: the ice-salt freezer on ice and salt (T1), the freezing unit. The drying rack
     * that quick-freezes in the cold holds neither a fluid nor a mold.
     */
    private ContentRecipe moldFreeze() {
        return r(CHILLING).mode("quick_freezing").temp("freezing");
    }
}
