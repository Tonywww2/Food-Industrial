package com.tonywww.foodindustrial.core.text;

import com.google.gson.JsonObject;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.datagen.PlatformDatagen;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Language keys (text standard §4) and the zh_cn / en_us entries of the mod. Features add their
 * entries during mod construction with {@link #add}; the data run writes both files after
 * {@link TextChecks} has accepted every entry.
 */
public final class Lang {
    private static final Map<String, String> ZH = new TreeMap<>();
    private static final Map<String, String> EN = new TreeMap<>();
    /** Professional name → common name (text standard §2.1), from the material table. */
    private static final Map<String, String> COMMON_NAMES = new TreeMap<>();
    /** Keys whose text is a material's standard name (checked as chemical names, I31). */
    private static final Set<String> CHEMICAL_NAMES = new HashSet<>();

    private Lang() {
    }

    /** Adds one key in both languages. A key may be added only once. */
    /** Adds an entry whose text is a material's standard name, checked by the chemical name rules (I31). */
    public static void addName(String key, String zh, String en) {
        add(key, zh, en);
        CHEMICAL_NAMES.add(key);
    }

    public static void add(String key, String zh, String en) {
        if (ZH.containsKey(key)) {
            throw new IllegalStateException("Duplicate language key " + key);
        }
        ZH.put(key, zh);
        EN.put(key, en);
    }

    /**
     * Declares that {@code professional} has the common name {@code common}: its name must be written
     * {@code 专业名称（日常名称）} and the common name never stands alone (checked at data generation).
     */
    public static void addCommonName(String professional, String common) {
        COMMON_NAMES.put(professional, common);
    }

    /** Whether {@code key} was added by {@link #addName} (its text follows the chemical name rules). */
    static boolean isChemicalName(String key) {
        return CHEMICAL_NAMES.contains(key);
    }

    public static Map<String, String> zh() {
        return Collections.unmodifiableMap(ZH);
    }

    public static Map<String, String> en() {
        return Collections.unmodifiableMap(EN);
    }

    public static String item(String id) {
        return "item." + ModInfo.MOD_ID + "." + id;
    }

    public static String block(String id) {
        return "block." + ModInfo.MOD_ID + "." + id;
    }

    public static String fluid(String id) {
        return "fluid_type." + ModInfo.MOD_ID + "." + id;
    }

    /** Shift description of an item, block or fluid. */
    public static String description(String id) {
        return "tooltip." + ModInfo.MOD_ID + "." + id + ".desc";
    }

    public static String jeiCategory(String recipeType) {
        return "jei." + ModInfo.MOD_ID + ".category." + recipeType;
    }

    public static String condition(String key) {
        return "condition." + ModInfo.MOD_ID + "." + key;
    }

    /** GUI keys of machines/04 §7, e.g. {@code gui("status", "output_full")}. */
    public static String gui(String group, String key) {
        return "gui." + ModInfo.MOD_ID + "." + group + "." + key;
    }

    public static String creativeTab(String id) {
        return "itemGroup." + ModInfo.MOD_ID + "." + id;
    }

    /** Records the tag files the generators write ({@link TagNames}). Called once by the framework's catalogue. */
    public static void bootstrap() {
        TagNames.bootstrap();
    }

    /**
     * The generator {@code lang}: the language files, after the texts are checked. It runs after all other generators
     * (the framework's catalogue adds it last), when the tag names are known from the tag files they wrote.
     */
    public static void generate(PlatformDatagen.Sink sink) {
        TagNames.addNames();
        TextChecks.checkAll(ZH, EN, COMMON_NAMES, CHEMICAL_NAMES);
        sink.json(PlatformDatagen.Kind.LANG, ModInfo.MOD_ID, "zh_cn", toJson(ZH));
        sink.json(PlatformDatagen.Kind.LANG, ModInfo.MOD_ID, "en_us", toJson(EN));
    }

    private static JsonObject toJson(Map<String, String> entries) {
        JsonObject json = new JsonObject();
        entries.forEach(json::addProperty);
        return json;
    }
}
