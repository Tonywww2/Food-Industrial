package com.tonywww.foodindustrial.core.gui.client;

import com.tonywww.foodindustrial.core.gui.GuiLayout;
import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.gui.MachineView;
import com.tonywww.foodindustrial.platform.client.gui.Canvas;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * The structure page of a multiblock controller's screen (machines/04 §5), shown in the main window instead of the
 * slots: formed or not, the layers, the port directions the structure lacks (2026-11-10), the wrong blocks with the
 * block expected there and a button that highlights them in the world, and the number of ports.
 */
final class StructurePage {
    private final MachineScreen screen;
    private final GuiLayout layout;

    StructurePage(MachineScreen screen, GuiLayout layout) {
        this.screen = screen;
        this.layout = layout;
    }

    void draw(Canvas canvas, int mx, int my) {
        MachineView view = screen.view();
        int y = 20;
        canvas.text(Component.translatable(GuiText.key("structure", view.formed ? "formed" : "unformed")), 8, y,
            view.formed ? 0xFF2E7D32 : 0xFFB71C1C, false);
        y += 11;
        if (view.layers > 0) {
            canvas.text(Component.translatable(GuiText.key("structure", "layers"), String.valueOf(view.layers)), 8, y, Widgets.TEXT, false);
            y += 10;
        }
        if (!view.missingPorts.isEmpty()) {
            // ports set to each direction the machine needs (2026-11-10)
            MutableComponent names = Component.empty();
            for (int i = 0; i < view.missingPorts.size(); i++) {
                if (i > 0) {
                    names.append(Component.translatable(GuiText.key("manual", "separator")));
                }
                names.append(Component.translatable(GuiText.key("port_need", view.missingPorts.get(i))));
            }
            Widgets.fitText(canvas, Component.translatable(GuiText.key("structure", "needs_ports"), names), 8, y, GuiLayout.WIDTH - 16, Widgets.TEXT, false);
            y += 10;
        }
        int rows = Math.max(1, (layout.statusY() - 6 - y) / 10);
        int shown = view.wrong.size() <= rows ? view.wrong.size() : rows - 1;
        for (int i = 0; i < shown; i++) {
            BlockPos pos = view.wrong.get(i);
            String expected = i < view.expected.size() ? view.expected.get(i) : "";
            Component line = Component.translatable(GuiText.key("structure", "wrong"),
                pos.getX() + ", " + pos.getY() + ", " + pos.getZ(), Component.translatable(expected));
            Widgets.fitText(canvas, line, 8, y, 140, Widgets.TEXT, false);
            y += 10;
        }
        if (view.wrong.size() > shown) {
            canvas.text(Component.translatable(GuiText.key("structure", "more"), String.valueOf(view.wrong.size() - shown)), 8, y, Widgets.TEXT, false);
        }
        canvas.text(Component.translatable(GuiText.key("structure", "ports"), String.valueOf(view.ports.size())), 8, layout.statusY(), Widgets.TEXT, false);
        if (!view.wrong.isEmpty()) {
            GuiLayout.Box box = highlightButton();
            Widgets.textButton(canvas, box.x(), box.y(), box.w(), box.h(),
                Component.translatable(GuiText.key("structure", "highlight")), box.contains(mx, my), false);
        }
    }

    private GuiLayout.Box highlightButton() {
        return new GuiLayout.Box(GuiLayout.WIDTH - 8 - 44, layout.statusY() - 4, 44, 14);
    }

    /** A click on the page: the highlight button shows the wrong blocks in the world. */
    boolean click(double mx, double my) {
        if (!screen.view().wrong.isEmpty() && highlightButton().contains(mx, my)) {
            StructureHighlight.show(screen.view().wrong);
            return true;
        }
        return false;
    }
}
