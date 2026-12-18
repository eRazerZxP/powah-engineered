package io.github.erazerzxp.powahengineered.client;

import io.github.erazerzxp.powahengineered.PowahEngineered;
import io.github.erazerzxp.powahengineered.orb.OrbMenu;
import io.github.erazerzxp.powahengineered.orb.SetOrbFilterPayload;
import io.github.erazerzxp.powahengineered.orb.SideMode;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import owmii.powah.client.screen.Textures;
import owmii.powah.lib.client.screen.Texture;
import owmii.powah.lib.client.screen.widget.IconButton;
import owmii.powah.lib.logistics.Transfer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Energizing Orb GUI in the style of Powah's machines.
 * Background: own texture; buttons: Powah's own button textures (gen-mode button, side cross).
 */
public class OrbScreen extends AbstractContainerScreen<OrbMenu> {
    public static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PowahEngineered.MODID, "textures/gui/energizing_orb.png");

    // areas in the texture (relative to the GUI)
    public static final int PROGRESS_X = 91, PROGRESS_Y = 33, PROGRESS_W = 26, PROGRESS_H = 9;

    private static final Texture FILTER_ON = new Texture(TEXTURE, 8, 8, 192, 0);
    private static final Texture FILTER_OFF = new Texture(TEXTURE, 8, 8, 200, 0);
    private static final Texture EXPORT_ON = new Texture(TEXTURE, 8, 8, 208, 0);
    private static final Texture EXPORT_OFF = new Texture(TEXTURE, 8, 8, 216, 0);
    private static final Texture IMPORT_ON = new Texture(TEXTURE, 8, 8, 224, 0);
    private static final Texture IMPORT_OFF = new Texture(TEXTURE, 8, 8, 232, 0);

    private IconButton batchButton = null;
    private IconButton filterButton = null;
    private IconButton exportButton = null;
    private IconButton importButton = null;
    /** Swallow the mouse release after setting a filter, otherwise vanilla would still drop an item. */
    private boolean skipRelease = false;
    private final IconButton[] sideButtons = new IconButton[6];
    private IconButton allSidesButton = null;

    public OrbScreen(OrbMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();

        // outside on the left, like the reactor's gen-mode button
        batchButton = addRenderableWidget(new IconButton(leftPos - 11, topPos + 10,
                Textures.REACTOR_GEN_MODE.get(menu.batch()), b -> click(OrbMenu.BTN_BATCH), this)
                .setTooltipSupplier(() -> List.of(
                        Component.translatable("gui.powahengineered.batch.name").withStyle(ChatFormatting.GRAY)
                                .append(": ")
                                .append(Component.translatable(menu.batch() ? "info.lollipop.on" : "info.lollipop.off")
                                        .withStyle(menu.batch() ? ChatFormatting.GREEN : ChatFormatting.RED)),
                        Component.translatable("gui.powahengineered.batch.desc").withStyle(ChatFormatting.DARK_GRAY))));

        // below it, same style: filter mode on/off (blue funnel = on)
        filterButton = addRenderableWidget(new IconButton(leftPos - 11, topPos + 30,
                menu.filterMode() ? FILTER_ON : FILTER_OFF, b -> click(OrbMenu.BTN_FILTER_MODE), this)
                .setTooltipSupplier(() -> List.of(
                        Component.translatable("gui.powahengineered.filter_mode.name").withStyle(ChatFormatting.GRAY)
                                .append(": ")
                                .append(Component.translatable(menu.filterMode() ? "info.lollipop.on" : "info.lollipop.off")
                                        .withStyle(menu.filterMode() ? ChatFormatting.GREEN : ChatFormatting.RED)),
                        Component.translatable("gui.powahengineered.filter_mode.desc").withStyle(ChatFormatting.DARK_GRAY))));

        // below that: auto export on/off (orange down arrow = on)
        exportButton = addRenderableWidget(new IconButton(leftPos - 11, topPos + 50,
                menu.autoExport() ? EXPORT_ON : EXPORT_OFF, b -> click(OrbMenu.BTN_EXPORT), this)
                .setTooltipSupplier(() -> List.of(
                        Component.translatable("gui.powahengineered.export.name").withStyle(ChatFormatting.GRAY)
                                .append(": ")
                                .append(Component.translatable(menu.autoExport() ? "info.lollipop.on" : "info.lollipop.off")
                                        .withStyle(menu.autoExport() ? ChatFormatting.GREEN : ChatFormatting.RED)),
                        Component.translatable("gui.powahengineered.export.desc").withStyle(ChatFormatting.DARK_GRAY))));

        // below that: auto import on/off (blue up arrow = on)
        importButton = addRenderableWidget(new IconButton(leftPos - 11, topPos + 70,
                menu.autoImport() ? IMPORT_ON : IMPORT_OFF, b -> click(OrbMenu.BTN_IMPORT), this)
                .setTooltipSupplier(() -> List.of(
                        Component.translatable("gui.powahengineered.import.name").withStyle(ChatFormatting.GRAY)
                                .append(": ")
                                .append(Component.translatable(menu.autoImport() ? "info.lollipop.on" : "info.lollipop.off")
                                        .withStyle(menu.autoImport() ? ChatFormatting.GREEN : ChatFormatting.RED)),
                        Component.translatable("gui.powahengineered.import.desc").withStyle(ChatFormatting.DARK_GRAY))));

        // outside on the right: side cross like Powah's energy cells
        int[][] offsets = {{0, 6}, {0, -6}, {0, 0}, {6, 6}, {-6, 0}, {6, 0}}; // index = Direction#get3DDataValue
        for (int i = 0; i < 6; i++) {
            Direction dir = Direction.from3DDataValue(i);
            sideButtons[i] = addRenderableWidget(new IconButton(leftPos + imageWidth + 8 + offsets[i][0],
                    topPos + 14 + offsets[i][1], Texture.CONFIG.get(toTransfer(menu.side(dir))),
                    b -> click(OrbMenu.BTN_SIDE + dir.get3DDataValue()), this)
                    .setTooltipSupplier(() -> List.of(
                            Component.translatable("info.lollipop.facing").append(": ").withStyle(ChatFormatting.GRAY)
                                    .append(Component.translatable("info.lollipop.side." + dir.getSerializedName())
                                            .withStyle(ChatFormatting.DARK_GRAY)),
                            menu.side(dir).displayName())));
        }
        allSidesButton = addRenderableWidget(new IconButton(leftPos + imageWidth + 14, topPos + 8, Texture.CONFIG_BTN,
                b -> click(OrbMenu.BTN_SIDE_ALL), this)
                .setTooltipSupplier(() -> List.of(
                        Component.translatable("info.lollipop.facing").append(": ").withStyle(ChatFormatting.GRAY)
                                .append(Component.translatable("info.lollipop.all").withStyle(ChatFormatting.DARK_GRAY)),
                        menu.side(Direction.UP).displayName())));
    }

    private void click(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    private static Transfer toTransfer(SideMode mode) {
        return switch (mode) {
            case BOTH -> Transfer.ALL;
            case OUTPUT -> Transfer.EXTRACT;
            case INPUT -> Transfer.RECEIVE;
            case NONE -> Transfer.NONE;
        };
    }

    /** Update button icons every frame (not just every tick) so nothing pops. */
    private void updateButtonTextures() {
        if (batchButton != null) batchButton.setTexture(Textures.REACTOR_GEN_MODE.get(menu.batch()));
        if (filterButton != null) filterButton.setTexture(menu.filterMode() ? FILTER_ON : FILTER_OFF);
        if (exportButton != null) exportButton.setTexture(menu.autoExport() ? EXPORT_ON : EXPORT_OFF);
        if (importButton != null) importButton.setTexture(menu.autoImport() ? IMPORT_ON : IMPORT_OFF);
        for (int i = 0; i < 6; i++) {
            if (sideButtons[i] != null) {
                sideButtons[i].setTexture(Texture.CONFIG.get(toTransfer(menu.side(Direction.from3DDataValue(i)))));
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        updateButtonTextures();
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        renderFilterTooltip(g, mouseX, mouseY);
    }

    // ------------------------------------------------------------------ Filters (JEI ghost items)

    /** Index 0-5 of the hovered empty input slot that has a filter, or -1. */
    private int hoveredFilterSlot() {
        if (hoveredSlot == null || hoveredSlot.hasItem()) return -1;
        int index = menu.slots.indexOf(hoveredSlot);
        return index >= 0 && index < 6 && menu.hasFilter(index + 1) ? index : -1;
    }

    private void renderFilterTooltip(GuiGraphics g, int mouseX, int mouseY) {
        int index = hoveredFilterSlot();
        if (index < 0 || !menu.getCarried().isEmpty()) return;
        Item item = menu.filter(index + 1);
        g.renderComponentTooltip(font, List.of(
                Component.translatable("gui.powahengineered.filter", item.getDescription().copy().withStyle(ChatFormatting.AQUA))
                        .withStyle(ChatFormatting.GRAY),
                Component.translatable("gui.powahengineered.filter.remove").withStyle(ChatFormatting.DARK_GRAY)
        ), mouseX, mouseY);
    }

    /**
     * Filter mode only:
     * <ul>
     *   <li>right-click an input slot while holding an item: sets that item as the slot's filter (the item stays on the cursor)</li>
     *   <li>click an empty filtered slot with an empty cursor: removes the filter</li>
     * </ul>
     */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (menu.filterMode() && button == 1 && !menu.getCarried().isEmpty() && hoveredSlot != null) {
            int input = menu.slots.indexOf(hoveredSlot);
            if (input >= 0 && input < 6) {
                PacketDistributor.sendToServer(new SetOrbFilterPayload(input + 1, menu.getCarried().copyWithCount(1)));
                skipRelease = true;
                return true;
            }
        }
        int index = hoveredFilterSlot();
        if (index >= 0 && menu.getCarried().isEmpty() && (button == 0 || button == 1)) {
            PacketDistributor.sendToServer(new SetOrbFilterPayload(index + 1, ItemStack.EMPTY));
            skipRelease = true;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (skipRelease) {
            skipRelease = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (skipRelease) return true; // no item spreading while the filter click is held
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    /** For JEI: screen areas of the input slots, mapped to inventory slot 1-6. Empty while filter mode is off. */
    public Map<Integer, Rect2i> filterTargets() {
        Map<Integer, Rect2i> targets = new LinkedHashMap<>();
        if (!menu.filterMode()) return targets;
        for (int i = 0; i < 6; i++) {
            Slot slot = menu.slots.get(i);
            targets.put(i + 1, new Rect2i(leftPos + slot.x, topPos + slot.y, 16, 16));
        }
        return targets;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        // progress of the current cycle
        int w = Math.round(PROGRESS_W * menu.progress());
        if (w > 0) {
            g.blit(TEXTURE, leftPos + PROGRESS_X, topPos + PROGRESS_Y, 176, 70, w, PROGRESS_H);
        }

        // backgrounds of the outer buttons (Powah textures)
        Textures.REACTOR_GEN_MODE_BG.draw(g, batchButton.getX() - 4, batchButton.getY() - 4);
        Textures.REACTOR_GEN_MODE_BG.draw(g, filterButton.getX() - 4, filterButton.getY() - 4);
        Textures.REACTOR_GEN_MODE_BG.draw(g, exportButton.getX() - 4, exportButton.getY() - 4);
        Textures.REACTOR_GEN_MODE_BG.draw(g, importButton.getX() - 4, importButton.getY() - 4);
        Texture.CONFIG_BTN_BG.draw(g, leftPos + imageWidth, topPos + 4);

        // filter mode: ghost result in the empty output if the filters form a valid recipe
        Slot output = menu.slots.get(6);
        Item result = menu.filterMode() ? menu.filterResult() : Items.AIR;
        if (!output.hasItem() && result != Items.AIR) {
            int sx = leftPos + output.x, sy = topPos + output.y;
            g.renderFakeItem(new ItemStack(result), sx, sy);
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.fill(sx, sy, sx + 16, sy + 16, 0xA07E7E7E);
            g.pose().popPose();
        }

        // filter mode: ghost items (greyed out, blue corner) in empty filtered input slots
        if (menu.filterMode()) {
            for (int i = 0; i < 6; i++) {
                Slot slot = menu.slots.get(i);
                Item ghost = menu.filter(i + 1);
                if (slot.hasItem() || ghost == Items.AIR) continue;
                int sx = leftPos + slot.x, sy = topPos + slot.y;
                g.renderFakeItem(new ItemStack(ghost), sx, sy);
                g.pose().pushPose();
                g.pose().translate(0, 0, 300);
                g.fill(sx, sy, sx + 16, sy + 16, 0xA07E7E7E);
                g.fill(sx, sy, sx + 4, sy + 1, 0xFF3F76E4);
                g.fill(sx, sy, sx + 1, sy + 4, 0xFF3F76E4);
                g.pose().popPose();
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // Powah GUIs show no titles - intentionally empty
    }

    /** For JEI: areas outside the window that the item list must not cover. */
    public List<Rect2i> getExtraAreas() {
        List<Rect2i> areas = new ArrayList<>();
        Texture bg = Textures.REACTOR_GEN_MODE_BG;
        areas.add(new Rect2i(leftPos - 15, topPos + 6, bg.getWidth(), bg.getHeight()));
        areas.add(new Rect2i(leftPos - 15, topPos + 26, bg.getWidth(), bg.getHeight()));
        areas.add(new Rect2i(leftPos - 15, topPos + 46, bg.getWidth(), bg.getHeight()));
        areas.add(new Rect2i(leftPos - 15, topPos + 66, bg.getWidth(), bg.getHeight()));
        areas.add(new Rect2i(leftPos + imageWidth, topPos + 4, Texture.CONFIG_BTN_BG.getWidth(), Texture.CONFIG_BTN_BG.getHeight()));
        return areas;
    }
}
