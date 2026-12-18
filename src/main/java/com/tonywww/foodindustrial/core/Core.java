package com.tonywww.foodindustrial.core;

import com.tonywww.foodindustrial.core.datagen.DamageTypes;
import com.tonywww.foodindustrial.core.datagen.Generators;
import com.tonywww.foodindustrial.core.purity.BundledPurityRules;
import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.core.purity.PurityData;
import com.tonywww.foodindustrial.core.registry.ModCreativeTabs;
import com.tonywww.foodindustrial.core.text.ConditionVocabulary;
import com.tonywww.foodindustrial.core.text.Lang;

/**
 * The framework's catalogue: the modules of {@code core} that start before any content, one line each, in this order.
 * The framework parts that register among the content (the recipe types, the multiblock ports and machine tools, the
 * machines' data and display, the machine menus) start from the content catalogue at their place in the registration
 * order ({@code content.Content}).
 * <p>
 * The catalogue sits at the top of the framework layers (module {@code core.catalogue} of
 * {@code src/test/resources/architecture/layers.txt}), so it may start every framework module.
 */
public final class Core {
    private Core() {
    }

    /** Called once by {@code FoodIndustrial.init()} during mod construction, before the content catalogue. */
    public static void bootstrap() {
        Lang.bootstrap();
        ConditionVocabulary.bootstrap();
        Purity.bootstrap();
        ModCreativeTabs.bootstrap();
        generators();
    }

    /**
     * The framework's data generators ({@link Generators}), in the order of the data run: the purity data and the bundled
     * purity rules before every content generator; after all generators the armour tag of the damage types they wrote, and
     * the language files, when every tag is known.
     */
    private static void generators() {
        Generators.add("purity data", PurityData::generate);
        Generators.add("purity rules", BundledPurityRules::generate);
        Generators.addLast("damage types", DamageTypes::armorTag);
        Generators.addLast("lang", Lang::generate);
    }
}
