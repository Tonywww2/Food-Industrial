package com.tonywww.foodindustrial.core.machine;

import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.core.machine.entity.PortBlockEntity;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiConsumer;

/**
 * Opens the window of a machine or a multiblock port for a player. The machine framework only asks for it; the GUI
 * framework, which owns the menus, sets how ({@code core.gui.ModMenus}, during mod construction).
 */
public final class MachineWindows {
    private static BiConsumer<ServerPlayer, MachineBlockEntity> machineWindow;
    private static BiConsumer<ServerPlayer, PortBlockEntity> portWindow;

    private MachineWindows() {
    }

    /** Sets how the windows open. Called once during mod construction by the GUI framework. */
    public static void set(BiConsumer<ServerPlayer, MachineBlockEntity> machine, BiConsumer<ServerPlayer, PortBlockEntity> port) {
        machineWindow = machine;
        portWindow = port;
    }

    /** Opens {@code machine}'s window for {@code player} (server side). */
    public static void open(ServerPlayer player, MachineBlockEntity machine) {
        machineWindow.accept(player, machine);
    }

    /** Opens {@code port}'s window for {@code player} (server side). */
    public static void open(ServerPlayer player, PortBlockEntity port) {
        portWindow.accept(player, port);
    }
}
