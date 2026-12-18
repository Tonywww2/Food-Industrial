package com.tonywww.foodindustrial.compat.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.datagen.Crafting;
import com.tonywww.foodindustrial.core.datagen.Models;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.core.text.Tooltips;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.MachineMode;
import com.tonywww.foodindustrial.core.machine.definition.MachineModule;
import com.tonywww.foodindustrial.core.machine.definition.StructurePattern;
import com.tonywww.foodindustrial.content.handcraft.HandTool;
import com.tonywww.foodindustrial.content.handcraft.T0Kind;
import com.tonywww.foodindustrial.core.registry.ModCreativeTabs;
import com.tonywww.foodindustrial.platform.item.PlatformItem;
import com.tonywww.foodindustrial.platform.PlatformRegistry;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.compat.patchouli.PatchouliBooks;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;
import com.tonywww.foodindustrial.platform.player.PlatformPlayers;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The handbook (I23, additives/10 §5, additives/07 §历史原型速览): a Patchouli book with one chapter per
 * tier T0–T4, an entry for every hand tool, passive device, world interaction and machine, the
 * structure preview of every multiblock, and a chapter of historical prototypes. Crafted from a book
 * and wheat (2026-11-11, user decision); never given automatically.
 * <p>
 * Entry texts are written in full sentences from the machine data (names, descriptions, recipe
 * types, power, modes, modules, structure) when the mod is constructed, as language entries
 * ({@code book.foodindustrial.manual.*}); the book uses Patchouli's i18n mode, so one set of entry
 * files serves both languages. English texts are drafts awaiting review (2026-11-11).
 */
public final class ManualBook {
    public static final String ID = "manual";
    private static final String NS = ModInfo.MOD_ID;
    private static final String BOOK = "book." + NS + "." + ID;

    public static final Supplier<ManualItem> ITEM = PlatformRegistry.item(ID, ManualItem::new, new Item.Properties().stacksTo(1));

    private static final List<Chapter> CHAPTERS = new ArrayList<>();
    private static final List<Entry> ENTRIES = new ArrayList<>();

    private ManualBook() {
    }

    /** A Patchouli category. */
    private record Chapter(String id, String icon, int sort) {
    }

    /** A Patchouli entry: its pages as JSON objects (texts are language keys). */
    private record Entry(String id, String chapter, String icon, List<Supplier<JsonObject>> pages, int sort) {
    }

    /** The book item: right-click opens the handbook (needs Patchouli). */
    public static final class ManualItem extends PlatformItem {
        public ManualItem(Item.Properties properties) {
            super(properties);
        }

        @Override
        protected boolean onUseInAir(Level level, Player player, InteractionHand hand) {
            if (!level.isClientSide() && player instanceof ServerPlayer server && !PatchouliBooks.open(server, ID)) {
                PlatformPlayers.actionBar(server, Component.translatable(BOOK + ".needs_patchouli"));
            }
            return true;
        }

        @Override
        protected void appendTooltip(ItemStack stack, List<Component> lines, boolean shiftDown) {
            Tooltips.machine(Lang.description(ID), lines, shiftDown);
        }
    }

    // ---- text helpers ----

    static String key(String path) {
        return BOOK + "." + path;
    }

    private static String add(String path, String zh, String en) {
        Lang.add(key(path), zh, en);
        return key(path);
    }

    private static String zh(String key) {
        return Lang.zh().getOrDefault(key, key);
    }

    private static String en(String key) {
        return Lang.en().getOrDefault(key, key);
    }

    private static String typeZh(ProcessType type) {
        return zh(Lang.jeiCategory(type.id()));
    }

    private static String typeEn(ProcessType type) {
        return en(Lang.jeiCategory(type.id()));
    }

    private static String modeZh(String mode) {
        return zh(Lang.condition("mode." + mode));
    }

    private static String modeEn(String mode) {
        return en(Lang.condition("mode." + mode));
    }

    private static JsonObject text(String key) {
        JsonObject page = new JsonObject();
        page.addProperty("type", "patchouli:text");
        page.addProperty("text", key);
        return page;
    }

    private static JsonObject spotlight(String item, String key) {
        JsonObject page = new JsonObject();
        page.addProperty("type", "patchouli:spotlight");
        page.addProperty("item", item);
        page.addProperty("text", key);
        return page;
    }

    private static Supplier<JsonObject> constant(JsonObject page) {
        return () -> page;
    }

    // ---- content ----

