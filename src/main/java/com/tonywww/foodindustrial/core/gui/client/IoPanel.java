package com.tonywww.foodindustrial.core.gui.client;

import com.tonywww.foodindustrial.core.gui.GuiLayout;
import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.gui.MachineMenu;
import com.tonywww.foodindustrial.core.gui.MachineView;
import com.tonywww.foodindustrial.core.gui.MenuActions;
import com.tonywww.foodindustrial.core.machine.block.MachineBlock;
import com.tonywww.foodindustrial.core.machine.component.SideConfig;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.client.gui.Canvas;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The input/output panel of the machine screen (machines/04 §3, 2026-11-05): a grid of the six faces, each cell a
 * square for the item channel over one for the fluid channel coloured by mode, with the four automation switches in the
 * corners; Alt + click on a face opens its advanced options (output scope of the items, output and input tank of the
 * fluids). {@link MachineScreen} places the panel and passes it the origin of its content.
 */
final class IoPanel {
    /** A 4-by-3 grid. Corner switches stay centred when the cells shrink on narrow screens. */
    private static final int CELL = 14;
    private static final int CELL_GAP = 2;
    private static final int GRID_WIDTH = 4 * CELL + 3 * CELL_GAP;
    /** Height of the text buttons in the advanced input/output options and the pitch of their rows. */
    private static final int TEXT_BUTTON_H = 14;
    private static final int LABEL_H = 10;
    private static final int CHANNEL_W = 6;
    private static final int CHANNEL_H = 4;
    private static final int[][] FACE_CELLS = {
        {1, 1}, // FRONT
        {3, 1}, // BACK
        {0, 1}, // LEFT
        {2, 1}, // RIGHT
        {1, 0}, // TOP
        {1, 2}, // BOTTOM
    };
    /** Automation switches in the corners: input items, input fluids, output items, output fluids. */
    private static final int[][] AUTO_CELLS = {{0, 0}, {2, 0}, {0, 2}, {2, 2}};
    private static final Widgets.SmallIcon[] AUTO_ICONS = {Widgets.SmallIcon.IN_ITEMS, Widgets.SmallIcon.IN_FLUIDS, Widgets.SmallIcon.OUT_ITEMS, Widgets.SmallIcon.OUT_FLUIDS};
    private static final String[] AUTO_KEYS = {"auto_input_items", "auto_input_fluids", "auto_output_items", "auto_output_fluids"};

    private final MachineScreen screen;
    private final MachineMenu menu;
    private final MachineDefinition definition;
    /** Face shown in the advanced options of the input/output panel, or -1. */
    private int advancedFace = -1;

    IoPanel(MachineScreen screen, MachineMenu menu) {
        this.screen = screen;
        this.menu = menu;
        this.definition = menu.definition();
    }

    /** Whether the advanced options of a face are shown. */
    boolean advanced() {
        return advancedFace >= 0;
    }

    /** Back to the face grid. */
    void closeAdvanced() {
        advancedFace = -1;
    }

    /** Height of the content: the face grid, or the rows of the advanced options. */
    int contentHeight() {
        return advanced() ? advancedHeight() : 3 * cellSize() + 2 * CELL_GAP;
    }

    /** Title of the advanced options of the face shown. */
    Component advancedTitle() {
        return advancedTitle(SideConfig.Face.values()[advancedFace]);
    }

    private static Component advancedTitle(SideConfig.Face face) {
        return Component.translatable(GuiText.key("io", "advanced_title"), Component.translatable(GuiText.key("io", face.name().toLowerCase(Locale.ROOT))));
    }

