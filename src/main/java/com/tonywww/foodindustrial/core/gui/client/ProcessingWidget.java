package com.tonywww.foodindustrial.core.gui.client;

import com.tonywww.foodindustrial.core.gui.MachineMenu;
import com.tonywww.foodindustrial.core.gui.MachineView;
import com.tonywww.foodindustrial.platform.client.gui.Canvas;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * What one kind of machine draws in its window's processing zone instead of the progress arrow and the purity box (the
 * culture plate of the culture bench), registered for its machine id with {@link ClientGui#processingWidget}. One
 * instance per open window; it may keep its own selection.
 */
public interface ProcessingWidget {
    /** Draws the widget ({@code mx}, {@code my}: the mouse, window coordinates). */
    void draw(Canvas canvas, MachineView view, int mx, int my);

    /** Adds the tooltip of what is at the mouse; whether there was something. */
    boolean tooltip(MachineView view, int mx, int my, List<Component> lines);

    /** Handles a click at the mouse; whether the widget took it. */
    boolean click(MachineView view, double mx, double my, MachineMenu menu);
}
