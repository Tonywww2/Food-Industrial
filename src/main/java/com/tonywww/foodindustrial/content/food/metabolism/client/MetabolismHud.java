package com.tonywww.foodindustrial.content.food.metabolism.client;

import com.tonywww.foodindustrial.content.food.metabolism.Metabolism;
import com.tonywww.foodindustrial.content.food.metabolism.MetabolismEffects;
import com.tonywww.foodindustrial.content.food.metabolism.MetabolismView;
import com.tonywww.foodindustrial.content.food.metabolism.MetabolismView.Unconscious;
import com.tonywww.foodindustrial.content.food.metabolism.Substance;
import com.tonywww.foodindustrial.platform.client.PlatformHud;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/**
 * What the metabolism does to the player's view (foods/02 §8): the substances' icons on the attribute modifiers, camera
 * sway when drunk, the darkened view at moderate nitrite poisoning and night blindness, and the black screen when
 * unconscious.
 */
final class MetabolismHud {
    /** Camera sway when drunk: roll amplitude (degrees) and period (ticks). */
    private static final float SWAY_ROLL = 3.0F;
    private static final float SWAY_ROLL_HEAVY = 5.0F;
    private static final float SWAY_PERIOD = 80.0F;
    private static final int BLACKOUT = 0xF5000000;
    /** Darkened view at moderate nitrite poisoning (foods/02 §4.4) and vitamin A deficiency (night blindness, §5.6.1). */
    private static final int DARKEN = 0x80000000;

    private MetabolismHud() {
    }

    static void register() {
        PlatformHud.showModifierIcons(id -> {
            Substance substance = MetabolismEffects.substanceOf(id);
            return substance == null ? null : substance.icon();
        });
        PlatformHud.onCameraAngles((angles, partialTick) -> {
            MetabolismView view = Metabolism.client();
            int tier = view.tier(Substance.ALCOHOL);
            Player player = Minecraft.getInstance().player;
            if (tier < 2 || player == null) {
                return;
            }
            double time = (player.tickCount + partialTick) * (2 * Math.PI / SWAY_PERIOD);
            float amplitude = tier >= 3 ? SWAY_ROLL_HEAVY : SWAY_ROLL;
            angles.roll += (float) (Math.sin(time) * amplitude);
            angles.yaw += (float) (Math.sin(time * 0.5) * amplitude * 0.5);
        });
        PlatformHud.onScreenTint(() -> {
            MetabolismView view = Metabolism.client();
            if (view.applies(Unconscious.SCREEN)) {
                return BLACKOUT;
            }
            for (Substance substance : Substance.all()) {
                if (MetabolismEffects.darkens(substance, view.tier(substance))) {
                    return DARKEN;
                }
            }
            return 0;
        });
    }
}
