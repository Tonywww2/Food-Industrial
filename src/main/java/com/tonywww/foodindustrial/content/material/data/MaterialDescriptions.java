package com.tonywww.foodindustrial.content.material.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tonywww.foodindustrial.core.material.MaterialDef;
import com.tonywww.foodindustrial.core.quality.FlavorType;
import com.tonywww.foodindustrial.core.quality.Flavors;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Shift text shared by material stacks, fluids and filled buckets. Read only during data generation. */
final class MaterialDescriptions {
    private static final String RESOURCE = "/foodindustrial/material_descriptions.json";

    record Text(String zh, String en) {
    }

    private MaterialDescriptions() {
    }

    static Map<String, Text> load(List<MaterialDef> materials) {
        JsonObject entries;
        try (var stream = MaterialDescriptions.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Missing " + RESOURCE);
            }
            entries = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + RESOURCE, e);
        }
        Map<String, Text> result = new HashMap<>();
        for (MaterialDef material : materials) {
            String id = material.id();
            if (entries.has(id)) {
                JsonObject row = entries.remove(id).getAsJsonObject();
                result.put(id, new Text(row.get("zh").getAsString(), row.get("en").getAsString()));
            } else if (material.category().equals("flavor") && Flavors.isNote(id)) {
                result.put(id, flavor(Flavors.groups(id)));
            } else {
                throw new IllegalStateException("Missing Shift description for " + id + " in " + RESOURCE);
            }
        }
        if (entries.size() != 0) {
            throw new IllegalStateException("Unknown materials in " + RESOURCE + ": " + entries.keySet());
        }
        return result;
    }

    /** The first group is the automatic choice. Give examples in that same order when the list is long. */
    private static Text flavor(List<FlavorType> groups) {
        if (groups.isEmpty()) {
            return new Text("调配香精时只能用作辅香", "Use as a secondary note in a flavor blend");
        }
        FlavorType first = groups.get(0);
        String zh = first.zh();
        String en = first.en().toLowerCase(Locale.ROOT);
        if (groups.size() == 2) {
            zh += "或" + groups.get(1).zh();
            en += " or " + groups.get(1).en().toLowerCase(Locale.ROOT);
        } else if (groups.size() > 2) {
            zh += "、" + groups.get(1).zh() + "等";
            en += ", " + groups.get(1).en().toLowerCase(Locale.ROOT) + " and other";
            return new Text("调配" + zh + "香精时可作主香", "Main note in " + en + " blends");
        }
        return new Text("可作" + zh + "型香精的主香", "Primary note for " + en + " blends");
    }
}