    /**
     * Writes the language entries and registers the item, the book files and the recipe. Called at the
     * end of mod construction, after every machine, tool and device has its names.
     */
    public static void bootstrap() {
        Lang.add(Lang.item(ID), "工艺手册", "Process Handbook");
        Lang.add(Lang.description(ID), "按阶段查阅设备用法与多方块结构", "Tools, machines and processes by stage");
        ModCreativeTabs.add(ModCreativeTabs.Tab.MACHINES, output -> output.accept(new ItemStack(ITEM.get())));
        Lang.add(key("name"), "工艺手册", "Process Handbook");
        Lang.add(key("subtitle"), "食品工业", "Food Industrial");
        // the handbook names stages, never tiers or 档次 (2026-11-11)
        Lang.add(key("landing"),
            "将光标移到 JEI 中的机器图标上，用 R 和 U 分别查看配方和用途。$(br2)本手册按" + stage(Tier.T0, true) + "、"
                + stage(Tier.T1, true) + "、" + stage(Tier.T2, true) + "、" + stage(Tier.T3, true) + "和"
                + stage(Tier.T4, true) + "五个阶段介绍工具与机器，成品一章按食品大类列出做法。末章介绍传统工艺的历史原型。",
            "Hover over a machine in JEI and press R for recipes or U for uses.$(br2)The handbook covers five stages: "
                + stage(Tier.T0, false) + ", " + stage(Tier.T1, false) + ", " + stage(Tier.T2, false) + ", " + stage(Tier.T3, false)
                + " and " + stage(Tier.T4, false) + ". The chapter on finished foods lists how each one is made, by food category."
                + " The final chapter explores the origins of traditional processes.");
        Lang.add(key("needs_patchouli"), "阅读工艺手册需要安装 Patchouli", "Patchouli is needed to read it");

        chapter("t0", "minecraft:campfire", 0, STAGE_ZH[0], STAGE_EN[0],
            "初期可用工具、简易设备、营火和熔炉加工原料。部分配方对手工制品的纯度设有上限，进一步提纯时可改用后续阶段的机器。",
            "Start with hand tools, simple devices, campfires and furnaces. Some recipes cap purity at this stage. Later machines can refine the products further.");
        chapter("t1", NS + ":stone_mill", 1, STAGE_ZH[1], STAGE_EN[1],
            "作坊常用手摇柄或燃料驱动机器。曲房、土窑和烘房要按结构图搭建。",
            "Many workshop machines use a hand crank or fuel. Follow the structure diagrams to build the koji room, clay kiln and drying room.");
        chapter("t2", NS + ":crusher", 2, STAGE_ZH[2], STAGE_EN[2],
            "工业机器用 FE 供电，基础加工速度是作坊机器的 2 倍。部分配方也会产出更多主产物。",
            "Industrial machines use FE and have twice the base speed of workshop machines. Some recipes also yield more of the main product.");
        chapter("t3", NS + ":high_pressure_reactor", 3, STAGE_ZH[3], STAGE_EN[3],
            "化工设备可用于高压反应、高温处理、电解和精馏。多数设备需要搭建多方块结构。",
            "High pressure, high heat, electrolysis and rectification, mostly multiblocks.");
        chapter("t4", NS + ":culture_bench", 4, STAGE_ZH[4], STAGE_EN[4],
            "这一阶段的设备用于菌种操作、无菌发酵和膜分离。",
            "Sterile fermentation, culture work and membranes.");
        // the food chapter (FoodChapter, I54) is the sixth, written by the data run; history stays last
        chapter("history", "minecraft:writable_book", 6, "历史原型", "Historical Prototypes",
            "本章介绍晒盐、制碱等传统工艺的来历和游戏中的做法。",
            "Most methods in the game have real historical prototypes; this chapter tells where they come from.");

        int sort = 0;
        for (HandTool tool : HandTool.values()) {
            simple("t0", tool.id(), NS + ":" + tool.id(), sort++, tool.zh(), tool.en(), tool.descriptionZh(), tool.descriptionEn(),
                new ArrayList<>(tool.spec().types()));
        }
        for (T0Kind kind : T0Kind.values()) {
            simple("t0", kind.id(), NS + ":" + kind.id(), sort++, kind.zh(), kind.en(), kind.descriptionZh(), kind.descriptionEn(),
                new ArrayList<>(kind.spec().types()));
        }
        // H16 (I43): its own block, not a T0Kind
        List<Supplier<JsonObject>> pump = new ArrayList<>();
        pump.add(constant(spotlight(NS + ":hand_seawater_pump", add("entry.hand_seawater_pump.text",
            stage(Tier.T0, true) + "阶段可用手摇海水泵取水。水泵必须放在海洋或沙滩群系，并与水相邻。"
                + "$(br2)空手右键水泵 8 次可抽取 1,000 mB 海水。用桶或液体瓶取水，也可在泵的正下方放置储罐自动接水。",
            "The Hand Seawater Pump is a device of the " + stage(Tier.T0, false) + " stage. Set it beside water in an ocean or beach biome and right-click with an empty hand; eight strokes fill its 1,000 mB.$(br2)Take the seawater out with a bucket or bottle; a tank right below takes it too."))));
        add("entry.hand_seawater_pump", "手摇海水泵", "Hand Seawater Pump");
        ENTRIES.add(new Entry("hand_seawater_pump", "t0", NS + ":hand_seawater_pump", pump, sort++));
        world(sort);
        for (Tier tier : List.of(Tier.T1, Tier.T2, Tier.T3, Tier.T4)) {
            int order = 0;
            for (MachineDefinition machine : MachineDefinition.all()) {
                if (machine.tier() == tier && !machine.development()) {
                    machine(machine, order++);
                }
            }
        }
        airSeparation();
        toxicVenting();
        history();
        FoodChapter.bootstrap();
    }

