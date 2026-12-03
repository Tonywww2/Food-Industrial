package com.tonywww.foodindustrial.core.quality;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.material.MaterialDef;
import com.tonywww.foodindustrial.core.material.MaterialTable;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.item.PlatformItemData;
import com.tonywww.foodindustrial.platform.item.PlatformItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Flavourings on stacks (I48, foods/11), which the recipe and machine framework read and write: the flavouring item of
 * each flavour type (registered by the content, {@code content.food.flavor.Flavorings}), the type of an item, id or
 * premix fluid, the dosage form as item data, and the flavour groups of the 1,885 flavouring materials (foods/12, read
 * from {@value #RESOURCE}, {@code tools/export/flavor_notes.py}).
 * <p>
 * A material in several groups makes the flavouring of the type its device is set to (I48, 2026-11-19, user); the crafting
 * table and a device left on "automatic" take the first group the table lists for the first flavouring material among
 * the inputs ({@link #autoType}).
 */
public final class Flavors {
    private static final String NS = ModInfo.MOD_ID;
    public static final String RESOURCE = "/foodindustrial/flavor_notes.json";
    /** Item data key of the dosage form. */
    public static final String DATA = "flavoring";

    private static final Map<FlavorType, Supplier<Item>> ITEMS = new EnumMap<>(FlavorType.class);
    /** Material (plain id) → its flavour groups in table order; materials without a group map to an empty list. */
    private static final Map<String, List<FlavorType>> GROUPS = load();
    /** Tag (full id) → flavouring material (plain id) of the material table's category {@code flavor}; built when first asked. */
    private static Map<String, String> materialOfTag;

    private Flavors() {
    }

    private static Map<String, List<FlavorType>> load() {
        try (InputStream in = Flavors.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("Missing " + RESOURCE + "; run tools/fi.py export flavor-notes");
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            Map<String, List<FlavorType>> groups = new LinkedHashMap<>();
            for (JsonElement element : root.getAsJsonArray("flavors")) {
                JsonObject flavor = element.getAsJsonObject();
                List<FlavorType> types = new ArrayList<>();
                for (JsonElement group : flavor.getAsJsonArray("groups")) {
                    FlavorType type = FlavorType.byId(group.getAsString());
                    if (type == null) {
                        throw new IllegalStateException("Unknown flavour type " + group + " in " + RESOURCE);
                    }
                    types.add(type);
                }
                groups.put(flavor.get("id").getAsString(), List.copyOf(types));
            }
            return Collections.unmodifiableMap(groups);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + RESOURCE, e);
        }
    }

    // ---- items ----

    /** Sets the flavouring item of {@code type}; called by the content when it registers the items. */
    public static void bind(FlavorType type, Supplier<Item> item) {
        ITEMS.put(type, item);
    }

    public static Item item(FlavorType type) {
        return ITEMS.get(type).get();
    }

    /** The type of a flavouring item, or {@code null}. */
    @Nullable
    public static FlavorType type(Item item) {
        for (Map.Entry<FlavorType, Supplier<Item>> entry : ITEMS.entrySet()) {
            if (entry.getValue().get() == item) {
                return entry.getKey();
            }
        }
        return null;
    }

    /** The type of a flavouring by its id ({@code <type>_flavoring}, with or without the namespace), or {@code null}. */
    @Nullable
    public static FlavorType typeOfId(@Nullable String id) {
        if (id == null) {
            return null;
        }
        String plain = id.startsWith(NS + ":") ? id.substring(NS.length() + 1) : id;
        return plain.endsWith("_flavoring") ? FlavorType.byId(plain.substring(0, plain.length() - "_flavoring".length())) : null;
    }

    /** The type of the coarse emulsion fluid of a type ({@link FlavorType#premixId}), or {@code null}. */
    @Nullable
    public static FlavorType typeOfPremix(Fluid fluid) {
        String id = PlatformTags.fluidId(fluid);
        String plain = id.startsWith(NS + ":") ? id.substring(NS.length() + 1) : id;
        return plain.endsWith("_flavoring_premix") ? FlavorType.byId(plain.substring(0, plain.length() - "_flavoring_premix".length())) : null;
    }

    /** The dosage form of a flavouring stack, or {@code null}. */
    @Nullable
    public static DosageForm form(ItemStack stack) {
        if (stack.isEmpty() || type(stack.getItem()) == null) {
            return null;
        }
        return DosageForm.byId(PlatformItemData.getString(stack, DATA, "form"));
    }

    /** {@code count} flavourings of {@code type} in {@code form}. */
    public static ItemStack stack(FlavorType type, DosageForm form, int count) {
        return withForm(new ItemStack(item(type), count), form);
    }

    /** Writes the dosage form onto a flavouring stack (and picks its model); returns the stack. */
    public static ItemStack withForm(ItemStack stack, DosageForm form) {
        PlatformItemData.putString(stack, DATA, "form", form.id());
        PlatformItems.setModelVariant(stack, form.variant());
        return stack;
    }

    // ---- flavour groups ----

    /** Every flavouring material (plain id) with its flavour groups, in the table's order. */
    public static Map<String, List<FlavorType>> notes() {
        return GROUPS;
    }

    /** The flavour groups of a flavouring material (plain id), in the table's order; empty when it is only a secondary note. */
    public static List<FlavorType> groups(@Nullable String material) {
        return material == null ? List.of() : GROUPS.getOrDefault(material, List.of());
    }

    /** Whether {@code material} (plain id) is one of the flavouring materials of tables B.2 and B.3. */
    public static boolean isNote(@Nullable String material) {
        return material != null && GROUPS.containsKey(material);
    }

    /**
     * The flavouring material (plain id, material table category {@code flavor}, foods/11 §1) whose tag is {@code tag} (a
     * full id, with or without {@code #}), or {@code null}: a finished product's recipe must not take one, only a flavouring.
     */
    @Nullable
    public static String flavorMaterialOfTag(String tag) {
        if (materialOfTag == null) {
            Map<String, String> map = new HashMap<>();
            for (MaterialDef def : MaterialTable.load()) {
                if ("flavor".equals(def.category())) {
                    map.put(NS + ":" + def.tag(), def.id());
                }
            }
            materialOfTag = map;
        }
        return materialOfTag.get(tag.startsWith("#") ? tag.substring(1) : tag);
    }

    /**
     * The type made on "automatic" and on the crafting table: the first group of the first flavouring material with a
     * group among {@code materials} (in input order), or {@code null}.
     */
    @Nullable
    public static FlavorType autoType(List<String> materials) {
        for (String material : materials) {
            List<FlavorType> groups = groups(material);
            if (!groups.isEmpty()) {
                return groups.get(0);
            }
        }
        return null;
    }
}
