package com.tonywww.foodindustrial;

import com.tonywww.foodindustrial.compat.Compat;
import com.tonywww.foodindustrial.content.Content;
import com.tonywww.foodindustrial.core.Core;
import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.dev.DevTestContent;
import com.tonywww.foodindustrial.platform.Platform;

/**
 * The wiring of the mod, in the outer layer: {@link #init()} starts every module. The mod's id and logger are in
 * {@link ModInfo} at the bottom layer; nothing below the outer layer may use this class (ARCHITECTURE.md section 2).
 * <p>
 * The loader entrypoint ({@code @Mod}) lives in {@link com.tonywww.foodindustrial.platform.ModEntrypoint};
 * it calls {@link #init()} once during mod construction. This class and everything outside the
 * {@code platform} package must not contain Stonecutter conditions, loader imports or version-specific
 * Minecraft APIs; use the {@code platform} API instead (see CONVENTIONS.md).
 */
public final class FoodIndustrial {
    private FoodIndustrial() {
    }

    /**
     * Mod construction hook: starts the catalogues of the layers, in this order. Each catalogue starts its modules in
     * registration order: the framework's ({@link Core}), the content's ({@link Content}, which also starts the framework
     * parts that register among the content), the compatibility modules' ({@link Compat}) and, in development, the
     * test content ({@link DevTestContent}).
     */
    public static void init() {
        ModInfo.LOGGER.info("Initializing {} on {} / Minecraft {}", ModInfo.MOD_ID, Platform.loaderName(), Platform.minecraftVersion());
        Core.bootstrap();
        Content.bootstrap();
        Compat.bootstrap();
        if (Platform.isDevelopment()) {
            DevTestContent.bootstrap();
        }
    }
}