    /** Stage names of the chapters by tier: the handbook names stages, never tiers (2026-11-11). */
    private static final String[] STAGE_ZH = {"手工与世界", "作坊", "工业", "化工", "生物与精细"};
    private static final String[] STAGE_EN = {"By Hand", "Workshop", "Industry", "Chemistry", "Biology and Fine Chemicals"};

    /** The stage of {@code tier} in the tier's colour (docs/text-standard.md §3.4); also for the food chapter. */
    static String stage(Tier tier, boolean chinese) {
        String name = (chinese ? STAGE_ZH : STAGE_EN)[tier.ordinal()];
        return "$(#" + String.format(Locale.ROOT, "%06x", tier.color()) + ")" + name + "$()";
    }

    private static void chapter(String id, String icon, int sort, String zh, String en, String descZh, String descEn) {
        add("category." + id, zh, en);
        add("category." + id + ".desc", descZh, descEn);
        CHAPTERS.add(new Chapter(id, icon, sort));
    }

    /** Entry of a hand tool or passive device: what it is and which recipe types it runs. */
    private static void simple(String chapter, String id, String item, int sort, String zh, String en, String descZh, String descEn,
                               List<ProcessType> types) {
        List<String> typesZh = new ArrayList<>();
        List<String> typesEn = new ArrayList<>();
        types.sort((a, b) -> a.code().compareTo(b.code()));
        for (ProcessType type : types) {
            typesZh.add(typeZh(type));
            typesEn.add(typeEn(type));
        }
        String name = add("entry." + id, zh, en);
        String body = add("entry." + id + ".text",
            stage(Tier.T0, true) + " · " + String.join("、", typesZh) + "配方$(br2)" + descZh + "。",
            "The " + en + " is available in the " + stage(Tier.T0, false) + " stage. " + descEn + ".$(br2)Recipe types: "
                + String.join(", ", typesEn) + ".");
        List<Supplier<JsonObject>> pages = new ArrayList<>();
        JsonObject spotlight = spotlight(item, body);
        spotlight.addProperty("title", name);
        pages.add(() -> spotlight);
        ENTRIES.add(new Entry(id, chapter, item, pages, sort));
    }

