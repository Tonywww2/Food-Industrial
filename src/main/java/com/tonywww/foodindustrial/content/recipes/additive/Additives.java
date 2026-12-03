package com.tonywww.foodindustrial.content.recipes.additive;

/**
 * The entry of the additive recipes: registers their generators, one class per GB 2760 function class (appendix D),
 * the nutrients split into vitamins, minerals and other nutrients (GB 14880), and the optional refining. Called during
 * mod construction by the recipes' entry ({@code content.recipes.Recipes}).
 */
public final class Additives {
    private Additives() {
    }

    /** Registers the generators of the additive routes, in the order of GB 2760 appendix D. */
    public static void bootstrap() {
        AcidityRegulators.bootstrap();
        Anticaking.bootstrap();
        Antifoaming.bootstrap();
        Antioxidants.bootstrap();
        Bleaching.bootstrap();
        Leavening.bootstrap();
        GumBase.bootstrap();
        Colorants.bootstrap();
        ColorRetention.bootstrap();
        Emulsifiers.bootstrap();
        Enzymes.bootstrap();
        FlavorEnhancers.bootstrap();
        FlourTreatment.bootstrap();
        Glazing.bootstrap();
        Humectants.bootstrap();
        Vitamins.bootstrap();
        Minerals.bootstrap();
        OtherNutrients.bootstrap();
        Preservatives.bootstrap();
        Stabilizers.bootstrap();
        Sweeteners.bootstrap();
        Thickeners.bootstrap();
        Flavorings.bootstrap();
        ProcessingAids.bootstrap();
        Others.bootstrap();
        Refining.bootstrap();
    }
}
