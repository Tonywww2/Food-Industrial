package com.tonywww.foodindustrial.core.gui.client;

import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.purity.PurityText;
import com.tonywww.foodindustrial.core.text.Tooltips;
import com.tonywww.foodindustrial.core.quality.QualityText;
import com.tonywww.foodindustrial.core.gui.GuiLayout;
import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.gui.MachineView;
import com.tonywww.foodindustrial.core.gui.MenuActions;
import com.tonywww.foodindustrial.core.gui.PortMenu;
import com.tonywww.foodindustrial.core.machine.component.SideConfig;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.component.ToxicGas;
import com.tonywww.foodindustrial.core.machine.component.VentMode;
import com.tonywww.foodindustrial.core.machine.definition.IoLayout;
import com.tonywww.foodindustrial.core.machine.entity.PortBlockEntity;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.client.gui.Canvas;
import com.tonywww.foodindustrial.platform.client.gui.PlatformScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Port screen (machines/04 §5): the controller's slots (with the fuel flame), tanks (with the venting
 * switches) or energy that the port connects, at the positions a single-block window has them, and two
 * buttons: direction (input, output, off) and automatic output.
 */
public class PortScreen extends PlatformScreen<PortMenu> {
    private static final SideConfig.Mode[] DIRECTIONS = {SideConfig.Mode.INPUT, SideConfig.Mode.OUTPUT, SideConfig.Mode.OFF};
    private static final SideConfig.Mode[] ADDITIVE_DIRECTIONS = {SideConfig.Mode.INPUT, SideConfig.Mode.ADDITIVE, SideConfig.Mode.OUTPUT,
        SideConfig.Mode.OFF};
    private static final long DUMP_CONFIRM_MS = 2000;

    private int dumpTank = -1;
    private long dumpUntil;

