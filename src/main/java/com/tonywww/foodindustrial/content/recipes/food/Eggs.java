package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;

/**
 * Eggs and egg products (GB 2760 E 10 蛋及蛋制品; foods.json {@code eggs}): foods/16 §5 – the preserved eggs, the braised and
 * soy-marinated eggs, egg pudding and egg white powder. The boiled egg, raw salted egg and egg custard mix they share are
 * in {@link Intermediates}; the braised, tea and ramen eggs carry a nitrite mistaken for salt in from their soy sauce or
 * master stock (foods/16 §8, I45).
 */
public final class Eggs extends FoodSteps {
    private Eggs(RecipeGen.Output out) {
        super(out, "food/eggs");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new Eggs(out).generate());
    }

    private void generate() {
        // The R25 steps carry no sealing or cooling: the fermentation vat and the aging cellar offer neither (2026-12-08 user,
        // as I47 did for the koji room and the dark soy sauce)
        // 5.1 century egg: duck or hen eggs in lime, soda ash, salt and plant ash (mixing the mud, coating and aging merged in)
        marinate().in(POULTRY_EGGS, 8).in("chemicals/quicklime", 1).in("chemicals/soda_ash", 1).in(SALT, 1).in("chemicals/wood_ash", 2)
            .fin(WATER, BOTTLE).out("century_egg", 8).add("century_egg");
        // 5.2 salted egg: the raw salted egg boiled
        boil().in("materials/raw_salted_egg", 4).fin(WATER, B).out("salted_egg", 4).add("salted_egg");
        // 5.3 braised egg: in the master stock (batch 1), its colour carried in (shelling and steeping merged in)
        braise().in("materials/boiled_egg", 4).fin("master_stock", B).out("braised_egg", 4).add("braised_egg");
        // 5.4 tea egg: black tea and a soy sauce (cracking the shells and steeping merged in)
        braise().in("materials/boiled_egg", 4).in("materials/black_tea", 1).fin("foods/soy_sauce", BOTTLE).fin(WATER, 750).out("tea_egg", 4)
            .add("tea_egg");
        // 5.5 wine-preserved egg: in the vinasse of the huangjiu (brought forward, I55; cracking and aging merged in)
        marinate().in(POULTRY_EGGS, 8).in("materials/vinasse", 4).in(SALT, 1).out("wine_preserved_egg", 8).add("wine_preserved_egg");
        // 5.6 ramen egg: boiled soft with ice for the ice bath, marinated in soy sauce and sugar (no mirin in this mod)
        boil().in(EGG, 4).fin(WATER, B).in("materials/ice", 1).sout("ramen_egg|soft_boiled", 4).add("ramen_egg_soft_boiled");
        marinate().semi("ramen_egg|soft_boiled", 4).fin("foods/soy_sauce", BOTTLE).in(SUGAR, 1).fin(WATER, BOTTLE).out("ramen_egg", 4)
            .add("ramen_egg");
        // 5.7 egg pudding: the custard mix jarred first, then steamed in the jar (foods/15 §7 #8)
        r(PACKAGING).fin("egg_custard_mix", BOTTLE).in(GLASS_JAR, 1).sout("egg_pudding|raw", 1).add("egg_pudding_raw");
        bench.of(PACKAGING).in(NS + ":egg_custard_mix_bucket", 1).in(GLASS_JAR, 4).sout("egg_pudding|raw", 4).add("egg_pudding_raw");
        steam().semi("egg_pudding|raw", 1).out("egg_pudding", 1).add("egg_pudding");
        // 5.8 egg white powder: desugared on brewer's yeast, spray dried (T3; the dry-heat pasteurizing merged in), bagged
        ferment().in("materials/egg_white", 8).cat(YEAST, CULTURE_RUNS).fout("egg_white_powder_desugared", B).add("egg_white_powder_desugared");
        sprayDry().fin("egg_white_powder_desugared", B).sout("egg_white_powder|powder", 1).add("egg_white_powder_powder");
        pack("egg_white_powder", "egg_white_powder|powder", 1, PAPER_BAG);
        logMachineOnly();
    }
}
