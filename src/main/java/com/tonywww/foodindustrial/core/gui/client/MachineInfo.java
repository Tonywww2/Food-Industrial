package com.tonywww.foodindustrial.core.gui.client;

import com.tonywww.foodindustrial.core.gui.GuiLayout;
import com.tonywww.foodindustrial.core.gui.GuiText;
import com.tonywww.foodindustrial.core.gui.MachineTexts;
import com.tonywww.foodindustrial.core.gui.MachineView;
import com.tonywww.foodindustrial.core.machine.definition.MachineDefinition;
import com.tonywww.foodindustrial.core.machine.definition.PowerKind;
import com.tonywww.foodindustrial.core.machine.processing.MachineStatus;
import com.tonywww.foodindustrial.core.purity.Purity;
import com.tonywww.foodindustrial.core.purity.PurityScale;
import com.tonywww.foodindustrial.core.purity.PurityText;
import com.tonywww.foodindustrial.core.text.Lang;
import com.tonywww.foodindustrial.platform.client.gui.Canvas;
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

    private int statusColor() {
        return switch (MachineTexts.tone(screen.view().status)) {
            case GOOD -> Widgets.GOOD;
            case NORMAL -> 0xFFD4D9D2;
            case INFO -> 0xFF83C7FF;
            default -> Widgets.BAD;
        };
    }

    /** The optional third-row instrument never takes the place of a catalyst or a mould. */
    void drawProgress(Canvas canvas, GuiLayout.Box purity) {
        int center = purity.x() + purity.w() / 2;
        int top = GuiLayout.TOP + 2 * GuiLayout.SLOT + 2;
        MachineView view = screen.view();
        if (view.total <= 0) {
            for (int dx = -4; dx <= 4; dx += 4) {
                canvas.fill(center + dx - 1, top + 6, center + dx + 1, top + 8, 0xFF787883);
            }
            return;
        }
        String percent = Math.max(0, Math.min(100, 100L * view.progress / view.total)) + "%";
        canvas.fill(center - 13, top + 1, center + 13, top + 12, Widgets.GLASS);
        canvas.fill(center - 11, top, center + 11, top + 13, Widgets.GLASS);
        canvas.text(percent, center - canvas.width(percent) / 2, top + 3, Widgets.AMBER, false);
    }

    /** Rate is in thousandths of a tick per tick. Both time readouts use the same rounding. */
    private static String remaining(MachineView view) {
        long tenths = Math.max(0, Math.round((view.total - (long) view.progress) * 500.0 / view.rate));
        return tenths / 10 + "." + tenths % 10;
    }

    /** Keep the complete status first. Drop optional readings when the translation needs the room. */
    void drawStatus(Canvas canvas, int y) {
        MachineView view = screen.view();
        Component status = MachineTexts.status(view, definition);
        int color = statusColor();
        canvas.fill(GuiLayout.AREA_LEFT, y, GuiLayout.AREA_RIGHT, y + 12, 0xFF100F17);
        canvas.fill(8, y + 1, 168, y + 11, 0xFF21242B);
        canvas.fill(10, y + 2, 12, y + 10, color);
        canvas.fill(13, y + 2, 14, y + 10, color);
        int textY = y + 2;
        Widgets.fitText(canvas, status, 18, textY, 146, color, true);
        int left = 18 + canvas.width(status) + 6;
        int right = 164;
        if (view.status == MachineStatus.NO_POWER && definition.power() == PowerKind.ENERGY) {
            String charge = view.energy + " FE";
            int x = right - canvas.width(charge);
            if (x >= left) {
                canvas.text(charge, x, textY, color, false);
            }
        }
        if (!view.status.running() || view.total <= 0) {
            return;
        }
        if (view.rate > 0) {
            String eta = remaining(view) + " s";
            int x = right - canvas.width(eta);
            if (x >= left) {
                canvas.text(eta, x, textY, color, false);
                right = Math.min(117, x - 12);
            }
        }
        if (definition.power() == PowerKind.ENERGY) {
            String cost = view.energyPerTick + " FE/t";
            int x = right - canvas.width(cost);
            if (x >= left) {
                canvas.text(cost, x, textY, Widgets.TEXT, false);
                if (right < 164) {
                    canvas.fill(right + 5, textY, right + 6, textY + 8, 0xFF565762);
                }
            }
        }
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
                lines.add(Component.translatable(GuiText.key("info", "remaining"), remaining(view)));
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
