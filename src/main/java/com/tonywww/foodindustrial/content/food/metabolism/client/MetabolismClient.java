package com.tonywww.foodindustrial.content.food.metabolism.client;

import com.tonywww.foodindustrial.content.food.metabolism.Metabolism;
import com.tonywww.foodindustrial.content.food.metabolism.MetabolismView;
import com.tonywww.foodindustrial.platform.client.PlatformClient;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/**
 * Client side of the metabolism (foods/02 §8, I35 UI chosen on 2026-11-13): registers the nutrition part of food
 * tooltips ({@link FoodTooltip}), what the metabolism does to the view ({@link MetabolismHud}: camera sway when drunk,
 * the darkened view, the black screen when unconscious) and the body panel beside the survival inventory with its
 * hover cards ({@link BodyPanel}, {@link BodyCard}), and applies the views the server sends.
 */
public final class MetabolismClient {
    private MetabolismClient() {
    }

    public static void bootstrap() {
        PlatformClient.onTooltipRows(FoodTooltip::rows);
        Metabolism.onClientView(view -> Minecraft.getInstance().execute(() -> {
            BodyPanel.viewArrived(view);
            applyLocally(view);
        }));
        MetabolismHud.register();
        BodyPanel.register();
    }

    /** Applies the stats that 1.20.1 computes on the client too (mining, jumping) to the local player. */
    private static void applyLocally(MetabolismView view) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            Metabolism.applyClient(player, view);
        }
    }
}
