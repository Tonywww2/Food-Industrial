package com.tonywww.foodindustrial.core.gui.client;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.gui.GuiLayout;
import com.tonywww.foodindustrial.platform.client.gui.Canvas;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * Drawing of the screen elements from the cast-steel textures of {@code tools/art/gui/gui_textures.py}
 * (machines/04, 2026-11-05): windows and panels are cut from 256 × 256 frames into four corners, so
 * any size up to 256 works; coordinates of {@code elements.png} are mirrored from the script.
 */
public final class Widgets {
    public static final String WINDOW = ModInfo.MOD_ID + ":textures/gui/window.png";
    public static final String ELEMENTS = ModInfo.MOD_ID + ":textures/gui/elements.png";
    private static final int SIZE = 256;

    /** Panel colours (frame textures). */
    public enum Color {
        BLUE(0xFF6EB0EF), GREEN(0xFF80C680), ORANGE(0xFFF3AC52), RED(0xFFEC7362);

        final int accent;

        Color(int accent) {
            this.accent = accent;
        }

        String texture() {
            return ModInfo.MOD_ID + ":textures/gui/panel_" + name().toLowerCase(Locale.ROOT) + ".png";
        }
    }

    /** 16 × 16 icons in {@code elements.png} row 100. The toolbar uses {@link SwitchIcons}. */
    public enum Icon {
        INFO(0, 100), UPGRADES(16, 100), STRUCTURE(64, 100), MODE(80, 100), HIGHLIGHT(96, 100), DISPLAY(112, 100);

        final int u;
        final int v;

        Icon(int u, int v) {
            this.u = u;
            this.v = v;
        }
    }

    /** 8 × 8 icons of the small panel buttons in {@code elements.png} row 132 (2026-11-05). */
    public enum SmallIcon {
        IGNORE, LOW, HIGH, DISABLED, IN_ITEMS, IN_FLUIDS, OUT_ITEMS, OUT_FLUIDS, BACK;

        int u() {
            return ordinal() * 8;
        }
    }

    /** Size of the small panel buttons (redstone and input/output panels). */
    public static final int SMALL = 12;

    /** Slot frames in row 0, with a darker hotbar variant in row 32. */
    public enum SlotKind {
        NORMAL(0), CATALYST(18), MAIN(36), UPGRADE(54), HOTBAR(152);

        final int u;

        SlotKind(int u) {
            this.u = u;
        }
    }

    public static final int TEXT = 0xFFF2E5C8;
    static final int GOOD = 0xFF8DEC87;
    static final int BAD = 0xFFFF8469;
    /** Over a venting switch that would let out a toxic gas (machines/03 §4.1). */
    static final int VENT_HARMFUL = 0xB0D03A2E;
    static final int GLASS = 0xFF1B1B25;
    static final int AMBER = 0xFFFFDB84;
    public static final int TEXT_LIGHT = 0xFFFFFFFF;
    public static final int CHANNEL_OFF = 0xFF8B8B8B;
    public static final int CHANNEL_INPUT = 0xFF3F76E4;
    public static final int CHANNEL_OUTPUT = 0xFFE07B27;
    /** Side set to feed the additive slots (foods/05 §3, I38): green, apart from input blue and output orange. */
    public static final int CHANNEL_ADDITIVE = 0xFF4FB548;
    public static final int CHANNEL_NONE = 0xFF353641;

    private Widgets() {
    }

    /** Four pieces. On the main window the entire inventory drawer follows the lower edge. */
    private static void frame(Canvas canvas, String texture, int x, int y, int w, int h, int bottom) {
        int top = h - bottom;
        canvas.blit(texture, x, y, 0, 0, w - 4, top, SIZE, SIZE);
        canvas.blit(texture, x + w - 4, y, SIZE - 4, 0, 4, top, SIZE, SIZE);
        canvas.blit(texture, x, y + top, 0, SIZE - bottom, w - 4, bottom, SIZE, SIZE);
        canvas.blit(texture, x + w - 4, y + top, SIZE - 4, SIZE - bottom, 4, bottom, SIZE, SIZE);
    }

