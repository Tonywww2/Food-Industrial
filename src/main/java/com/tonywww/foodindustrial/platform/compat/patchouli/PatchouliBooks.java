package com.tonywww.foodindustrial.platform.compat.patchouli;

import net.minecraft.server.level.ServerPlayer;
//? if <26.4 {
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.PlatformIdentifier;
import vazkii.patchouli.api.PatchouliAPI;
//?}

/** Opens the mod's Patchouli books (I23); does nothing when Patchouli is not installed. */
public final class PatchouliBooks {
    private PatchouliBooks() {
    }

    /**
     * Whether a Patchouli version exists for this node (up to 26.1; none for 26.4 yet, 2026-12-22), installed or not:
     * without one the node has no manual.
     */
    public static boolean onNode() {
        //? if >=26.4 {
        /*return false;
        *///?} else {
        return true;
        //?}
    }

    /** Opens book {@code foodindustrial:<book>} for {@code player}; {@code false} without Patchouli. */
    public static boolean open(ServerPlayer player, String book) {
        //? if >=26.4 {
        /*return false;
        *///?} else {
        if (!Platform.isModLoaded("patchouli")) {
            return false;
        }
        Api.open(player, book);
        return true;
        //?}
    }

    //? if <26.4 {
    /** Kept apart so Patchouli classes load only when the mod is present. */
    private static final class Api {
        static void open(ServerPlayer player, String book) {
            PatchouliAPI.get().openBookGUI(player, PlatformIdentifier.id(book));
        }
    }
    //?}
}
