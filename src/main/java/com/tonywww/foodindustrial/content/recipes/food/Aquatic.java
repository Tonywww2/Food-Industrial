package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.material.tags.ModTags;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CURING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CUTTING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.FORMING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.SEPARATING;

/** Fish, shellfish and aquatic products (foods/18). */
final class Aquatic extends FoodSteps {
    private static final String FISH = "materials/raw_fish";
    private static final String COD = "materials/raw_cod";
    private static final String SALMON = "materials/raw_salmon";
    private static final String SHRIMP = "materials/shrimp";
    private static final String SURIMI = "materials/surimi";

    private Aquatic(RecipeGen.Output out) {
        super(out, "food/aquatic");
    }

    static void bootstrap() {
        ModTags.extra(COD, "minecraft:cod");
        ModTags.extra(COD, "#forge:raw_fishes/cod", "#c:foods/raw_cod");
        ModTags.extra(SALMON, "minecraft:salmon");
        ModTags.extra(SALMON, "#forge:raw_fishes/salmon", "#c:foods/raw_salmon");
        RecipeGen.register(out -> new Aquatic(out).generate());
    }

    private void generate() {
        // At the workbench the second product occupies the fish or shrimp slot. The knife stays in its own slot.
        step(CUTTING, "slicing").in(FISH, 1).tool(KNIFE).out("fish_fillet", 1).byproduct("fish_skin").add("fish_fillet");
        step(CUTTING, "slicing").in(SHRIMP, 1).tool(KNIFE).out("peeled_shrimp", 1).byproduct("crustacean_shell").add("peeled_shrimp");
        step(CUTTING, "chopping").in("materials/fish_fillet", 4).fin(WATER, B).tool(KNIFE).out("surimi", 3).add("surimi");
        surimiProducts();
        preservedFish();
        seasonings();
        cans();
        cookedFish();
        logMachineOnly();
    }

    private void surimiProducts() {
        step(MIXING, "whipping").in(SURIMI, 4).in(STARCH, 1).in(SALT, 1).in(SUGAR, 1).in("materials/ice", 1).in("materials/egg_white", 1)
            .sout("fish_balls|fish_paste", 4).quality("state:humectant,thickener").add("fish_balls_fish_paste");
        step(FORMING, "molding").semi("fish_balls|fish_paste", 4).sout("fish_balls|raw_balls", 4).add("fish_balls_raw_balls");
        boil().semi("fish_balls|raw_balls", 4).fin(WATER, BOTTLE).out("fish_balls", 8).add("fish_balls");

        step(MIXING, "blending").in(SURIMI, 4).in(STARCH, 1).in(SALT, 1).in(SUGAR, 1).in("materials/ice", 1)
            .sout("crab_sticks|mix", 4).quality("color:colorant", "state:thickener,humectant", "taste:savory_flavoring").add("crab_sticks_mix");
        step(FORMING, "sheeting").semi("crab_sticks|mix", 4).sout("crab_sticks|slice", 4).add("crab_sticks_slice");
        steam().semi("crab_sticks|slice", 4).sout("crab_sticks|cooked_sheet", 4).add("crab_sticks_cooked_sheet");
        step(FORMING, "molding").semi("crab_sticks|cooked_sheet", 4).out("crab_sticks", 8).add("crab_sticks");

        step(MIXING, "blending").in(SURIMI, 4).in(EGG, 1).in(STARCH, 1).in(SALT, 1).in(SUGAR, 1).fin("light_soy_sauce", BOTTLE)
            .sout("fish_tofu|mix", 4).quality("state:thickener").add("fish_tofu_mix");
        steam().semi("fish_tofu|mix", 4).sout("fish_tofu|fish_cake", 4).add("fish_tofu_cake");
        fry().semi("fish_tofu|fish_cake", 4).fin(COOKING_OIL, BOTTLE).out("fish_tofu", 8).add("fish_tofu");
    }

