package com.tonywww.foodindustrial.platform.gui;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

/**
 * A menu slot that belongs to a {@link Group}. From 26.4 on the Tab key walks a window group by group and the narrator
 * names the group; before, slots have none.
 */
public class PlatformSlot extends Slot {
    /** What a slot is for. */
    public enum Group {
        INPUT,
        FUEL,
        OUTPUT,
        /** Slots of the window that take no part in the processing (upgrades, modules). */
        OTHER,
        /** The player's inventory without the hotbar. */
        INVENTORY,
        HOTBAR
    }

    public PlatformSlot(Container container, int index, int x, int y, Group group) {
        //? if >=26.4 {
        /*super(container, index, x, y, section(group));
        *///?} else {
        super(container, index, x, y);
        //?}
    }

    //? if >=26.4 {
    /*private static Section section(Group group) {
        return switch (group) {
            case INPUT -> Section.INPUT;
            case FUEL -> Section.FUEL;
            case OUTPUT -> Section.RESULT;
            case OTHER -> Section.CONTAINER;
            case INVENTORY -> Section.INVENTORY;
            case HOTBAR -> Section.HOTBAR;
        };
    }
    *///?}
}
