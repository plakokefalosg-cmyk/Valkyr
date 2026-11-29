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

    /** Rounded rectangle (stepped corners). */
    public void rrect(int x1, int y1, int x2, int y2, int r, int argb) {
        r = Math.max(0, Math.min(r, Math.min((x2 - x1) / 2, (y2 - y1) / 2)));
        if (r == 0) { rect(x1, y1, x2, y2, argb); return; }
        rect(x1, y1 + r, x2, y2 - r, argb);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            rect(x1 + inset, y1 + i, x2 - inset, y1 + i + 1, argb);
            rect(x1 + inset, y2 - 1 - i, x2 - inset, y2 - i, argb);
        }
    }

    public void textScaled(String s, int x, int y, int color, float scale) {
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(scale, scale);
        text(s, 0, 0, color);
        pose.popMatrix();
    }

    public void centerText(String s, int cx, int y, int color) { text(s, cx - width(s) / 2, y, color); }

    public static int lerpColor(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int ar = a >> 16 & 255, ag = a >> 8 & 255, ab = a & 255;
        int br = b >> 16 & 255, bg = b >> 8 & 255, bb = b & 255;
        return 0xFF000000 | ((int) (ar + (br - ar) * t) << 16) | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    /** Smooth rainbow colour. offset shifts the hue (0..1) so neighbouring things can form a wave. */
    public static int rainbow(float offset) {
        float h = (float) (((System.currentTimeMillis() * 0.0003 * Theme.rgbSpeed) + offset) % 1.0);
        if (h < 0) h += 1f;
        float r = 0, g = 0, b = 0;
        float x = h * 6f; int i = (int) x; float f = x - i;
        float q = 1f - f;
        switch (i % 6) {
            case 0 -> { r = 1; g = f; }
            case 1 -> { r = q; g = 1; }
            case 2 -> { g = 1; b = f; }
            case 3 -> { g = q; b = 1; }
            case 4 -> { r = f; b = 1; }
            default -> { r = 1; b = q; }
        }
        return 0xFF000000 | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    /** Text with extra letter spacing (the wide, tracked-out look). */
    public void spaced(String s, int x, int y, int color, int spacing) {
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            String c = String.valueOf(s.charAt(i));
            text(c, cx, y, color);
            cx += width(c) + spacing;
        }
    }
    public int spacedWidth(String s, int spacing) {
        int w = 0;
        for (int i = 0; i < s.length(); i++) w += width(String.valueOf(s.charAt(i))) + spacing;
        return Math.max(0, w - spacing);
    }
    public void spacedCenter(String s, int cx, int y, int color, int spacing) {
        spaced(s, cx - spacedWidth(s, spacing) / 2, y, color, spacing);
    }

    /** Liquid-glass panel: translucent body, soft top sheen, bright rim and a faint bottom shade. */
    public void glass(int x1, int y1, int x2, int y2, int r, int argb) {
        int a = (argb >>> 24) & 0xFF;
        if (a == 0) a = 0xFF;
        int body = (Math.min(255, a * 6 / 10) << 24) | (argb & 0xFFFFFF);
        rrect(x1, y1, x2, y2, r, body);
        int h = (y2 - y1) / 2;
        if (h > 3 && x2 - x1 > 4) rrect(x1 + 1, y1 + 1, x2 - 1, y1 + h, Math.max(0, r - 1), 0x2AFFFFFF);
        outline(x1, y1, x2, y2, 0x38FFFFFF);
        if (x2 - x1 > 6) rect(x1 + 2, y2 - 1, x2 - 2, y2, 0x33000000);
    }
}
