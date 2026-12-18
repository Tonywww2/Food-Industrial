package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.material.tags.ModTags;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CUTTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.EXTRACTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PRESSING;

/**
 * Fruit and vegetable products (foods/19 §3, §4). The bean products ({@link SoyProducts}) and the fungi, algae, nuts and seeds
 * ({@link NutsAndSeaweed}) of the same food category share the recipe prefix. Apple slices are the shared intermediate of four
 * apple products ({@link Intermediates}).
 */
final class Produce extends FoodSteps {
    static final String PREFIX = "food/fruits_vegetables";
    private static final String SWEET_BERRIES = "materials/sweet_berries";
    private static final String APPLE_SLICES = "materials/apple_slices";
    private static final String MUSTARD_GREEN = "materials/mustard_green";
    private static final String CARROT = "materials/carrot";
    private static final String CABBAGE = "materials/cabbage";
    /** The card's 品质 of the candied fruit (foods/19 §3.8, §3.9) and the fruit cans (§3.11, §3.12). */
    private static final String CRISP = "state:calcium_chloride";
    private static final String BROWNING = "color:ascorbic_acid";
    /** The candied fruit's colour also takes the silicone emulsion, a glazing agent in GB 2760 A.1 (I54, pending review). */
    private static final String CANDIED_COLOR = BROWNING + "+polydimethylsiloxane_emulsion";
    private static final String SORBATE = "preservation:potassium_sorbate";

    private Produce(RecipeGen.Output out) {
        super(out, PREFIX);
    }

    static void bootstrap() {
        // The general berries tag takes both berries, but these recipes must stay distinct.
        ModTags.extra("materials/sweet_berries", "minecraft:sweet_berries");
        ModTags.extra("materials/glow_berries", "minecraft:glow_berries");
        RecipeGen.register(out -> new Produce(out).generate());
    }

    private void generate() {
        jams();
        driedAndCandiedFruit();
        fruitCans();
        pickles();
        vegetables();
        logMachineOnly();
    }

    private Step blend() {
        return step(MIXING, "blending");
    }

    // ---- §3 fruit ----

    /** foods/19 §3.1–3.5: blended, boiled down, jarred; the jams take the berry jam's quality items (同 3.1). */
    private void jams() {
        jam("apple_jam", blend().in(APPLE_SLICES, 4).in(SUGAR, 2).in("chemicals/citric_acid", 1));
        jam("berry_jam", blend().in(SWEET_BERRIES, 4).in(SUGAR, 2).in("chemicals/pectin", 1));
        jam("glow_berry_jam", blend().in("materials/glow_berries", 4).in(SUGAR, 2).in("chemicals/pectin", 1));
        // 3.4 marmalade: the cutting yields citrus peel as well (foods/19 §3.4)
        step(CUTTING, "slicing").in("materials/citrus", 4).tool(KNIFE).sout("marmalade|peel_and_pulp", 4).byproduct("citrus_peel")
            .add("marmalade_peel_and_pulp");
        jam("marmalade", blend().semi("marmalade|peel_and_pulp", 4).in(SUGAR, 2).fin(WATER, BOTTLE));
        // 3.5 low-sugar jam: sorbitol for the sugar, jarred, then a water bath (high acid)
        blend().in(SWEET_BERRIES, 4).in("chemicals/sorbitol", 1).in("chemicals/pectin", 1).sout("low_sugar_jam|mix", 4)
            .quality("state:pectin", SORBATE, FRUITY).add("low_sugar_jam_mix");
        simmer().semi("low_sugar_jam|mix", 4).sout("low_sugar_jam|bulk", 2).add("low_sugar_jam_bulk");
        step(PACKAGING, null).semi("low_sugar_jam|bulk", 1).in(GLASS_JAR, 1).sout("low_sugar_jam|canned", 1).add("low_sugar_jam_canned");
        pasteurize().semi("low_sugar_jam|canned", 1).out("low_sugar_jam", 1).add("low_sugar_jam");
    }