    public PortScreen(PortMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GuiLayout.WIDTH, menu.height());
    }

    private boolean hasAdditivePanel() {
        return menu.kind() == PortBlockEntity.Kind.ITEM && menu.controller() != null && menu.controller().layout().additives() > 0;
    }

    @Override
    protected void init() {
        super.init();
        if (hasAdditivePanel()) {
            leftPos = Math.max(leftPos, GuiLayout.UPGRADES_WIDTH);
        }
    }

    private GuiLayout.Box modeButton() {
        return GuiLayout.portButton(imageHeight, hasAuto(), 0);
    }

    private GuiLayout.Box autoButton() {
        return GuiLayout.portButton(imageHeight, true, 1);
    }

    /** The energy port has just one key. Align its gauge and readout over that key. */
    private GuiLayout.Box energyGauge(GuiLayout.Box bar) {
        return new GuiLayout.Box(modeButton().x(), bar.y(), bar.w(), bar.h());
    }

    /** Item ports of machines with additive slots also have the additive direction (I42). */
    private SideConfig.Mode[] directions() {
        return hasAdditivePanel() ? ADDITIVE_DIRECTIONS : DIRECTIONS;
    }

    private boolean hasAuto() {
        return menu.kind() != PortBlockEntity.Kind.ENERGY;
    }

    @Override
    protected void drawBackground(Canvas canvas, int mouseX, int mouseY) {
        int mx = mouseX - leftPos;
        int my = mouseY - topPos;
        MachineView view = menu.view();
        canvas.push();
        canvas.translate(leftPos, topPos);
        Widgets.window(canvas, imageHeight, getTitle(), playerInventoryName, GuiLayout.WIDTH - 8);
        GuiLayout layout = menu.layout();
        if (layout != null && hasAdditivePanel()) {
            // the additives panel (I42), drawn open like the one of a single-block machine
            IoLayout io = menu.controller().layout();
            int top = GuiLayout.additivesPanelTop(io);
            Widgets.panel(canvas, Widgets.Color.GREEN, -GuiLayout.UPGRADES_WIDTH, top, GuiLayout.UPGRADES_WIDTH + 4,
                GuiLayout.additivesSlotsBottom(io) + 6);
            Widgets.fitText(canvas, Component.translatable(GuiText.key("panel", "additives")), -GuiLayout.UPGRADES_WIDTH + 5,
                top + 7, GuiLayout.UPGRADES_WIDTH - 10, Widgets.Color.GREEN.accent, true);
        }
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            boolean catalyst = menu.controller() != null && menu.kind() == PortBlockEntity.Kind.ITEM
                && i < menu.controller().layout().itemSlots() && menu.controller().layout().roleOf(i) == SlotRole.CATALYST;
            Widgets.SlotKind kind = catalyst ? Widgets.SlotKind.CATALYST
                : slot.y == imageHeight - 25 ? Widgets.SlotKind.HOTBAR : Widgets.SlotKind.NORMAL;
            Widgets.slot(canvas, kind, slot.x - 1, slot.y - 1);
        }
        if (layout == null || menu.controller() == null) {
            Component message = Component.translatable(GuiText.key("port", "unattached"));
            int width = Math.min(GuiLayout.AREA_RIGHT - GuiLayout.AREA_LEFT, canvas.width(message));
            Widgets.fitText(canvas, message, (GuiLayout.WIDTH - width) / 2,
                (GuiLayout.HEADER + modeButton().y() - 8) / 2, width, Widgets.BAD, true);
        } else if (menu.kind() == PortBlockEntity.Kind.FLUID) {
            IoLayout io = menu.controller().layout();
            drawTankGroups(canvas, layout, io, menu.controller().block().getName());
            for (int i = 0; i < io.tanks(); i++) {
                GuiLayout.Box box = layout.tank(i);
                FluidAmount fluid = i < view.tanks.length ? view.tanks[i] : FluidAmount.EMPTY;
                Widgets.tank(canvas, box.x(), box.y(), box.w(), box.h(), fluid, view.tankCapacity);
                if (i == dumpTank && System.currentTimeMillis() < dumpUntil) {
                    canvas.outline(box.x(), box.y(), box.w(), box.h(), 0xFFFF4040);
                }
                GuiLayout.Box vent = layout.vent(i);
                if (vent != null) {
                    int ventMode = i < view.tankVents.length ? view.tankVents[i] : 0;
                    Widgets.ventButton(canvas, ventMode, vent, vent.contains(mx, my),
                        ToxicGas.harmful(fluid, VentMode.byIndex(ventMode), view.toxicVenting));
                }
            }
        } else if (menu.kind() == PortBlockEntity.Kind.ITEM && layout.flame() != null) {
            GuiLayout.Box flame = layout.flame();
            int lit = view.burnTotal > 0 && view.burnLeft > 0 ? Math.max(1, view.burnLeft * 14 / view.burnTotal) : 0;
            Widgets.flame(canvas, flame.x(), flame.y(), lit);
        } else if (menu.kind() == PortBlockEntity.Kind.ENERGY && layout.energy() != null) {
            GuiLayout.Box box = energyGauge(layout.energy());
            Widgets.energy(canvas, box, view.energy, view.energyCapacity, false);
            int x = box.x() + box.w() + 4;
            int width = modeButton().w() - box.w() - 4;
            int center = box.centerY(0);
            Component name = menu.controller().block().getName();
            Component charge = Component.literal(view.energy + " FE");
            canvas.fill(x, center - 1, x + width, center, Widgets.GLASS);
            Widgets.fitText(canvas, name, x + (width - Math.min(width, canvas.width(name))) / 2, center - 14, width, Widgets.TEXT, true);
            Widgets.fitText(canvas, charge, x + (width - Math.min(width, canvas.width(charge))) / 2, center + 5, width, Widgets.AMBER, true);
        }
        SideConfig.Mode mode = SideConfig.Mode.of(view.portMode);
        GuiLayout.Box modeBox = modeButton();
        SwitchIcons.labeled(canvas, modeBox, SwitchIcons.Label.direction(mode),
            Component.translatable(GuiText.key("port", "mode"), Component.translatable(GuiText.key("io", mode.name().toLowerCase(Locale.ROOT)))),
            modeBox.contains(mx, my), false);
        if (hasAuto()) {
            GuiLayout.Box autoBox = autoButton();
            SwitchIcons.labeled(canvas, autoBox, view.portAuto ? SwitchIcons.Label.AUTO_ON : SwitchIcons.Label.AUTO_OFF,
                Component.translatable(GuiText.key("port", "auto"), Component.translatable(GuiText.key("io", view.portAuto ? "on" : "switched_off"))),
                autoBox.contains(mx, my), view.portAuto);
        }
        canvas.pop();
    }

    /** A fluid port uses only the tank columns of a full layout. Decorate the spare space only. */
    private static void drawTankGroups(Canvas canvas, GuiLayout layout, IoLayout io, Component controller) {
        int left = GuiLayout.AREA_LEFT;
        int right = GuiLayout.AREA_RIGHT;
        if (io.fluidIn() > 0) {
            GuiLayout.Box last = layout.tank(io.fluidIn() - 1);
            tankGroup(canvas, layout.tank(0), last, left, true);
            left = last.x() + last.w() + 3;
        }
        if (io.fluidOut() > 0) {
            GuiLayout.Box first = layout.tank(io.fluidIn());
            right = tankGroup(canvas, first, layout.tank(io.tanks() - 1), left, false);
        }
        if (right - left >= 45) {
            int center = (left + right) / 2;
            int room = right - left - 4;
            int width = Math.min(room, canvas.width(controller));
            Widgets.fitText(canvas, controller, center - width / 2, GuiLayout.TOP + 3, room, Widgets.TEXT, true);
            canvas.blit(Widgets.ELEMENTS, center - 22, GuiLayout.TOP + 16, 104, 32, 45, 34, 256, 256);
        }
    }

    private static int tankGroup(Canvas canvas, GuiLayout.Box first, GuiLayout.Box last, int bound, boolean input) {
        int start = Math.max(bound, first.x() - 23);
        int end = Math.min(GuiLayout.AREA_RIGHT, last.x() + last.w() + 3);
        int top = GuiLayout.TOP - 2;
        canvas.fill(start, top, end, GuiLayout.TOP + GuiLayout.ROWS * GuiLayout.SLOT + 1, Widgets.GLASS);
        canvas.fill(start, top, end, top + 1, input ? 0xFF60BAB5 : 0xFFE69B45);
        if (first.x() - start >= 21) {
            Component label = Component.translatable(GuiText.key("io", input ? "input" : "output"));
            int width = Math.min(19, canvas.width(label));
            Widgets.fitText(canvas, label, start + (21 - width) / 2, GuiLayout.TOP + 23, 19, Widgets.TEXT, false);
        }
        return start;
    }

    @Override
    protected void drawOverlay(Canvas canvas, int mouseX, int mouseY) {
        int mx = mouseX - leftPos;
        int my = mouseY - topPos;
        MachineView view = menu.view();
        GuiLayout layout = menu.layout();
        List<Component> lines = new ArrayList<>();
        if (layout != null && menu.controller() != null) {
            if (menu.kind() == PortBlockEntity.Kind.FLUID) {
                for (int i = 0; i < menu.controller().layout().tanks(); i++) {
                    if (layout.tank(i).contains(mx, my)) {
                        FluidAmount fluid = i < view.tanks.length ? view.tanks[i] : FluidAmount.EMPTY;
                        Component role = Component.translatable(GuiText.key("tank", i < menu.controller().layout().fluidIn() ? "input" : "output"));
                        if (fluid.isEmpty()) {
                            lines.add(role);
                            lines.add(Component.translatable(GuiText.key("tank", "empty")).withStyle(ChatFormatting.GRAY));
                        } else {
                            lines.add(ToxicGas.name(fluid));
                            QualityText.append(fluid.quality(), Platform.isShiftDown(), lines);
                            if (Purity.bears(fluid.fluid())) {
                                PurityText.purityLine(Purity.materialOf(fluid.fluid()), Purity.get(fluid), lines);
                            }
                            Tooltips.fluidDescription(fluid, lines, Platform.isShiftDown());
                            lines.add(role.copy().withStyle(ChatFormatting.GRAY));
                        }
                        lines.add(Component.translatable(GuiText.key("tank", "amount"), String.valueOf(fluid.amount()), String.valueOf(view.tankCapacity))
                            .withStyle(ChatFormatting.GRAY));
                        if (i == dumpTank && System.currentTimeMillis() < dumpUntil) {
                            lines.add(Component.translatable(GuiText.key("tank", "dump")).withStyle(ChatFormatting.RED));
                        }
                    }
                    GuiLayout.Box vent = layout.vent(i);
                    if (vent != null && vent.contains(mx, my)) {
                        int ventMode = i < view.tankVents.length ? view.tankVents[i] : 0;
                        lines.add(Component.translatable(GuiText.key("vent", "title"),
                            Component.translatable(GuiText.key("vent", VentMode.byIndex(ventMode).id()))));
                        lines.add(Component.translatable(GuiText.key("vent", "gas_only")).withStyle(ChatFormatting.GRAY));
                        FluidAmount vented = i < view.tanks.length ? view.tanks[i] : FluidAmount.EMPTY;
                        if (ToxicGas.harmful(vented, VentMode.byIndex(ventMode), view.toxicVenting)) {
                            lines.add(Component.translatable(GuiText.key("vent", "harmful")).withStyle(ChatFormatting.RED));
                        }
                    }
                }
            } else if (menu.kind() == PortBlockEntity.Kind.ITEM) {
                Slot slot = hoveredSlot();
                if (slot != null && !slot.hasItem()) {
                    Component name = slotName(slot.index);
                    if (name != null) {
                        lines.add(name);
                    }
                }
            } else if (menu.kind() == PortBlockEntity.Kind.ENERGY && layout.energy() != null && energyGauge(layout.energy()).contains(mx, my)) {
                lines.add(Component.translatable(GuiText.key("energy", "amount"), String.valueOf(view.energy), String.valueOf(view.energyCapacity)));
            }
        }
        if (!lines.isEmpty()) {
            canvas.tooltip(lines, mouseX, mouseY);
        }
    }

    /** Name of the controller's slot {@code index} (2026-11-11), or {@code null} for the player's slots. */
    @Nullable
    private Component slotName(int index) {
        if (menu.controller() == null || menu.kind() != PortBlockEntity.Kind.ITEM || index >= menu.controller().layout().itemSlots()) {
            return null;
        }
        IoLayout io = menu.controller().layout();
        SlotRole role = io.roleOf(index);
        return Component.translatable(menu.controller().slotName(role, index - io.start(role)));
    }

    @Override
    protected void appendSlotTooltip(Slot slot, List<Component> lines) {
        Component name = slotName(slot.index);
        if (name != null && !name.getString().equals(slot.getItem().getHoverName().getString())) {
            lines.add(name.copy().withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    protected boolean onClick(double mouseX, double mouseY, int button) {
        double mx = mouseX - leftPos;
        double my = mouseY - topPos;
        MachineView view = menu.view();
        if (modeButton().contains(mx, my)) {
            SideConfig.Mode[] directions = directions();
            int current = 0;
            for (int i = 0; i < directions.length; i++) {
                if (directions[i].ordinal() == view.portMode) {
                    current = i;
                }
            }
            int next = Math.floorMod(current + (button == 1 ? -1 : 1), directions.length);
            menu.send(MenuActions.PORT_MODE, directions[next].ordinal(), 0);
            return true;
        }
        if (hasAuto() && autoButton().contains(mx, my)) {
            menu.send(MenuActions.PORT_AUTO, 0, view.portAuto ? 0 : 1);
            return true;
        }
        GuiLayout layout = menu.layout();
        if (layout != null && menu.controller() != null && menu.kind() == PortBlockEntity.Kind.FLUID) {
            for (int i = 0; i < menu.controller().layout().tanks(); i++) {
                GuiLayout.Box vent = layout.vent(i);
                if (vent != null && vent.contains(mx, my)) {
                    int ventMode = i < view.tankVents.length ? view.tankVents[i] : 0;
                    menu.send(MenuActions.VENT, i, VentMode.byIndex(ventMode).cycle(button != 1).ordinal());
                    return true;
                }
                if (layout.tank(i).contains(mx, my)) {
                    if (button == 1 && Platform.isShiftDown()) {
                        long now = System.currentTimeMillis();
                        if (dumpTank == i && now < dumpUntil) {
                            menu.send(MenuActions.TANK_DUMP, i, 0);
                            dumpTank = -1;
                        } else {
                            dumpTank = i;
                            dumpUntil = now + DUMP_CONFIRM_MS;
                        }
                    } else if (!menu.getCarried().isEmpty() && button <= 1) {
                        // left: pour the container in; right: fill it from the tank (2026-11-19)
                        menu.send(MenuActions.TANK_CLICK, i, button);
                    }
                    return true;
                }
            }
        }
        return false;
    }
}
