package com.tonywww.foodindustrial.platform.item;

/**
 * A block entity that tells its renderers the box culling tests before drawing it: the block entities of the machine
 * framework, whose drawing may reach beyond their block ({@code platform.machine.PlatformBlockEntity}). The renderers
 * of the client foundation ({@code platform.client.PlatformPanels}) ask through this interface.
 */
public interface RenderBounds {
    /** The box that culling tests before drawing this block entity. */
    net.minecraft.world.phys.AABB renderBounds();
}
