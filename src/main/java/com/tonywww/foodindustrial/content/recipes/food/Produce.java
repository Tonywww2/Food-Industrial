package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.material.tags.ModTags;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CURING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SOLID_FERMENTING;

/** Fruit and vegetable products (foods/19). The two berry jams supply batch 4's flavoured yogurt. */
final class Produce extends FoodSteps {
    private Produce(RecipeGen.Output out) {
        super(out, "food/fruits_vegetables");
    }

    static void bootstrap() {
        // The general berries tag takes both berries, but these recipes must stay distinct.
        ModTags.extra("materials/sweet_berries", "minecraft:sweet_berries");
        ModTags.extra("materials/glow_berries", "minecraft:glow_berries");
        RecipeGen.register(out -> new Produce(out).generate());
    }

    private void generate() {
        berryJam("berry_jam", "materials/sweet_berries");
        berryJam("glow_berry_jam", "materials/glow_berries");
        douchi();
        logMachineOnly();
    }

    /** foods/19 §5.15, brought forward for the canned fish of foods/18 §4.8. */
    private void douchi() {
        steam().in("materials/black_soybean", 4).fin(WATER, BOTTLE).out("steamed_black_soybean", 4).add("steamed_black_soybean");
        r(SOLID_FERMENTING).in("materials/steamed_black_soybean", 4).cat("cultures/aspergillus_oryzae", CULTURE_RUNS)
            .sout("douchi|black_bean_koji", 4).tier(0).add("douchi_koji");
        marinate().semi("douchi|black_bean_koji", 4).in(SALT, 1).sout("douchi|salted_mash", 4).add("douchi_salted_mash");
        r(CURING).mode("aging").tier(0).semi("douchi|salted_mash", 4).sout("douchi|wet_douchi", 4).add("douchi_wet");
        dry().semi("douchi|wet_douchi", 4).sout("douchi|bulk", 1).add("douchi_bulk");
        pack("douchi", "douchi|bulk", 4, PAPER_BAG);
    }

    /** foods/19 §3.2–3.3: pectin is required in both mixes. */
    private void berryJam(String product, String berries) {
        step(MIXING, "blending").in(berries, 4).in(SUGAR, 2).in("chemicals/pectin", 1).sout(product + "|mix", 4)
            .quality("state:pectin", "preservation:potassium_sorbate", FRUITY).add(product + "_mix");
        simmer().semi(product + "|mix", 4).sout(product + "|bulk", 2).add(product + "_bulk");
        pack(product, product + "|bulk", 1, GLASS_JAR);
    }
}
