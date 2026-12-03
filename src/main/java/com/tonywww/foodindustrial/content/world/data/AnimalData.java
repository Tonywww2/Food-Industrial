package com.tonywww.foodindustrial.content.world.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.content.world.source.SourceTable;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.datagen.Json;
import com.tonywww.foodindustrial.core.datagen.Loot;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

/** Generated data of the I44 animals ({@code SourceAnimals}): their loot tables and biome spawns. */
public final class AnimalData {
    private static final String NS = ModInfo.MOD_ID;

    private AnimalData() {
    }

    /** The generator {@code animals}: per animal its loot table and the loader biome modifier of its spawns. */
    public static void generate(PlatformDatagen.Sink sink) {
        for (SourceTable.Animal animal : SourceTable.get().animals()) {
            JsonArray pools = new JsonArray();
            pools.add(Loot.pool(Json.array(Loot.item(NS + ":" + animal.drop().item())), null));
            JsonObject table = new JsonObject();
            table.addProperty("type", "minecraft:entity");
            table.add("pools", pools);
            table.addProperty("random_sequence", NS + ":entities/" + animal.id());
            sink.json(PlatformDatagen.Kind.ENTITY_LOOT, NS, animal.id(), table);

            JsonObject modifier = new JsonObject();
            modifier.addProperty("type", PlatformDatagen.loaderNamespace() + ":add_spawns");
            JsonArray biomes = new JsonArray();
            for (String group : animal.biomes()) {
                SourceTable.get().biomes().get(group).biomes().forEach(biomes::add);
            }
            modifier.add("biomes", biomes);
            JsonObject spawner = new JsonObject();
            spawner.addProperty("type", NS + ":" + animal.id());
            spawner.addProperty("weight", animal.weight());
            spawner.addProperty("minCount", animal.min());
            spawner.addProperty("maxCount", animal.max());
            JsonArray spawners = new JsonArray();
            spawners.add(spawner);
            modifier.add("spawners", spawners);
            sink.json(PlatformDatagen.Kind.BIOME_MODIFIER, NS, "spawn_" + animal.id(), modifier);
        }
    }
}
