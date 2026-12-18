package io.github.erazerzxp.powahengineered.mixin.client;

import io.github.erazerzxp.powahengineered.compat.mekanism.MekanismClient;
import io.github.erazerzxp.powahengineered.ReactorLogic;
import io.github.erazerzxp.powahengineered.compat.mekanism.MekanismCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import owmii.powah.block.reactor.ReactorTile;
import owmii.powah.client.screen.Textures;
import owmii.powah.client.screen.container.ReactorScreen;
import owmii.powah.inventory.ReactorContainer;
import owmii.powah.lib.client.screen.Texture;
import owmii.powah.lib.client.screen.container.AbstractEnergyScreen;
import owmii.powah.lib.client.screen.widget.IconButton;
import owmii.powah.util.Util;

import java.util.List;

/**
 * Dynamic reactor GUI, only while the Mekanism waste tank is active:
 * <ul>
 *   <li>the water tank moves into its own panel left of the FE storage (tooltip and bucket clicks keep working)</li>
 *   <li>the gen-mode button moves to its left</li>
 *   <li>the old water spot on the right shows the Spent Nuclear Waste tank</li>
 * </ul>
 * Powah's side and redstone buttons on the right stay where they are.
 */
@Mixin(value = ReactorScreen.class, remap = false)
public abstract class ReactorScreenMixin extends AbstractEnergyScreen<ReactorTile, ReactorContainer> {
    // Powah's water tank (relative to the GUI)
    @Unique private static final int ORIG_TANK_X = 157, TANK_Y = 5, TANK_W = 14, TANK_H = 65;
    // new water panel left of the FE storage (1 px gap like Powah)
    @Unique private static final int WATER_PANEL_X = -25, PANEL_W = 24, PANEL_H = 75;
    @Unique private static final int WATER_TANK_X = WATER_PANEL_X + 5;
    @Unique private static final int SHIFT = PANEL_W + 1;

    @Shadow private IconButton modeButton;

    @Unique private boolean powahengineered$waterMoved;
    @Unique private boolean powahengineered$buttonMoved;

    protected ReactorScreenMixin(ReactorContainer container, Inventory inv, Component title, Texture bg) {
        super(container, inv, title, bg);
    }

    /**
     * Known as soon as the screen opens: the server config is sent to every client on join,
     * so the layout never jumps.
     */
    @Unique
    private boolean powahengineered$active() {
        return MekanismCompat.wasteActive();
    }

    /** Fill level from Powah's block sync (already available when the screen opens). */
    @Unique
    private float powahengineered$fill() {
        long cap = MekanismCompat.wasteCapacity();
        return cap > 0 ? Math.min(1f, ReactorLogic.getWaste(te) / (float) cap) : 0f;
    }

    /** init() recreates the gen-mode button at its default position. */
    @Inject(method = "init", at = @At("TAIL"))
    private void powahengineered$afterInit(CallbackInfo ci) {
        powahengineered$buttonMoved = false;
        powahengineered$updateLayout();
    }

    /** In case the config changes while the game is running. */
    @Inject(method = "containerTick", at = @At("TAIL"))
    private void powahengineered$tick(CallbackInfo ci) {
        powahengineered$updateLayout();
    }

    @Unique
    private void powahengineered$updateLayout() {
        boolean active = powahengineered$active();

        // move the water tank: swap Powah's tank area (same extra tooltip info)
        if (active != powahengineered$waterMoved) {
            int from = active ? ORIG_TANK_X : WATER_TANK_X;
            int to = active ? WATER_TANK_X : ORIG_TANK_X;
            for (int i = 0; i < tankAreas.size(); i++) {
                var area = tankAreas.get(i);
                if (area.x() == from && area.y() == TANK_Y) {
                    tankAreas.remove(i);
                    addTankArea(area.tank(), to, area.y(), area.width(), area.height(),
                            area.purposeTranslationKey(), area.extraInfoSupplier());
                    break;
                }
            }
            powahengineered$waterMoved = active;
        }

        // gen-mode button to the left of the water panel
        if (modeButton != null && modeButton != IconButton.EMPTY && active != powahengineered$buttonMoved) {
            modeButton.setX(modeButton.getX() + (active ? -SHIFT : SHIFT));
            powahengineered$buttonMoved = active;
        }
    }

    /** Draw before Powah so Powah's water fill ends up on top of our panel. */
    @Inject(method = "drawBackground", at = @At("HEAD"))
    private void powahengineered$drawWaterPanel(GuiGraphics g, float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
        if (!powahengineered$active()) return;
        int x = leftPos + WATER_PANEL_X, y = topPos;
        powahengineered$panel(g, x, y, x + PANEL_W - 1, y + PANEL_H - 1);
        powahengineered$tankWell(g, leftPos + WATER_TANK_X, topPos + TANK_Y);
    }

    /** After Powah: waste into the old water well on the right (the well itself is part of Powah's texture). */
    @Inject(method = "drawBackground", at = @At("TAIL"))
    private void powahengineered$drawWaste(GuiGraphics g, float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
        if (!powahengineered$active()) return;
        int h = Math.round(TANK_H * powahengineered$fill());
        MekanismClient.drawWaste(g, leftPos + ORIG_TANK_X, topPos + TANK_Y + TANK_H, TANK_W, h);
    }