    private static void world(int sort) {
        List<Supplier<JsonObject>> pages = new ArrayList<>();
        pages.add(constant(spotlight("minecraft:furnace", add("entry.vanilla_devices.text",
            "营火、熔炉、烟熏炉和高炉支持部分干燥、烟熏、烘烤和窑炉配方。每次只加工 1 件物品，产出 1 件成品。原版配方优先。"
                + "$(br2)按相同的基础用时计算，营火耗时是熔炉的 3 倍，也是烟熏炉和高炉的 6 倍。高炉属于" + stage(Tier.T1, true) + "阶段。",
            "Campfires, furnaces, smokers and blast furnaces support some drying, smoking, baking and kiln recipes, one item in and one item out. Vanilla recipes come first.$(br2)The campfire is slowest, the smoker and blast furnace fastest; the blast furnace counts as the " + stage(Tier.T1, false) + " stage."))));
        add("entry.vanilla_devices", "原版设备", "Vanilla Devices");
        ENTRIES.add(new Entry("vanilla_devices", "t0", "minecraft:furnace", pages, sort++));

        pages = new ArrayList<>();
        pages.add(constant(spotlight(NS + ":flint_knife", add("entry.harvesting.text",
            "主手持刀、副手拿玻璃瓶时，右键原木即可采集树液。乳胶和松脂分别来自橡胶木原木和云杉原木。每次割取后，同一位置要等 5 分钟才能再次采集。",
            "Hold a knife in the main hand and a bottle in the other, then right-click a rubber log for latex or a spruce log for resin. A cut log rests for a while."))));
        add("entry.harvesting", "割取", "Harvesting");
        ENTRIES.add(new Entry("harvesting", "t0", NS + ":flint_knife", pages, sort++));

        pages = new ArrayList<>();
        pages.add(constant(spotlight(NS + ":nitre_soil", add("entry.nitre_soil.text",
            "上方有遮挡的泥土和砂土有机会变成硝土。附近的牲畜会加快转化。在淋灰桶中用水淋出硝水，再加入草木灰熬煮，就能得到硝酸钾（硝石）。",
            "Sheltered dirt and coarse dirt can turn into nitre soil, especially near livestock. Leach it with water and boil the liquor with wood ash to crystallise saltpetre."))));
        add("entry.nitre_soil", "硝土", "Nitre Soil");
        ENTRIES.add(new Entry("nitre_soil", "t0", NS + ":nitre_soil", pages, sort++));

        pages = new ArrayList<>();
        pages.add(constant(spotlight(NS + ":seawater_bucket", add("entry.seawater.text",
            "在海洋或沙滩群系的水边放置手摇海水泵，空手右键抽水。通电后可改用电动海水泵。将海水倒入露天的晒盐池，晴天白昼就能晒出氯化钠（盐）和苦卤。",
            "Set a hand seawater pump beside water in an ocean or beach biome and right-click to draw seawater; the electric pump comes later. Pour it into salt pans in the open and clear weather to get salt, with bittern left over."))));
        add("entry.seawater", "海水", "Seawater");
        ENTRIES.add(new Entry("seawater", "t0", NS + ":seawater_bucket", pages, sort));
    }

    /** Where nitrogen and oxygen come from at the chemistry stage (I56, 11 问题 83): the column separating air; after the machines. */
    private static void airSeparation() {
        List<Supplier<JsonObject>> pages = new ArrayList<>();
        pages.add(constant(spotlight(NS + ":air_intake", add("entry.air_separation.text",
            "精馏塔的塔壁可换成进气口。切换到深冷分离模式后，只要输入储罐是空的，精馏塔就从空气中分离出氮气和氧气，不消耗物料。"
                + "$(br2)每批得到 780 mB 氮气和 210 mB 氧气。",
            "Air intakes can replace the walls of a distillation column. In cryogenic separation with empty input tanks, the column"
                + " separates air into nitrogen and oxygen without using any material.$(br2)Each batch gives 780 mB of nitrogen and 210 mB of oxygen."))));
        add("entry.air_separation", "空气分离", "Air Separation");
        ENTRIES.add(new Entry("air_separation", "t3", NS + ":air_intake", pages, 100));
    }

    /** The consequence of venting toxic gases (machines/03 §4.1, I56): one paragraph in the chemical stage. */
    private static void toxicVenting() {
        List<Supplier<JsonObject>> pages = new ArrayList<>();
        pages.add(constant(spotlight(NS + ":gas_cylinder", add("entry.toxic_venting.text",
            "排放开关排掉有毒气体时会伤及周围的生物，亡灵与傀儡除外：剧毒气体如氯气、光气，5 格内每秒 2 点伤害，不计护甲；"
                + "有毒气体如氨、一氧化碳，使 3 格内的生物中毒。排放处正上方露天时，范围各减 2 格。尾气送进吸收塔吸收或在气相反应炉里烧掉，就没有这些后果。",
            "Venting a toxic gas harms living things nearby, except the undead and golems: highly toxic gases such as chlorine and"
                + " phosgene deal 2 damage a second through armor within 5 blocks; toxic gases such as ammonia and carbon monoxide"
                + " poison within 3 blocks. Under open sky both ranges shrink by 2 blocks. Absorb the off-gas in an absorption tower"
                + " or burn it in a gas-phase reactor instead."))));
        add("entry.toxic_venting", "有毒气体的排放", "Venting Toxic Gases");
        ENTRIES.add(new Entry("toxic_venting", "t3", NS + ":gas_cylinder", pages, 101));
    }

