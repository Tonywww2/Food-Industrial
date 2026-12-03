package com.tonywww.foodindustrial.content.food.flavor.client;

import com.tonywww.foodindustrial.core.quality.DosageForm;
import com.tonywww.foodindustrial.core.quality.FlavorType;
import com.tonywww.foodindustrial.core.quality.Flavors;
import com.tonywww.foodindustrial.platform.client.PlatformClient;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** The flavour type and dosage form lines of a flavouring's tooltip (I48, foods/11 §4). */
public final class FlavoringClient {
    private FlavoringClient() {
    }

    public static void bootstrap() {
        PlatformClient.onItemTooltip((stack, lines) -> {
            FlavorType type = Flavors.type(stack.getItem());
            if (type == null || lines.isEmpty()) {
                return;
            }
            int at = 1;
            lines.add(at++, Component.translatable("tooltip.foodindustrial.flavoring.type", Component.translatable(type.key()))
                .withStyle(ChatFormatting.GRAY));
            DosageForm form = Flavors.form(stack);
            if (form != null) {
                lines.add(at, Component.translatable("tooltip.foodindustrial.flavoring.form", Component.translatable(form.key()))
                    .withStyle(ChatFormatting.GRAY));
            }
        });
    }
}
