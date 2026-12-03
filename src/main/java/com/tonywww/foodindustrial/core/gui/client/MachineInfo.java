package com.tonywww.foodindustrial.core.gui.client;

import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.gui.MachineTexts;
import com.tonywww.foodindustrial.core.gui.MachineView;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.core.purity.PurityScale;
import com.tonywww.foodindustrial.core.purity.PurityText;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.fluid.PlatformFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * What the machine screen says about the machine (machines/04 §1, §2): the status line and its colour, the purity of
 * the planned main product, and the lines of the info panel (recipe, progress, speed, energy, purity, yield, climate,
 * capabilities) and of the upgrades panel (speed, energy, parallel copies, what the modules add).
 */
final class MachineInfo {
    private final MachineScreen screen;
    private final MachineDefinition definition;

    MachineInfo(MachineScreen screen, MachineDefinition definition) {
        this.screen = screen;
        this.definition = definition;
    }

    Component statusText() {
        return MachineTexts.status(screen.view(), definition);
    }

    int statusColor() {
        return switch (MachineTexts.tone(screen.view().status)) {
            case GOOD -> 0xFF2E7D32;
            case NORMAL -> 0xFF505050;
            case INFO -> 0xFF1565C0;
            default -> 0xFFB71C1C;
        };
    }

    /** Purity of the planned main product: the percentage (short) or the full purity line. */
    @Nullable
    Component productPurity(boolean shortForm) {
        MachineView view = screen.view();
        String material;
        int b;
        if (!view.productItem.isEmpty() && Purity.bears(view.productItem.getItem()) && Purity.stored(view.productItem).isPresent()) {
            material = Purity.materialOf(view.productItem.getItem());
            b = Purity.stored(view.productItem).getAsInt();
        } else if (!view.productFluid.isEmpty() && view.productFluid.hasPurity() && Purity.bears(view.productFluid.fluid())) {
            material = Purity.materialOf(view.productFluid.fluid());
            b = view.productFluid.purity();
        } else {
            return null;
        }
        List<Component> lines = new ArrayList<>(1);
        PurityText.purityLine(material, b, lines);
        if (lines.isEmpty()) {
            return null;
        }
        if (!shortForm) {
            return lines.get(0);
        }
        Integer color = lines.get(0).getStyle().getColor() == null ? null : lines.get(0).getStyle().getColor().getValue();
        MutableComponent percent = Component.literal(PurityScale.format(b) + "%");
        return color == null ? percent.withStyle(ChatFormatting.GRAY) : percent.withStyle(style -> style.withColor(color));
    }

    List<Component> infoLines() {
        MachineView view = screen.view();
        List<Component> lines = new ArrayList<>();
        Component product = !view.productItem.isEmpty() ? view.productItem.getHoverName()
            : !view.productFluid.isEmpty() ? PlatformFluids.displayName(view.productFluid) : null;
        if (product == null) {
            lines.add(Component.translatable(GuiText.key("info", "recipe"), Component.translatable(GuiText.key("info", "none"))));
        } else {
            lines.add(Component.translatable(GuiText.key("info", "recipe"), ""));
            lines.add(Component.literal("  ").append(product));
        }
        if (view.total > 0) {
            lines.add(Component.translatable(GuiText.key("info", "progress"), String.valueOf(view.progress), String.valueOf(view.total)));
            if (view.rate > 0) {
                double seconds = (view.total - view.progress) * 1000.0 / view.rate / 20.0;
                lines.add(Component.translatable(GuiText.key("info", "remaining"), String.format(Locale.ROOT, "%.1f", Math.max(0, seconds))));
            }
        }
        lines.add(Component.translatable(GuiText.key("info", "speed"), String.format(Locale.ROOT, "%.2f", view.rate / 1000.0)));
        if (definition.power() == PowerKind.ENERGY && view.total > 0) {
            lines.add(Component.translatable(GuiText.key("info", "energy"), String.valueOf(view.energyPerTick)));
        }
        Component purity = productPurity(false);
        if (purity != null) {
            lines.add(Component.translatable(GuiText.key("info", "purity"), ""));
            lines.add(Component.literal("  ").append(purity));
        }
        if (view.total > 0) {
            lines.add(Component.translatable(GuiText.key("info", "yield"), String.valueOf(view.yieldPermille / 10)));
        }
        if (view.contaminated) {
            lines.add(Component.translatable(GuiText.key("info", "contaminated")).withStyle(ChatFormatting.RED));
        }
        if (definition.climate() != null) {
            String climate = switch (view.climate) {
                case 3 -> "met";
                case 1 -> "warm";
                case 2 -> "humid";
                default -> "none";
            };
            lines.add(Component.translatable(GuiText.key("info", "climate"), Component.translatable(GuiText.key("climate", climate))));
        }
        List<Component> capabilities = capabilityNames(view.capabilities);
        if (!capabilities.isEmpty()) {
            lines.add(Component.translatable(GuiText.key("info", "capabilities")));
            lines.addAll(capabilities);
        }
        return lines;
    }

    List<Component> upgradeLines() {
        MachineView view = screen.view();
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(GuiText.key("upgrades", "speed"), String.format(Locale.ROOT, "%.2f", view.speedPermille / 1000.0)));
        lines.add(Component.translatable(GuiText.key("upgrades", "energy"), String.format(Locale.ROOT, "%.2f", view.energyPermille / 1000.0)));
        lines.add(Component.translatable(GuiText.key("upgrades", "parallel"), String.valueOf(view.parallel)));
        if (view.normalizing) {
            lines.add(Component.translatable(GuiText.key("upgrades", "normalizing")));
        }
        List<Component> added = capabilityNames(view.moduleCapabilities);
        if (!added.isEmpty()) {
            lines.add(Component.translatable(GuiText.key("upgrades", "adds")));
            lines.addAll(added);
        }
        return lines;
    }

    /** Names of the capabilities, without modes; words shared by two categories (vacuum) appear once. */
    private static List<Component> capabilityNames(List<String> keys) {
        List<Component> names = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String key : keys) {
            if (!key.startsWith("mode.")) {
                Component name = Component.translatable(Lang.condition(key));
                if (seen.add(name.getString())) {
                    names.add(Component.literal("· ").append(name));
                }
            }
        }
        return names;
    }
}