    /** A jam's mix (its ingredient step), boiled down to two jars' worth, jarred one by one. */
    private void jam(String product, Step mix) {
        mix.sout(product + "|mix", 4).quality("state:pectin", SORBATE, FRUITY).add(product + "_mix");
        simmer().semi(product + "|mix", 4).sout(product + "|bulk", 2).add(product + "_bulk");
        pack(product, product + "|bulk", 1, GLASS_JAR);
    }

    /** foods/19 §3.6–3.10; dried apple and dried berries replace the direct drying of I12 (2026-12-15 user). */
    private void driedAndCandiedFruit() {
        // 3.6 dried apple: the slices dried four to one, bagged
        dry().in(APPLE_SLICES, 4).sout("dried_apple|bulk", 1).add("dried_apple_bulk");
        pack("dried_apple", "dried_apple|bulk", 4, PAPER_BAG);
        // 3.7 dried berries: scalded to crack the skins first
        boil().in(SWEET_BERRIES, 4).fin(WATER, BOTTLE).sout("dried_berries|scalded_berries", 4).add("dried_berries_scalded");
        dry().semi("dried_berries|scalded_berries", 4).sout("dried_berries|bulk", 1).add("dried_berries_bulk");
        pack("dried_berries", "dried_berries|bulk", 4, PAPER_BAG);
        // 3.8 candied apple slices: sugared with calcium chloride, boiled in the syrup, dried
        blend().in(APPLE_SLICES, 4).in(SUGAR, 2).fin(WATER, BOTTLE).in("chemicals/calcium_chloride", 1)
            .sout("candied_apple_slices|candied", 4).quality(CRISP, CANDIED_COLOR, SORBATE).add("candied_apple_slices_candied");
        simmer().semi("candied_apple_slices|candied", 4).sout("candied_apple_slices|sugar_infused", 4).add("candied_apple_slices_infused");
        dry().semi("candied_apple_slices|sugar_infused", 4).sout("candied_apple_slices|bulk", 1).add("candied_apple_slices_bulk");
        pack("candied_apple_slices", "candied_apple_slices|bulk", 4, PAPER_BAG);
        // 3.9 candied citrus peel: boiled to take the bitterness out, then as 3.8 (its quality items 同 3.8)
        boil().in("materials/citrus_peel", 4).fin(WATER, BOTTLE).sout("candied_citrus_peel|debittered", 4).add("candied_citrus_peel_debittered");
        blend().semi("candied_citrus_peel|debittered", 4).in(SUGAR, 2).fin(WATER, BOTTLE).sout("candied_citrus_peel|candied", 4)
            .quality(CRISP, CANDIED_COLOR, SORBATE).add("candied_citrus_peel_candied");
        simmer().semi("candied_citrus_peel|candied", 4).sout("candied_citrus_peel|sugar_infused_peel", 4).add("candied_citrus_peel_infused");
        dry().semi("candied_citrus_peel|sugar_infused_peel", 4).sout("candied_citrus_peel|bulk", 1).add("candied_citrus_peel_bulk");
        pack("candied_citrus_peel", "candied_citrus_peel|bulk", 4, PAPER_BAG);
        // 3.10 preserved plum: the salted plum desalted in water, dried, seasoned, dried again
        r(EXTRACTING).in("materials/salted_plum", 4).fin(WATER, B).sout("preserved_plum|desalted", 4).tier(0).add("preserved_plum_desalted");
        dry().semi("preserved_plum|desalted", 4).sout("preserved_plum|dried_blank", 4).add("preserved_plum_dried_blank");
        blend().semi("preserved_plum|dried_blank", 4).in(SUGAR, 1).in(SALT, 1).sout("preserved_plum|seasoned_fish", 4)
            .quality("taste:sweetener", SORBATE).add("preserved_plum_seasoned");
        dry().semi("preserved_plum|seasoned_fish", 4).sout("preserved_plum|bulk", 1).add("preserved_plum_bulk");
        pack("preserved_plum", "preserved_plum|bulk", 4, PAPER_BAG);
    }

