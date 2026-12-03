package com.tonywww.foodindustrial.content.food.flavor;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.quality.DosageForm;
import com.tonywww.foodindustrial.core.quality.FlavorType;
import com.tonywww.foodindustrial.core.quality.Flavors;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.content.food.flavor.client.FlavoringClient;
import com.tonywww.foodindustrial.content.material.ModMaterials;
import com.tonywww.foodindustrial.content.material.tags.ModTags;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.PlatformRegistry;
import com.tonywww.foodindustrial.core.registry.ModCreativeTabs;
import com.tonywww.foodindustrial.core.registry.SharedTags;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The flavourings of the second batch (I48, foods/11): registers the flavourings ({@code <type>_flavoring}, one item per
 * flavour type, the dosage form as item data) and the flavour groups of the 1,885 flavouring materials (foods/12) as the
 * tags {@code flavor_notes/<type>} (main notes) and {@code flavor_notes/all} (secondary notes), each an item and a fluid
 * tag. Reading and writing flavourings on stacks, and the flavour groups themselves, are the quality mechanism's
 * ({@link Flavors}).
 */
public final class Flavorings {
    private static final String NS = ModInfo.MOD_ID;
    /** The secondary-note tags: every flavouring material. */
    public static final String ALL_NOTES = "flavor_notes/all";

    private Flavorings() {
    }

    /** Registers the items, names and tags. Called during mod construction, after the materials. */
    public static void bootstrap() {
        for (FlavorType type : FlavorType.values()) {
            Flavors.bind(type, PlatformRegistry.item(type.itemId(), new Item.Properties()));
            Lang.add(Lang.item(type.itemId()), type.zh() + "香精", type.en() + " Flavoring");
            Lang.add(type.key(), type.zh(), type.en());
            SharedTags.item(NS + ":flavorings", NS + ":" + type.itemId());
            SharedTags.item(NS + ":flavorings/" + type.id(), NS + ":" + type.itemId());
        }
        for (DosageForm form : DosageForm.values()) {
            Lang.add(form.key(), form.zh(), form.en());
        }
        Lang.add("tooltip.foodindustrial.flavoring.type", "风味类型：%s", "Flavor type: %s");
        Lang.add("tooltip.foodindustrial.flavoring.form", "剂型：%s", "Dosage form: %s");
        tags();
        ModCreativeTabs.add(ModCreativeTabs.Tab.FLAVORS, output -> {
            for (FlavorType type : FlavorType.values()) {
                for (DosageForm form : DosageForm.values()) {
                    output.accept(Flavors.stack(type, form, 1));
                }
            }
        });
        if (Platform.isPhysicalClient()) {
            FlavoringClient.bootstrap();
        }
    }

    /** {@code flavor_notes/<type>} and {@code flavor_notes/all}: items by their material tag, fluids by theirs. */
    private static void tags() {
        for (FlavorType type : FlavorType.values()) {
            ModTags.declare(type.notesTag());
        }
        ModTags.declare(ALL_NOTES);
        for (Map.Entry<String, List<FlavorType>> entry : Flavors.notes().entrySet()) {
            ModMaterials.Entry material = ModMaterials.get(entry.getKey());
            if (material == null) {
                throw new IllegalStateException("Flavouring material " + entry.getKey() + " is not registered");
            }
            String member = "#" + NS + ":" + material.def().tag();
            List<String> tags = new ArrayList<>();
            tags.add(ALL_NOTES);
            entry.getValue().forEach(type -> tags.add(type.notesTag()));
            for (String tag : tags) {
                if (material.fluid() != null) {
                    ModTags.extraFluid(tag, member);
                }
                if (material.item() != null) {
                    SharedTags.item(NS + ":" + tag, member);
                }
            }
        }
    }

    /**
     * Whether {@code material} (plain id) is a flavouring material of its own (category {@code flavor}, foods/11 §1): one
     * a finished product's recipe must not take, only a flavouring (I48). The additives that are also listed as
     * flavourings (acids, sugars, polyols) are chemicals and stay allowed.
     */
    public static boolean isFlavorMaterial(@Nullable String material) {
        if (material == null) {
            return false;
        }
        ModMaterials.Entry entry = ModMaterials.get(material);
        return entry != null && "flavor".equals(entry.def().category());
    }
}
