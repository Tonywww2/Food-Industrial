package com.tonywww.foodindustrial.platform.client;

import com.tonywww.foodindustrial.core.ModInfo;
import com.tonywww.foodindustrial.platform.Platform;
import com.tonywww.foodindustrial.platform.fluid.PlatformFluids;
import com.tonywww.foodindustrial.platform.PlatformIdentifier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import com.mojang.datafixers.util.Either;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
//? if forge {
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.model.DynamicFluidContainerModel;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
*///?}
//? if neoforge && <26.4 {
/*import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
*///?}
//? if <26.1 {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
//?} else {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?}
//? if neoforge && <26.1 {
/*import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
*///?}
//? if >=26.1 {
/*import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
*///?}
//? if >=26.4 {
/*import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?}

/**
 * Client-side registration: menu screens, fluid rendering, bucket tints and slot labels. Only used on the
 * physical client.
 */
public final class PlatformClient {
    private static final List<ScreenEntry<?, ?>> SCREEN_ENTRIES = new ArrayList<>();

    private PlatformClient() {
    }

    private record ScreenEntry<M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>>(
        Supplier<MenuType<M>> type, MenuScreens.ScreenConstructor<M, U> constructor) {
    }

    /** A run of slot label text in one colour (ARGB); small runs are drawn smaller and lower (subscripts). */
    public record LabelRun(String text, boolean small, int color) {
    }

    private record SlotLabel(Supplier<? extends Item> item, List<LabelRun> runs) {
    }

    private static final List<SlotLabel> SLOT_LABELS = new ArrayList<>();
    /** Largest label size relative to the font, and the size of small runs relative to normal ones. */
    private static final float LABEL_MAX_SCALE = 0.5F;
    private static final float LABEL_SMALL = 0.7F;
    private static final float LABEL_SMALL_DROP = 3.5F;
    private static final int SLOT = 16;

    /** Binds the screen class of a menu type. Call during mod construction from client-only code. */
    public static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerScreen(Supplier<MenuType<M>> type, MenuScreens.ScreenConstructor<M, U> constructor) {
        SCREEN_ENTRIES.add(new ScreenEntry<>(type, constructor));
    }

    /**
     * Draws a one-line label along the top of the item's icon wherever it is drawn in a GUI slot
     * (inventories, hotbar, JEI): centred, at most half the font size and shrunk to fit the slot
     * width. Call during mod construction from client-only code.
     */
    public static void registerSlotLabel(Supplier<? extends Item> item, List<LabelRun> runs) {
        if (!runs.isEmpty()) {
            SLOT_LABELS.add(new SlotLabel(item, List.copyOf(runs)));
        }
    }

    private static void registerItemDecorations(RegisterItemDecorationsEvent event) {
        for (SlotLabel label : SLOT_LABELS) {
            //? if >=26.4 {
            /*event.register(label.item().get(), new IItemDecorator() {
                @Override
                public void extractMainDecorations(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
                }

                @Override
                public void extractAfterDecorations(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
                    drawLabel(graphics, font, label, x, y);
                }
            });
            *///?} else {
            event.register(label.item().get(), (graphics, font, stack, x, y) -> {
                drawLabel(graphics, font, label, x, y);
                return false;
            });
            //?}
        }
    }

    private static float labelWidth(Font font, List<LabelRun> runs) {
        float width = 0;
        for (LabelRun run : runs) {
            width += font.width(run.text()) * (run.small() ? LABEL_SMALL : 1.0F);
        }
        return width;
    }

    //? if <26.1 {
    private static void drawLabel(GuiGraphics graphics, Font font, SlotLabel label, int x, int y) {
        float width = labelWidth(font, label.runs());
        float scale = Math.min(LABEL_MAX_SCALE, SLOT / width);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        // z 200: above the item, like the stack count
        pose.translate(x + (SLOT - width * scale) / 2.0F, y, 200.0F);
        pose.scale(scale, scale, 1.0F);
        float cursor = 0;
        for (LabelRun run : label.runs()) {
            pose.pushPose();
            pose.translate(cursor, run.small() ? LABEL_SMALL_DROP : 0.0F, 0.0F);
            if (run.small()) {
                pose.scale(LABEL_SMALL, LABEL_SMALL, 1.0F);
            }
            graphics.drawString(font, run.text(), 0, 0, run.color(), true);
            pose.popPose();
            cursor += font.width(run.text()) * (run.small() ? LABEL_SMALL : 1.0F);
        }
        pose.popPose();
    }
    //?} else {
    /*private static void drawLabel(GuiGraphicsExtractor graphics, Font font, SlotLabel label, int x, int y) {
        float width = labelWidth(font, label.runs());
        float scale = Math.min(LABEL_MAX_SCALE, SLOT / width);
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(x + (SLOT - width * scale) / 2.0F, y);
        pose.scale(scale, scale);
        float cursor = 0;
        for (LabelRun run : label.runs()) {
            pose.pushMatrix();
            pose.translate(cursor, run.small() ? LABEL_SMALL_DROP : 0.0F);
            if (run.small()) {
                pose.scale(LABEL_SMALL, LABEL_SMALL);
            }
            graphics.text(font, run.text(), 0, 0, run.color(), true);
            pose.popMatrix();
            cursor += font.width(run.text()) * (run.small() ? LABEL_SMALL : 1.0F);
        }
        pose.popMatrix();
    }
    *///?}

