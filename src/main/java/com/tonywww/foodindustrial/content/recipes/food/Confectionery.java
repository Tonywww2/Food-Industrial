package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.content.food.SemiFinished;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.CONFECTIONERY;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;

/** Cocoa products, chocolate and confectionery (foods/20). */
final class Confectionery extends FoodSteps {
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
        logMachineOnly();
    }

    /** foods/20 §3.1–3.3: separate stages preserve the kind of chocolate through grinding, tempering and casting. */
    private void chocolate(String product, Step mix) {
        mix.in(SUGAR, 1).in("chemicals/lecithin", 1).sout(product + "|mix", 4)
            .quality("state:emulsifier", "taste:sweet_flavoring", "color").add(product + "_mix");
        r(GRINDING).semi(product + "|mix", 4).sout(product + "|chocolate_paste", 4).add(product + "_paste");
        r(CONFECTIONERY).mode("tempering").temp("heated", "cooling")
            .semi(product + "|chocolate_paste", 4).sout(product + "|tempered", 4).add(product + "_tempering");
        step(CONFECTIONERY, "depositing").semi(product + "|tempered", 1).tool("molds/chocolate_mold").out(product, 1).add(product);
    }
}