    static void window(Canvas canvas, int height, Component title, Component inventory, int buttonsFrom) {
        frame(canvas, WINDOW, 0, 0, GuiLayout.WIDTH, height, GuiLayout.DRAWER);
        int titleEnd = buttonsFrom - 5;
        if (canvas.width(title) + 44 <= titleEnd) {
            canvas.blit(ELEMENTS, titleEnd - 18, 8, 80, 42, 18, 5, SIZE, SIZE);
            titleEnd -= 24;
        }
        fitText(canvas, title, 16, 6, titleEnd - 16, TEXT, true);
        fitText(canvas, inventory, 9, height - 94, 126, TEXT, true);
        int bars = 16 + canvas.width(inventory);
        if (bars < 120) {
            for (int y = height - 92; y <= height - 88; y += 2) {
                canvas.fill(bars, y, 131, y + 1, 0xFF2E303B);
            }
        }
    }

    public static void panel(Canvas canvas, Color color, int x, int y, int w, int h) {
        frame(canvas, color.texture(), x, y, w, h, 4);
    }

    public static void slot(Canvas canvas, SlotKind kind, int x, int y) {
        canvas.blit(ELEMENTS, x, y, kind.u, kind == SlotKind.HOTBAR ? 32 : 0, 18, 18, SIZE, SIZE);
    }

    public static void icon(Canvas canvas, Icon icon, int x, int y) {
        canvas.blit(ELEMENTS, x, y, icon.u, icon.v, 16, 16, SIZE, SIZE);
    }

    public static void lock(Canvas canvas, int x, int y) {
        canvas.blit(ELEMENTS, x, y, 160, 0, 7, 9, SIZE, SIZE);
    }

    /** The last occupied item column can have one or two vacant rows below its final slot. */
    static void grille(Canvas canvas, GuiLayout.Box lastSlot) {
        int row = GuiLayout.TOP + (GuiLayout.ROWS - 1) * GuiLayout.SLOT;
        if (lastSlot.y() < row) {
            canvas.blit(ELEMENTS, lastSlot.x() + 3, row + 5, 176, 32, 12, 8, SIZE, SIZE);
        }
    }

    /** The six-pixel tanks still leave four pixels between the two button edges. */
    /**
     * The venting switch under an output tank; {@code harmful} (a toxic gas in the tank and the switch not off,
     * machines/03 §4.1) turns it red.
     */
    static void ventButton(Canvas canvas, int mode, GuiLayout.Box box, boolean hovered, boolean harmful) {
        button(canvas, box.x(), box.y(), box.w(), box.h(), hovered, mode != 0);
        if (harmful) {
            canvas.fill(box.x() + 1, box.y() + 1, box.x() + box.w() - 1, box.y() + box.h() - 1, VENT_HARMFUL);
        }
        int state = Math.floorMod(mode, 3);
        if (box.w() < 10) {
            canvas.blit(ELEMENTS, box.x() + (box.w() - 4) / 2, box.y() + 2, 192 + state * 4, 32, 4, 5, SIZE, SIZE);
        } else {
            canvas.blit(ELEMENTS, box.x() + (box.w() - 8) / 2, box.y(), 176 + state * 8, 0, 8, 8, SIZE, SIZE);
        }
    }

    /** Narrow tanks need smaller symbols and two separate rows when both markers are present. */
    static void tankMarkers(Canvas canvas, GuiLayout.Box box, boolean locked, boolean gas) {
        boolean narrow = box.w() < 10;
        int x = box.x(), y = box.y() + 1;
        if (locked) {
            if (narrow) {
                canvas.blit(ELEMENTS, x + (box.w() - 6) / 2, y, 208, 32, 6, 7, SIZE, SIZE);
            } else {
                lock(canvas, x + box.w() - 8, y);
            }
            if (box.w() < 17) {
                y += narrow ? 8 : 10;
            }
        }
        if (gas) {
            if (narrow) {
                canvas.blit(ELEMENTS, x + (box.w() - 6) / 2, y, 214, 32, 6, 7, SIZE, SIZE);
            } else {
                canvas.blit(ELEMENTS, x + 1, y, 168, 0, 8, 8, SIZE, SIZE);
            }
        }
    }

