package com.tonywww.foodindustrial.content.handcraft;

import com.tonywww.foodindustrial.core.recipe.Capabilities;
import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.core.storage.FluidTransfer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

/**
 * The in-place processing of a passive T0 device (machines/02 §6.1 rule 3): a batch every 20 ticks advances each unit's
 * {@link InPlaceProcess} (rain resets the salt pans), the fumigation box burns sulfur under food, and the leaching
 * barrel drains its liquor into the block below. A part of {@link T0DeviceBlockEntity}, which runs the batch on its
 * phase.
 */
final class DeviceProcessing {
    private final T0DeviceBlockEntity device;
    /** Fumigation box: ticks of the current fumigation. */
    int fumigation;

    DeviceProcessing(T0DeviceBlockEntity device) {
        this.device = device;
    }

    /** One batch of a passive device covering {@code delta} ticks; development commands pass more to skip time. */
    void runBatch(int delta) {
        if (device.kind.manual() || device.contents.isEmpty()) {
            return;
        }
        boolean changed = false;
        if (device.kind == T0Kind.FUMIGATION_BOX) {
            changed = fumigate(delta);
        } else {
            Capabilities current = device.capabilities();
            boolean rain = current.keys().contains("environment.rain");
            for (InPlaceProcess unit : device.units) {
                if (device.kind == T0Kind.SALT_PAN && rain) {
                    unit.resetProgress();
                }
                InPlaceProcess.Step step = unit.tick(device.getLevel(), device.kind.spec(), device.contents, current, delta);
                if (step == InPlaceProcess.Step.DONE) {
                    changed = true;
                } else if (step == InPlaceProcess.Step.PROGRESS) {
                    device.markUnsaved();
                }
            }
        }
        if (device.kind == T0Kind.LEACH_BARREL && drainBelow()) {
            changed = true;
        }
        if (changed) {
            device.contentsChanged();
        } else {
            device.flush();
        }
    }

    /** The leaching barrel pushes up to 1,000 mB of liquor into the block below each batch. */
    private boolean drainBelow() {
        FluidAmount liquor = device.contents.tank(1);
        if (liquor.isEmpty()) {
            return false;
        }
        FluidTransfer below = device.neighbors().fluids(Direction.DOWN);
        if (below == null) {
            return false;
        }
        int filled = below.fill(liquor.withAmount(Math.min(liquor.amount(), 1000)), false);
        if (filled <= 0) {
            return false;
        }
        device.contents.setTank(1, liquor.withAmount(liquor.amount() - filled));
        return true;
    }

    /** One batch of the fumigation box: sulfur burns under food that can be fumigated and is not yet. */
    private boolean fumigate(int delta) {
        boolean food = false;
        for (int i = 0; i < device.contents.itemSlots(); i++) {
            if (Fumigation.canFumigate(device.contents.item(i))) {
                food = true;
            }
        }
        if (!food || !Fumigation.isFuel(device.contents.catalyst(0))) {
            fumigation = 0;
            return false;
        }
        fumigation += delta;
        if (fumigation < Fumigation.TIME) {
            device.markUnsaved();
            return false;
        }
        fumigation = 0;
        for (int i = 0; i < device.contents.itemSlots(); i++) {
            if (Fumigation.canFumigate(device.contents.item(i))) {
                device.contents.setItem(i, Fumigation.mark(device.contents.item(i), device.getLevel().registryAccess()));
            }
        }
        ItemStack fuel = device.contents.catalyst(0).copy();
        fuel.shrink(1);
        device.contents.setCatalyst(0, fuel);
        return true;
    }
}
