package com.tonywww.foodindustrial.core.gui.client;

import com.tonywww.foodindustrial.core.gui.GuiLayout;
import com.tonywww.foodindustrial.core.gui.ModMenus;
import com.tonywww.foodindustrial.platform.client.PlatformClient;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Client side of the machine screens: screen classes, the structure highlight, and the registration point for the
 * widgets a kind of machine draws in its processing zone ({@link #processingWidget(String, Function)}).
 */
public final class ClientGui {
    /** Machine id → widget for its processing zone, built from the zone's frame. */
    private static final Map<String, Function<GuiLayout.Box, ProcessingWidget>> PROCESSING_WIDGETS = new HashMap<>();

    private ClientGui() {
    }

    /**
     * Draws {@code factory}'s widget (built from the processing zone's frame) in the windows of machine {@code machineId}
     * instead of the progress arrow and purity box. Call during mod construction on the physical client.
     */
    public static void processingWidget(String machineId, Function<GuiLayout.Box, ProcessingWidget> factory) {
        PROCESSING_WIDGETS.put(machineId, factory);
    }

    /** The processing-zone widget of machine {@code machineId}, or {@code null}. */
    @Nullable
    static Function<GuiLayout.Box, ProcessingWidget> processingWidget(String machineId) {
        return PROCESSING_WIDGETS.get(machineId);
    }

    /** Called during mod construction on the physical client. */
    public static void bootstrap() {
        PlatformClient.registerScreen(ModMenus.MACHINE, MachineScreen::new);
        PlatformClient.registerScreen(ModMenus.PORT, PortScreen::new);
        PlatformClient.onClientTick(StructureHighlight::tick);
    }
}