    /** Progress arrow, {@code done} of 24 pixels filled. */
    public static void arrow(Canvas canvas, int x, int y, int done) {
        canvas.blit(ELEMENTS, x, y, 80, 0, GuiLayout.ARROW_W, GuiLayout.ARROW_H, SIZE, SIZE);
        if (done > 0) {
            canvas.blit(ELEMENTS, x, y, 104, 0, Math.min(GuiLayout.ARROW_W, done), GuiLayout.ARROW_H, SIZE, SIZE);
        }
    }

    /** Fuel flame, {@code lit} of 14 pixels from the bottom. */
    public static void flame(Canvas canvas, int x, int y, int lit) {
        canvas.blit(ELEMENTS, x, y, 128, 0, 14, 14, SIZE, SIZE);
        if (lit > 0) {
            int h = Math.min(14, lit);
            canvas.blit(ELEMENTS, x, y + 14 - h, 142, 14 - h, 14, h, SIZE, SIZE);
        }
    }

    /** Recessed frame of a tank or bar (cut from the 18 × 64 or 14 × 64 frames). */
    private static void inset(Canvas canvas, int u, int frameW, int x, int y, int w, int h) {
        int corner = 2;
        canvas.blit(ELEMENTS, x, y, u, 32, w - corner, h - corner, SIZE, SIZE);
        canvas.blit(ELEMENTS, x + w - corner, y, u + frameW - corner, 32, corner, h - corner, SIZE, SIZE);
        canvas.blit(ELEMENTS, x, y + h - corner, u, 32 + 64 - corner, w - corner, corner, SIZE, SIZE);
        canvas.blit(ELEMENTS, x + w - corner, y + h - corner, u + frameW - corner, 32 + 64 - corner, corner, corner, SIZE, SIZE);
    }

    /** Tank with its fluid from the bottom and gauge marks. */
    public static void tank(Canvas canvas, int x, int y, int w, int h, FluidAmount fluid, int capacity) {
        inset(canvas, 0, 18, x, y, w, h);
        if (!fluid.isEmpty() && capacity > 0) {
            int inner = h - 2;
            int filled = (int) Math.max(1, Math.min(inner, (long) inner * fluid.amount() / capacity));
            canvas.fluid(fluid, x + 1, y + 1 + inner - filled, w - 2, filled);
        }
        // Keep some of the liquid visible even in a six-pixel tank.
        int step = w < 12 ? 2 : 1;
        for (int tick = step; tick < 8; tick += step) {
            int my = y + 1 + (h - 2) * tick / 8;
            int length = Math.min((w - 1) / 2, tick == 4 ? 5 : tick % 2 == 0 ? 3 : 2);
            canvas.fill(x + 1, my, x + 1 + length, my + 1, tick % 2 == 0 ? 0xC3FFFFFF : 0x709FB4BE);
        }
    }

    /** Energy bar filled {@code value} of {@code max} from the bottom. */
    static void energy(Canvas canvas, GuiLayout.Box box, long value, long max, boolean manual) {
        int x = box.x(), y = box.y(), w = box.w(), h = box.h();
        inset(canvas, 36, 14, x, y, w, h);
        int inner = h - 2;
        int filled = value > 0 && max > 0 ? Math.max(1, (int) (inner * Math.min(1.0, (double) value / max))) : 0;
        if (filled > 0) {
            int top = y + 1 + inner - filled;
            canvas.blit(ELEMENTS, x + 1, top, manual ? 64 : 50, 96 - filled, w - 2, filled, SIZE, SIZE);
            canvas.fill(x + 1, top, x + w - 1, top + 1, 0xFFFFD7A0);
        }
        if (inner - filled >= 11) {
            canvas.blit(ELEMENTS, x + 3, y + 4, manual ? 88 : 80, 32, 6, 7, SIZE, SIZE);
        }
    }

