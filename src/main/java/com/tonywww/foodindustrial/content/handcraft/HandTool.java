package com.tonywww.foodindustrial.content.handcraft;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.Tier;
import com.tonywww.foodindustrial.core.recipe.Capabilities;
import com.tonywww.foodindustrial.core.recipe.DeviceProfile;
import com.tonywww.foodindustrial.core.recipe.DeviceSpec;
import com.tonywww.foodindustrial.core.recipe.ProcessType;
import com.tonywww.foodindustrial.core.recipe.ProcessTypes;

import java.util.Set;

/**
 * Hand tools used in the inventory by stacking (additives/07 §操作与实现规格, 2026-11-10): H01 mortar,
 * H02 sieve and cloth bag.
 */
public enum HandTool {
    MORTAR("mortar", "研钵", "Mortar", "在物品栏拿起研钵或原料，右键单击另一件即可研磨",
        "Held, right-click an ingredient (or the reverse) to grind",
        "grind", Set.of(ProcessTypes.GRINDING), Capabilities.NONE),
    SIEVE("sieve", "筛子", "Sieve", "在物品栏拿起筛子或原料（含桶装液体），右键点另一件过滤",
        "Held, right-click an ingredient or bucket (or the reverse)",
        "filter", Set.of(ProcessTypes.SEPARATING), Capabilities.of("method.filtration")),
    CLOTH_BAG("cloth_bag", "布袋", "Cloth Bag", "在物品栏拿起布袋或原料，右键单击另一件拧压或过滤",
        "Held, right-click an ingredient (or the reverse) to press",
        "press", Set.of(ProcessTypes.PRESSING, ProcessTypes.SEPARATING), Capabilities.of("method.filtration"));

    private final String id;
    private final String zh;
    private final String en;
    private final String descriptionZh;
    private final String descriptionEn;
    private final String verb;
    private final Set<ProcessType> types;
    private final Capabilities capabilities;
    private DeviceSpec spec;

    HandTool(String id, String zh, String en, String descriptionZh, String descriptionEn, String verb, Set<ProcessType> types,
             Capabilities capabilities) {
        this.id = id;
        this.zh = zh;
        this.en = en;
        this.descriptionZh = descriptionZh;
        this.descriptionEn = descriptionEn;
        this.verb = verb;
        this.types = types;
        this.capabilities = capabilities;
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

    /** Word of the progress line ({@code gui.foodindustrial.manual.<verb>}). */
    public String verb() {
        return verb;
    }

    public DeviceSpec spec() {
        return spec;
    }

    /** Registers the device specs. Called once during mod construction. */
    static void registerSpecs() {
        for (HandTool tool : values()) {
            tool.spec = DeviceSpec.register(new DeviceSpec(ModInfo.MOD_ID + ":" + tool.id, DeviceProfile.standard(Tier.T0), tool.types,
                tool.capabilities, new DeviceSpec.Slots(1, 9, 1, 1), true, false, null, true));
        }
    }
}
