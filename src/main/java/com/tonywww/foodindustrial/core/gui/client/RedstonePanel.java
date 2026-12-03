package com.tonywww.foodindustrial.core.gui.client;

import com.tonywww.foodindustrial.core.gui.GuiLayout;
import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.gui.MachineMenu;
import com.tonywww.foodindustrial.core.gui.MenuActions;
import com.tonywww.foodindustrial.core.machine.component.RedstoneControl;
import com.tonywww.foodindustrial.platform.client.gui.Canvas;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * The redstone panel of the machine screen (machines/04 §2): four buttons (ignore, low, high, disabled) and the name of
 * the current mode. {@link MachineScreen} places the panel and passes it the origin of its content.
 */
final class RedstonePanel {
    /** Pitch of the redstone buttons. */
    private static final int SMALL_PITCH = Widgets.SMALL + 2;
    private static final Widgets.SmallIcon[] REDSTONE_ICONS = {Widgets.SmallIcon.IGNORE, Widgets.SmallIcon.LOW, Widgets.SmallIcon.HIGH, Widgets.SmallIcon.DISABLED};

    private final MachineScreen screen;
    private final MachineMenu menu;

    RedstonePanel(MachineScreen screen, MachineMenu menu) {
        this.screen = screen;
        this.menu = menu;
    }

    /** Content width of the redstone panel: the buttons, every mode name, the title. */
    int contentWidth() {
        int width = Math.max(4 * SMALL_PITCH - 2, screen.titleRoom(Component.translatable(GuiText.key("panel", MachineScreen.Panel.REDSTONE.key)), false));
        for (RedstoneControl control : RedstoneControl.values()) {
            width = Math.max(width, screen.font().width(Component.translatable(GuiText.key("redstone", control.id()))));
        }
        return width;
    }

    void draw(Canvas canvas, int cx, int cy, int mx, int my) {
        for (int i = 0; i < 4; i++) {
            GuiLayout.Box button = redstoneButton(cx, cy, i);
            Widgets.smallButton(canvas, button.x(), button.y(), REDSTONE_ICONS[i], button.contains(mx, my), screen.view().redstone == i);
        }
        RedstoneControl current = RedstoneControl.byIndex(screen.view().redstone);
        canvas.text(Component.translatable(GuiText.key("redstone", current.id())), cx, cy + Widgets.SMALL + 4, 0xFFFFFFFF, true);
    }

    private static GuiLayout.Box redstoneButton(int cx, int cy, int i) {
        return new GuiLayout.Box(cx + i * SMALL_PITCH, cy, Widgets.SMALL, Widgets.SMALL);
    }

    /** Tooltip of a redstone button: the mode's name. */
    void tooltip(int cx, int cy, int mx, int my, List<Component> lines) {
        for (int i = 0; i < 4; i++) {
            if (redstoneButton(cx, cy, i).contains(mx, my)) {
                lines.add(Component.translatable(GuiText.key("redstone", RedstoneControl.byIndex(i).id())));
                return;
            }
        }
    }

    void click(int cx, int cy, double mx, double my) {
        for (int i = 0; i < 4; i++) {
            if (redstoneButton(cx, cy, i).contains(mx, my)) {
                menu.send(MenuActions.REDSTONE, i, 0);
            }
        }
    }
}
