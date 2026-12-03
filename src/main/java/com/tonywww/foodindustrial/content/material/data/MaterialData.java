package com.tonywww.foodindustrial.content.material.data;

import com.tonywww.foodindustrial.content.material.ModMaterials;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

/** Generated assets of the materials: item models (and 26.1 item definitions), fluid block states and models. */
public final class MaterialData {
    private MaterialData() {
    }

    /** The generator {@code materials}: a flat item model per solid material, the bucket and liquid block per fluid with a block. */
    public static void generate(PlatformDatagen.Sink sink) {
        for (ModMaterials.Entry entry : ModMaterials.all()) {
            String id = entry.def().id();
            if (entry.item() != null) {
                Models.generatedItem(sink, id);
            } else if (entry.fluid().block() != null) {
                Models.fluidBlock(sink, id);
            }
        }
    }
}
