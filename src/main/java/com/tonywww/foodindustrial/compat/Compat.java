package com.tonywww.foodindustrial.compat;

import com.tonywww.foodindustrial.compat.external.Integrations;
import com.tonywww.foodindustrial.compat.guide.ManualBook;
import com.tonywww.foodindustrial.core.datagen.Generators;

/** The catalogue of the version-independent compatibility modules, one line each; started after the content. */
public final class Compat {
    private Compat() {
    }

    /** Called once by {@code FoodIndustrial.init()} during mod construction, after the content catalogue. */
    public static void bootstrap() {
        ManualBook.bootstrap();
        Integrations.bootstrap();
        JeiCounts.bootstrap();
        generators();
    }

    /** The compatibility modules' data generators ({@link Generators}), after the content's: the Patchouli book. */
    private static void generators() {
        Generators.add("manual_book", ManualBook::generate);
    }
}
