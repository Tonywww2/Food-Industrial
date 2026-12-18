package com.tonywww.foodindustrial.core.gui.client;

import com.tonywww.foodindustrial.core.gui.GuiLayout;
import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.gui.MachineView;
import com.tonywww.foodindustrial.core.machine.component.SlotRole;
import com.tonywww.foodindustrial.core.machine.component.ToxicGas;
import com.tonywww.foodindustrial.core.machine.component.VentMode;
import com.tonywww.foodindustrial.core.machine.definition.IoLayout;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.machine.display.client.ImmersiveDisplay;
import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.core.purity.PurityText;
import com.tonywww.foodindustrial.core.text.Tooltips;
import com.tonywww.foodindustrial.core.quality.FlavorType;
import com.tonywww.foodindustrial.core.quality.QualityText;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.fluid.PlatformFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * Tooltips of the machine screen's main window (machines/04 §1): the mode, structure, flavour type and immersive display
 * buttons, the processing zone, energy or fuel, the tanks and their venting switches, the progress arrow, the product's
 * purity and the machine slots (their names, catalyst uses, locks). {@link MachineScreen} asks the side panels first.
 */
final class WindowTooltips {
    private final MachineScreen screen;
    private final MachineDefinition definition;
    private final GuiLayout layout;
    @Nullable
    private final ProcessingWidget processingWidget;

    WindowTooltips(MachineScreen screen, MachineDefinition definition, GuiLayout layout, @Nullable ProcessingWidget processingWidget) {
        this.screen = screen;
        this.definition = definition;
        this.layout = layout;
        this.processingWidget = processingWidget;
    }

    /** Lines of the tooltip at {@code mx, my} (relative to the window) outside the side panels; none for nothing there. */
    void window(int mx, int my, List<Component> lines) {
        MachineView view = screen.view();
        if (!definition.modes().isEmpty() && screen.modeButton().contains(mx, my)) {
            lines.add(Component.translatable(GuiText.key("mode", "current"), Component.translatable(Lang.condition("mode." + screen.currentModeId()))));
            return;
        }
        if (definition.isMultiblock() && screen.structureButton().contains(mx, my)) {
            lines.add(Component.translatable(GuiText.key("structure", screen.structurePage() ? "main" : "tab")));
            return;
        }
        if (definition.choosesFlavor() && screen.flavorButton().contains(mx, my)) {
            int target = view.flavorTarget;
            boolean auto = target < 0 || target >= FlavorType.values().length;
            lines.add(Component.translatable(GuiText.key("flavor", "target"), auto ? Component.translatable(GuiText.key("flavor", "auto"))
                : Component.translatable(FlavorType.values()[target].key())));
            if (auto) {
                lines.add(Component.translatable(GuiText.key("flavor", "auto_hint")).withStyle(ChatFormatting.GRAY));
            }
            return;
        }
        if (screen.displayButton().contains(mx, my)) {
            lines.add(Component.translatable(GuiText.key("display", "switch"),
                Component.translatable(GuiText.key("io", ImmersiveDisplay.enabled() ? "on" : "switched_off"))));
            lines.add(Component.translatable(GuiText.key("display", "hint")).withStyle(ChatFormatting.GRAY));
            return;
        }
        if (screen.structurePage()) {
            return;
        }
        if (processingWidget != null && processingWidget.tooltip(view, mx, my, lines)) {
            return;
        }
        GuiLayout.Box energy = layout.energy();
        if (energy != null && energy.contains(mx, my)) {
            if (definition.power() == PowerKind.MANUAL) {
                lines.add(Component.translatable(GuiText.key("energy", "manual"), String.format(Locale.ROOT, "%.1f", view.energy / 20.0),
                    String.format(Locale.ROOT, "%.0f", view.energyCapacity / 20.0)));
            } else {
                lines.add(Component.translatable(GuiText.key("energy", "amount"), String.valueOf(view.energy), String.valueOf(view.energyCapacity)));
            }
            return;
        }
        GuiLayout.Box flame = layout.flame();
        if (flame != null && flame.contains(mx, my)) {
            lines.add(view.burnLeft > 0
                ? Component.translatable(GuiText.key("fuel", "burning"), String.format(Locale.ROOT, "%.1f", view.burnLeft / 20.0))
                : Component.translatable(GuiText.key("fuel", "out")));
            for (String key : view.capabilities) {
                if (key.startsWith("temperature.")) {
                    lines.add(Component.translatable(Lang.condition(key)).withStyle(ChatFormatting.GRAY));
                }
            }
            return;
        }
        for (int i = 0; i < screen.shownTanks(); i++) {
            if (layout.tank(i).contains(mx, my)) {
                tankTooltip(i, lines);
                return;
            }
            GuiLayout.Box vent = layout.vent(i);
            if (vent != null && vent.contains(mx, my)) {
                int mode = i < view.tankVents.length ? view.tankVents[i] : 0;
                lines.add(Component.translatable(GuiText.key("vent", "title"),
                    Component.translatable(GuiText.key("vent", VentMode.byIndex(mode).id()))));
                lines.add(Component.translatable(GuiText.key("vent", "gas_only")).withStyle(ChatFormatting.GRAY));
                FluidAmount vented = i < view.tanks.length ? view.tanks[i] : FluidAmount.EMPTY;
                if (ToxicGas.harmful(vented, VentMode.byIndex(mode), view.toxicVenting)) {
                    lines.add(Component.translatable(GuiText.key("vent", "harmful")).withStyle(ChatFormatting.RED));
                }
                return;
            }
        }
        GuiLayout.Box arrow = layout.arrow();
        if (arrow.contains(mx, my) && view.total > 0) {
            lines.add(Component.translatable(GuiText.key("info", "progress"), String.valueOf(view.progress), String.valueOf(view.total)));
            return;
        }
        Component purity = layout.purity().contains(mx, my) ? screen.info().productPurity(false) : null;
        if (purity != null) {
            lines.add(Component.translatable(GuiText.key("info", "purity"), ""));
            lines.add(Component.literal("  ").append(purity));
            return;
        }
        Slot slot = screen.hoveredSlot();
        if (slot != null && !slot.hasItem() && slot.index < definition.layout().itemSlots()) {
            lines.add(slotName(slot.index));
            ItemStack lock = slot.index < view.slotLocks.length ? view.slotLocks[slot.index] : ItemStack.EMPTY;
            if (!lock.isEmpty()) {
                lines.add(Component.translatable(GuiText.key("slot", "locked"), lock.getHoverName()).withStyle(ChatFormatting.GOLD));
            }
        }
    }

