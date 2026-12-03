package com.tonywww.foodindustrial.content.world;

import com.tonywww.foodindustrial.content.world.interaction.WorldInteractions;

/**
 * The entry of the module {@code content.world}: the world blocks with the plants and animals of the world sources
 * ({@link ModWorldBlocks}) and the world interactions ({@link WorldInteractions}). The content catalogue starts the two
 * parts at their places in the registration order: the blocks right after the materials, the interactions last, after
 * the content's recipes.
 */
public final class World {
    private World() {
    }

    /** Registers the world blocks and the world sources. Called by the content catalogue during mod construction. */
    public static void bootstrap() {
        ModWorldBlocks.bootstrap();
    }

    /**
     * Registers the world interactions (the knife, the fluid bottle, their recipe types and hooks). Called by the content
     * catalogue during mod construction, after the content's recipes.
     */
    public static void afterRecipes() {
        WorldInteractions.bootstrap();
    }
}
