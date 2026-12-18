package com.tonywww.foodindustrial.content.world;

import org.jetbrains.annotations.Nullable;

/**
 * The metals with an ore of this mod (additives/08 §C, 11 问题 14): each has an ore block that drops its raw metal like
 * vanilla gold ore, and an ingot smelted from either; the three join the common {@code ores}, {@code raw_materials} and
 * {@code ingots} tags and the ingot joins {@code materials/<id>}. One row per metal: IDs ({@code <id>_ore},
 * {@code raw_<id>}, {@code <id>_ingot}), names and the overworld veins (stone only, {@code count} tries a chunk). The
 * textures' colours are the per-metal ramps of {@code tools/art/palette.py}.
 * <p>
 * {@link #fallback()} is the one setting of when an ore generates: a {@link Fallbacks} entry (only while its providing
 * mod is absent, unless forced in the config) or {@code null}, always. Silver came first (2026-12-16); the user added
 * the other eleven on 2026-12-17: nickel and tin as fallbacks keyed on Thermal Foundation like silver, the nine that
 * Thermal does not provide always (like the selenium and chromite ores). Palladium followed the same evening, so that
 * the last metal tag without a source of this mod has one. Heights, counts and sizes are the
 * implementer's proposals under review (docs/review-2026-12.md).
 */
public enum OreMetal {
    SILVER("silver", "银", "Silver", Fallbacks.SILVER, 0, 32, 3, 7),
    NICKEL("nickel", "镍", "Nickel", Fallbacks.NICKEL, 0, 48, 4, 8),
    COBALT("cobalt", "钴", "Cobalt", null, 0, 32, 3, 6),
    TIN("tin", "锡", "Tin", Fallbacks.TIN, 16, 64, 5, 8),
    /** The mod's tags spell it {@code aluminum} ({@code ingots/aluminum}, the aluminium can). */
    ALUMINUM("aluminum", "铝", "Aluminum", null, 32, 80, 5, 9),
    ZINC("zinc", "锌", "Zinc", null, 0, 64, 4, 8),
    VANADIUM("vanadium", "钒", "Vanadium", null, 0, 32, 2, 6),
    RHODIUM("rhodium", "铑", "Rhodium", null, 0, 16, 1, 4),
    MOLYBDENUM("molybdenum", "钼", "Molybdenum", null, 0, 32, 2, 6),
    BISMUTH("bismuth", "铋", "Bismuth", null, 0, 48, 2, 6),
    PLATINUM("platinum", "铂", "Platinum", null, 0, 16, 1, 5),
    TUNGSTEN("tungsten", "钨", "Tungsten", null, 0, 24, 2, 6),
    /** Added 2026-12-17 (evening) so that {@code materials/palladium} has a source of this mod (11 问题 4, 21). */
    PALLADIUM("palladium", "钯", "Palladium", null, 0, 16, 1, 5);

    private final String id;
    private final String nameZh;
    private final String nameEn;
    @Nullable
    private final Fallbacks fallback;
    private final int minY;
    private final int maxY;
    private final int count;
    private final int size;

    OreMetal(String id, String nameZh, String nameEn, @Nullable Fallbacks fallback, int minY, int maxY, int count, int size) {
        this.id = id;
        this.nameZh = nameZh;
        this.nameEn = nameEn;
        this.fallback = fallback;
        this.minY = minY;
        this.maxY = maxY;
        this.count = count;
        this.size = size;
    }

    /** The metal's name in tags ({@code materials/<id>}, {@code ingots/<id>}) and IDs. */
    public String id() {
        return id;
    }

    public String nameZh() {
        return nameZh;
    }

    public String nameEn() {
        return nameEn;
    }

    /** The fallback the ore generates under, or {@code null} when it always generates. */
    @Nullable
    public Fallbacks fallback() {
        return fallback;
    }

    public String oreId() {
        return id + "_ore";
    }

    public String rawId() {
        return "raw_" + id;
    }

    public String ingotId() {
        return id + "_ingot";
    }

    public int minY() {
        return minY;
    }

    public int maxY() {
        return maxY;
    }

    /** Tries a chunk. */
    public int count() {
        return count;
    }

    /** Vein size. */
    public int size() {
        return size;
    }
}
