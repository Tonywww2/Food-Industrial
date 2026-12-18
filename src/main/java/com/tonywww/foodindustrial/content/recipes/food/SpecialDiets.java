package com.tonywww.foodindustrial.content.recipes.food;

import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;

import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.DRYING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.GRINDING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.MIXING;
import static com.tonywww.foodindustrial.core.recipe.ProcessTypes.PACKAGING;

/**
 * Foods for special dietary uses (foods/21 §5): infant rice cereal and meal replacement with the vitamin-mineral premix, protein
 * powder, energy gel. A liquid dried to a powder is plain R07 from T2, without a quality penalty (2026-12-15 user); the energy gel
 * is an item only, filled at {@link #BOTTLE} mB from its gel (2026-12-15 user).
 */
final class SpecialDiets extends FoodSteps {
    private static final String PREMIX = "premix_vitamin_mineral";

    private SpecialDiets(RecipeGen.Output out) {
        super(out, "food/special_dietary");
    }

    static void bootstrap() {
        RecipeGen.register(out -> new SpecialDiets(out).generate());
    }

    private void generate() {
        // 5.1 infant rice cereal: the rice slurry (foods/08 §4.1) drum-dried to flakes, ground, fortified, bagged
        r(DRYING).fin("rice_slurry", B).sout("infant_rice_cereal|rice_flakes", 4).tier(2).add("infant_rice_cereal_flakes");
        r(GRINDING).semi("infant_rice_cereal|rice_flakes", 4).sout("infant_rice_cereal|rice_flour", 4).manual(GRIND).tier(0)
            .add("infant_rice_cereal_flour");
        step(MIXING, "blending").semi("infant_rice_cereal|rice_flour", 4).in(PREMIX, 1).sout("infant_rice_cereal|bulk", 4)
            .quality("state", "taste", "preservation").add("infant_rice_cereal_bulk");
        pack("infant_rice_cereal", "infant_rice_cereal|bulk", 4, PAPER_BAG);
        // 5.2 protein powder: whey dried (plain R07, from T2); the flavouring of the card's quality column is a quality additive
        r(DRYING).fin("whey", B).sout("protein_powder|whey_powder", 1).tier(2).add("protein_powder_whey_powder");
        step(MIXING, "blending").semi("protein_powder|whey_powder", 4).sout("protein_powder|bulk", 4).quality("taste", "state:emulsifier")
            .add("protein_powder_bulk");
        pack("protein_powder", "protein_powder|bulk", 4, PAPER_BAG);
        // 5.3 meal replacement powder: dry-blended, bagged
        step(MIXING, "blending").in(FLOUR, 2).in("foods/milk_powder", 1).in(SUGAR, 1).in(PREMIX, 1).sout("meal_replacement_powder|bulk", 4)
            .quality("taste", "state:emulsifier,thickener+galactomannan", "preservation").add("meal_replacement_powder_bulk");
        pack("meal_replacement_powder", "meal_replacement_powder|bulk", 4, PAPER_BAG);
        // 5.4 energy gel: glucose syrup (the cards' corn syrup) thickened, bagged
        blendFluid().fin(CORN_SYRUP, 750).in(STARCH, 1).in(SALT, 1).in("chemicals/citric_acid", 1).fout("energy_gel_mix", B)
            .quality("food", "taste", "state:thickener", "preservation").add("energy_gel_mix");
        r(PACKAGING).fin("energy_gel_mix", BOTTLE).in(PLASTIC_BAG, 1).out("energy_gel", 1).add("energy_gel");
        bench.of(PACKAGING).in(NS + ":energy_gel_mix_bucket", 1).in(PLASTIC_BAG, 4).out("energy_gel", 4).add("energy_gel");
        logMachineOnly();
    }
}
