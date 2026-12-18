package io.github.erazerzxp.powahengineered.compat.mekanism;

import mekanism.api.chemical.Chemical;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;

/** Client: renders Spent Nuclear Waste with Mekanism's own chemical texture and colour. */
public final class MekanismClient {
    private MekanismClient() {}

    /** Fills the area from the bottom with {@code height} pixels. */
    public static void drawWaste(GuiGraphics g, int x, int bottomY, int width, int height) {
        if (height <= 0) return;
        Chemical chemical = MekanismWaste.wasteChemical().map(h -> h.value()).orElse(null);
        if (chemical == null) {
            g.fill(x, bottomY - height, x + width, bottomY, 0xFF262015);
            return;
        }
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(chemical.getIcon());
        int tint = chemical.getTint();
        float r = ((tint >> 16) & 0xFF) / 255f, gr = ((tint >> 8) & 0xFF) / 255f, b = (tint & 0xFF) / 255f;
        int drawn = 0;
        while (drawn < height) {
            int seg = Math.min(16, height - drawn);
            g.blit(x, bottomY - drawn - seg, 0, width, seg, sprite, r, gr, b, 1f);
            drawn += seg;
        }
    }
}