    static void zone(Canvas canvas, GuiLayout.Zone zone) {
        GuiLayout.Box box = zone.frame();
        int x = box.x(), y = box.y(), right = x + box.w(), bottom = y + box.h();
        canvas.fill(x, y, right, bottom, zone.kind() == GuiLayout.ZoneKind.PROCESSING ? 0xFF2A2C36 : 0xFF353640);
        canvas.outline(x, y, box.w(), box.h(), 0xFF1C1E28);
        canvas.fill(x + 1, bottom - 2, right - 1, bottom - 1, 0xFF666674);
        if (zone.kind() == GuiLayout.ZoneKind.INPUTS || zone.kind() == GuiLayout.ZoneKind.PRODUCTS) {
            int color = zone.kind() == GuiLayout.ZoneKind.INPUTS ? 0xFF60BAB5 : 0xFFE69B45;
            canvas.fill(x + 2, y, Math.min(right - 1, x + 16), y + 2, color);
        }
    }

    static void purityFrame(Canvas canvas, GuiLayout.Box box) {
        int x = box.x(), y = box.y();
        canvas.fill(x, y, x + box.w(), y + box.h(), GLASS);
        canvas.fill(x + 1, y + box.h() - 1, x + box.w(), y + box.h(), 0xFF777781);
    }

    /** Button background (normal, hovered or selected) cut from the 120 × 20 frames. */
    public static void button(Canvas canvas, int x, int y, int w, int h, boolean hovered, boolean selected) {
        int u = selected ? 0 : hovered ? 120 : 0;
        int v = selected ? 180 : 160;
        int corner = 2;
        canvas.blit(ELEMENTS, x, y, u, v, w - corner, h - corner, SIZE, SIZE);
        canvas.blit(ELEMENTS, x + w - corner, y, u + 120 - corner, v, corner, h - corner, SIZE, SIZE);
        canvas.blit(ELEMENTS, x, y + h - corner, u, v + 20 - corner, w - corner, corner, SIZE, SIZE);
        canvas.blit(ELEMENTS, x + w - corner, y + h - corner, u + 120 - corner, v + 20 - corner, corner, corner, SIZE, SIZE);
    }

    /** A button with centred text. */
    public static void textButton(Canvas canvas, int x, int y, int w, int h, Component text, boolean hovered, boolean selected) {
        button(canvas, x, y, w, h, hovered, selected);
        int width = Math.min(w - 4, canvas.width(text));
        fitText(canvas, text, x + (w - width) / 2, y + (h - 8) / 2, width, TEXT_LIGHT, true);
    }

    /** A button with a centred 16 × 16 icon. */
    public static void iconButton(Canvas canvas, int x, int y, int size, Icon icon, boolean hovered, boolean selected) {
        button(canvas, x, y, size, size, hovered, selected);
        icon(canvas, icon, x + (size - 16) / 2, y + (size - 16) / 2);
    }

    /** A {@link #SMALL} button with a centred 8 × 8 icon. */
    public static void smallButton(Canvas canvas, int x, int y, SmallIcon icon, boolean hovered, boolean selected) {
        button(canvas, x, y, SMALL, SMALL, hovered, selected);
        int inset = (SMALL - 8) / 2;
        canvas.blit(ELEMENTS, x + inset, y + inset, icon.u(), 132, 8, 8, SIZE, SIZE);
    }

    /** Text shrunk to {@code maxWidth} when longer. */
    public static void fitText(Canvas canvas, Component text, int x, int y, int maxWidth, int color, boolean shadow) {
        int width = canvas.width(text);
        if (width <= maxWidth) {
            canvas.text(text, x, y, color, shadow);
            return;
        }
        float scale = (float) maxWidth / width;
        canvas.push();
        canvas.translate(x, y + (1 - scale) * 4);
        canvas.scale(scale);
        canvas.text(text, 0, 0, color, shadow);
        canvas.pop();
    }
}
