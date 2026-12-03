package com.tonywww.foodindustrial.content.material;

import com.tonywww.foodindustrial.content.material.tags.ModTags;

/**
 * The entry of the module {@code content.material}: the material items and fluids of the material table
 * ({@link ModMaterials}) and their tags ({@link ModTags}). The content catalogue starts it first, as every other
 * content module may use the materials.
 */
public final class Materials {
    private Materials() {
    }

    /** Registers the materials, then hooks their tags. Called once by the content catalogue during mod construction. */
    public static void bootstrap() {
        ModMaterials.bootstrap();
        ModTags.bootstrap();
    }
}