    private static final List<Runnable> CLIENT_TICK = new ArrayList<>();
    private static final List<BiConsumer<ItemStack, List<Component>>> TOOLTIPS = new ArrayList<>();

    /**
     * Adds lines to the tooltip of every item stack (marks on foreign items, e.g. sulfured food). Call
     * during mod construction from client-only code.
     */
    public static void onItemTooltip(BiConsumer<ItemStack, List<Component>> hook) {
        TOOLTIPS.add(hook);
    }

    private static void tooltip(ItemStack stack, List<Component> lines) {
        for (BiConsumer<ItemStack, List<Component>> hook : TOOLTIPS) {
            hook.accept(stack, lines);
        }
    }

    private static final List<Function<ItemStack, TooltipRows>> TOOLTIP_ROWS = new ArrayList<>();

    /**
     * Adds a {@link TooltipRows} part at the end of every item stack's tooltip ({@code hook} returns {@code null}
     * for none). Read every frame the tooltip shows. Call during mod construction from client-only code.
     */
    public static void onTooltipRows(Function<ItemStack, TooltipRows> hook) {
        TOOLTIP_ROWS.add(hook);
    }

    /** Adds the parts before the mod-name line that tooltip mods put last, or at the end when there is none. */
    private static void gatherRows(ItemStack stack, List<Either<FormattedText, TooltipComponent>> elements) {
        if (stack.isEmpty() || TOOLTIP_ROWS.isEmpty()) {
            return;
        }
        int at = elements.size();
        if (at > 1 && elements.get(at - 1).left().map(text -> namesMod(stack, plain(text))).orElse(false)) {
            at--;
        }
        for (Function<ItemStack, TooltipRows> hook : TOOLTIP_ROWS) {
            TooltipRows rows = hook.apply(stack);
            if (rows != null) {
                elements.add(at++, Either.right(rows));
            }
        }
    }

    /** Whether {@code line} is the name of the mod that {@code stack} comes from. */
    private static boolean namesMod(ItemStack stack, String line) {
        String modName = Platform.modName(
            net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace());
        return modName != null && modName.equals(net.minecraft.ChatFormatting.stripFormatting(line));
    }

    //? if >=26.4 {
    /*/^*
     * The lines of a slot's tooltip with the parts, at the same place: a slot is a widget whose tooltip the loader's
     * event for parts does not see. Called by the mixin into the graphics; {@code texts} are the lines as text.
     ^/
    public static List<ClientTooltipComponent> withRows(ItemStack stack, List<FormattedCharSequence> texts, List<ClientTooltipComponent> lines) {
        if (stack.isEmpty() || TOOLTIP_ROWS.isEmpty() || lines.stream().anyMatch(TooltipRowsRenderer.class::isInstance)) {
            return lines;
        }
        int at = lines.size();
        if (texts.size() > 1 && namesMod(stack, plain(texts.get(texts.size() - 1)))) {
            at--;
        }
        List<ClientTooltipComponent> result = new ArrayList<>(lines);
        for (Function<ItemStack, TooltipRows> hook : TOOLTIP_ROWS) {
            TooltipRows rows = hook.apply(stack);
            if (rows != null) {
                result.add(at++, ClientTooltipComponent.create(rows));
            }
        }
        return result;
    }

    private static String plain(FormattedCharSequence text) {
        StringBuilder characters = new StringBuilder();
        text.accept((index, style, character) -> {
            characters.appendCodePoint(character);
            return true;
        });
        return characters.toString();
    }
    *///?}

    /** The characters of {@code text} without its style. */
    public static String plain(FormattedText text) {
        //? if >=26.4 {
        /*return text.getString(Integer.MAX_VALUE);
        *///?} else {
        return text.getString();
        //?}
    }

    /** Runs at the end of every client tick. Call during mod construction from client-only code. */
    public static void onClientTick(Runnable task) {
        CLIENT_TICK.add(task);
    }

    private static void clientTick() {
        for (Runnable task : CLIENT_TICK) {
            task.run();
        }
    }

