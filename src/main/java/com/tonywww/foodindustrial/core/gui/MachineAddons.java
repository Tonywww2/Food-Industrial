package com.tonywww.foodindustrial.core.gui;

import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * What one kind of machine adds to the framework's machine window and readout: values of its own in the synced
 * {@link MachineView} (the culture plate, {@link MachineView#PLATE}), the menu action {@link MenuActions#CULTURE}, a
 * status line, the readout's "interrupted" line. A content module registers its add-on during mod construction
 * ({@code content.machine.bio}); the framework asks every registered add-on, and an add-on answers only for its own
 * machines. The client side of the window has its own registration point ({@code core.gui.client.ClientGui}).
 */
public final class MachineAddons {
    /** One kind of machine's additions; each method answers "nothing" for other machines. */
    public interface Addon {
        /** View groups beyond the common ones that the menu of {@code definition} syncs ({@code machine} is null on the client). */
        default int syncGroups(MachineDefinition definition, @Nullable MachineBlockEntity machine) {
            return 0;
        }

        /** Fills this add-on's groups among {@code groups} of {@code view} from {@code machine} (server side). */
        default void capture(MachineBlockEntity machine, int groups, MachineView view) {
        }

        /** Runs the menu action {@code action} with its arguments on {@code machine} (server side). */
        default void action(MachineBlockEntity machine, int action, int a, int b) {
        }

        /** The status line of a running machine of {@code definition} when this add-on shows its own, else {@code null}. */
        @Nullable
        default Component status(MachineView view, MachineDefinition definition) {
            return null;
        }

        /** Whether {@code machine}'s run was interrupted (shown by the readout). */
        default boolean interrupted(MachineBlockEntity machine) {
            return false;
        }
    }

    private static final List<Addon> ADDONS = new ArrayList<>();

    private MachineAddons() {
    }

    /** Adds an add-on. Call during mod construction. */
    public static void register(Addon addon) {
        ADDONS.add(addon);
    }

    static int syncGroups(MachineDefinition definition, @Nullable MachineBlockEntity machine) {
        int groups = 0;
        for (Addon addon : ADDONS) {
            groups |= addon.syncGroups(definition, machine);
        }
        return groups;
    }

    static void capture(MachineBlockEntity machine, int groups, MachineView view) {
        for (Addon addon : ADDONS) {
            addon.capture(machine, groups, view);
        }
    }

    static void action(MachineBlockEntity machine, int action, int a, int b) {
        for (Addon addon : ADDONS) {
            addon.action(machine, action, a, b);
        }
    }

    @Nullable
    static Component status(MachineView view, MachineDefinition definition) {
        for (Addon addon : ADDONS) {
            Component status = addon.status(view, definition);
            if (status != null) {
                return status;
            }
        }
        return null;
    }

    static boolean interrupted(MachineBlockEntity machine) {
        for (Addon addon : ADDONS) {
            if (addon.interrupted(machine)) {
                return true;
            }
        }
        return false;
    }
}
