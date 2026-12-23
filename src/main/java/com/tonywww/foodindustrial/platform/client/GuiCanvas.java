package com.tonywww.foodindustrial.platform.client;

import com.tonywww.foodindustrial.platform.PlatformIdentifier;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
//? if forge {
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.RenderTooltipEvent;
import org.joml.Vector2ic;
//?} else {
/*import com.mojang.datafixers.util.Either;
import net.minecraft.network.chat.FormattedText;
*///?}
//? if <26.1 {
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
//?} else {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
*///?}
//? if >=26.1 && <26.4 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
*///?}
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
*///?}

/**
 * Version-neutral drawing for the mod's own GUI widgets (I35): rectangles, icons, text, bars and tooltips. One
 * shared instance wraps the frame's graphics; render thread only.
 */
final class GuiCanvas {
    private static final GuiCanvas INSTANCE = new GuiCanvas();
    //? if <26.1 {
    private static final Map<String, ResourceLocation> IDS = new HashMap<>();
    private GuiGraphics graphics;

    static GuiCanvas of(GuiGraphics graphics) {
        INSTANCE.graphics = graphics;
        return INSTANCE;
    }
    //?} else {
    /*private static final Map<String, Identifier> IDS = new HashMap<>();
    private GuiGraphicsExtractor graphics;

    static GuiCanvas of(GuiGraphicsExtractor graphics) {
        INSTANCE.graphics = graphics;
        return INSTANCE;
    }
    *///?}

    //? if >=26.1 && <26.4 {
    /*/^* How the GUI draws a texture. ^/
    private static final RenderPipeline TEXTURED = RenderPipelines.GUI_TEXTURED;
    *///?}
    //? if >=26.4 {
    /*/^* How the GUI draws a texture. ^/
    private static final GuiPipeline TEXTURED = GuiPipeline.TEXTURED;
    *///?}

    private GuiCanvas() {
    }

    /** Fills a rectangle (corners inclusive–exclusive) with an ARGB colour. */
    void fill(int x0, int y0, int x1, int y1, int argb) {
        if (x1 > x0 && y1 > y0) {
            graphics.fill(x0, y0, x1, y1, argb);
        }
    }

    /** Draws a {@code textureSize} square texture ({@code namespace:textures/....png}) {@code size} square. */
    void icon(String texture, int x, int y, int size, int textureSize) {
        //? if <26.1 {
        graphics.blit(IDS.computeIfAbsent(texture, PlatformIdentifier::parse), x, y, size, size, 0, 0, textureSize, textureSize, textureSize, textureSize);
        //?} else {
        /*graphics.blit(TEXTURED, IDS.computeIfAbsent(texture, PlatformIdentifier::parse), x, y, 0, 0, size, size,
            textureSize, textureSize, textureSize, textureSize);
        *///?}
    }

    /** Draws text in an ARGB colour (the text's own colours win). */
    void text(Font font, Component text, int x, int y, int argb, boolean shadow) {
        //? if <26.1 {
        graphics.drawString(font, text, x, y, argb, shadow);
        //?} else {
        /*graphics.text(font, text, x, y, argb, shadow);
        *///?}
    }

    /** Draws a bar inside {@code x, y, width, height}; its edge (if any) lies one pixel outside. */
    void bar(GuiBar bar, int x, int y, int width, int height) {
        if (bar.edgeColor() != 0) {
            fill(x - 1, y - 1, x + width + 1, y + height + 1, bar.edgeColor());
        }
        fill(x, y, x + width, y + height, bar.trackColor());
        if (bar.stripeColor() != 0) {
            for (int i = 0; i < width; i += 2) {
                fill(x + i, y, x + i + 1, y + height, bar.stripeColor());
            }
        }
        float[] zones = bar.zones();
        for (int i = 0; i + 1 < zones.length; i += 2) {
            fill(x + Math.round(zones[i] * width), y, x + Math.round(zones[i + 1] * width), y + height, bar.zoneColors()[i / 2]);
        }
        if (bar.fill() > 0) {
            int filled = Math.max(1, Math.round(Math.min(1.0F, bar.fill()) * width));
            fill(x, y, x + filled, y + height, bar.fillColor());
        }
        for (float tick : bar.ticks()) {
            int at = x + Math.round(tick * width);
            fill(at, y, at + 1, y + height, bar.tickColor());
        }
    }

    /** Shows a tooltip made of one part at the mouse, above everything else. */
    void tooltip(Font font, TooltipComponent part, int mouseX, int mouseY) {
        //? if forge {
        componentTooltip(font, ClientTooltipComponent.create(part), mouseX, mouseY);
        //?} else if <26.1 {
        /*List<Either<FormattedText, TooltipComponent>> elements = List.of(Either.right(part));
        graphics.renderComponentTooltipFromElements(font, elements, mouseX, mouseY, ItemStack.EMPTY);
        *///?} else {
        /*List<Either<FormattedText, TooltipComponent>> elements = List.of(Either.right(part));
        graphics.setComponentTooltipFromElementsForNextFrame(font, elements, mouseX, mouseY, ItemStack.EMPTY);
        *///?}
    }

    //? if forge {
    /**
     * A tooltip of one component, drawn the way {@code GuiGraphics.renderTooltipInternal} draws it, with Forge's
     * tooltip events. {@code renderComponentTooltipFromElements} exists only from Forge 47.3.10, and the older
     * {@code renderTooltip} with a component needs a text line before it (2026-12-18).
     */
    private void componentTooltip(Font font, ClientTooltipComponent component, int mouseX, int mouseY) {
        List<ClientTooltipComponent> components = List.of(component);
        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();
        RenderTooltipEvent.Pre pre = ForgeHooksClient.onRenderTooltipPre(ItemStack.EMPTY, graphics, mouseX, mouseY, screenWidth, screenHeight,
            components, font, DefaultTooltipPositioner.INSTANCE);
        if (pre.isCanceled()) {
            return;
        }
        Font drawFont = pre.getFont();
        int width = component.getWidth(drawFont);
        int height = component.getHeight() - 2;
        Vector2ic at = DefaultTooltipPositioner.INSTANCE.positionTooltip(screenWidth, screenHeight, pre.getX(), pre.getY(), width, height);
        int x = at.x();
        int y = at.y();
        graphics.pose().pushPose();
        graphics.drawManaged(() -> {
            RenderTooltipEvent.Color color = ForgeHooksClient.onRenderTooltipColor(ItemStack.EMPTY, graphics, x, y, drawFont, components);
            TooltipRenderUtil.renderTooltipBackground(graphics, x, y, width, height, 400, color.getBackgroundStart(), color.getBackgroundEnd(),
                color.getBorderStart(), color.getBorderEnd());
        });
        graphics.pose().translate(0.0F, 0.0F, 400.0F);
        component.renderText(drawFont, x, y, graphics.pose().last().pose(), graphics.bufferSource());
        component.renderImage(drawFont, x, y, graphics);
        graphics.pose().popPose();
    }
    //?}

    /** Shows a one-line tooltip at the mouse. */
    void tooltip(Font font, Component text, int mouseX, int mouseY) {
        //? if <26.1 {
        graphics.renderTooltip(font, text, mouseX, mouseY);
        //?} else {
        /*graphics.setTooltipForNextFrame(font, text, mouseX, mouseY);
        *///?}
    }
}
