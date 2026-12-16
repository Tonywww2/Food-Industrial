package com.tonywww.foodindustrial.content.handcraft;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.recipe.Capabilities;
import com.tonywww.foodindustrial.core.recipe.DeviceProfile;
import com.tonywww.foodindustrial.core.recipe.DeviceSpec;
import com.tonywww.foodindustrial.core.recipe.Environment;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import com.tonywww.foodindustrial.core.recipe.ProcessTypes;

import java.util.List;
import java.util.Set;

/**
 * The placed T0 devices (additives/07 §操作与实现规格, 2026-11-10): the pots H03 (worked by hand) and
 * the passive devices H04–H09 (20-tick batches). Each kind fixes its contents, its process units and
 * what it can run.
 */
public enum T0Kind {
    CLAY_POT("clay_pot", "陶锅", "Clay Pot", "将锅放在点燃的营火上熬煮，空手右键搅拌", "Boils over a lit campfire; stir with an empty hand",
        4, 3, 4000, 1, false, true,
        Set.of(ProcessTypes.EXTRACTING, ProcessTypes.BOILING, ProcessTypes.CRYSTALLIZING, ProcessTypes.KILN, ProcessTypes.REACTING,
            ProcessTypes.STERILIZING, ProcessTypes.COOKING, ProcessTypes.FRYING),
        Capabilities.of("temperature.heated").with(potModes())),
    IRON_POT("iron_pot", "铁锅", "Iron Pot", "将锅放在点燃的营火上熬煮或焦化原料，空手右键搅拌", "Boils and chars over a lit campfire; stir with an empty hand",
        4, 3, 4000, 1, false, true,
        Set.of(ProcessTypes.EXTRACTING, ProcessTypes.BOILING, ProcessTypes.CRYSTALLIZING, ProcessTypes.KILN, ProcessTypes.REACTING,
            ProcessTypes.STERILIZING, ProcessTypes.COOKING, ProcessTypes.FRYING, ProcessTypes.BAKING),
        Capabilities.of("temperature.heated", "method.open_flame", "mode.pan_roasting").with(potModes())),
    CROCK("crock", "陶坛", "Crock", "静置发酵、腌制或浸提时，空手右键开坛或封坛", "Ferments, pickles and steeps; right-click to open or seal",
        6, 2, 4000, 2, false, false,
        Set.of(ProcessTypes.SEPARATING, ProcessTypes.EXTRACTING, ProcessTypes.REACTING, ProcessTypes.FERMENTING, ProcessTypes.CULTURING,
            ProcessTypes.CURING, ProcessTypes.CHILLING),
        Capabilities.of("atmosphere.air", "atmosphere.airtight", "method.settling")),
    LEACH_BARREL("leach_barrel", "淋灰桶", "Leaching Barrel", "向灰或硝土中加水后，浸出液会流入下方的容器", "Water poured over ash or nitre soil; the liquor drains below",
        1, 2, 4000, 1, false, false,
        Set.of(ProcessTypes.EXTRACTING, ProcessTypes.PURIFYING), Capabilities.NONE),
    SALT_PAN("salt_pan", "晒盐池", "Salt Pan", "晴天可在露天晒海水取盐，相邻的晒盐池会自动连通", "Sun-dries seawater into salt; neighbouring pans join",
        1, 1, 1000, 0, false, false,
        Set.of(ProcessTypes.CRYSTALLIZING), Capabilities.NONE),
    DRYING_RACK("drying_rack", "晾晒架", "Drying Rack", "可同时晾晒或冻融 4 份物料", "Holds four batches to dry or freeze-thaw",
        4, 0, 0, 0, true, false,
        Set.of(ProcessTypes.DRYING, ProcessTypes.CRYSTALLIZING, ProcessTypes.CHILLING), Capabilities.NONE),
    KOJI_TRAY("koji_tray", "曲盘", "Koji Tray", "可同时摊放 4 份谷物，用于催芽或制曲", "Spreads four batches of grain to sprout or grow koji",
        4, 0, 0, 0, true, false,
        Set.of(ProcessTypes.SOLID_FERMENTING, ProcessTypes.CULTURING), Capabilities.of("atmosphere.air")),
    FUMIGATION_BOX("fumigation_box", "熏蒸箱", "Fumigation Box", "在箱底燃硫后，熏蒸过的果干等食品会带有硫熏标记", "Burns sulfur below to fumigate dried fruit and other food",
        4, 0, 0, 1, false, false,
        Set.of(ProcessTypes.FUMIGATING), Capabilities.NONE);

    /**
     * The pots have no mode switch (machines/05 §7 #1): they offer every food-line mode they can do, and a recipe is
     * picked by its inputs and conditions (I41: R21 pasteurizing and boiling-water canning, R22, R11 setting).
     * A method, not a field: the enum constants use it before static fields exist.
     */
    static Capabilities potModes() {
        return Capabilities.of("mode.pasteurizing", "mode.retorting", "mode.water_boiling", "mode.steaming", "mode.braising",
            "mode.coagulating", "mode.curdling", "mode.enzymolysis");
    }