    private void tankTooltip(int tank, List<Component> lines) {
        MachineView view = screen.view();
        FluidAmount fluid = tank < view.tanks.length ? view.tanks[tank] : FluidAmount.EMPTY;
        Component role = Component.translatable(GuiText.key("tank", tank < definition.layout().fluidIn() ? "input" : "output"));
        if (fluid.isEmpty()) {
            lines.add(role);
            lines.add(Component.translatable(GuiText.key("tank", "empty")).withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(ToxicGas.name(fluid));
            lines.addAll(QualityText.lines(fluid.quality(), Platform.isShiftDown()));
            if (Purity.bears(fluid.fluid())) {
                PurityText.purityLine(Purity.materialOf(fluid.fluid()), Purity.get(fluid), lines);
            }
            Tooltips.fluidDescription(fluid, lines, Platform.isShiftDown());
            lines.addAll(QualityText.declarations(fluid.quality()));
            lines.add(role.copy().withStyle(ChatFormatting.GRAY));
        }
        lines.add(Component.translatable(GuiText.key("tank", "amount"), String.valueOf(fluid.amount()), String.valueOf(view.tankCapacity))
            .withStyle(ChatFormatting.GRAY));
        FluidAmount lock = tank < view.tankLocks.length ? view.tankLocks[tank] : FluidAmount.EMPTY;
        if (!lock.isEmpty()) {
            lines.add(Component.translatable(GuiText.key("tank", "locked"), PlatformFluids.displayName(lock)).withStyle(ChatFormatting.GOLD));
        }
        if (screen.dumping(tank)) {
            lines.add(Component.translatable(GuiText.key("tank", "dump")).withStyle(ChatFormatting.RED));
        }
    }

    /** The slot's name: the machine's own word or its role (2026-11-11). */
    private Component slotName(int index) {
        IoLayout io = definition.layout();
        SlotRole role = io.roleOf(index);
        return Component.translatable(definition.slotName(role, index - io.start(role)));
    }

    /** Lines of a machine slot's tooltip after the item's own: the slot's name, catalyst uses, the lock. */
    void slot(Slot slot, List<Component> lines) {
        if (slot.index >= screen.getMenu().machineSlots()) {
            return;
        }
        IoLayout io = definition.layout();
        SlotRole role = io.roleOf(slot.index);
        MachineView view = screen.view();
        Component name = slotName(slot.index);
        // an item named like its slot (an expression vector in the vector slot) would repeat the same line
        if (!name.getString().equals(slot.getItem().getHoverName().getString())) {
            lines.add(name.copy().withStyle(ChatFormatting.GRAY));
        }
        if (role == SlotRole.CATALYST) {
            int index = slot.index - io.start(SlotRole.CATALYST);
            if (index < view.catalystLeft.length && view.catalystLeft[index] > 0) {
                lines.add(Component.translatable(GuiText.key("slot", "uses"), String.valueOf(view.catalystLeft[index])).withStyle(ChatFormatting.GRAY));
            } else if (index < view.catalystLeft.length && view.catalystLeft[index] < 0) {
                lines.add(Component.translatable(GuiText.key("slot", "saturated")).withStyle(ChatFormatting.GOLD));
            }
        } else if (role == SlotRole.INPUT && slot.index < view.slotLocks.length && !view.slotLocks[slot.index].isEmpty()) {
            lines.add(Component.translatable(GuiText.key("slot", "locked"), view.slotLocks[slot.index].getHoverName()).withStyle(ChatFormatting.GOLD));
        }
    }
}
