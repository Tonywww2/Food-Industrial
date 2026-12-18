package com.tonywww.foodindustrial.core.gui;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.quality.AdditiveFunctions;
import com.tonywww.foodindustrial.core.quality.FoodQuality;
import com.tonywww.foodindustrial.core.quality.Flavors;
import com.tonywww.foodindustrial.core.quality.QualityRules;
import com.tonywww.foodindustrial.core.quality.QualitySpec;
import com.tonywww.foodindustrial.core.quality.QualityText;
import com.tonywww.foodindustrial.core.recipe.ProcessOutput;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The quality slots of an ingredient step on a recipe page (I54, foods/05 §3 "JEI 在配方页列出各评价项接受的添加剂与能达到的档"):
 * for each evaluated item the additive classes, flavourings or varieties its two slots accept and the best grade it
 * reaches ({@link QualityRules#bestGrade}), then the best grade of the product and the purity baseline of the label.
 * Shown in the tooltip of the quality icon of a process page and below the result of a crafting-table step.
 */
public final class QualityPanel {
    private static final String CLASS_KEY = "quality." + ModInfo.MOD_ID + ".class.";

    private QualityPanel() {
    }

    /** Language key of the name of additive function class {@code name} (GB 2760 appendix D). */
    public static String classKey(String name) {
        return CLASS_KEY + name;
    }

    /** The panel of {@code spec} in the ingredient step whose main product is {@code main}. */
    public static List<Component> lines(QualitySpec spec, ProcessOutput main) {
        String product = main.isSemi() ? ModInfo.MOD_ID + ":" + main.semi().substring(0, main.semi().indexOf('|')) : main.id();
        return lines(spec, product);
    }

    /** The panel of {@code spec} in the ingredient step of {@code product} (full id). */
    public static List<Component> lines(QualitySpec spec, String product) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(RecipeText.key("quality")).withStyle(ChatFormatting.GOLD));
        if (spec.items().isEmpty()) {
            lines.add(Component.translatable(RecipeText.key("quality_none")).withStyle(ChatFormatting.GRAY));
        }
        for (QualitySpec.Slot slot : spec.items()) {
            lines.add(Component.translatable(RecipeText.key("quality_item"), QualityText.item(slot.item()), accepted(slot),
                QualityText.grade(QualityRules.bestGrade(slot, product))).withStyle(ChatFormatting.GRAY));
        }
        int best = QualityRules.bestGrade(spec, product);
        MutableComponent line = Component.translatable(RecipeText.key("quality_best"), QualityText.grade(best)).withStyle(ChatFormatting.GRAY);
        if (best < FoodQuality.EXCELLENT) {
            line.append(Component.literal(" · ")).append(Component.translatable(RecipeText.key("quality_premium")));
        }
        lines.add(line);
        lines.add(Component.translatable(RecipeText.key("quality_baseline"), Component.translatable(spec.minGrade().translationKey()))
            .withStyle(ChatFormatting.DARK_GRAY));
        return lines;
    }

    /**
     * What the slots of an item take: its default classes, or the classes, flavourings and varieties the recipe names; then
     * the varieties it adds.
     */
    private static Component accepted(QualitySpec.Slot slot) {
        List<Component> names = new ArrayList<>();
        if (slot.accepts().isEmpty()) {
            for (String name : AdditiveFunctions.classesOf(slot.item())) {
                names.add(Component.translatable(classKey(name)));
            }
        } else {
            for (String entry : slot.accepts()) {
                names.add(name(entry));
            }
        }
        for (String entry : slot.also()) {
            names.add(name(entry));
        }
        MutableComponent text = Component.empty();
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                text.append(Component.translatable(RecipeText.key("list_separator")));
            }
            text.append(names.get(i));
        }
        return text;
    }

    private static Component name(String entry) {
        if (AdditiveFunctions.isClass(entry)) {
            return Component.translatable(classKey(entry));
        }
        if (Flavors.typeOfId(entry) != null) {
            return Component.translatable(Lang.item(entry));
        }
        Optional<Item> item = PlatformTags.item(ModInfo.MOD_ID + ":" + entry);
        if (item.isPresent()) {
            return new ItemStack(item.get()).getHoverName();
        }
        return PlatformTags.fluid(ModInfo.MOD_ID + ":" + entry).isPresent()
            ? Component.translatable(Lang.fluid(entry)) : Component.literal(entry);
    }

    /** The class names of the panel (language entries; GB 2760 appendix D names, English drafts). Called once by the recipe texts. */
    static void bootstrap() {
        String[][] names = {
            {"acidity_regulator", "酸度调节剂", "Acidity regulator"}, {"anticaking", "抗结剂", "Anticaking agent"},
            {"antifoaming", "消泡剂", "Antifoaming agent"}, {"antioxidant", "抗氧化剂", "Antioxidant"},
            {"bleaching", "漂白剂", "Bleaching agent"}, {"leavening", "膨松剂", "Leavening agent"},
            {"colorant", "着色剂", "Colourant"}, {"color_retention", "护色剂", "Colour retention agent"},
            {"emulsifier", "乳化剂", "Emulsifier"}, {"flavor_enhancer", "增味剂", "Flavour enhancer"},
            {"flour_treatment", "面粉处理剂", "Flour treatment agent"}, {"glazing", "被膜剂", "Glazing agent"},
            {"humectant", "水分保持剂", "Humectant"}, {"preservative", "防腐剂", "Preservative"},
            {"stabilizer", "稳定剂和凝固剂", "Stabilizer and coagulant"}, {"sweetener", "甜味剂", "Sweetener"},
            {"thickener", "增稠剂", "Thickener"}, {"other", "其他", "Other"}};
        List<String> named = new ArrayList<>();
        for (String[] row : names) {
            Lang.add(classKey(row[0]), row[1], row[2]);
            named.add(row[0]);
        }
        for (String name : AdditiveFunctions.classes()) {
            if (!named.contains(name)) {
                throw new IllegalStateException("Additive function class " + name + " has no name for the recipe pages");
            }
        }
    }
}