    /** foods/19 §3.11–3.12: in syrup, canned, a water bath (high acid, T0 pots). */
    private void fruitCans() {
        fruitCan("canned_apple", APPLE_SLICES);
        fruitCan("canned_berries", SWEET_BERRIES);
    }

    private void fruitCan(String product, String fruit) {
        blend().in(fruit, 4).in(SUGAR, 1).fin(WATER, 500).sout(product + "|mix", 4).quality(CRISP, BROWNING, "preservation")
            .add(product + "_mix");
        step(PACKAGING, null).semi(product + "|mix", 4).in(TIN_CAN, 1).sout(product + "|canned", 1).add(product + "_canned");
        waterBath(product);
    }

    // ---- §4 vegetables ----

    /** foods/19 §4.1–4.6: salted, pickled and fermented vegetables. */
    private void pickles() {
        // 4.1 Sichuan pickles: cut, salted in brine, fermented sealed on the lactic culture, jarred
        step(CUTTING, "slicing").in(MUSTARD_GREEN, 2).in("materials/radish", 1).in(CABBAGE, 1).tool(KNIFE)
            .sout("sichuan_pickles|cleaned", 4).add("sichuan_pickles_cleaned");
        marinate().semi("sichuan_pickles|cleaned", 4).fin("brine", 500).sout("sichuan_pickles|salt_cured", 4).add("sichuan_pickles_salt_cured");
        ferment().semi("sichuan_pickles|salt_cured", 4).fin(WATER, 500).in("materials/ginger", 1).cat(LACTIC_CULTURE, CULTURE_RUNS)
            .airtight().sout("sichuan_pickles|pickled", 4).add("sichuan_pickles_pickled");
        pack("sichuan_pickles", "sichuan_pickles|pickled", 4, GLASS_JAR);
        // 4.2 suancai: cabbage cut, salted, fermented sealed
        step(CUTTING, "slicing").in(CABBAGE, 4).tool(KNIFE).sout("suancai|cleaned", 4).add("suancai_cleaned");
        marinate().semi("suancai|cleaned", 4).in(SALT, 1).sout("suancai|salt_cured", 4).add("suancai_salt_cured");
        ferment().semi("suancai|salt_cured", 4).fin(WATER, 500).cat(LACTIC_CULTURE, CULTURE_RUNS).airtight().out("suancai", 4).add("suancai");
        // 4.3 zhacai: air-dried, salted, pressed (no liquid kept), spiced, aged, jarred
        dry().in(MUSTARD_GREEN, 4).sout("zhacai|air_dried_head", 4).add("zhacai_air_dried");
        marinate().semi("zhacai|air_dried_head", 4).in(SALT, 2).sout("zhacai|salt_cured", 4).add("zhacai_salt_cured");
        r(PRESSING).semi("zhacai|salt_cured", 4).sout("zhacai|pressed", 4).manual(4).tier(0).add("zhacai_pressed");
        blend().semi("zhacai|pressed", 4).in(SALT, 1).in("foods/five_spice_powder", 1).sout("zhacai|seasoned_mash", 4)
            .quality("taste", SORBATE, "state").add("zhacai_seasoned");
        age().semi("zhacai|seasoned_mash", 4).sout("zhacai|bulk", 4).add("zhacai_bulk");
        pack("zhacai", "zhacai|bulk", 4, GLASS_JAR);
        // 4.4 xuecai: mustard greens salted (yellowing merged in)
        marinate().in(MUSTARD_GREEN, 4).in(SALT, 1).out("xuecai", 4).add("xuecai");
        // 4.5 pickled cucumber: in vinegar, jarred, a water bath (high acid)
        marinate().in("materials/cucumber", 4).fin(VINEGAR, 500).in(SALT, 1).sout("pickled_cucumber|vinegar_cured", 4)
            .add("pickled_cucumber_vinegar_cured");
        step(PACKAGING, null).semi("pickled_cucumber|vinegar_cured", 4).in(GLASS_JAR, 1).sout("pickled_cucumber|canned", 1)
            .add("pickled_cucumber_canned");
        pasteurize().semi("pickled_cucumber|canned", 1).out("pickled_cucumber", 1).add("pickled_cucumber");
        // 4.6 pickled beetroot: boiled first, then in sweetened vinegar, jarred
        boil().in("materials/beetroot", 4).fin(WATER, 500).sout("pickled_beetroot|cooked_beet", 4).add("pickled_beetroot_cooked");
        marinate().semi("pickled_beetroot|cooked_beet", 4).fin(VINEGAR, 500).in(SUGAR, 1).in(SALT, 1)
            .sout("pickled_beetroot|vinegar_cured", 4).add("pickled_beetroot_vinegar_cured");
        pack("pickled_beetroot", "pickled_beetroot|vinegar_cured", 4, GLASS_JAR);
    }