    /** Only the advanced page needs room for translated scope labels. */
    int contentWidth() {
        if (!advanced()) {
            return 4 * cellSize() + 3 * CELL_GAP;
        }
        int width = screen.titleRoom(advancedTitle(), true);
        for (String key : new String[]{"scope_out", "scope_in"}) {
            width = Math.max(width, screen.font().width(Component.translatable(GuiText.key("io", key))));
        }
        int widest = screen.font().width(Component.translatable(GuiText.key("io", "scope_tank"), "9"));
        for (String key : new String[]{"scope_all", "scope_main", "scope_byproduct"}) {
            widest = Math.max(widest, screen.font().width(Component.translatable(GuiText.key("io", key))));
        }
        width = Math.max(width, rowLabelWidth() + 3 + SwitchIcons.Label.ALL.size + widest + 10);
        return Math.min(Math.max(GRID_WIDTH, width), screen.rightPanelRoom());
    }

    /** Width of the row labels of the advanced options ("物品：", "流体："). */
    private int rowLabelWidth() {
        return Math.max(screen.font().width(Component.translatable(GuiText.key("io", "label_items"))),
            screen.font().width(Component.translatable(GuiText.key("io", "label_fluids"))));
    }

    /** On narrow screens keep at least the grid's width for the icon and the scope name. */
    private boolean stacked() {
        return screen.rightPanelRoom() < rowLabelWidth() + 3 + GRID_WIDTH;
    }

    private int rowPitch() {
        return TEXT_BUTTON_H + 2 + (stacked() ? LABEL_H : 0);
    }

    private boolean hasItems() {
        return definition.layout().itemIn() + definition.layout().itemOut() + definition.layout().catalyst() + definition.layout().fuel() > 0;
    }

    private boolean hasFluids() {
        return definition.layout().tanks() > 0;
    }

    void draw(Canvas canvas, int cx, int cy, int width, int mx, int my) {
        if (advancedFace >= 0) {
            drawAdvanced(canvas, cx, cy, width, mx, my);
            return;
        }
        MachineView view = screen.view();
        for (SideConfig.Face face : SideConfig.Face.values()) {
            drawFace(canvas, face, faceCell(cx, cy, face), view, mx, my);
        }
        for (int i = 0; i < 4; i++) {
            if (!hasAuto(i)) {
                continue;
            }
            GuiLayout.Box button = autoButton(cx, cy, i);
            boolean on = (view.auto & (1 << i)) != 0;
            Widgets.smallButton(canvas, button.x(), button.y(), AUTO_ICONS[i], button.contains(mx, my), on);
        }
    }

    private int cellSize() {
        return screen.rightPanelRoom() >= GRID_WIDTH ? CELL : Widgets.SMALL;
    }

    private GuiLayout.Box cell(int cx, int cy, int[] position, int size) {
        int cell = cellSize();
        int pitch = cell + CELL_GAP;
        int inset = (cell - size) / 2;
        return new GuiLayout.Box(cx + position[0] * pitch + inset, cy + position[1] * pitch + inset, size, size);
    }

    private GuiLayout.Box faceCell(int cx, int cy, SideConfig.Face face) {
        return cell(cx, cy, FACE_CELLS[face.ordinal()], cellSize());
    }

    /** Automation switch {@code i} in a corner cell of the face grid. */
    private GuiLayout.Box autoButton(int cx, int cy, int i) {
        return cell(cx, cy, AUTO_CELLS[i], Widgets.SMALL);
    }

    private boolean hasAuto(int i) {
        return (i & 1) == 1 ? hasFluids() : hasItems();
    }

    /**
     * A face cell: a centred bar for the item channel on top and one for the fluid channel below,
     * coloured by mode; no letters, the tooltip names the modes (2026-11-05).
     */
    private void drawFace(Canvas canvas, SideConfig.Face face, GuiLayout.Box cell, MachineView view, int mx, int my) {
        int x = cell.x();
        int y = cell.y();
        int channelX = cell.centerX(CHANNEL_W);
        int mid = cell.centerY(0);
        canvas.fill(x, y, x + cell.w(), y + cell.h(), Widgets.GLASS);
        drawChannel(canvas, channelX, mid - 1 - CHANNEL_H, CHANNEL_W, CHANNEL_H, hasItems() ? view.sideItems[face.ordinal()] : -1);
        drawChannel(canvas, channelX, mid + 1, CHANNEL_W, CHANNEL_H, hasFluids() ? view.sideFluids[face.ordinal()] : -1);
        if (cell.contains(mx, my)) {
            canvas.outline(x - 1, y - 1, cell.w() + 2, cell.h() + 2, 0xFFFFFFFF);
        }
    }