    /** The crock's R25 modes and R28 chilling (I41); chilling needs cold, see {@code T0DeviceBlockEntity}. */
    static Capabilities crockModes() {
        return Capabilities.of("mode.proofing", "mode.marinating", "mode.aging", "mode.chilling");
    }

    /** What the drying rack offers out in the open in a cold biome (I41: R28 freezing). */
    static Capabilities rackFreezing() {
        return Capabilities.of("temperature.cooling", "temperature.freezing", "mode.quick_freezing");
    }

    /** Batch length of passive devices, ticks (machines/02 §6.1 rule 3). */
    public static final int BATCH = 20;

    private final String id;
    private final String zh;
    private final String en;
    private final String descriptionZh;
    private final String descriptionEn;
    private final int itemSlots;
    private final int tanks;
    private final int tankCapacity;
    private final int catalystSlots;
    private final boolean positions;
    private final boolean manual;
    private final Set<ProcessType> types;
    private final Capabilities own;
    private DeviceSpec spec;

    T0Kind(String id, String zh, String en, String descriptionZh, String descriptionEn, int itemSlots, int tanks, int tankCapacity,
           int catalystSlots, boolean positions, boolean manual, Set<ProcessType> types, Capabilities own) {
        this.id = id;
        this.zh = zh;
        this.en = en;
        this.descriptionZh = descriptionZh;
        this.descriptionEn = descriptionEn;
        this.itemSlots = itemSlots;
        this.tanks = tanks;
        this.tankCapacity = tankCapacity;
        this.catalystSlots = catalystSlots;
        this.positions = positions;
        this.manual = manual;
        this.types = types;
        this.own = own;
    }

    public String id() {
        return id;
    }

    public String zh() {
        return zh;
    }

    public String en() {
        return en;
    }

    public String descriptionZh() {
        return descriptionZh;
    }

    public String descriptionEn() {
        return descriptionEn;
    }

    /** Whether the stir of a hand advances it (the pots); otherwise it runs on time. */
    public boolean manual() {
        return manual;
    }

    /** Whether each item slot is a position of its own (rack, tray): one batch per position. */
    public boolean positions() {
        return positions;
    }

    public boolean isPot() {
        return this == CLAY_POT || this == IRON_POT;
    }

    /** A fresh, empty contents of this kind. */
    public DeviceContents newContents() {
        return new DeviceContents(itemSlots, tanks, tankCapacity, catalystSlots);
    }

    /** The process units: one per position, or one for the whole device. */
    public InPlaceProcess.Unit[] units() {
        if (positions) {
            InPlaceProcess.Unit[] units = new InPlaceProcess.Unit[itemSlots];
            for (int i = 0; i < itemSlots; i++) {
                units[i] = new InPlaceProcess.Unit(new int[]{i}, new int[0]);
            }
            return units;
        }
        int[] slots = new int[itemSlots];
        for (int i = 0; i < itemSlots; i++) {
            slots[i] = i;
        }
        return new InPlaceProcess.Unit[]{new InPlaceProcess.Unit(slots, tankOrder())};
    }

    /** The tanks in the order fluids go in and come out: the leaching barrel's outlet (1) before its inlet (0), else first to last. */
    public int[] tankOrder() {
        if (this == LEACH_BARREL) {
            return new int[]{1, 0};
        }
        int[] order = new int[tanks];
        for (int i = 0; i < tanks; i++) {
            order[i] = i;
        }
        return order;
    }

    /** What the device runs; registered once. */
    public DeviceSpec spec() {
        return spec;
    }

    /** Capabilities of the device itself, any state (the environment is added for passive devices). */
    public Capabilities ownCapabilities() {
        return own;
    }

    /** Registers the device specs. Called once during mod construction. */
    static void registerSpecs() {
        for (T0Kind kind : values()) {
            int perUnitSlots = kind.positions ? 1 : kind.itemSlots;
            Capabilities capabilities = kind.manual ? kind.own : kind.own.with(Environment.ALL);
            if (kind == CROCK) {
                capabilities = capabilities.with(crockModes()).with(Capabilities.of("temperature.cooling"));
            } else if (kind == DRYING_RACK) {
                capabilities = capabilities.with(rackFreezing());
            }
            // the crock is open or sealed at one time, like a machine's modes (I47: soy sauce sealed, soybean paste open)
            List<DeviceSpec.Configuration> configurations = List.of();
            if (kind == CROCK) {
                Capabilities base = Capabilities.of("method.settling").with(Environment.ALL).with(crockModes())
                    .with(Capabilities.of("temperature.cooling"));
                configurations = List.of(
                    new DeviceSpec.Configuration(base.with(Capabilities.of("atmosphere.air")), Set.of()),
                    new DeviceSpec.Configuration(base.with(Capabilities.of("atmosphere.airtight")), Set.of()));
            }
            kind.spec = DeviceSpec.register(new DeviceSpec(ModInfo.MOD_ID + ":" + kind.id, DeviceProfile.standard(Tier.T0), kind.types,
                capabilities, new DeviceSpec.Slots(perUnitSlots, perUnitSlots, kind.tanks, kind.tanks, kind.catalystSlots),
                kind.manual, !kind.manual, null, false, configurations));
        }
    }
}