    private void preservedFish() {
        step(MIXING, "blending").in(COD, 4).in(SALT, 1).sout("salted_fish|salted", 4).quality().add("salted_fish_salted");
        marinate().semi("salted_fish|salted", 4).sout("salted_fish|cured", 4).add("salted_fish_cured");
        dry().semi("salted_fish|cured", 4).sout("salted_fish|raw", 4).add("salted_fish_raw");
        steam().semi("salted_fish|raw", 4).out("salted_fish", 4).add("salted_fish");

        dry().in(COD, 4).sout("stockfish|raw", 1).add("stockfish_raw");
        boil().semi("stockfish|raw", 1).fin(WATER, BOTTLE).out("stockfish", 1).add("stockfish");

        step(MIXING, "blending").in(SALMON, 4).in(SALT, 1).in(SUGAR, 1).sout("gravlax|salted", 4).quality().add("gravlax_salted");
        marinate().semi("gravlax|salted", 4).out("gravlax", 4).add("gravlax");
        smoke(false).in("foods/gravlax", 4).out("smoked_salmon", 4).add("smoked_salmon");
    }

    private void seasonings() {
        ferment().in(FISH, 4).fin("brine", B).airtight().fout("fish_sauce_mash", B).add("fish_sauce_mash");
        r(SEPARATING).fin("fish_sauce_mash", B).fout("fish_sauce", 750).tier(0).add("fish_sauce");
        fill("fish_sauce", GLASS_BOTTLE);

        r(GRINDING).in(SHRIMP, 4).sout("shrimp_paste|ground_shrimp", 4).manual(GRIND).tier(0).add("shrimp_paste_ground");
        step(MIXING, "blending").semi("shrimp_paste|ground_shrimp", 4).in(SALT, 1)
            .sout("shrimp_paste|mash", 4).quality().add("shrimp_paste_mash");
        r(CURING).mode("aging").tier(0).semi("shrimp_paste|mash", 4).sout("shrimp_paste|bulk", 4).add("shrimp_paste_bulk");
        pack("shrimp_paste", "shrimp_paste|bulk", 4, GLASS_JAR);
    }

    private void cans() {
        step(PACKAGING, null).in(SALMON, 4).in(SALT, 1).in(TIN_CAN, 1).sout("canned_fish|canned", 1).add("canned_fish_canned");
        retort("canned_fish");

        step(MIXING, "blending").in(FISH, 4).in(SALT, 1).fin(SOY_SAUCE, BOTTLE).in(SUGAR, 1)
            .sout("fried_dace_black_bean|seasoned_fish", 4).quality("taste:flavor_enhancer").add("fried_dace_black_bean_seasoned");
        fry().semi("fried_dace_black_bean|seasoned_fish", 4).fin(COOKING_OIL, BOTTLE)
            .sout("fried_dace_black_bean|fried_fish", 4).add("fried_dace_black_bean_fried");
        step(PACKAGING, null).semi("fried_dace_black_bean|fried_fish", 4).in("foods/douchi", 2).fin(COOKING_OIL, BOTTLE)
            .in(TIN_CAN, 1).sout("fried_dace_black_bean|canned", 1).add("fried_dace_black_bean_canned");
        retort("fried_dace_black_bean");
    }

    private void cookedFish() {
        step(MIXING, "blending").in(COD, 4).in(FLOUR, 1).in(STARCH, 1).in(SALT, 1).fin(WATER, BOTTLE)
            .sout("sweet_sour_fish|battered_fish", 4).quality().add("sweet_sour_fish_battered");
        fry().semi("sweet_sour_fish|battered_fish", 4).fin(COOKING_OIL, BOTTLE)
            .sout("sweet_sour_fish|fried_pieces", 4).add("sweet_sour_fish_fried");
        simmer().semi("sweet_sour_fish|fried_pieces", 4).fin("ketchup", BOTTLE).fin("foods/vinegar", BOTTLE)
            .in(SUGAR, 1).in(STARCH, 1).out("sweet_sour_fish", 4).add("sweet_sour_fish");

        boil().in("materials/fish_skin", 4).fin(WATER, B).sout("fish_skin_jelly|gelatin_stock", 4).add("fish_skin_jelly_stock");
        chill().semi("fish_skin_jelly|gelatin_stock", 4).out("fish_skin_jelly", 4).add("fish_skin_jelly");
    }
}