    @Inject(method = "renderTooltip", at = @At("TAIL"))
    private void powahengineered$wasteTooltip(GuiGraphics g, int mouseX, int mouseY, CallbackInfo ci) {
        if (!powahengineered$active() || !isHovering(ORIG_TANK_X, TANK_Y, TANK_W, TANK_H, mouseX, mouseY)) return;
        g.renderComponentTooltip(font, List.of(
                Component.translatable("chemical.mekanism.spent_nuclear_waste").withStyle(ChatFormatting.GREEN),
                Component.translatable("info.lollipop.stored").append(": ").withStyle(ChatFormatting.GRAY)
                        .append(Component.translatable("info.lollipop.mb.stored",
                                Util.addCommas(ReactorLogic.getWaste(te)), Util.numFormat(MekanismCompat.wasteCapacity())).withStyle(ChatFormatting.DARK_GRAY)),
                Component.translatable("gui.powahengineered.waste.desc").withStyle(ChatFormatting.DARK_GRAY)
        ), mouseX, mouseY);
    }

    /** JEI must not cover the water panel and the moved gen-mode button. */
    @Override
    public List<Rect2i> getExtraAreas() {
        List<Rect2i> areas = super.getExtraAreas();
        if (powahengineered$active()) {
            areas.add(new Rect2i(leftPos + WATER_PANEL_X, topPos, PANEL_W, PANEL_H));
            if (modeButton != null && modeButton != IconButton.EMPTY) {
                Texture bg = Textures.REACTOR_GEN_MODE_BG;
                areas.add(new Rect2i(modeButton.getX() - 4, modeButton.getY() - 4, bg.getWidth(), bg.getHeight()));
            }
        }
        return areas;
    }

    // ------------------------------------------------------------------ Drawing in Powah style

    @Unique
    private static void powahengineered$px(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
        if (x1 >= x0 && y1 >= y0) g.fill(x0, y0, x1 + 1, y1 + 1, color); // inclusive coordinates
    }

    /** Panel like Powah's water tank panel: rounded black border, 2 px light top/left, 2 px shadow bottom/right. */
    @Unique
    private static void powahengineered$panel(GuiGraphics g, int x0, int y0, int x1, int y1) {
        final int black = 0xFF000000, light = 0xFFD8D8D8, base = 0xFFB2B2B2, shadow = 0xFF4D4D4D;
        powahengineered$px(g, x0 + 2, y0, x1 - 2, y1, black);
        powahengineered$px(g, x0 + 1, y0 + 1, x1 - 1, y1 - 1, black);
        powahengineered$px(g, x0, y0 + 2, x1, y1 - 2, black);
        powahengineered$px(g, x0 + 2, y0 + 1, x1 - 2, y0 + 1, light);
        powahengineered$px(g, x0 + 1, y0 + 2, x1 - 3, y0 + 2, light);
        powahengineered$px(g, x0 + 1, y0 + 3, x0 + 2, y1 - 3, light);
        powahengineered$px(g, x0 + 1, y1 - 2, x0 + 1, y1 - 2, light);
        powahengineered$px(g, x0 + 3, y0 + 3, x1 - 3, y1 - 3, base);
        powahengineered$px(g, x1 - 2, y0 + 2, x1 - 2, y0 + 2, base);
        powahengineered$px(g, x0 + 2, y1 - 2, x0 + 2, y1 - 2, base);
        powahengineered$px(g, x1 - 1, y0 + 2, x1 - 1, y0 + 2, shadow);
        powahengineered$px(g, x1 - 2, y0 + 3, x1 - 1, y1 - 3, shadow);
        powahengineered$px(g, x0 + 3, y1 - 2, x1 - 1, y1 - 2, shadow);
        powahengineered$px(g, x0 + 2, y1 - 1, x1 - 2, y1 - 1, shadow);
    }

    /** Tank well like Powah's: dark edge top/left, light edge bottom/right, ribbed inside. */
    @Unique
    private static void powahengineered$tankWell(GuiGraphics g, int innerX, int innerY) {
        int x0 = innerX - 1, y0 = innerY - 1, x1 = innerX + TANK_W, y1 = innerY + TANK_H;
        powahengineered$px(g, x0, y0, x1 - 1, y0, 0xFF323232);
        powahengineered$px(g, x0, y0, x0, y1 - 1, 0xFF323232);
        powahengineered$px(g, x1, y0, x1, y1, 0xFFD8D8D8);
        powahengineered$px(g, x0 + 1, y1, x1, y1, 0xFFD8D8D8);
        powahengineered$px(g, x0, y1, x0, y1, 0xFF7E7E7E);
        for (int yy = innerY; yy < innerY + TANK_H; yy++) {
            powahengineered$px(g, innerX, yy, innerX + TANK_W - 1, yy, (yy - innerY) % 2 == 0 ? 0xFF7F7F7F : 0xFF797979);
        }
    }
}