    /** Entry of a machine: description, recipe types, power, modes, modules and the structure. */
    private static void machine(MachineDefinition machine, int sort) {
        String id = machine.id();
        String item = NS + ":" + id;
        String nameZh = zh(Lang.block(id));
        String nameEn = en(Lang.block(id));
        String descZh = zh(Lang.description(id));
        String descEn = en(Lang.description(id));
        List<String> typesZh = new ArrayList<>();
        List<String> typesEn = new ArrayList<>();
        for (ProcessType type : machine.types()) {
            typesZh.add(typeZh(type));
            typesEn.add(typeEn(type));
        }
        StructurePattern structure = machine.structure();
        String powerZh = switch (machine.power()) {
            case FUEL -> "燃料槽可放煤、木炭或木柴";
            case MANUAL -> "在顶部装上手摇柄，空手右键转动";
            case ENERGY -> structure == null ? "可从任一未关闭的面接入 FE" : "结构成形后，从能量仓接入 FE";
            default -> "运行时无需外接动力";
        };
        String powerEn = switch (machine.power()) {
            case FUEL -> "fuel (coal, charcoal or firewood)";
            case MANUAL -> "a hand crank on top, turned with an empty hand";
            case ENERGY -> structure == null ? "FE through any face that is not closed" : "FE through an energy port on the formed structure";
            default -> "none";
        };
        StringBuilder zh = new StringBuilder(stage(machine.tier(), true) + " · " + String.join("、", typesZh)
            + "配方$(br2)" + descZh + "。$(br)" + powerZh + "。");
        StringBuilder en = new StringBuilder("The " + nameEn + " is a machine of the " + stage(machine.tier(), false) + " stage. " + descEn
            + ".$(br2)Recipe types: " + String.join(", ", typesEn) + ".$(br)Power: " + powerEn + ".");
        List<MachineMode> modes = machine.modes();
        if (modes.size() > 1) {
            List<String> modeZh = new ArrayList<>();
            List<String> modeEn = new ArrayList<>();
            for (MachineMode mode : modes) {
                modeZh.add(modeZh(mode.id()));
                modeEn.add(modeEn(mode.id()));
            }
            zh.append("$(br)可在界面中切换");
            if (!modeZh.stream().allMatch(descZh::contains)) {
                zh.append(String.join("、", modeZh));
            }
            zh.append("模式。");
            en.append("$(br)Modes: ").append(String.join(", ", modeEn)).append(", switched in the screen.");
        }
        List<MachineModule> modules = machine.modules();
        if (!modules.isEmpty()) {
            List<String> moduleZh = new ArrayList<>();
            List<String> moduleEn = new ArrayList<>();
            for (MachineModule module : modules) {
                moduleZh.add(zh(Lang.item(module.id())));
                moduleEn.add(en(Lang.item(module.id())));
            }
            zh.append("$(br)");
            if (moduleZh.stream().allMatch(descZh::contains)) {
                zh.append("将所需的组件放入模块槽即可启用。");
            } else {
                zh.append("可安装").append(String.join("、", moduleZh)).append("。");
            }
            en.append("$(br)Modules: ").append(String.join(", ", moduleEn)).append(".");
        }
        String body = add("entry." + id + ".text", zh.toString(), en.toString());
        add("entry." + id, nameZh, nameEn);
        List<Supplier<JsonObject>> pages = new ArrayList<>();
        JsonObject spotlight = spotlight(item, body);
        pages.add(() -> spotlight);
        if (structure != null) {
            StructurePattern shape = structure.smallest();
            int[] repeat = structure.repeat();
            boolean bottom = shape.cell(shape.width() / 2, 0, shape.depth() - 1) == 'C';
            String size = shape.width() + " × " + shape.height() + " × " + shape.depth();
            String structureZh = "图中结构为 " + size + " 格（宽 × 高 × 深）。控制器放在"
                + (bottom ? "底层" : "从下往上数第 2 层") + "的正面中央。物品仓、流体仓和能量仓均可替换外壳方块。";
            String structureEn = "The structure measures " + size + " (W × H × D). Centre the controller on the front of the "
                + (bottom ? "bottom layer" : "second layer from the bottom") + ". Item, fluid or energy ports can replace casing blocks.";
            if (repeat != null) {
                String range = repeat[0] + "–" + repeat[1];
                structureZh += switch (id) {
                    case "absorption_tower" -> "塔身中间可建 " + range + " 层。每加高 1 层，加工速度就会增加基础速度的 25%。";
                    case "distillation_column" -> "塔身中间可建 " + range + " 层。每层相当于 1 块塔板，塔板数不能少于配方的馏分数。";
                    case "gas_phase_reactor" -> "在炉顶中央竖直安装 " + range + " 段炉管。装 1 段时，裂解主产物的产量为标准值的 70%，每多装 1 段就提高 10 个百分点。";
                    case "sterile_fermenter" -> "罐体中间可建 " + range + " 层。每层可并行处理 1 份原料，安装并行升级可增加每批的处理量。";
                    default -> "中间层可搭建 " + range + " 层。";
                };
                structureEn += switch (id) {
                    case "absorption_tower" -> " Build " + range + " middle layers. Each extra layer adds 25% of the base speed.";
                    case "distillation_column" -> " Build " + range + " middle layers. Each provides one tray. Each fraction needs a tray.";
                    case "gas_phase_reactor" -> " Stack " + range + " tubes in the roof centre. Cracking yields 70% with one tube, plus 10 percentage points per extra tube.";
                    case "sterile_fermenter" -> " Build " + range + " middle layers. Each runs one copy of the recipe, multiplied by parallel upgrades.";
                    default -> " Build " + range + " middle layers.";
                };
            }
            pages.add(() -> {
                JsonObject page = new JsonObject();
                page.addProperty("type", "patchouli:multiblock");
                page.addProperty("name", key("entry." + id));
                page.addProperty("enable_visualize", true);
                page.add("multiblock", multiblock(machine));
                return page;
            });
            JsonObject structurePage = text(add("entry." + id + ".structure", structureZh, structureEn));
            pages.add(() -> structurePage);
        }
        ENTRIES.add(new Entry(id, machine.tier().name().toLowerCase(Locale.ROOT), item, pages, sort));
    }

