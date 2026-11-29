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

/** Custom-drawn, Lunar-style menu: header, category sidebar, mod card grid, per-mod settings page. */
public class MenuScreen extends Screen {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("valkyr", "textures/gui/logo.png");

    private static final int BG = 0xF20B1117, PANEL = 0xFF111A22, CARD = 0xFF16212B, HOVER = 0xFF1D2B37;
    private static final int ACCENT = 0xFF3FD0D0, ACCENT_DIM = 0xFF17363B, TEXT = 0xFFFFFFFF, MUTED = 0xFF7F90A0;
    private static final int OFF = 0xFF34414E;
    private static final String[] CATS = {"All", "HUD", "PvP", "Utility", "Performance"};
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
        pw = Math.min(width - 16, 448);
        ph = Math.min(height - 16, 252);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
    }

    // ---------- widgets ----------
    private boolean over(int mx, int my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    private void button(Draw d, int x, int y, int w, int h, String label, boolean primary, int mx, int my, Runnable r) {
        boolean hov = over(mx, my, x, y, w, h);
        int bg = primary ? (hov ? 0xFF5CE0E0 : ACCENT) : (hov ? HOVER : CARD);
        d.rrect(x, y, x + w, y + h, 3, bg);
        d.centerText(label, x + w / 2, y + (h - d.lineHeight()) / 2 + 1, primary ? 0xFF001418 : TEXT);
        hits.add(new Hit(x, y, x + w, y + h, r));
    }

    /** iOS-style switch. t is 0..1 for the knob/colour animation. */
    private void toggle(Draw d, int x, int y, float t, Runnable r) {
        d.rrect(x, y, x + 26, y + 12, 6, Draw.lerpColor(OFF, ACCENT, t));
        int kx = x + 2 + Math.round(t * 14);
        d.rrect(kx, y + 2, kx + 8, y + 10, 4, 0xFFFFFFFF);
        hits.add(new Hit(x - 2, y - 2, x + 28, y + 14, r));
    }

    private float animate(Module m) {
        m.anim += ((m.enabled ? 1f : 0f) - m.anim) * 0.35f;
        if (Math.abs((m.enabled ? 1f : 0f) - m.anim) < 0.02f) m.anim = m.enabled ? 1f : 0f;
        return m.anim;
    }

    // ---------- main render ----------
    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        hits.clear();
        Draw d = new Draw(g, minecraft);

        d.rect(0, 0, width, height, 0x90000000);
        d.rrect(px - 1, py - 1, px + pw + 1, py + ph + 1, 5, ACCENT_DIM);
        d.rrect(px, py, px + pw, py + ph, 4, BG);

        // header
        d.rrect(px, py, px + pw, py + 32, 4, PANEL);
        d.rect(px, py + 28, px + pw, py + 32, PANEL);
        d.rect(px, py + 32, px + pw, py + 33, ACCENT_DIM);
        d.texture(LOGO, px + 8, py + 3, 34, 27, 372, 300);
        d.textScaled("VALKYR", px + 48, py + 5, ACCENT, 1.5f);
        d.text("CLIENT", px + 48, py + 19, MUTED);
        button(d, px + pw - 98, py + 9, 54, 15, "Edit HUD", false, mx, my,
                () -> minecraft.gui.setScreen(new HudEditorScreen(this)));
        button(d, px + pw - 40, py + 9, 34, 15, "Close", true, mx, my, this::onClose);

        // sidebar
        int sy = py + 40;
        for (String c : CATS) {
            boolean sel = c.equals(cat) && open == null;
            boolean hov = over(mx, my, px + 6, sy, 76, 18);
            d.rrect(px + 6, sy, px + 82, sy + 18, 3, sel ? ACCENT_DIM : (hov ? HOVER : BG));
            if (sel) d.rect(px + 6, sy + 3, px + 8, sy + 15, ACCENT);
            d.text(c, px + 13, sy + 5, sel ? ACCENT : TEXT);
            String n = String.valueOf(count(c));
            d.text(n, px + 78 - d.width(n), sy + 5, MUTED);
            final String cc = c;
            hits.add(new Hit(px + 6, sy, px + 82, sy + 18, () -> { cat = cc; open = null; scrollRow = 0; }));
            sy += 21;
        }
        d.text("Right Shift: menu", px + 8, py + ph - 12, MUTED);

        int cx = px + 92, cw = pw - 98, top = py + 40;
        if (open == null) drawList(d, cx, top, cw, mx, my);
        else drawSettings(d, cx, top, cw, mx, my);
    }

    private int count(String c) {
        int n = 0;
        for (Module m : ValkyrClient.modules.all) if (c.equals("All") || m.category.equals(c)) n++;
        return n;
    }

    private List<Module> visible() {
        List<Module> out = new ArrayList<>();
        for (Module m : ValkyrClient.modules.all) if (cat.equals("All") || m.category.equals(cat)) out.add(m);
        return out;
    }

    // ---------- mod grid ----------
    private void drawList(Draw d, int cx, int top, int cw, int mx, int my) {
        List<Module> mods = visible();
        d.text((cat.equals("All") ? "All Mods" : cat) + "  (" + mods.size() + ")", cx, top, TEXT);

        int cols = cw >= 320 ? 3 : 2, gap = 5, cardW = (cw - gap * (cols - 1)) / cols, cardH = 42;
        int listTop = top + 14;
        int rowsVisible = Math.max(1, (py + ph - 14 - listTop) / (cardH + gap));
        int totalRows = (mods.size() + cols - 1) / cols;
        scrollRow = Math.max(0, Math.min(scrollRow, Math.max(0, totalRows - rowsVisible)));

        for (int i = 0; i < mods.size(); i++) {
            int row = i / cols - scrollRow;
            if (row < 0 || row >= rowsVisible) continue;
            Module m = mods.get(i);
            int x = cx + (i % cols) * (cardW + gap), y = listTop + row * (cardH + gap);
            boolean hov = over(mx, my, x, y, cardW, cardH);
            d.rrect(x, y, x + cardW, y + cardH, 4, hov ? HOVER : CARD);

            // icon tile with the mod's initial
            d.rrect(x + 6, y + 6, x + 28, y + 28, 4, m.enabled ? ACCENT_DIM : 0xFF1B2733);
            d.centerText(m.name.substring(0, 1), x + 17, y + 13, m.enabled ? ACCENT : MUTED);
            d.text(m.name, x + 33, y + 8, TEXT);
            d.text(m.category, x + 33, y + 19, MUTED);

            hits.add(new Hit(x, y, x + cardW, y + cardH, () -> open = m));
            d.text("Configure", x + 7, y + 31, hov ? ACCENT : MUTED);
            toggle(d, x + cardW - 33, y + 28, animate(m), () -> m.toggle(minecraft));
        }
        if (totalRows > rowsVisible) {
            String hint = "Scroll for more  " + (scrollRow + 1) + "/" + (totalRows - rowsVisible + 1);
            d.text(hint, cx, py + ph - 12, MUTED);
        }
    }

    // ---------- settings page ----------
    private void drawSettings(Draw d, int cx, int top, int cw, int mx, int my) {
        Module m = open;
        button(d, cx, top - 2, 44, 15, "< Back", false, mx, my, () -> open = null);
        d.textScaled(m.name, cx + 52, top, TEXT, 1.4f);
        d.text(m.description, cx, top + 18, MUTED);

        int right = cx + cw - 28, y = top + 34;
        d.text("Enabled", cx, y + 2, TEXT);
        toggle(d, right, y, animate(m), () -> m.toggle(minecraft));

        if (m.isHud()) {
            y += 20;
            d.text("Color", cx, y + 3, TEXT);
            for (int i = 0; i < PALETTE.length; i++) {
                int sx = cx + 70 + i * 18, c = PALETTE[i];
                if (m.color == c) d.rrect(sx - 2, y - 2, sx + 16, y + 16, 4, TEXT);
                d.rrect(sx, y, sx + 14, y + 14, 3, c);
                hits.add(new Hit(sx, y, sx + 14, y + 14, () -> m.color = c));
            }
            y += 20;
            d.text("Background", cx, y + 2, TEXT);
            toggle(d, right, y, m.background ? 1f : 0f, () -> m.background = !m.background);
            y += 20;
            d.text(String.format("Scale  %.1fx", m.scale), cx, y + 3, TEXT);
            button(d, right - 22, y, 16, 15, "-", false, mx, my,
                    () -> m.scale = Math.max(0.5f, Math.round((m.scale - 0.1f) * 10f) / 10f));
            button(d, right + 12, y, 16, 15, "+", false, mx, my,
                    () -> m.scale = Math.min(3.0f, Math.round((m.scale + 0.1f) * 10f) / 10f));
        }
        for (Module.Opt o : m.opts) {
            y += 20;
            d.text(o.label, cx, y + 2, TEXT);
            toggle(d, right, y, o.value ? 1f : 0f, () -> o.value = !o.value);
        }
        if (m.isHud()) {
            y += 22;
            button(d, cx, y, 100, 15, "Reset position", false, mx, my, () -> { m.x = m.defX; m.y = m.defY; m.scale = 1f; });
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
