package com.tonywww.foodindustrial.content.handcraft;

import com.tonywww.foodindustrial.core.data.DataReader;
import com.tonywww.foodindustrial.core.data.DataWriter;
import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.gui.MachineReadout;
import com.tonywww.foodindustrial.core.gui.MachineReadout.Bar;
import com.tonywww.foodindustrial.core.gui.MachineReadout.Line;
import com.tonywww.foodindustrial.core.gui.MachineTexts;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.platform.fluid.PlatformFluids;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The in-world readout of a T0 device (Jade, 2026-11-11), registered with the GUI framework's {@link MachineReadout} by
 * {@link Handcraft}: its contents, the states of the conditions its recipes care about, what each idle unit lacks,
 * and a progress bar per running unit (stirs for a pot, time otherwise).
 */
final class DeviceReadout implements MachineReadout.Source {
    @Override
    public boolean shows(BlockEntity blockEntity) {
        return blockEntity instanceof T0DeviceBlockEntity;
    }

    @Override
    public void write(BlockEntity blockEntity, DataWriter out) {
        T0DeviceBlockEntity device = (T0DeviceBlockEntity) blockEntity;
        out.putString("Asked", String.join(",", MachineReadout.asked(device.kind().spec(), device.getLevel())));
        out.putString("Caps", String.join(",", device.capabilities().keys()));
        DeviceContents contents = device.contents();
        DataWriter.ListWriter items = out.list("Items");
        for (int i = 0; i < contents.itemSlots(); i++) {
            items.add().putItem("Item", contents.item(i));
        }
        for (int i = 0; i < contents.catalystSlots(); i++) {
            items.add().putItem("Item", contents.catalyst(i));
        }
        DataWriter.ListWriter fluids = out.list("Fluids");
        for (int i = 0; i < contents.tankCount(); i++) {
            fluids.add().putFluid("Fluid", contents.tank(i));
        }
        DataWriter.ListWriter missing = out.list("Missing");
        for (T0DeviceBlockEntity.UnitState unit : device.unitStates()) {
            if (unit.goal() == 0 && !unit.missing().isEmpty()) {
                missing.add().putString("Keys", String.join(",", unit.missing()));
            }
        }
    }

    @Override
    public void bars(BlockEntity blockEntity, List<Bar> bars) {
        T0DeviceBlockEntity device = (T0DeviceBlockEntity) blockEntity;
        for (T0DeviceBlockEntity.UnitState unit : device.unitStates()) {
            if (unit.goal() <= 0) {
                continue;
            }
            float fraction = Math.min(1F, (float) unit.progress() / unit.goal());
            bars.add(unit.manual() ? new Bar(fraction, Bar.Kind.STIRS, unit.progress(), unit.goal())
                : new Bar(fraction, Bar.Kind.TIME, unit.goal() - unit.progress(), 0));
        }
    }

    @Override
    public void lines(BlockEntity blockEntity, DataReader in, List<String> asked, List<Line> lines) {
        boolean any = false;
        for (DataReader item : in.list("Items")) {
            ItemStack stack = item.getItem("Item");
            if (!stack.isEmpty()) {
                lines.add(new Line(stack.getHoverName().copy().append(" ×" + stack.getCount()), MachineTexts.Tone.NORMAL));
                any = true;
            }
        }
        for (DataReader tank : in.list("Fluids")) {
            FluidAmount fluid = tank.getFluid("Fluid");
            if (!fluid.isEmpty()) {
                lines.add(new Line(PlatformFluids.displayName(fluid).copy().append(" " + fluid.amount() + " mB"), MachineTexts.Tone.NORMAL));
                any = true;
            }
        }
        if (!any) {
            lines.add(new Line(Component.translatable(GuiText.key("tank", "empty")), MachineTexts.Tone.NORMAL));
        }
        MachineReadout.conditions(lines, asked, Set.copyOf(split(in.getString("Caps", ""))), false);
        for (DataReader unit : in.list("Missing")) {
            lines.add(new Line(Component.translatable(GuiText.key("manual", "missing"),
                Handcraft.conditionNames(new LinkedHashSet<>(split(unit.getString("Keys", ""))))), MachineTexts.Tone.WARNING));
        }
    }

    private static List<String> split(String text) {
        return text.isEmpty() ? List.of() : Arrays.asList(text.split(","));
    }
}