    /** The Patchouli multiblock of a machine's smallest shape: layers top first, the controller is '0'. */
    private static JsonObject multiblock(MachineDefinition machine) {
        StructurePattern pattern = machine.structure().smallest();
        JsonObject json = new JsonObject();
        JsonObject mapping = new JsonObject();
        Map<Character, Character> symbols = new LinkedHashMap<>();
        JsonArray layers = new JsonArray();
        for (int y = pattern.height() - 1; y >= 0; y--) {
            JsonArray rows = new JsonArray();
            for (int z = 0; z < pattern.depth(); z++) {
                StringBuilder row = new StringBuilder();
                for (int x = 0; x < pattern.width(); x++) {
                    char c = pattern.cell(x, y, z);
                    if (c == ' ') {
                        row.append(' ');
                    } else if (c == 'C') {
                        row.append('0');
                    } else {
                        char symbol = symbols.computeIfAbsent(c, key -> (char) ('A' + symbols.size()));
                        row.append(symbol);
                    }
                }
                rows.add(row.toString());
            }
            layers.add(rows);
        }
        symbols.forEach((c, symbol) -> {
            StructurePattern.Member member = pattern.member(c);
            Block block = member.blocks().get(0).get();
            mapping.addProperty(String.valueOf(symbol), PlatformTags.blockId(block));
        });
        mapping.addProperty("0", NS + ":" + machine.id() + "[facing=south]");
        json.add("mapping", mapping);
        json.add("pattern", layers);
        return json;
    }

