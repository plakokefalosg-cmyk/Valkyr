package dev.valkyr.client.gui;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Lunar-style mod menu: logo + category sidebar, a grid of mod cards, and a per-mod settings page. */
public class MenuScreen extends Screen {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("valkyr", "textures/gui/logo.png");
    private static final int BG = 0xF00D131A, PANEL = 0xFF141C25, CARD = 0xFF1A2530, HOVER = 0xFF22303D;
    private static final int ACCENT = 0xFF3FD0D0, TEXT = 0xFFFFFFFF, MUTED = 0xFF8A99A8, ON = 0xFF2ECC71, OFF = 0xFF3A4654;
    private static final String[] CATS = {"All", "HUD", "PvP", "Utility"};
    private static final int[] PALETTE = {0xFFFFFFFF, 0xFF3FD0D0, 0xFF55FF55, 0xFFFFFF55,
            0xFFFFAA00, 0xFFFF5555, 0xFFFF55FF, 0xFF5599FF};

    private record Hit(int x1, int y1, int x2, int y2, Runnable run) {}
    private final List<Hit> hits = new ArrayList<>();
    private String cat = "All";
    private Module open;
    private int scrollRow;
    private int px, py, pw, ph;

    public MenuScreen() { super(Component.literal("Valkyr Client")); }

    @Override protected void init() {
        pw = Math.min(width - 16, 400);
        ph = Math.min(height - 16, 240);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
    }

    private void button(Draw d, int x, int y, int w, int h, String label, boolean selected, int mx, int my, Runnable r) {
        boolean hov = mx >= x && mx < x + w && my >= y && my < y + h;
        d.rect(x, y, x + w, y + h, selected ? ACCENT : (hov ? HOVER : CARD));
        d.text(label, x + (w - d.width(label)) / 2, y + (h - d.lineHeight()) / 2 + 1, selected ? 0xFF001418 : TEXT);
        hits.add(new Hit(x, y, x + w, y + h, r));
    }

    private void pill(Draw d, int x, int y, boolean on, Runnable r) {
        d.rect(x, y, x + 28, y + 11, on ? ON : OFF);
        String s = on ? "ON" : "OFF";
        d.text(s, x + (28 - d.width(s)) / 2, y + 2, TEXT);
        hits.add(new Hit(x, y, x + 28, y + 11, r));
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        hits.clear();
        Draw d = new Draw(g, minecraft);

        d.rect(px - 1, py - 1, px + pw + 1, py + ph + 1, ACCENT);
        d.rect(px, py, px + pw, py + ph, BG);

        // sidebar
        int sw = 72;
        d.rect(px, py, px + sw, py + ph, PANEL);
        d.texture(LOGO, px + 10, py + 4, 52, 42, 372, 300);
        int y = py + 54;
        for (String c : CATS) {
            button(d, px + 6, y, sw - 12, 16, c, c.equals(cat) && open == null, mx, my,
                    () -> { cat = c; open = null; scrollRow = 0; });
            y += 19;
        }
        button(d, px + 6, py + ph - 40, sw - 12, 16, "Edit HUD", false, mx, my,
                () -> minecraft.gui.setScreen(new HudEditorScreen(this)));
        button(d, px + 6, py + ph - 20, sw - 12, 16, "Close", false, mx, my, this::onClose);

        int cx = px + sw + 8, cw = pw - sw - 14, top = py + 8;
        if (open == null) drawList(d, cx, top, cw, mx, my);
        else drawSettings(d, cx, top, cw, mx, my);
    }

    private List<Module> visible() {
        List<Module> out = new ArrayList<>();
        for (Module m : ValkyrClient.modules.all) if (cat.equals("All") || m.category.equals(cat)) out.add(m);
        return out;
    }

    private void drawList(Draw d, int cx, int top, int cw, int mx, int my) {
        d.text(cat.equals("All") ? "All Mods" : cat + " Mods", cx, top, TEXT);
        List<Module> mods = visible();
        int cols = 3, gap = 4, cardW = (cw - gap * (cols - 1)) / cols, cardH = 36;
        int listTop = top + 16;
        int rowsVisible = Math.max(1, (py + ph - 16 - listTop) / (cardH + gap));
        int totalRows = (mods.size() + cols - 1) / cols;
        scrollRow = Math.max(0, Math.min(scrollRow, Math.max(0, totalRows - rowsVisible)));

        for (int i = 0; i < mods.size(); i++) {
            int row = i / cols - scrollRow;
            if (row < 0 || row >= rowsVisible) continue;
            Module m = mods.get(i);
            int x = cx + (i % cols) * (cardW + gap), y = listTop + row * (cardH + gap);
            boolean hov = mx >= x && mx < x + cardW && my >= y && my < y + cardH;
            d.rect(x, y, x + cardW, y + cardH, hov ? HOVER : CARD);
            if (m.enabled) d.rect(x, y, x + 2, y + cardH, ACCENT);
            d.text(m.name, x + 6, y + 5, TEXT);
            d.text(m.category, x + 6, y + 16, MUTED);
            hits.add(new Hit(x, y, x + cardW, y + cardH, () -> open = m));
            pill(d, x + 6, y + cardH - 14, m.enabled, () -> m.toggle(minecraft));
        }
        if (totalRows > rowsVisible) d.text("Scroll for more", cx, py + ph - 12, MUTED);
    }

    private void drawSettings(Draw d, int cx, int top, int cw, int mx, int my) {
        Module m = open;
        d.text(m.name, cx, top, TEXT);
        button(d, cx + cw - 46, top - 3, 46, 14, "Back", false, mx, my, () -> open = null);
        d.text(m.description, cx, top + 14, MUTED);

        int right = cx + cw - 28, y = top + 34;
        d.text("Enabled", cx, y + 2, TEXT);
        pill(d, right, y, m.enabled, () -> m.toggle(minecraft));

        if (m.isHud()) {
            y += 22;
            d.text("Color", cx, y + 3, TEXT);
            for (int i = 0; i < PALETTE.length; i++) {
                int sx = cx + 70 + i * 18, c = PALETTE[i];
                if (m.color == c) d.rect(sx - 1, y - 1, sx + 15, y + 15, TEXT);
                d.rect(sx, y, sx + 14, y + 14, c);
                hits.add(new Hit(sx, y, sx + 14, y + 14, () -> m.color = c));
            }
            y += 22;
            d.text("Background", cx, y + 2, TEXT);
            pill(d, right, y, m.background, () -> m.background = !m.background);
            y += 22;
            d.text(String.format("Scale: %.1fx", m.scale), cx, y + 3, TEXT);
            button(d, right - 20, y, 14, 14, "-", false, mx, my,
                    () -> m.scale = Math.max(0.5f, Math.round((m.scale - 0.1f) * 10f) / 10f));
            button(d, right + 14, y, 14, 14, "+", false, mx, my,
                    () -> m.scale = Math.min(3.0f, Math.round((m.scale + 0.1f) * 10f) / 10f));
            y += 22;
            button(d, cx, y, 110, 16, "Reset position", false, mx, my, () -> { m.x = m.defX; m.y = m.defY; m.scale = 1f; });
        }
    }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (e.x() >= h.x1() && e.x() < h.x2() && e.y() >= h.y1() && e.y() < h.y2()) {
                h.run().run();
                return true;
            }
        }
        return super.mouseClicked(e, dbl);
    }

    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (open == null) { scrollRow -= (int) Math.signum(sy); return true; }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override public void onClose() {
        ValkyrClient.modules.save();
        minecraft.gui.setScreen(null);
    }
}
