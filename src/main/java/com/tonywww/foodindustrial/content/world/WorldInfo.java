package com.tonywww.foodindustrial.content.world;

import com.tonywww.foodindustrial.core.gui.RecipeInfo;

import java.util.Locale;

/**
 * Where raw materials come from, as JEI information pages (additives/10 §5 原料来源, I22): ores, crust blocks, wild
 * crops, sea plants, the rubber tree, tartar and seawater. Places follow the world generation of I07
 * ({@code ModWorldgen}); texts are drafts awaiting review (2026-11-11). Added through the GUI framework's
 * {@link RecipeInfo} by {@link ModWorldBlocks#bootstrap()}, after the pages of the world sources.
 */
final class WorldInfo {
    private WorldInfo() {
    }

    static void bootstrap() {
        page(ModWorldBlocks.GYPSUM_ORE.id(), "在沙漠和恶地的 0–80 层用镐开采", "Mine with a pickaxe in deserts and badlands at Y 0–80");
        page(ModWorldBlocks.ALUNITE_ORE.id(), "分布在山地和风袭丘陵的 32–160 层", "Found in mountains and windswept hills at Y 32–160");
        page(ModWorldBlocks.ROCK_SALT.id(), "主世界的 0–48 层有大型岩盐矿脉", "Large veins all over the Overworld at Y 0–48");
        page(ModWorldBlocks.MAGNESITE_ORE.id(), "分布在主世界的 0–64 层", "Found all over the Overworld at Y 0–64");
        page(ModWorldBlocks.SELENIUM_ORE.id(), "分布在主世界的 0–48 层", "Found all over the Overworld at Y 0–48");
        page(ModWorldBlocks.CHROMITE_ORE.id(), "分布在山地和风袭丘陵的 0–64 层", "Found in mountains and windswept hills at Y 0–64");
        page(ModWorldBlocks.APATITE_ORE.id(), "未安装 Thermal Foundation 时，主世界的 0–64 层会生成磷灰石矿石", "Found at Y 0–64 in the Overworld when Thermal Foundation is absent");
        page(ModWorldBlocks.SULFUR_ORE.id(), "未安装 Thermal Foundation 时，主世界的 0–32 层会生成硫矿石。用镐开采可获得硫（硫磺）", "Found at Y 0–32 in the Overworld when Thermal Foundation is absent; drops sulfur");
        for (OreMetal metal : OreMetal.values()) {
            metal(metal);
        }
        page(ModWorldBlocks.OIL_SHALE.id(), "未安装 Thermal Foundation 时，主世界的 0–64 层会生成油页岩。用石镐或更好的镐开采，干馏可得原油",
            "Found at Y 0–64 in the Overworld when Thermal Foundation is absent; mine with a stone pickaxe, dry-distil for crude oil");
        // I44 (08 §C 矿类)
        page(ModWorldBlocks.ILMENITE.id(), "分布在主世界的 0–48 层", "Found all over the Overworld at Y 0–48");
        page(ModWorldBlocks.PYROLUSITE.id(), "分布在主世界的 0–64 层", "Found all over the Overworld at Y 0–64");
        page("attapulgite", "在沙漠和恶地的 40–80 层挖掘凹凸棒石黏土矿层", "Dug from attapulgite deposits under deserts and badlands at Y 40–80");
        page("bentonite_ore", "在沙漠和恶地的 32–80 层挖掘膨润土矿层", "Dug from bentonite deposits under deserts and badlands at Y 32–80");
        page("diatomite", "在沼泽、红树林沼泽和河流的 32–64 层用铲挖掘硅藻土矿层",
            "Dig diatomite deposits with a shovel in swamps, mangrove swamps and rivers at Y 32–64");
        page("perlite_ore", "在山地和风袭丘陵的 32–160 层开采珍珠岩矿层", "Mined from perlite deposits in mountains and windswept hills at Y 32–160");
        page("talc_ore", "在山地和风袭丘陵的 0–96 层开采滑石矿层", "Mined from talc deposits in mountains and windswept hills at Y 0–96");
        page(ModWorldBlocks.TRONA_ORE.id(), "埋在沙漠和恶地地表的沙子或陶瓦中", "Found in surface sand or terracotta in deserts and badlands");
        page(ModWorldBlocks.NITRATINE.id(), "埋在沙漠和恶地地表的沙子或陶瓦中", "Found in surface sand or terracotta in deserts and badlands");
        page(ModWorldBlocks.NITRE_SOIL.id(), "上方有遮挡的泥土和砂土会逐渐变成硝土，附近有牲畜时转化更快", "Sheltered dirt and coarse dirt turn into nitre soil faster near livestock");
        crop(ModWorldBlocks.STEVIA, "在平原和热带草原采集后，可直接种在耕地上", "Grows wild in plains and savannas; can be planted");
        crop(ModWorldBlocks.MINT, "在平原和草甸采集后，可直接种在耕地上", "Grows wild in plains and meadows; can be planted");
        crop(ModWorldBlocks.TURMERIC, "在丛林和热带草原采集后，可直接种在耕地上", "Grows wild in jungles and savannas; can be planted");
        crop(ModWorldBlocks.CHILI, "在平原和热带草原采集后，可直接种在耕地上", "Grows wild in plains and savannas; can be planted");
        crop(ModWorldBlocks.ROSEMARY, "在草甸和风袭丘陵采集后，可直接种在耕地上", "Grows wild in meadows and windswept hills; can be planted");
        crop(ModWorldBlocks.INDIGO_PLANT, "在河边和沼泽采集后，可直接种在耕地上", "Grows wild by rivers and in swamps; can be planted");
        crop(ModWorldBlocks.PADDY, "在沼泽和河边采集稻谷后，可直接种在耕地上。收获时会同时获得稻草，稻谷碾磨后可得大米和米糠",
            "Grows wild in swamps and by rivers; can be planted; the harvest gives straw too; milled into rice and rice bran");
        produce(ModWorldBlocks.GARDENIA_BUSH, "栀子丛生长在丛林中，结果后空手右键即可采摘", "Gardenia bushes in jungles bear fruit; right-click to pick");
        produce(ModWorldBlocks.VANILLA, "香荚兰长在丛林原木上，成熟后采收豆荚", "Grows on jungle tree trunks; pick when ripe");
        block(ModWorldBlocks.GELIDIUM, "生长在暖水海洋和温水海洋的海底", "Grows on the floor of warm and lukewarm oceans");
        block(ModWorldBlocks.EUCHEUMA, "生长在暖水海洋的海底", "Grows on the floor of warm oceans");
        block(ModWorldBlocks.LAVER, "生长在冷水海洋和温水海洋的海底", "Grows on the floor of cold and lukewarm oceans");
        block(ModWorldBlocks.OYSTER_REEF, "破坏暖水海洋或温水海洋海底的蚝礁会掉落蚝。若要取下整块蚝礁，需用剪刀或精准采集工具", "On the floor of warm and lukewarm oceans; "
            + "break it for oysters, Silk Touch or shears keep it");
        page("oyster", "破坏暖水海洋或温水海洋海底的蚝礁可获得蚝，钓鱼时也有机会钓到", "From oyster reefs on warm and lukewarm ocean floors; now and then fished up");
        block(ModWorldBlocks.RUBBER_LOG, "橡胶树生长在丛林中。副手拿玻璃瓶，用主手的刀右键原木采集乳胶", "Rubber trees grow in jungles. Use a knife on the log with a glass bottle in the off hand to collect latex");
        block(ModWorldBlocks.RUBBER_SAPLING, "橡胶树生长在丛林中，树叶有时会掉落树苗", "Dropped by rubber tree leaves in jungles");
        page("potassium_bitartrate", "在寒冷群系或紧贴冰块处放置木桶罐，再倒入葡萄酒。罐壁结出酒石后，用刀刮下即可", "Wine in a wooden tank kept cold or by ice deposits it; scrape it off with a knife");
        page("wine_lees", "刮下木桶罐里的酒石时，会一并得到酒脚", "Comes off a wooden tank with the tartar");
        page("seawater_bucket", "在海洋或沙滩群系抽取海水时，海水泵至少要有一面与水相邻", "Pumped by a seawater pump beside water in an ocean or beach biome");
    }

