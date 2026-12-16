package com.tonywww.foodindustrial.content.world.source;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.core.gui.RecipeInfo;
import com.tonywww.foodindustrial.platform.world.PlatformAnimals;

import java.util.Locale;
import java.util.stream.Collectors;

/**
 * The animals of I44 (user 2026-11-19: 兽类新增生物): the civet on the ocelot's body (jungles and savannas, drops
 * civet musk), the beaver on the fox's body (swamps and rivers, drops castoreum) and the duck on the chicken's body
 * (swamps and rivers, drops raw duck, lays duck eggs; foods/23). Their loot tables and biome spawns are data
 * ({@code AnimalData}). Spawn weights and group sizes follow the I44 generation list.
 */
final class SourceAnimals {
    private static final String NS = ModInfo.MOD_ID;

    private SourceAnimals() {
    }

    static void bootstrap() {
        for (SourceTable.Animal animal : SourceTable.get().animals()) {
            String lays = animal.lays();
            PlatformAnimals.register(animal.id(), PlatformAnimals.Body.valueOf(animal.body()), lays == null ? null : () -> SourceBlocks.item(lays));
            Lang.add("entity." + NS + "." + animal.id(), animal.zh(), animal.en());
            var habitats = animal.biomes().stream().map(SourceTable.get().biomes()::get).toList();
            String whereZh = habitats.stream().map(SourceTable.Biomes::zh).collect(Collectors.joining("和"));
            String whereEn = habitats.stream().map(SourceTable.Biomes::en).collect(Collectors.joining(" and "));
            String name = animal.en().toLowerCase(Locale.ROOT);
            RecipeInfo.page(animal.drop().item(), animal.zh() + "栖息在" + whereZh + "，击杀后可获得", "Dropped by " + name
                + "s, found in " + whereEn);
            if (lays != null) {
                RecipeInfo.page(lays, animal.zh() + "栖息在" + whereZh + "，成年后会定期下蛋", "Laid by grown " + name
                    + "s, found in " + whereEn);
            }
        }
    }
}
