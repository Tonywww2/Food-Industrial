package com.tonywww.foodindustrial.content.material.data;

import com.tonywww.foodindustrial.content.material.ModMaterials;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

/** Generated assets of the materials: item models (and 26.1 item definitions), fluid block states and models. */
public final class MaterialData {
    private MaterialData() {
    }

    /** Write descriptions alongside the models so the game only needs the generated language keys. */
    public static void generate(PlatformDatagen.Sink sink) {
        var descriptions = MaterialDescriptions.load(ModMaterials.all().stream().map(ModMaterials.Entry::def).toList());
        for (ModMaterials.Entry entry : ModMaterials.all()) {
            String id = entry.def().id();
            var description = descriptions.get(id);
            Lang.add(Lang.description(id), description.zh(), description.en());
            if (entry.item() != null) {
                Models.generatedItem(sink, id);
            } else if (entry.fluid().block() != null) {
                Models.fluidBlock(sink, id);
            }
        }
    }
}