    /** A metal ore's page (silver's text of 2026-12-16; the others in the same words, 2026-12-17). */
    private static void metal(OreMetal metal) {
        String raw = metal.nameEn().toLowerCase(Locale.ROOT);
        String y = metal.minY() + "–" + metal.maxY();
        Fallbacks fallback = metal.fallback();
        if (fallback != null) {
            page(metal.oreId(), "未安装 " + fallback.providerName() + " 时，主世界的 " + y + " 层会生成" + metal.nameZh() + "矿石。用铁镐或更好的镐开采可获得粗"
                + metal.nameZh(), "Found at Y " + y + " in the Overworld when " + fallback.providerName()
                + " is absent; mine with an iron pickaxe for raw " + raw);
        } else {
            page(metal.oreId(), "分布在主世界的 " + y + " 层。用铁镐或更好的镐开采可获得粗" + metal.nameZh(),
                "Found all over the Overworld at Y " + y + "; mine with an iron pickaxe for raw " + raw);
        }
    }

    private static void page(String name, String zh, String en) {
        RecipeInfo.page(name, zh, en);
    }

    private static void crop(ModWorldBlocks.Crop crop, String zh, String en) {
        RecipeInfo.page(crop.id(), crop.produce(), zh, en);
    }

    private static void produce(ModWorldBlocks.Entry entry, String zh, String en) {
        RecipeInfo.page(entry.id(), entry.produce() != null ? entry.produce() : entry.item(), zh, en);
    }

    private static void block(ModWorldBlocks.Entry entry, String zh, String en) {
        RecipeInfo.page(entry.id(), zh, en);
    }
}