    private static void history() {
        // id, icon, name zh / en, the history zh, the game zh, the history en, the game en; the game goes on its
        // own line (2026-11-11)
        String[][] items = {
            {"kelp_ash", "minecraft:kelp", "海藻灰制碱", "Kelp Ash Soda",
                "17–19 世纪，苏格兰和法国诺曼底等地的居民将海藻烧成灰，用来制碱和提取碘。",
                "游戏中用营火将干海带烧成海藻灰，再用淋灰桶浸出碱液。",
                "From the 17th to the 19th century, coastal people in Scotland, Normandy and elsewhere burned seaweed and leached soda and iodine from the ash.",
                "In the game, ash is burned on a campfire and leached in a leaching barrel."},
            {"potash", "minecraft:oak_log", "草木灰与珍珠灰", "Potash and Pearl Ash",
                "从古代到 19 世纪，人们常用水浸出草木灰中的碱，再将碱液熬干制成钾碱。",
                "游戏中用营火将原木烧成草木灰，在淋灰桶中浸出钾碱液，再用锅熬出碳酸钾。",
                "From antiquity to the 19th century, people leached wood ash with water and boiled the lye dry for potash.",
                "In the game it takes three steps: ash on a campfire, a leaching barrel and a pot."},
            {"sea_salt", NS + ":salt_pan", "晒盐与苦卤", "Sea Salt and Bittern",
                "中国沿海的盐工把海水引入浅池晒盐。盐析出后，余下的苦卤可用来点豆腐。",
                "游戏中从晒盐池收盐时，也能收集苦卤。",
                "Salt fields on the Chinese coast let seawater dry in shallow pans; the bittern left over set tofu.",
                "The salt pan in the game follows them."},
            {"kanten", NS + ":drying_rack", "寒天", "Kanten",
                "日本江户时代，京都一带的居民在冬季把石花菜冻放到室外，反复冻融、脱水后制成寒天（琼脂）。",
                "游戏中要把晾晒架放在寒冷群系的露天处，再放上石花菜冻。",
                "In Edo-period Japan, people around Kyoto froze and thawed gelidium jelly outdoors through the winter to dry it into kanten (agar).",
                "In the game the drying rack does it in cold biomes."},
            {"red_yeast_rice", NS + ":koji_tray", "红曲", "Red Yeast Rice",
                "中国传统曲房用红曲霉制曲。宋代前后，人们已广泛使用红曲酿酒和着色。",
                "游戏中要在曲房选择曲盘模式。每批红曲米的纯度在 40%–73% 之间随机变化。",
                "Traditional Chinese koji rooms grew red yeast rice, widely used for wine and colouring by the Song dynasty.",
                "Use the koji room in koji tray mode. Each batch of red yeast rice has a random purity of 40%–73%."},
            {"saltpetre", NS + ":nitre_soil", "熬硝", "Boiling Saltpetre",
                "古人从墙根收集硝土，用水淋出硝水，再加入草木灰熬煮，待硝石结晶。",
                "游戏中用淋灰桶收集硝水，再用锅熬煮。",
                "In ancient China, nitre soil scraped from the foot of walls was leached, mixed with ash lye and boiled until saltpetre crystallised.",
                "The nitre soil, leaching barrel and pot of the game follow it."},
            {"sulfuring", NS + ":fumigation_box", "燃硫熏蒸", "Sulfur Fumigation",
                "过去加工果干、蜜饯和银耳时，人们曾在密闭的房间内燃硫熏蒸，以防褐变和霉变。",
                "游戏中经熏蒸箱处理的果干会带有硫熏标记。",
                "Dried fruit, candied fruit and white fungus were traditionally fumigated with burning sulfur in a closed room against browning and mould.",
                "The game uses the fumigation box."},
            {"hartshorn", NS + ":earth_kiln", "鹿角盐", "Hartshorn",
                "17–18 世纪，欧洲人用鹿角干馏制成膨松剂，称为鹿角盐。它的主要成分是碳酸铵类化合物。",
                "游戏中用土窑干馏骨头或山羊角可制得碳酸铵。",
                "In the 17th and 18th centuries, Europeans dry-distilled deer antlers into an ammonium carbonate leavening called hartshorn.",
                "In the game, the clay kiln dry-distils it."},
            {"tartar", NS + ":wooden_tank", "酒石", "Tartar",
                "古罗马人已发现葡萄酒桶内壁会结出酒石。1769 年，舍勒用酒石制得了酒石酸。",
                "游戏中将盛有葡萄酒的木桶罐放在寒冷群系或冰块旁，等酒石析出后用刀刮取。",
                "The Romans knew the tartar on the walls of wine casks; in 1769 Scheele made tartaric acid from it.",
                "In the game, wine kept cold in a wooden tank deposits tartar."},
            {"stevia", NS + ":stevia", "甜菊", "Stevia",
                "巴拉圭的瓜拉尼人用甜菊叶给马黛茶增甜。",
                "游戏中用锅加水煮甜菊干叶，提取甜菊糖苷。",
                "The Guarani of Paraguay sweetened mate with stevia leaves.",
                "In the game, boil dried stevia leaves in water to extract steviol glycosides."},
            {"indigo", NS + ":indigo_plant", "靛蓝", "Indigo",
                "古人用蓼蓝发酵制靛，这就是“青出于蓝”的由来。",
                "游戏中把蓼蓝和水装入陶坛，封口后可得到蓼蓝发酵液。",
                "Ancient China fermented indigo plants into indigo dye; the saying that blue comes from the indigo plant is about it.",
                "In the game it ferments in a crock."},
            {"cod_liver_oil", "minecraft:cod", "鱼肝油", "Cod Liver Oil",
                "18–19 世纪，北欧沿海居民靠熬煮鳕鱼肝取油。",
                "游戏中把鱼肝放入锅中加热，搅拌后即可取油。",
                "In the 18th and 19th centuries, Nordic coasts rendered oil from cod livers.",
                "In the game it is boiled in a pot."},
            {"tapping", NS + ":flint_knife", "割胶与采脂", "Tapping Latex and Resin",
                "中美洲的奥尔梅克人很早就开始使用天然乳胶。割取松脂也是古老的采集方式。",
                "游戏中主手持刀、副手拿玻璃瓶，右键橡胶木原木或云杉原木即可割取。",
                "The Olmecs of Central America already used rubber tree latex, and tapping pine resin is just as old.",
                "In the game, a knife cuts both."},
            {"papain", NS + ":flint_knife", "木瓜嫩肉", "Papaya Tenderising",
                "中美洲居民曾用木瓜叶和木瓜乳汁包裹肉块，使肉质更嫩。",
                "游戏中主手持刀、副手拿玻璃瓶，右键结出青果的番木瓜树叶割取乳汁，干燥后得到木瓜蛋白酶。",
                "In Central America, meat was wrapped in papaya leaves and latex to tenderise it.",
                "In the game, score the leaves bearing green fruit with a knife and dry the latex into papain."}
        };
        int sort = 0;
        for (String[] row : items) {
            add("entry.history_" + row[0], row[2], row[3]);
            String body = add("entry.history_" + row[0] + ".text", row[4] + "$(br)" + row[5], row[6] + "$(br)" + row[7]);
            List<Supplier<JsonObject>> pages = new ArrayList<>();
            pages.add(constant(spotlight(row[1], body)));
            ENTRIES.add(new Entry("history_" + row[0], "history", row[1], pages, sort++));
        }
    }

