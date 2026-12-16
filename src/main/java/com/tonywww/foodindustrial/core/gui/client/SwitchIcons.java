package com.tonywww.foodindustrial.core.gui.client;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.gui.GuiLayout;
import com.tonywww.foodindustrial.core.machine.component.SideConfig;
import com.tonywww.foodindustrial.core.quality.FlavorType;
import com.tonywww.foodindustrial.platform.client.gui.Canvas;
import net.minecraft.network.chat.Component;

/** Native-size controls from tools/art/gui/mode_icons.py. No fractional scaling of small sprites. */
public final class SwitchIcons {
    private static final String GUI = ModInfo.MOD_ID + ":textures/gui/";
    private static final String SHEET = GUI + "switches.png";
    private static final FlavorType[] FLAVORS = FlavorType.values();

    private SwitchIcons() {
    }

    enum Toolbar {
        DISPLAY_OFF, DISPLAY_ON, STRUCTURE, RETURN
    }

    enum Label {
        OFF(0), INPUT(1), OUTPUT(2), BOTH(3), ADDITIVE(4), AUTO_OFF(5), AUTO_ON(6),
        ALL(0, 22, 8), MAIN(1, 22, 8), BYPRODUCT(2, 22, 8), TANK(3, 22, 8);

        final int u;
        final int v;
        final int size;

        Label(int column) {
            this(column, 12, 10);
        }

        Label(int column, int row, int size) {
            this.u = column * size;
            this.v = row;
            this.size = size;
        }

        static Label direction(SideConfig.Mode direction) {
            return switch (direction) {
                case OFF -> OFF;
                case INPUT -> INPUT;
                case OUTPUT -> OUTPUT;
                case BOTH -> BOTH;
                case ADDITIVE -> ADDITIVE;
            };
        }
    }

    private static void background(Canvas canvas, GuiLayout.Box box, boolean hovered, boolean selected) {
        Widgets.button(canvas, box.x(), box.y(), box.w(), box.h(), hovered, selected);
        if (selected && hovered) {
            canvas.fill(box.x() + 1, box.y() + 1, box.x() + box.w() - 1, box.y() + 2, Widgets.AMBER);
        }
    }

    static void toolbar(Canvas canvas, GuiLayout.Box box, Toolbar icon, boolean hovered, boolean selected) {
        background(canvas, box, hovered, selected);
        canvas.blit(SHEET, box.centerX(12), box.centerY(12), icon.ordinal() * 12, 0, 12, 12, 128, 64);
    }

    static void mode(Canvas canvas, GuiLayout.Box box, String id, boolean hovered) {
        background(canvas, box, hovered, false);
        canvas.blit(GUI + "mode/" + id + ".png", box.centerX(12), box.centerY(12), 0, 0, 12, 12, 12, 12);
    }

    static void flavor(Canvas canvas, GuiLayout.Box box, int target, boolean hovered) {
        boolean fixed = target >= 0 && target < FLAVORS.length;
        String id = fixed ? FLAVORS[target].id() : "auto";
        background(canvas, box, hovered, fixed);
        canvas.blit(GUI + "flavor/" + id + ".png", box.centerX(12), box.centerY(12), 0, 0, 12, 12, 12, 12);
    }

    /** Centre the icon and its localised label as one group. */
    static void labeled(Canvas canvas, GuiLayout.Box box, Label icon, Component text, boolean hovered, boolean selected) {
        background(canvas, box, hovered, selected);
        int width = Math.min(box.w() - 6 - icon.size, canvas.width(text));
        int x = box.centerX(width + icon.size + 2);
        canvas.blit(SHEET, x, box.centerY(icon.size), icon.u, icon.v, icon.size, icon.size, 128, 64);
        Widgets.fitText(canvas, text, x + icon.size + 2, box.centerY(8), width, Widgets.TEXT_LIGHT, true);
    }

    /** The action buttons inside a custom processing widget. */
    public static void action(Canvas canvas, GuiLayout.Box box, int column, boolean hovered, boolean enabled) {
        background(canvas, box, hovered && enabled, false);
        canvas.blit(SHEET, box.centerX(10), box.centerY(10), column * 10, enabled ? 30 : 40, 10, 10, 128, 64);
    }
}
