package com.tonywww.foodindustrial.content.food.data;

import com.tonywww.foodindustrial.core.datagen.DamageTypes;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.content.food.metabolism.Metabolism;

/** Generated data of the metabolism: the alcohol and nitrite poisoning damage types (I35, I45), which bypass armour. */
public final class MetabolismData {
    private MetabolismData() {
    }

    public static void generate(PlatformDatagen.Sink sink) {
        DamageTypes.write(sink, Metabolism.ALCOHOL_POISONING);
        DamageTypes.write(sink, Metabolism.NITRITE_POISONING);
    }
}
