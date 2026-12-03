package com.tonywww.foodindustrial.content.recipes.chemical;

/**
 * The entry of the chemical recipes: registers their generators. Called during mod construction by the recipes'
 * entry ({@code content.recipes.Recipes}).
 */
public final class Chemicals {
    private Chemicals() {
    }

    /** Registers the generators of the basic chemicals and shared intermediates. */
    public static void bootstrap() {
        Inorganics.bootstrap();
        Organics.bootstrap();
        Petrochemicals.bootstrap();
        Aromatics.bootstrap();
        Catalysts.bootstrap();
    }
}
