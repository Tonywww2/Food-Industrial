package fi.trailer;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

/**
 * A pointer for the window shots. It only tells the game where its own pointer is and calls the screen's own click
 * methods; the computer's mouse is never read or moved. It is drawn into the frame, because the real one is not in it.
 */
final class Pointer {
    private static final String[] ARROW = {
        "X",
        "XX",
        "X.X",
        "X..X",
        "X...X",
        "X....X",
        "X.....X",
        "X......X",
        "X.......X",
        "X........X",
        "X.........X",
        "X......XXXXX",
        "X...X..X",
        "X..XX..X",
        "X.X  X..X",
        "XX   X..X",
        "X     X..X",
        "      X..X",
        "       XX"};
    private double fromX;
    private double fromY;
    private double toX;
    private double toY;
    private long start;
    private long length;
    double x;
    double y;

    void to(double toX, double toY, long ms) {
        fromX = x;
        fromY = y;
        this.toX = toX;
        this.toY = toY;
        length = ms * 1_000_000L;
        start = Driver.clock();
        frame();
    }

    /** @return whether the pointer has arrived */
    boolean frame() {
        double u = length <= 0 ? 1 : Math.min(1, (Driver.clock() - start) / (double) length);
        double e = u * u * u * (u * (u * 6 - 15) + 10);
        x = fromX + (toX - fromX) * e;
        y = fromY + (toY - fromY) * e;
        return u >= 1;
    }

    /** {@code slot:<n>} of the open window, or {@code gui:<x>,<y>} from its top left corner; the answer is in interface pixels. */
    static double[] place(Minecraft mc, String text) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) mc.f_91080_;
        if (text.startsWith("slot:")) {
            Slot slot = screen.m_6262_().f_38839_.get(Integer.parseInt(text.substring(5)));
            return new double[] {field(screen, "f_97735_") + slot.f_40220_ + 9, field(screen, "f_97736_") + slot.f_40221_ + 9};
        }
        String[] at = text.substring(4).split(",");
        return new double[] {field(screen, "f_97735_") + Double.parseDouble(at[0]), field(screen, "f_97736_") + Double.parseDouble(at[1])};
    }

    private static int field(AbstractContainerScreen<?> screen, String name) {
        try {
            Field f = AbstractContainerScreen.class.getDeclaredField(name);
            f.setAccessible(true);
            return f.getInt(screen);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Moves the open window sideways, so that wide tooltips have room on its right. */
    static void left(Minecraft mc, int left, boolean width) {
        if (width) {
            // the game's own container windows centre their background by the screen's width
            mc.f_91080_.f_96543_ = 2 * left + 176;
        }
        try {
            Field f = AbstractContainerScreen.class.getDeclaredField("f_97735_");
            f.setAccessible(true);
            f.setInt(mc.f_91080_, left);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static String slots(Minecraft mc) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) mc.f_91080_;
        StringBuilder text = new StringBuilder("window at " + field(screen, "f_97735_") + "," + field(screen, "f_97736_") + ":");
        for (int i = 0; i < screen.m_6262_().f_38839_.size(); i++) {
            Slot slot = screen.m_6262_().f_38839_.get(i);
            text.append(' ').append(i).append('(').append(slot.f_40220_).append(',').append(slot.f_40221_).append(')').append(slot.m_7993_().m_41619_() ? "" : "=" + slot.m_7993_());
        }
        return text.toString();
    }

    void click(Screen screen, int button) {
        screen.m_6375_(x, y, button);
        screen.m_6348_(x, y, button);
    }

    void draw(GuiGraphics graphics) {
        PoseStack pose = graphics.m_280168_();
        pose.m_85836_();
        pose.m_252880_((float) x, (float) y, 900F);
        pose.m_85841_(0.5F, 0.5F, 1F);
        for (int row = 0; row < ARROW.length; row++) {
            String line = ARROW[row];
            for (int from = 0; from < line.length(); ) {
                char c = line.charAt(from);
                int end = from;
                while (end < line.length() && line.charAt(end) == c) {
                    end++;
                }
                if (c != ' ') {
                    graphics.m_280509_(from, row, end, row + 1, c == 'X' ? 0xFF0B0B0E : 0xFFFFFFFF);
                }
                from = end;
            }
        }
        graphics.m_280262_();
        pose.m_85849_();
    }
}
