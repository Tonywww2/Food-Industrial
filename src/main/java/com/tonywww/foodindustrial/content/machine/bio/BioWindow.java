package com.tonywww.foodindustrial.content.machine.bio;

import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.gui.MachineAddons;
import com.tonywww.foodindustrial.core.gui.MachineView;
import com.tonywww.foodindustrial.core.gui.MenuActions;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.entity.MachineBlockEntity;
import com.tonywww.foodindustrial.core.machine.processing.MachineStatus;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * What the bio machines add to the machine window and readout (registered by {@link BioMachines}): the culture plate of
 * the culture bench (M30, I17: its view group, its actions, the incubating and identifying status lines) and the
 * interrupted run of the sterile fermenter. The plate's drawing is {@code client.PlateWidget}.
 */
final class BioWindow implements MachineAddons.Addon {
    @Override
    public int syncGroups(MachineDefinition definition, @Nullable MachineBlockEntity machine) {
        return machine instanceof CultureBenchBlockEntity || CultureBenchBlockEntity.ID.equals(definition.id()) ? MachineView.PLATE : 0;
    }

    @Override
    public void capture(MachineBlockEntity machine, int groups, MachineView view) {
        if ((groups & MachineView.PLATE) != 0 && machine instanceof CultureBenchBlockEntity bench) {
            view.plateStage = bench.stage().ordinal();
            view.canInoculate = bench.canInoculate();
            view.identified = bench.identified();
            List<ItemStack> colonies = bench.colonies();
            view.colonyLooks = new int[colonies.size()];
            view.colonyItems = new ItemStack[colonies.size()];
            for (int i = 0; i < colonies.size(); i++) {
                view.colonyLooks[i] = ColonyLook.of(colonies.get(i).getItem());
                view.colonyItems[i] = bench.identified() ? colonies.get(i) : ItemStack.EMPTY;
            }
        }
    }

    @Override
    public void action(MachineBlockEntity machine, int action, int a, int b) {
        if (action == MenuActions.CULTURE && machine instanceof CultureBenchBlockEntity bench) {
            bench.action(a, b);
        }
    }

    @Override
    @Nullable
    public Component status(MachineView view, MachineDefinition definition) {
        if (definition.id().equals(CultureBenchBlockEntity.ID) && view.status == MachineStatus.RUNNING) {
            if (view.plateStage == CultureBenchBlockEntity.Stage.INCUBATING.ordinal()) {
                return Component.translatable(GuiText.key("plate", "incubating"));
            }
            if (view.plateStage == CultureBenchBlockEntity.Stage.IDENTIFYING.ordinal()) {
                return Component.translatable(GuiText.key("plate", "identifying"));
            }
        }
        return null;
    }

    @Override
    public boolean interrupted(MachineBlockEntity machine) {
        return machine instanceof SterileFermenterBlockEntity fermenter && fermenter.interrupted();
    }
}