    /** foods/19 §4.7–4.10. */
    private void vegetables() {
        // 4.7 sweet and sour carrot
        step(CUTTING, "slicing").in(CARROT, 4).tool(KNIFE).sout("sweet_sour_carrot|carrot_sticks", 4).add("sweet_sour_carrot_sticks");
        marinate().semi("sweet_sour_carrot|carrot_sticks", 4).fin(VINEGAR, 500).in(SUGAR, 2).in(SALT, 1).out("sweet_sour_carrot", 4)
            .add("sweet_sour_carrot");
        // 4.8 carrot puree: boiled, pulped, canned, retorted under pressure (low acid, T2)
        boil().in(CARROT, 4).fin(WATER, 500).sout("carrot_puree|cooked_carrot", 4).add("carrot_puree_cooked");
        r(GRINDING).mode("wet_grinding").semi("carrot_puree|cooked_carrot", 4).sout("carrot_puree|vegetable_pulp", 4)
            .add("carrot_puree_pulp");
        step(PACKAGING, null).semi("carrot_puree|vegetable_pulp", 4).in(TIN_CAN, 1).sout("carrot_puree|canned", 1).add("carrot_puree_canned");
        retort("carrot_puree");
        // 4.9 canned vegetables: cut, boiled with salt, canned, retorted (low acid, T2)
        step(CUTTING, "slicing").in(CARROT, 2).in("materials/potato", 1).in("materials/soybean", 1).tool(KNIFE)
            .sout("canned_vegetables|vegetable_chunks", 4).add("canned_vegetables_chunks");
        boil().semi("canned_vegetables|vegetable_chunks", 4).in(SALT, 1).fin(WATER, 500).sout("canned_vegetables|cooked_vegetables", 4)
            .add("canned_vegetables_cooked");
        step(PACKAGING, null).semi("canned_vegetables|cooked_vegetables", 4).in(TIN_CAN, 1).sout("canned_vegetables|canned", 1)
            .add("canned_vegetables_canned");
        retort("canned_vegetables");
        // 4.10 dehydrated vegetables: cut, blanched, dried, bagged
        step(CUTTING, "slicing").in(CARROT, 2).in(CABBAGE, 2).tool(KNIFE).sout("dehydrated_vegetables|vegetable_slices", 4)
            .add("dehydrated_vegetables_slices");
        boil().semi("dehydrated_vegetables|vegetable_slices", 4).fin(WATER, BOTTLE).sout("dehydrated_vegetables|blanched_slices", 4)
            .add("dehydrated_vegetables_blanched");
        dry().semi("dehydrated_vegetables|blanched_slices", 4).sout("dehydrated_vegetables|bulk", 1).add("dehydrated_vegetables_bulk");
        pack("dehydrated_vegetables", "dehydrated_vegetables|bulk", 4, PAPER_BAG);
    }
}