    // ---- files ----

    /** The generator {@code manual_book}: the book, its chapters and entries, the recipe and the item model. */
    public static void generate(PlatformDatagen.Sink sink) {
        JsonObject book = new JsonObject();
        book.addProperty("name", key("name"));
        book.addProperty("landing_text", key("landing"));
        book.addProperty("use_resource_pack", true);
        book.addProperty("i18n", true);
        book.addProperty("show_progress", false);
        book.addProperty("custom_book_item", NS + ":" + ID);
        // Version 0 makes Patchouli show the translated subtitle instead of "1st Edition" (I23, 2026-11-11).
        book.addProperty("subtitle", key("subtitle"));
        sink.json(PlatformDatagen.Kind.DATA, NS, "patchouli_books/" + ID + "/book", book);
        String base = "patchouli_books/" + ID + "/en_us/";
        for (Chapter chapter : CHAPTERS) {
            JsonObject json = new JsonObject();
            json.addProperty("name", key("category." + chapter.id));
            json.addProperty("description", key("category." + chapter.id + ".desc"));
            json.addProperty("icon", chapter.icon);
            json.addProperty("sortnum", chapter.sort);
            sink.json(PlatformDatagen.Kind.ASSET, NS, base + "categories/" + chapter.id, json);
        }
        for (Entry entry : ENTRIES) {
            JsonObject json = new JsonObject();
            json.addProperty("name", key("entry." + entry.id));
            json.addProperty("icon", entry.icon);
            json.addProperty("category", NS + ":" + entry.chapter);
            json.addProperty("sortnum", entry.sort);
            JsonArray pages = new JsonArray();
            entry.pages.forEach(page -> pages.add(page.get()));
            json.add("pages", pages);
            sink.json(PlatformDatagen.Kind.ASSET, NS, base + "entries/" + entry.chapter + "/" + entry.id, json);
        }
        sink.json(PlatformDatagen.Kind.RECIPE, NS, ID, Crafting.shapeless("misc", ID, 1, "minecraft:book", "minecraft:wheat"));
        // the vanilla book's texture
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:item/generated");
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", "minecraft:item/book");
        model.add("textures", textures);
        sink.json(PlatformDatagen.Kind.MODEL, NS, "item/" + ID, model);
        Models.itemDefinition(sink, ID);
    }
}
