package com.tonywww.foodindustrial.content.logistics.client;

import com.tonywww.foodindustrial.core.storage.FluidAmount;
import com.tonywww.foodindustrial.content.logistics.Logistics;
import com.tonywww.foodindustrial.content.logistics.TankBlockEntity;
import com.tonywww.foodindustrial.content.logistics.TankKind;
import com.tonywww.foodindustrial.platform.client.PlatformBlockRenderers;

/** Client side of the tanks: the fluid drawn inside each block (machines/03 §5, 2026-11-05). */
public final class LogisticsClient {
    /** Both models have a 12-pixel bore. Keep the liquid just clear of the inside faces. */
    private static final float GAP = 1 / 1024F;
    private static final float INSET = 2 / 16F + GAP;

    private LogisticsClient() {
    }

    public static void bootstrap() {
        for (Logistics.Tank tank : Logistics.tanks()) {
            PlatformBlockRenderers.<TankBlockEntity>registerFluidBox(tank.type(), LogisticsClient::box);
        }
    }

    private static PlatformBlockRenderers.FluidBox box(TankBlockEntity tank) {
        FluidAmount fluid = tank.fluid();
        if (fluid.isEmpty()) {
            return null;
        }
        float fill = Math.min(1F, fluid.amount() / (float) tank.kind().capacity());
        boolean open = tank.kind() == TankKind.WOODEN;
        float bottom = open ? 1 / 16F + GAP : INSET;
        float ceiling = open ? 15.5F / 16F : 1 - INSET;
        float top = bottom + fill * (ceiling - bottom);
        return new PlatformBlockRenderers.FluidBox(fluid, INSET, bottom, INSET, 1 - INSET, top, 1 - INSET);
    }
}
