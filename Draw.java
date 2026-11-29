package dev.valkyr.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * ALL version-sensitive rendering calls live here. If a Minecraft update renames
 * something (GuiGraphicsExtractor, drawString, fill, renderItem...), this is the only file to fix.
 */
public class Draw {
    public final GuiGraphicsExtractor g;
    public final Minecraft mc;

    public Draw(GuiGraphicsExtractor g, Minecraft mc) { this.g = g; this.mc = mc; }

    public void text(String s, int x, int y, int color) { g.text(mc.font, s, x, y, color, true); }
    public int width(String s) { return mc.font.width(s); }
    public int lineHeight() { return mc.font.lineHeight; }
    public void rect(int x1, int y1, int x2, int y2, int argb) { g.fill(x1, y1, x2, y2, argb); }
    public void outline(int x1, int y1, int x2, int y2, int argb) {
        rect(x1, y1, x2, y1 + 1, argb); rect(x1, y2 - 1, x2, y2, argb);
        rect(x1, y1, x1 + 1, y2, argb); rect(x2 - 1, y1, x2, y2, argb);
    }
    public void item(ItemStack s, int x, int y) {
        g.item(s, x, y);
        g.itemDecorations(mc.font, s, x, y);
    }

    /** Draws a whole texture (texW x texH) at the given size. */
    public void texture(Identifier tex, int x, int y, int w, int h, int texW, int texH) {
        g.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, 0f, 0f, w, h, texW, texH);
    }
}
