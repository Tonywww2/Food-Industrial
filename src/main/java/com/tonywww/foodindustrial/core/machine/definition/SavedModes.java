package com.tonywww.foodindustrial.core.machine.definition;

import java.util.List;

/**
 * How a machine's mode is saved (machines/04 §4): by its place in the order the modes were ever declared, retired ones
 * included. A mode taken out keeps its place, so the modes after it read back as themselves, and a machine saved in the
 * retired mode reads back in the first mode (I56: the rotary kiln's {@code chlorination}, 11 问题 82).
 *
 * @param order   ids in the saved order: the current modes with the retired ones at their old places
 * @param current ids of the current modes, in their order
 */
public record SavedModes(List<String> order, List<String> current) {
    public SavedModes {
        order = List.copyOf(order);
        current = List.copyOf(current);
    }

    /** The saved number of current mode {@code index}. */
    public int save(int index) {
        if (current.isEmpty() || order.size() == current.size()) {
            return index;
        }
        return order.indexOf(current.get(index));
    }

    /** The current mode of saved number {@code saved}: a retired mode becomes the first; out of range wraps as before. */
    public int load(int saved) {
        if (current.isEmpty()) {
            return 0;
        }
        if (order.size() == current.size()) {
            return Math.floorMod(saved, current.size());
        }
        int index = current.indexOf(order.get(Math.floorMod(saved, order.size())));
        return Math.max(0, index);
    }
}