    private void drawChannel(Canvas canvas, int x, int y, int w, int h, int mode) {
        if (mode < 0) {
            canvas.fill(x, y, x + w, y + h, Widgets.CHANNEL_NONE);
            return;
        }
        SideConfig.Mode value = SideConfig.Mode.of(mode);
        switch (value) {
            case OFF -> canvas.fill(x, y, x + w, y + h, Widgets.CHANNEL_OFF);
            case INPUT -> canvas.fill(x, y, x + w, y + h, Widgets.CHANNEL_INPUT);
            case ADDITIVE -> canvas.fill(x, y, x + w, y + h, Widgets.CHANNEL_ADDITIVE);
            case OUTPUT -> canvas.fill(x, y, x + w, y + h, Widgets.CHANNEL_OUTPUT);
            case BOTH -> {
                for (int row = 0; row < h; row++) {
                    int split = x + w - (row + 1) * w / h;
                    canvas.fill(x, y + row, split, y + row + 1, Widgets.CHANNEL_INPUT);
                    canvas.fill(split, y + row, x + w, y + row + 1, Widgets.CHANNEL_OUTPUT);
                }
            }
        }
    }

    private ItemStack neighbour(SideConfig.Face face) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return ItemStack.EMPTY;
        }
        BlockState own = minecraft.level.getBlockState(menu.pos());
        Direction direction = face.toDirection(MachineBlock.facing(own));
        BlockPos pos = menu.pos().relative(direction);
        BlockState state = minecraft.level.getBlockState(pos);
        return state.isAir() ? ItemStack.EMPTY : new ItemStack(state.getBlock().asItem());
    }

    /** Rows of the advanced options: 0 item output scope, 1 fluid output tank, 2 fluid input tank. */
    private List<Integer> advancedRows() {
        List<Integer> rows = new ArrayList<>();
        if (definition.layout().itemOut() > 0) {
            rows.add(0);
        }
        if (definition.layout().fluidOut() > 0) {
            rows.add(1);
        }
        if (definition.layout().fluidIn() > 0) {
            rows.add(2);
        }
        return rows;
    }

    /** A row of the advanced options: option 0 item output, 1 fluid output, 2 fluid input. */
    private record AdvancedRow(int option, int y, boolean items) {
    }

    /** Section headings ("输出范围", "输入范围") and rows of the advanced options, from the top of the content. */
    private List<int[]> advancedSections() {
        List<int[]> sections = new ArrayList<>();
        int y = 0;
        List<Integer> options = advancedRows();
        if (options.contains(0) || options.contains(1)) {
            sections.add(new int[]{0, y});
            y += LABEL_H + (options.contains(0) ? rowPitch() : 0) + (options.contains(1) ? rowPitch() : 0);
        }
        if (options.contains(2)) {
            sections.add(new int[]{1, y + (y > 0 ? 4 : 0)});
        }
        return sections;
    }

    private List<AdvancedRow> advancedLayout() {
        List<AdvancedRow> rows = new ArrayList<>();
        List<Integer> options = advancedRows();
        for (int[] section : advancedSections()) {
            int y = section[1] + LABEL_H + (stacked() ? LABEL_H : 0);
            for (int option : section[0] == 0 ? new int[]{0, 1} : new int[]{2}) {
                if (options.contains(option)) {
                    rows.add(new AdvancedRow(option, y, option == 0));
                    y += rowPitch();
                }
            }
        }
        return rows;
    }

    private int advancedHeight() {
        List<AdvancedRow> rows = advancedLayout();
        return rows.isEmpty() ? 0 : rows.get(rows.size() - 1).y() + TEXT_BUTTON_H;
    }

    /**
     * Advanced options of one face (2026-11-05): "输出范围" with an item row and a fluid row, then
     * "输入范围" with a fluid row; each row is a label followed by its button.
     */
    private void drawAdvanced(Canvas canvas, int cx, int cy, int width, int mx, int my) {
        SideConfig.Face face = SideConfig.Face.values()[advancedFace];
        for (int[] section : advancedSections()) {
            Component heading = Component.translatable(GuiText.key("io", section[0] == 0 ? "scope_out" : "scope_in"));
            Widgets.fitText(canvas, heading, cx, cy + section[1], width, 0xFFFFFFFF, true);
        }
        for (AdvancedRow row : advancedLayout()) {
            Component label = Component.translatable(GuiText.key("io", row.items() ? "label_items" : "label_fluids"));
            GuiLayout.Box button = scopeButton(cx, cy, width, row);
            int labelY = stacked() ? button.y() - LABEL_H : button.centerY(8);
            Widgets.fitText(canvas, label, cx, labelY, stacked() ? width : button.x() - cx - 3, 0xFFE0E0E0, true);
            Scope scope = scope(face, row.option());
            SwitchIcons.labeled(canvas, button, scope.icon(), scope.text(), button.contains(mx, my), false);
        }
    }

    private GuiLayout.Box scopeButton(int cx, int cy, int width, AdvancedRow row) {
        int x = stacked() ? cx : cx + rowLabelWidth() + 3;
        return new GuiLayout.Box(x, cy + row.y(), cx + width - x, TEXT_BUTTON_H);
    }

    /** Back button of the advanced options: top left of the panel, before the title (2026-11-05). */
    static GuiLayout.Box backButton(int cx, int y) {
        return new GuiLayout.Box(cx, y + (GuiLayout.PANEL_HEADER - Widgets.SMALL) / 2, Widgets.SMALL, Widgets.SMALL);
    }

    private record Scope(SwitchIcons.Label icon, Component text) {
    }

    private Scope scope(SideConfig.Face face, int row) {
        MachineView view = screen.view();
        if (row == 0) {
            return switch (SideConfig.OutputScope.values()[Math.floorMod(view.itemScopes[face.ordinal()], 3)]) {
                case ALL -> new Scope(SwitchIcons.Label.ALL, Component.translatable(GuiText.key("io", "scope_all")));
                case MAIN -> new Scope(SwitchIcons.Label.MAIN, Component.translatable(GuiText.key("io", "scope_main")));
                case BYPRODUCT -> new Scope(SwitchIcons.Label.BYPRODUCT, Component.translatable(GuiText.key("io", "scope_byproduct")));
            };
        }
        int tank = row == 1 ? view.fluidOutTanks[face.ordinal()] : view.fluidInTanks[face.ordinal()];
        return tank < 0 ? new Scope(SwitchIcons.Label.ALL, Component.translatable(GuiText.key("io", "scope_all")))
            : new Scope(SwitchIcons.Label.TANK, Component.translatable(GuiText.key("io", "scope_tank"), String.valueOf(tank + 1)));
    }

    /** Tooltip of a face cell or an automation switch of the face grid. */
    void tooltip(int cx, int cy, int mx, int my, List<Component> lines) {
        MachineView view = screen.view();
        for (SideConfig.Face face : SideConfig.Face.values()) {
            if (faceCell(cx, cy, face).contains(mx, my)) {
                lines.add(Component.translatable(GuiText.key("io", face.name().toLowerCase(Locale.ROOT))));
                ItemStack neighbour = neighbour(face);
                if (!neighbour.isEmpty()) {
                    lines.add(Component.translatable(GuiText.key("io", "neighbour"), neighbour.getHoverName()).withStyle(ChatFormatting.GRAY));
                }
                if (hasItems()) {
                    lines.add(Component.translatable(GuiText.key("io", "items"), modeName(view.sideItems[face.ordinal()])).withStyle(ChatFormatting.GRAY));
                }
                if (hasFluids()) {
                    lines.add(Component.translatable(GuiText.key("io", "fluids"), modeName(view.sideFluids[face.ordinal()])).withStyle(ChatFormatting.GRAY));
                }
                if (!advancedRows().isEmpty()) {
                    lines.add(Component.translatable(GuiText.key("io", "advanced")).withStyle(ChatFormatting.DARK_GRAY));
                }
                return;
            }
        }
        for (int i = 0; i < 4; i++) {
            if (hasAuto(i) && autoButton(cx, cy, i).contains(mx, my)) {
                boolean on = (view.auto & (1 << i)) != 0;
                lines.add(Component.translatable(GuiText.key("io", AUTO_KEYS[i]), Component.translatable(GuiText.key("io", on ? "on" : "switched_off"))));
                return;
            }
        }
    }

    private static Component modeName(int mode) {
        String key = switch (SideConfig.Mode.of(mode)) {
            case OFF -> "off";
            case INPUT -> "input";
            case OUTPUT -> "output";
            case BOTH -> "both";
            case ADDITIVE -> "additive";
        };
        return Component.translatable(GuiText.key("io", key));
    }

    void click(int cx, int cy, int width, double mx, double my, int button) {
        MachineView view = screen.view();
        if (advancedFace >= 0) {
            SideConfig.Face face = SideConfig.Face.values()[advancedFace];
            for (AdvancedRow row : advancedLayout()) {
                if (scopeButton(cx, cy, width, row).contains(mx, my)) {
                    boolean forwards = button != 1;
                    if (row.option() == 0) {
                        int next = Math.floorMod(view.itemScopes[face.ordinal()] + (forwards ? 1 : -1), 3);
                        menu.send(MenuActions.SCOPE_ITEMS, face.ordinal(), next);
                    } else {
                        boolean out = row.option() == 1;
                        int tanks = out ? definition.layout().fluidOut() : definition.layout().fluidIn();
                        int current = out ? view.fluidOutTanks[face.ordinal()] : view.fluidInTanks[face.ordinal()];
                        int next = Math.floorMod(current + 1 + (forwards ? 1 : -1), tanks + 1) - 1;
                        menu.send(out ? MenuActions.SCOPE_FLUID_OUT : MenuActions.SCOPE_FLUID_IN, face.ordinal(), next);
                    }
                }
            }
            return;
        }
        for (SideConfig.Face face : SideConfig.Face.values()) {
            GuiLayout.Box cell = faceCell(cx, cy, face);
            if (cell.contains(mx, my)) {
                if (Platform.isAltDown()) {
                    if (!advancedRows().isEmpty()) {
                        advancedFace = face.ordinal();
                    }
                    return;
                }
                boolean fluid = my >= cell.centerY(0);
                if (fluid ? !hasFluids() : !hasItems()) {
                    return;
                }
                int current = fluid ? view.sideFluids[face.ordinal()] : view.sideItems[face.ordinal()];
                SideConfig.Mode next = Platform.isShiftDown() && button == 0 ? SideConfig.Mode.OFF
                    : SideConfig.Mode.of(current).cycle(button != 1, !fluid && definition.layout().additives() > 0);
                menu.send(MenuActions.SIDE, face.ordinal(), (fluid ? 16 : 0) | next.ordinal());
                return;
            }
        }
        for (int i = 0; i < 4; i++) {
            if (hasAuto(i) && autoButton(cx, cy, i).contains(mx, my)) {
                boolean on = (view.auto & (1 << i)) != 0;
                menu.send(MenuActions.AUTO, i, on ? 0 : 1);
                return;
            }
        }
    }
}
