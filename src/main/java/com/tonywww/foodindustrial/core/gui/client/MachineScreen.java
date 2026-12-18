package com.tonywww.foodindustrial.core.gui.client;

import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.quality.FlavorType;
import com.tonywww.foodindustrial.core.gui.GuiLayout;
import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.gui.MachineMenu;
import com.tonywww.foodindustrial.core.gui.MachineView;
import com.tonywww.foodindustrial.core.gui.MenuActions;
import com.tonywww.foodindustrial.core.machine.ModMachines;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.component.ToxicGas;
import com.tonywww.foodindustrial.core.machine.component.VentMode;
import com.tonywww.foodindustrial.core.machine.definition.IoLayout;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.machine.display.client.ImmersiveDisplay;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.data.PlatformTags;
import com.tonywww.foodindustrial.platform.client.gui.Canvas;
import com.tonywww.foodindustrial.platform.client.gui.PlatformScreen;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The machine screen (machines/04 §1–§5): main window with slots, tanks, energy or fuel, progress
 * arrow with the product purity and the status line; side panels (left: info, upgrades and modules;
 * right: input/output, redstone), one open per side, remembered per machine type for this game session;
 * the structure page of multiblock controllers.
 * <p>
 * The screen lays out the window and the panels, draws the main window and passes drawing, tooltips and clicks on to
 * the parts: {@link IoPanel} (input/output panel), {@link RedstonePanel}, {@link StructurePage},
 * {@link MachineInfo} (status line, product purity, the lines of the info and upgrades panels) and
 * {@link WindowTooltips} (the main window's tooltips).
 */
public class MachineScreen extends PlatformScreen<MachineMenu> {
    private static final int OVERLAP = 3;
    private static final int CONTROL_MARGIN = 5;
    private static final int CONTROL_TOP = GuiLayout.PANEL_HEADER + 2;
    private static final long DUMP_CONFIRM_MS = 2000;
    /** Open panel per side and machine type, for this game session (2026-11-05). */
    private static final Map<String, Panel> OPEN_LEFT = new HashMap<>();
    private static final Map<String, Panel> OPEN_RIGHT = new HashMap<>();
    private static final Map<String, Boolean> STRUCTURE_PAGE = new HashMap<>();

    /** The side panels; the input/output and redstone panels read their keys for their titles. */
    enum Panel {
        INFO(true, Widgets.Color.BLUE, Widgets.Icon.INFO, null, "info"),
        UPGRADES(true, Widgets.Color.GREEN, Widgets.Icon.UPGRADES, null, "upgrades"),
        /** Additive slots A (I41); tab icon: citric acid. */
        ADDITIVES(true, Widgets.Color.GREEN, null, () -> PlatformTags.item("foodindustrial:citric_acid")
            .map(ItemStack::new).orElse(new ItemStack(Items.SUGAR)), "additives"),
        /** Tab icon: the device wrench (2026-11-05). */
        IO(false, Widgets.Color.ORANGE, null, () -> new ItemStack(ModMachines.DEVICE_WRENCH.get()), "io"),
        /** Tab icon: redstone dust (2026-11-05). */
        REDSTONE(false, Widgets.Color.RED, null, () -> new ItemStack(Items.REDSTONE), "redstone");

        final boolean left;
        final Widgets.Color color;
        @Nullable
        final Widgets.Icon icon;
        @Nullable
        final Supplier<ItemStack> item;
        final String key;

        Panel(boolean left, Widgets.Color color, @Nullable Widgets.Icon icon, @Nullable Supplier<ItemStack> item, String key) {
            this.left = left;
            this.color = color;
            this.icon = icon;
            this.item = item;
            this.key = key;
        }
    }

    /** A panel's rectangle relative to the window. */
    private record PanelBox(Panel panel, boolean open, int x, int y, int w, int h) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }

        /** Left edge of the visible part (the window hides {@link #OVERLAP} pixels). */
        int inner() {
            return panel.left ? x : x + OVERLAP;
        }

        int contentX() {
            return inner() + CONTROL_MARGIN;
        }

        int controlsWidth() {
            return w - OVERLAP - 2 * CONTROL_MARGIN;
        }

        int contentY() {
            return y + (panel.left ? GuiLayout.PANEL_HEADER : CONTROL_TOP);
        }

        boolean onHeader(double px, double py) {
            return contains(px, py) && py < y + (open ? GuiLayout.PANEL_HEADER : GuiLayout.TAB);
        }
    }

    private final MachineDefinition definition;
    private final GuiLayout layout;
    private final List<Panel> panels = new ArrayList<>();
    private final IoPanel ioPanel;
    private final RedstonePanel redstonePanel;
    private final StructurePage structure;
    private final MachineInfo info;
    private final WindowTooltips tooltips;
    /** What the machine draws in its processing zone instead of the arrow (the culture plate of M30, I17), or {@code null}. */
    @Nullable
    private final ProcessingWidget processingWidget;
    private int dumpTank = -1;
    private long dumpUntil;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GuiLayout.WIDTH, menu.layout().height());
        this.definition = menu.definition();
        this.layout = menu.layout();
        ProcessingWidget widget = null;
        Function<GuiLayout.Box, ProcessingWidget> factory = ClientGui.processingWidget(definition.id());
        if (factory != null) {
            for (GuiLayout.Zone zone : layout.zones()) {
                if (zone.kind() == GuiLayout.ZoneKind.PROCESSING) {
                    widget = factory.apply(zone.frame());
                }
            }
        }
        this.processingWidget = widget;
        this.ioPanel = new IoPanel(this, menu);
        this.redstonePanel = new RedstonePanel(this, menu);
        this.structure = new StructurePage(this, layout);
        this.info = new MachineInfo(this, definition);
        this.tooltips = new WindowTooltips(this, definition, layout, widget);
        panels.add(Panel.INFO);
        if (definition.layout().upgrades() + definition.layout().modules() > 0) {
            panels.add(Panel.UPGRADES);
        }
        if (definition.layout().additives() > 0 && !definition.isMultiblock()) {
            panels.add(Panel.ADDITIVES);
        }
        if (!definition.isMultiblock()) {
            panels.add(Panel.IO);
        }
        panels.add(Panel.REDSTONE);
        syncMenuState();
    }

    @Override
    protected void init() {
        super.init();
        // Leave room for four fixed slot columns even at the smallest GUI scale width (320).
        if (panels.contains(Panel.UPGRADES) || panels.contains(Panel.ADDITIVES)) {
            leftPos = Math.max(leftPos, GuiLayout.UPGRADES_WIDTH);
        }
    }

    MachineView view() {
        return menu.view();
    }

    /** The screen's font, for the panels' text widths. */
    Font font() {
        return font;
    }

    MachineInfo info() {
        return info;
    }

    /** Whether a shift + right click on {@code tank} waits for its confirmation to dump the tank. */
    boolean dumping(int tank) {
        return tank == dumpTank && System.currentTimeMillis() < dumpUntil;
    }

    @Nullable
    private Panel open(boolean left) {
        Map<String, Panel> map = left ? OPEN_LEFT : OPEN_RIGHT;
        if (left && !map.containsKey(definition.id()) && panels.contains(Panel.ADDITIVES)) {
            // machines with additive slots open that panel until the player picks another (I41)
            return Panel.ADDITIVES;
        }
        Panel panel = map.get(definition.id());
        return panel != null && panels.contains(panel) ? panel : null;
    }

    private void toggle(Panel panel) {
        Map<String, Panel> map = panel.left ? OPEN_LEFT : OPEN_RIGHT;
        if (open(panel.left) == panel) {
            map.put(definition.id(), null);
        } else {
            map.put(definition.id(), panel);
        }
        if (!panel.left) {
            ioPanel.closeAdvanced();
        }
        syncMenuState();
    }

    boolean structurePage() {
        return definition.isMultiblock() && STRUCTURE_PAGE.getOrDefault(definition.id(), false);
    }

    private void syncMenuState() {
        menu.setUpgradesOpen(open(true) == Panel.UPGRADES && !structurePage());
        menu.setAdditivesOpen(open(true) == Panel.ADDITIVES && !structurePage());
        menu.setStructurePage(structurePage());
    }

    // ---- panel geometry ----

    private List<PanelBox> panelBoxes() {
        List<PanelBox> boxes = new ArrayList<>();
        int leftY = GuiLayout.PANEL_TOP;
        int rightY = GuiLayout.PANEL_TOP;
        for (Panel panel : panels) {
            boolean isOpen = open(panel.left) == panel;
            int w = (isOpen ? width(panel) : GuiLayout.TAB) + OVERLAP;
            int h = isOpen ? height(panel) : GuiLayout.TAB;
            int y = panel.left ? leftY : rightY;
            int x = panel.left ? -w + OVERLAP : GuiLayout.WIDTH - OVERLAP;
            boxes.add(new PanelBox(panel, isOpen, x, y, w, h));
            if (panel.left) {
                leftY += h + GuiLayout.PANEL_GAP;
            } else {
                rightY += h + GuiLayout.PANEL_GAP;
            }
        }
        return boxes;
    }

    private int width(Panel panel) {
        return switch (panel) {
            case INFO -> Math.min(118, leftPos);
            case UPGRADES, ADDITIVES -> GuiLayout.UPGRADES_WIDTH;
            case IO -> ioPanel.contentWidth() + 2 * CONTROL_MARGIN;
            case REDSTONE -> redstonePanel.contentWidth() + 2 * CONTROL_MARGIN;
        };
    }

    private int height(Panel panel) {
        return switch (panel) {
            case INFO -> GuiLayout.PANEL_HEADER + info.infoLines().size() * 10 + 4;
            case UPGRADES -> GuiLayout.upgradesSlotsBottom(definition.layout()) + 4 + info.upgradeLines().size() * 10 + 4;
            case ADDITIVES -> GuiLayout.additivesSlotsBottom(definition.layout()) + 6;
            case IO -> CONTROL_TOP + ioPanel.contentHeight() + CONTROL_MARGIN;
            case REDSTONE -> CONTROL_TOP + RedstonePanel.CONTENT_HEIGHT + CONTROL_MARGIN;
        };
    }

    /** Reserve a gap between the advanced header and the back button. */
    int titleRoom(Component title, boolean back) {
        return font.width(title) + (back ? Widgets.SMALL + 4 : 0);
    }

    int rightPanelRoom() {
        return width - leftPos - GuiLayout.WIDTH - 2 * CONTROL_MARGIN;
    }

    private Component panelTitle(Panel panel) {
        if (panel == Panel.IO && ioPanel.advanced()) {
            return ioPanel.advancedTitle();
        }
        return Component.translatable(GuiText.key("panel", panel.key));
    }

    @Override
    protected boolean isInsideExtras(double mouseX, double mouseY) {
        double mx = mouseX - leftPos;
        double my = mouseY - topPos;
        for (PanelBox box : panelBoxes()) {
            if (box.contains(mx, my)) {
                return true;
            }
        }
        return false;
    }

    // ---- drawing ----

    @Override
    protected void drawBackground(Canvas canvas, int mouseX, int mouseY) {
        int mx = mouseX - leftPos;
        int my = mouseY - topPos;
        canvas.push();
        canvas.translate(leftPos, topPos);
        for (PanelBox box : panelBoxes()) {
            drawPanel(canvas, box, mx, my);
        }
        int buttonsFrom = definition.choosesFlavor() ? flavorButton().x() : displayButton().x();
        Widgets.window(canvas, imageHeight, getTitle(), playerInventoryName, buttonsFrom);
        for (int i = menu.machineSlots(); i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            Widgets.slot(canvas, slot.y == imageHeight - 25 ? Widgets.SlotKind.HOTBAR : Widgets.SlotKind.NORMAL, slot.x - 1, slot.y - 1);
        }
        if (structurePage()) {
            structure.draw(canvas, mx, my);
        } else {
            drawMain(canvas, mx, my);
        }
        drawTopButtons(canvas, mx, my);
        canvas.pop();
    }

    private void drawMain(Canvas canvas, int mx, int my) {
        MachineView view = view();
        IoLayout io = definition.layout();
        for (GuiLayout.Zone zone : layout.zones()) {
            Widgets.zone(canvas, zone);
        }
        for (int i = 0; i < menu.machineSlots(); i++) {
            SlotRole role = io.roleOf(i);
            if (role == SlotRole.UPGRADE || role == SlotRole.MODULE || role == SlotRole.ADDITIVE || definition.isMultiblock()) {
                continue;
            }
            GuiLayout.Box box = layout.slot(i);
            Widgets.SlotKind kind = switch (role) {
                case CATALYST -> Widgets.SlotKind.CATALYST;
                case OUTPUT -> io.itemOut() > 1 && i == io.start(SlotRole.OUTPUT) ? Widgets.SlotKind.MAIN : Widgets.SlotKind.NORMAL;
                default -> Widgets.SlotKind.NORMAL;
            };
            Widgets.slot(canvas, kind, box.x(), box.y());
            if ((role == SlotRole.INPUT && i == io.start(role) + io.itemIn() - 1)
                || (role == SlotRole.OUTPUT && i == io.start(role) + io.itemOut() - 1)) {
                Widgets.grille(canvas, box);
            }
        }
        GuiLayout.Box energy = layout.energy();
        if (energy != null) {
            Widgets.energy(canvas, energy, view.energy, view.energyCapacity, definition.power() == PowerKind.MANUAL);
        }
        GuiLayout.Box flame = layout.flame();
        if (flame != null) {
            int lit = view.burnTotal > 0 && view.burnLeft > 0 ? Math.max(1, view.burnLeft * 14 / view.burnTotal) : 0;
            Widgets.flame(canvas, flame.x(), flame.y(), lit);
        }
        for (int i = 0; i < shownTanks(); i++) {
            GuiLayout.Box box = layout.tank(i);
            FluidAmount fluid = i < view.tanks.length ? view.tanks[i] : FluidAmount.EMPTY;
            Widgets.tank(canvas, box.x(), box.y(), box.w(), box.h(), fluid, view.tankCapacity);
            Widgets.tankMarkers(canvas, box, i < view.tankLocks.length && !view.tankLocks[i].isEmpty(),
                i < view.tankPhases.length && view.tankPhases[i] == 1);
            if (i == dumpTank && System.currentTimeMillis() < dumpUntil) {
                canvas.outline(box.x(), box.y(), box.w(), box.h(), 0xFFFF4040);
            }
            GuiLayout.Box vent = layout.vent(i);
            if (vent != null) {
                int mode = i < view.tankVents.length ? view.tankVents[i] : 0;
                Widgets.ventButton(canvas, mode, vent, vent.contains(mx, my), ToxicGas.harmful(fluid, VentMode.byIndex(mode), view.toxicVenting));
            }
        }
        if (processingWidget != null) {
            processingWidget.draw(canvas, view, mx, my);
        } else {
            GuiLayout.Box arrow = layout.arrow();
            int done = view.total > 0 ? (int) Math.min(GuiLayout.ARROW_W, (long) view.progress * GuiLayout.ARROW_W / view.total) : 0;
            Widgets.arrow(canvas, arrow.x(), arrow.y(), done);
            GuiLayout.Box purityBox = layout.purity();
            Widgets.purityFrame(canvas, purityBox);
            if (io.catalyst() == 0 || definition.isMultiblock()) {
                info.drawProgress(canvas, purityBox);
            }
            Component purity = info.productPurity(true);
            if (purity != null) {
                int room = purityBox.w() - 4;
                int width = Math.min(room, canvas.width(purity));
                Widgets.fitText(canvas, purity, purityBox.x() + (purityBox.w() - width) / 2, purityBox.y() + 2, room, 0xFFFFFFFF, true);
            }
        }
        info.drawStatus(canvas, layout.statusY());
    }

    private void drawTopButtons(Canvas canvas, int mx, int my) {
        if (!definition.modes().isEmpty()) {
            GuiLayout.Box box = modeButton();
            SwitchIcons.mode(canvas, box, currentModeId(), box.contains(mx, my));
        }
        if (definition.isMultiblock()) {
            GuiLayout.Box box = structureButton();
            boolean structure = structurePage();
            SwitchIcons.toolbar(canvas, box, structure ? SwitchIcons.Toolbar.RETURN : SwitchIcons.Toolbar.STRUCTURE,
                box.contains(mx, my), structure);
        }
        GuiLayout.Box box = displayButton();
        boolean display = ImmersiveDisplay.enabled();
        SwitchIcons.toolbar(canvas, box, display ? SwitchIcons.Toolbar.DISPLAY_ON : SwitchIcons.Toolbar.DISPLAY_OFF,
            box.contains(mx, my), display);
        if (definition.choosesFlavor()) {
            GuiLayout.Box flavor = flavorButton();
            SwitchIcons.flavor(canvas, flavor, view().flavorTarget, flavor.contains(mx, my));
        }
    }

    /** The flavour type of an ingredient-step mixer (I48): left of the immersive display switch. */
    GuiLayout.Box flavorButton() {
        return GuiLayout.toolbarButton(displayIndex() + 1);
    }

    /** Icon and tooltip follow the same server-synchronised mode on machines with a selector. */
    String currentModeId() {
        var modes = definition.modes();
        return modes.get(Math.floorMod(view().mode, modes.size())).id();
    }

    /** Tanks the window shows: none on a multiblock controller, whose fluids are in the fluid ports (2026-11-10). */
    int shownTanks() {
        return definition.isMultiblock() ? 0 : definition.layout().tanks();
    }

    GuiLayout.Box modeButton() {
        return GuiLayout.toolbarButton(0);
    }

    GuiLayout.Box structureButton() {
        return GuiLayout.toolbarButton(definition.modes().isEmpty() ? 0 : 1);
    }

    /** The immersive display switch (machines/04 §9.1): left of the mode and structure buttons, on every machine. */
    GuiLayout.Box displayButton() {
        return GuiLayout.toolbarButton(displayIndex());
    }

    private int displayIndex() {
        return (definition.modes().isEmpty() ? 0 : 1) + (definition.isMultiblock() ? 1 : 0);
    }

    @Override
    protected void drawForeground(Canvas canvas, int mouseX, int mouseY) {
        if (structurePage()) {
            return;
        }
        MachineView view = view();
        IoLayout io = definition.layout();
        for (int i = 0; i < (definition.isMultiblock() ? 0 : io.itemIn()); i++) {
            int index = io.start(SlotRole.INPUT) + i;
            ItemStack lock = index < view.slotLocks.length ? view.slotLocks[index] : ItemStack.EMPTY;
            if (lock.isEmpty()) {
                continue;
            }
            Slot slot = menu.slots.get(index);
            if (!slot.hasItem()) {
                canvas.item(lock, slot.x, slot.y);
                canvas.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0x9A64636C);
            }
            Widgets.lock(canvas, slot.x + 10, slot.y - 1);
        }
    }

    private void drawPanel(Canvas canvas, PanelBox box, int mx, int my) {
        Widgets.panel(canvas, box.panel.color, box.x, box.y, box.w, box.h);
        // right panels show their icon only on the collapsed tab (2026-11-05)
        if (box.panel.left || !box.open) {
            int iconX = box.panel.left ? box.x + 4 : box.x + box.w - 20;
            if (box.panel.item != null) {
                canvas.item(box.panel.item.get(), iconX, box.y + 3);
            } else if (box.panel.icon != null) {
                Widgets.icon(canvas, box.panel.icon, iconX, box.y + 3);
            }
        }
        if (!box.open) {
            return;
        }
        Component title = panelTitle(box.panel);
        int titleX = box.panel.left ? box.x + 22 : box.contentX();
        int titleWidth = box.panel.left ? box.w - OVERLAP - 26 : box.controlsWidth();
        if (box.panel == Panel.IO && ioPanel.advanced()) {
            GuiLayout.Box back = IoPanel.backButton(box.contentX(), box.y);
            Widgets.smallButton(canvas, back.x(), back.y(), Widgets.SmallIcon.BACK, back.contains(mx, my), false);
            titleX += Widgets.SMALL + 4;
            titleWidth -= Widgets.SMALL + 4;
        }
        Widgets.fitText(canvas, title, titleX, box.y + 7, titleWidth, box.panel.color.accent, true);
        int cx = box.contentX();
        int cy = box.contentY();
        switch (box.panel) {
            case INFO -> {
                int y = cy;
                for (Component line : info.infoLines()) {
                    Widgets.fitText(canvas, line, cx, y, box.w - OVERLAP - 10, Widgets.TEXT, true);
                    y += 10;
                }
            }
            case UPGRADES -> drawUpgrades(canvas, box, cx);
            case ADDITIVES -> {
                IoLayout io = definition.layout();
                for (int i = 0; i < io.additives(); i++) {
                    GuiLayout.Box slot = layout.slot(io.start(SlotRole.ADDITIVE) + i);
                    Widgets.slot(canvas, Widgets.SlotKind.NORMAL, slot.x(), slot.y());
                }
            }
            case IO -> ioPanel.draw(canvas, cx, cy, box.controlsWidth(), mx, my);
            case REDSTONE -> redstonePanel.draw(canvas, cx, cy, box.controlsWidth(), mx, my);
        }
    }

    private void drawUpgrades(Canvas canvas, PanelBox box, int cx) {
        IoLayout io = definition.layout();
        for (int i = 0; i < io.upgrades() + io.modules(); i++) {
            GuiLayout.Box slot = layout.slot(io.start(SlotRole.UPGRADE) + i);
            Widgets.slot(canvas, Widgets.SlotKind.UPGRADE, slot.x(), slot.y());
        }
        labelSlots(canvas, io, SlotRole.UPGRADE, io.upgrades(), "upgrade");
        labelSlots(canvas, io, SlotRole.MODULE, io.modules(), "module");
        int y = box.y + GuiLayout.upgradesSlotsBottom(io) + 4;
        for (Component line : info.upgradeLines()) {
            Widgets.fitText(canvas, line, cx, y, box.w - OVERLAP - 10, Widgets.TEXT, true);
            y += 10;
        }
    }

    private void labelSlots(Canvas canvas, IoLayout io, SlotRole role, int count, String key) {
        if (count < 1 || count > 3) {
            return;
        }
        GuiLayout.Box last = layout.slot(io.start(role) + count - 1);
        Component label = Component.translatable(GuiText.key("slot", key));
        int x = last.x() + GuiLayout.SLOT + 3;
        int room = -4 - x;
        if (canvas.width(label) <= room * 2) {
            Widgets.fitText(canvas, label, x, last.y() + 5, room, Widgets.TEXT, false);
        }
    }

    /** Side panels in screen coordinates (x, y, w, h), for other mods' overlays (JEI extra areas, I22). */
    @Override
    public List<int[]> extraAreas() {
        List<int[]> areas = new ArrayList<>();
        for (PanelBox box : panelBoxes()) {
            areas.add(new int[]{leftPos + box.x, topPos + box.y, box.w, box.h});
        }
        return areas;
    }

    /** Progress arrow in screen coordinates (x, y, w, h), or {@code null} on the structure page (JEI click area, I22). */
    @Nullable
    public int[] arrowArea() {
        if (structurePage()) {
            return null;
        }
        GuiLayout.Box arrow = layout.arrow();
        return new int[]{arrow.x(), arrow.y(), arrow.w(), arrow.h()};
    }

    /** Input slots a JEI ingredient can be dropped on to lock: {slot, x, y} relative to the window (I22). */
    public List<int[]> lockSlots() {
        List<int[]> targets = new ArrayList<>();
        if (structurePage()) {
            return targets;
        }
        for (int i = 0; i < menu.machineSlots(); i++) {
            Slot slot = menu.slots.get(i);
            if (definition.layout().roleOf(i) == SlotRole.INPUT && slot.isActive()) {
                targets.add(new int[]{i, slot.x - 1, slot.y - 1});
            }
        }
        return targets;
    }

    /** Input tanks a JEI fluid can be dropped on to lock: {tank, x, y, w, h} relative to the window (I22). */
    public List<int[]> lockTanks() {
        List<int[]> targets = new ArrayList<>();
        if (structurePage() || definition.isMultiblock()) {
            return targets;
        }
        for (int i = 0; i < definition.layout().fluidIn(); i++) {
            GuiLayout.Box box = layout.tank(i);
            targets.add(new int[]{i, box.x(), box.y(), box.w(), box.h()});
        }
        return targets;
    }

    // ---- tooltips ----

    @Override
    protected void drawOverlay(Canvas canvas, int mouseX, int mouseY) {
        int mx = mouseX - leftPos;
        int my = mouseY - topPos;
        List<Component> lines = tooltip(mx, my);
        if (!lines.isEmpty()) {
            canvas.tooltip(lines, mouseX, mouseY);
        }
    }

    private List<Component> tooltip(int mx, int my) {
        List<Component> lines = new ArrayList<>();
        for (PanelBox box : panelBoxes()) {
            if (box.contains(mx, my)) {
                panelTooltip(box, mx, my, lines);
                return lines;
            }
        }
        tooltips.window(mx, my, lines);
        return lines;
    }

    private void panelTooltip(PanelBox box, int mx, int my, List<Component> lines) {
        if (box.panel == Panel.IO && box.open && ioPanel.advanced() && IoPanel.backButton(box.contentX(), box.y).contains(mx, my)) {
            lines.add(Component.translatable(GuiText.key("io", "back_to_faces")));
            return;
        }
        if (box.onHeader(mx, my)) {
            lines.add(Component.translatable(GuiText.key("panel", box.panel.key)));
            return;
        }
        int cx = box.contentX();
        int cy = box.contentY();
        if (box.panel == Panel.IO && !ioPanel.advanced()) {
            ioPanel.tooltip(cx, cy, mx, my, lines);
        }
        if (box.panel == Panel.REDSTONE) {
            redstonePanel.tooltip(cx, cy, box.controlsWidth(), mx, my, lines);
        }
    }

    @Override
    protected void appendSlotTooltip(Slot slot, List<Component> lines) {
        tooltips.slot(slot, lines);
    }

    // ---- input ----

    @Override
    protected boolean onClick(double mouseX, double mouseY, int button) {
        double mx = mouseX - leftPos;
        double my = mouseY - topPos;
        for (PanelBox box : panelBoxes()) {
            if (box.contains(mx, my)) {
                return clickPanel(box, mx, my, button);
            }
        }
        if (!definition.modes().isEmpty() && modeButton().contains(mx, my)) {
            int size = definition.modes().size();
            menu.send(MenuActions.MODE, Math.floorMod(view().mode + (button == 1 ? -1 : 1), size), 0);
            return true;
        }
        if (definition.isMultiblock() && structureButton().contains(mx, my)) {
            STRUCTURE_PAGE.put(definition.id(), !structurePage());
            syncMenuState();
            return true;
        }
        if (displayButton().contains(mx, my)) {
            ImmersiveDisplay.toggle();
            return true;
        }
        if (definition.choosesFlavor() && flavorButton().contains(mx, my)) {
            // automatic, then the eleven types; right-click goes back
            int count = FlavorType.values().length + 1;
            int next = Math.floorMod(view().flavorTarget + 1 + (button == 1 ? -1 : 1), count) - 1;
            menu.send(MenuActions.FLAVOR_TARGET, next, 0);
            return true;
        }
        if (structurePage()) {
            return structure.click(mx, my);
        }
        if (processingWidget != null && processingWidget.click(view(), mx, my, menu)) {
            return true;
        }
        for (int i = 0; i < shownTanks(); i++) {
            if (layout.tank(i).contains(mx, my)) {
                clickTank(i, button);
                return true;
            }
            GuiLayout.Box vent = layout.vent(i);
            if (vent != null && vent.contains(mx, my)) {
                int mode = i < view().tankVents.length ? view().tankVents[i] : 0;
                menu.send(MenuActions.VENT, i, VentMode.byIndex(mode).cycle(button != 1).ordinal());
                return true;
            }
        }
        if (Platform.isAltDown()) {
            Slot slot = hoveredSlot();
            if (slot != null && slot.index < menu.machineSlots() && definition.layout().roleOf(slot.index) == SlotRole.INPUT) {
                menu.send(MenuActions.LOCK_SLOT, slot.index, 0);
                return true;
            }
        }
        return false;
    }

    private void clickTank(int tank, int button) {
        if (Platform.isAltDown()) {
            menu.send(MenuActions.LOCK_TANK, tank, 0);
        } else if (button == 1 && Platform.isShiftDown()) {
            long now = System.currentTimeMillis();
            if (dumpTank == tank && now < dumpUntil) {
                menu.send(MenuActions.TANK_DUMP, tank, 0);
                dumpTank = -1;
            } else {
                dumpTank = tank;
                dumpUntil = now + DUMP_CONFIRM_MS;
            }
        } else if (!menu.getCarried().isEmpty() && button <= 1) {
            // left: pour the container in; right: fill it from the tank (2026-11-19)
            menu.send(MenuActions.TANK_CLICK, tank, button);
        }
    }

    private boolean clickPanel(PanelBox box, double mx, double my, int button) {
        if (box.panel == Panel.IO && box.open && ioPanel.advanced() && IoPanel.backButton(box.contentX(), box.y).contains(mx, my)) {
            ioPanel.closeAdvanced();
            return true;
        }
        if (box.onHeader(mx, my)) {
            toggle(box.panel);
            return true;
        }
        int cx = box.contentX();
        int cy = box.contentY();
        switch (box.panel) {
            case IO -> ioPanel.click(cx, cy, box.controlsWidth(), mx, my, button);
            case REDSTONE -> redstonePanel.click(cx, cy, box.controlsWidth(), mx, my);
            case UPGRADES, ADDITIVES -> {
                return false;
            }
            default -> {
            }
        }
        return true;
    }
}
