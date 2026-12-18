package com.tonywww.foodindustrial.core.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.ArrayList;
import java.util.List;

/**
 * The mod's damage types (data-pack damage types on every node): a generator writes its types with {@link #write}, and the
 * vanilla tag {@code minecraft:bypasses_armor} that lists all of them is written once by {@link #armorTag}, which the
 * framework's catalogue adds after every other generator. The metabolism's poisonings (I35, I45) and the toxic gas
 * (I56) use it.
 */
public final class DamageTypes {
    private static final List<String> BYPASSING_ARMOR = new ArrayList<>();

    private DamageTypes() {
    }

    /**
     * Writes the damage type {@code id} ({@code namespace:path}): death message {@code death.attack.<namespace>.<path>},
     * no scaling with difficulty, no exhaustion; it bypasses armour.
     */
    public static void write(PlatformDatagen.Sink sink, String id) {
        int colon = id.indexOf(':');
        String namespace = id.substring(0, colon);
        String path = id.substring(colon + 1);
        JsonObject type = new JsonObject();
        type.addProperty("message_id", namespace + "." + path);
        type.addProperty("scaling", "never");
        type.addProperty("exhaustion", 0.0);
        sink.json(PlatformDatagen.Kind.DATA, namespace, "damage_type/" + path, type);
        BYPASSING_ARMOR.add(id);
    }

    /** The generator of the tag {@code minecraft:bypasses_armor} with every type written before, in id order. */
    public static void armorTag(PlatformDatagen.Sink sink) {
        JsonArray values = new JsonArray();
        BYPASSING_ARMOR.stream().sorted().forEach(values::add);
        JsonObject tag = new JsonObject();
        tag.add("values", values);
        sink.json(PlatformDatagen.Kind.DATA, "minecraft", "tags/damage_type/bypasses_armor", tag);
        BYPASSING_ARMOR.clear();
    }
}