    /** Called by the mod entrypoint on the physical client. */
    public static void bind(IEventBus modBus) {
        //? if forge {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ClientTickEvent event) -> {
            if (event.phase == net.minecraftforge.event.TickEvent.Phase.END) {
                clientTick();
            }
        });
        //?} else {
        /*net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post event) -> clientTick());
        *///?}
        //? if forge {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.ItemTooltipEvent event) ->
            tooltip(event.getItemStack(), event.getToolTip()));
        //?} else {
        /*net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) ->
            tooltip(event.getItemStack(), event.getToolTip()));
        *///?}
        //? if forge {
        // lowest priority: tooltip mods that append the mod-name line in this event have run, so the part goes before it
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST,
            (net.minecraftforge.client.event.RenderTooltipEvent.GatherComponents event) ->
            gatherRows(event.getItemStack(), event.getTooltipElements()));
        modBus.addListener((net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent event) ->
            event.register(TooltipRows.class, TooltipRowsRenderer::new));
        //?} else {
        /*net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,
            (net.neoforged.neoforge.client.event.RenderTooltipEvent.GatherComponents event) ->
            gatherRows(event.getItemStack(), event.getTooltipElements()));
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent event) ->
            event.register(TooltipRows.class, TooltipRowsRenderer::new));
        *///?}
        //? if forge {
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> SCREEN_ENTRIES.forEach(PlatformClient::registerVanilla)));
        //?}
        //? if neoforge && <26.4 {
        /*modBus.addListener((RegisterMenuScreensEvent event) -> SCREEN_ENTRIES.forEach(entry -> registerEvent(event, entry)));
        *///?}
        //? if >=26.4 {
        /*// a screen is registered under the ID of its menu type; the client's registries fill after the common ones
        modBus.addListener((RegisterEvent event) -> event.register(ClientRegistries.MENU_SCREEN, registry ->
            SCREEN_ENTRIES.forEach(entry -> registry.register(BuiltInRegistries.MENU.getKey(entry.type().get()), entry.constructor()))));
        *///?}
        //? if neoforge && <26.1 {
        /*modBus.addListener(PlatformClient::registerFluidExtensions);
        *///?}
        //? if <26.1 {
        modBus.addListener(PlatformClient::registerBucketColors);
        //?}
        modBus.addListener(PlatformClient::registerItemDecorations);
        PlatformBlockRenderers.bind(modBus);
        PlatformHud.bind();
        //? if >=26.1 {
        /*modBus.addListener(PlatformClient::registerFluidModels);
        *///?}
    }

    //? if forge {
    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerVanilla(ScreenEntry<M, U> entry) {
        MenuScreens.register(entry.type().get(), entry.constructor());
    }
    //?}
    //? if neoforge && <26.4 {
    /*private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerEvent(RegisterMenuScreensEvent event, ScreenEntry<M, U> entry) {
        event.register(entry.type().get(), entry.constructor());
    }
    *///?}

    //? if <26.1 {
    /** Tints the fluid layer of the mod's buckets (the loader's dynamic bucket model); from 26.1 the model tints itself. */
    private static void registerBucketColors(RegisterColorHandlersEvent.Item event) {
        DynamicFluidContainerModel.Colors colors = new DynamicFluidContainerModel.Colors();
        for (PlatformFluids.Registered fluid : PlatformFluids.registered()) {
            if (fluid.bucket() != null) {
                event.register(colors, fluid.bucket().get());
            }
        }
    }
    //?}

    //? if neoforge && <26.1 {
    /*private static void registerFluidExtensions(RegisterClientExtensionsEvent event) {
        for (PlatformFluids.Registered fluid : PlatformFluids.registered()) {
            PlatformFluids.Spec spec = fluid.spec();
            ResourceLocation still = PlatformIdentifier.id(ModInfo.MOD_ID, spec.stillTexture());
            ResourceLocation flowing = PlatformIdentifier.id(ModInfo.MOD_ID, spec.flowingTexture());
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override public int getTintColor() { return spec.color(); }
                @Override public ResourceLocation getStillTexture() { return still; }
                @Override public ResourceLocation getFlowingTexture() { return flowing; }
            }, fluid.source().get().getFluidType());
        }
    }
    *///?}

    //? if >=26.1 {
    /*private static void registerFluidModels(RegisterFluidModelsEvent event) {
        for (PlatformFluids.Registered fluid : PlatformFluids.registered()) {
            PlatformFluids.Spec spec = fluid.spec();
            register(event, fluid, new FluidModel.Unbaked(
                new Material(PlatformIdentifier.id(ModInfo.MOD_ID, spec.stillTexture())),
                new Material(PlatformIdentifier.id(ModInfo.MOD_ID, spec.flowingTexture())),
                null,
                FluidTintSources.constant(spec.color())));
        }
    }
    *///?}
    //? if >=26.1 && <26.4 {
    /*private static void register(RegisterFluidModelsEvent event, PlatformFluids.Registered fluid, FluidModel.Unbaked model) {
        event.register(model, fluid.source().get(), fluid.flowing().get());
    }
    *///?}
    //? if >=26.4 {
    /*private static void register(RegisterFluidModelsEvent event, PlatformFluids.Registered fluid, FluidModel.Unbaked model) {
        event.register(fluid.source().get(), model);
    }
    *///?}
}
