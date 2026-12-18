package com.tonywww.foodindustrial.compat;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.gui.RecipeDevices;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.recipe.DeviceSpec;
import com.tonywww.foodindustrial.core.recipe.ProcessRecipe;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import com.tonywww.foodindustrial.core.recipe.ProcessTypes;
import com.tonywww.foodindustrial.core.recipe.gen.RecipeGen;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The count check of the JEI integration (I54, additives/10 §8 检查清单): one category per recipe type and world
 * interaction, and what each shows as catalysts, from the same device list the JEI plugin reads ({@link RecipeDevices}).
 * Written to {@code jei_counts.md}; the data run fails when a recipe type has no catalyst or a machine, tool or device JEI
 * shows is the catalyst of no category.
 */
final class JeiCounts {
    private JeiCounts() {
    }

    static void bootstrap() {
        RecipeGen.addFollower(JeiCounts::write);
    }

    private static void write(PlatformDatagen.Sink sink, Map<String, ProcessRecipe> recipes) {
        List<String> problems = new ArrayList<>();
        StringBuilder rows = new StringBuilder();
        Set<String> catalysts = new LinkedHashSet<>();
        Set<String> listed = new LinkedHashSet<>();
        for (ProcessType type : ProcessTypes.recipeTypes()) {
            long count = recipes.values().stream().filter(recipe -> recipe.type() == type).count();
            List<String> items = new ArrayList<>();
            for (DeviceSpec device : RecipeDevices.of(type)) {
                listed.add(device.id());
                for (Item icon : RecipeDevices.iconItems(device)) {
                    String id = PlatformTags.itemId(icon);
                    if (!items.contains(id)) {
                        items.add(id);
                    }
                }
            }
            catalysts.addAll(items);
            if (items.isEmpty()) {
                problems.add(type.code() + " " + type.id() + " has no catalyst");
            }
            rows.append("| ").append(type.code()).append(" | ").append(type.id()).append(" | ").append(count).append(" | ")
                .append(items.size()).append(" | ").append(String.join("、", items.stream().map(JeiCounts::bare).toList())).append(" |\n");
        }
        // the world interactions and the structures, as FoodIndustrialJeiPlugin registers them
        rows.append("| W01 | block_transform | — | 0 | （硝土生成没有设备，类别图标为泥土） |\n");
        rows.append("| W02 | harvesting | — | 1 | flint_knife |\n");
        rows.append("| W03 | pumping | — | 2 | hand_seawater_pump、seawater_pump |\n");
        catalysts.add(ModInfo.MOD_ID + ":flint_knife");
        catalysts.add(ModInfo.MOD_ID + ":hand_seawater_pump");
        catalysts.add(ModInfo.MOD_ID + ":seawater_pump");
        int machines = 0;
        int multiblocks = 0;
        for (MachineDefinition machine : MachineDefinition.all()) {
            if (machine.development()) {
                continue;
            }
            machines++;
            if (machine.isMultiblock()) {
                multiblocks++;
            }
            if (!catalysts.contains(PlatformTags.itemId(machine.item())) && !machine.id().equals("seawater_pump")) {
                problems.add("machine " + machine.id() + " is the catalyst of no category");
            }
        }
        int tools = 0;
        int vanilla = 0;
        List<String> foreign = new ArrayList<>();
        for (DeviceSpec device : DeviceSpec.all()) {
            if (RecipeDevices.iconItem(device) == null || RecipeDevices.machine(device) != null) {
                continue;
            }
            if (device.vanilla() != null) {
                vanilla += RecipeDevices.iconItems(device).size();
                for (Item icon : RecipeDevices.iconItems(device)) {
                    String id = PlatformTags.itemId(icon);
                    if (!id.startsWith("minecraft:")) {
                        foreign.add(id);
                        vanilla--;
                    }
                }
            } else {
                tools++;
            }
            // a device of world interactions only (the hand seawater pump) is a catalyst of their category
            if (!listed.contains(device.id()) && !device.types().stream().allMatch(ProcessType::isWorldInteraction)) {
                problems.add("device " + device.id() + " is the catalyst of no category");
            }
        }
        StringBuilder text = new StringBuilder("# JEI 类别与催化剂（I54 计数核对）\n\n");
        text.append("对照 additives/10 §8 的检查清单。催化剂取 JEI 插件所读的同一份设备表（RecipeDevices），世界交互与结构页照插件的登记写出。\n\n");
        text.append("| 项 | 数目 |\n| --- | --- |\n");
        text.append("| 配方类型类别（R01–R29） | ").append(ProcessTypes.recipeTypes().size()).append(" |\n");
        text.append("| 世界交互类别（W01–W03） | 3 |\n");
        text.append("| 多方块结构类别 | 1（").append(multiblocks).append(" 台多方块各一页） |\n");
        text.append("| 机器（不含开发用） | ").append(machines).append("，其中多方块 ").append(multiblocks).append(" |\n");
        text.append("| 手工工具与被动设备（不含手摇海水泵） | ").append(tools).append(" |\n");
        text.append("| 原版方块（营火含灵魂营火） | ").append(vanilla).append(" |\n");
        text.append("| 他模组设备（原版设备的配方） | ").append(foreign.isEmpty() ? "0" : foreign.size() + "：" + String.join("、", foreign)).append(" |\n");
        text.append("| 催化剂物品合计（去重） | ").append(catalysts.size()).append(" |\n");
        text.append("\n| 代号 | 类别 | 配方数 | 催化剂数 | 催化剂 |\n| --- | --- | --- | --- | --- |\n").append(rows);
        text.append("\n").append(problems.isEmpty() ? "检查通过：每种配方类型都有催化剂，每台机器、每件工具与设备都是至少一个类别的催化剂。\n"
            : "## 问题\n\n- " + String.join("\n- ", problems) + "\n");
        sink.report("jei_counts.md", text.toString());
        if (!problems.isEmpty()) {
            throw new IllegalStateException("JEI count check: " + problems);
        }
    }

    private static String bare(String id) {
        return id.startsWith(ModInfo.MOD_ID + ":") ? id.substring(ModInfo.MOD_ID.length() + 1) : id;
    }
}
