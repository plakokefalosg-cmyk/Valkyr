package dev.valkyr.client.gui;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import dev.valkyr.client.util.Theme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Lunar-style layout: header tabs, profile list, filter chips + search, big mod cards with OPTIONS / ENABLED buttons. */
public class MenuScreen extends Screen {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("valkyr", "textures/gui/logo.png");

    private static final int BG = 0xF2222120, DARK = 0xFF1B1A19, HEADER = 0xFF2A2927, BORDER = 0xFF3C3B39;
    private static final int CARD = 0xFF333230, CARD_HOVER = 0xFF3C3B39, BTN = 0xFF4A4947, BTN_HOVER = 0xFF5A5957;
    private static final int GREEN = 0xFF2FB04A, RED = 0xFF9E3B38, CHIP = 0xFF2F4468, CHIP_HOVER = 0xFF3C5683;
    private static final int TEXT = 0xFFFFFFFF, MUTED = 0xFF9A9997, ICON = 0xFFD6D6D4;

    private static final String[] TABS = {"MODS", "SETTINGS"};
    private static final String[] CHIPS = {"All", "HUD", "PvP", "Utility", "Performance", "Streamer"};
    private static final int[] PALETTE = {0xFFFFFFFF, 0xFF3FD0D0, 0xFF55FF55, 0xFFFFFF55,
            0xFFFFAA00, 0xFFFF5555, 0xFFFF55FF, 0xFF5599FF};
    private static final int[] ACCENTS = {0xFF3FD0D0, 0xFFA06BFF, 0xFFFF5FA8, 0xFFFF5555,
            0xFFFFAA00, 0xFFFFE066, 0xFF55FF88, 0xFF5599FF};

    private record Hit(int x1, int y1, int x2, int y2, Runnable run) {}
    private record Sw(String label, boolean value, Runnable flip) {}

    private final List<Hit> hits = new ArrayList<>();
    private String tab = "MODS";
    private String cat = "All";
    private String search = "";
    private boolean searchFocused;
    private Module open;
    private int scrollRow;
    private int px, py, pw, ph, basePy;
    private int accent, accentDim;
    private long openedAt;

    public MenuScreen() { super(Component.literal("Valkyr Client")); }

    @Override protected void init() {
        pw = Math.min(width - 16, 470);
        ph = Math.min(height - 16, 256);
        px = (width - pw) / 2;
        basePy = (height - ph) / 2;
        py = basePy;
        openedAt = System.currentTimeMillis();
    }

    // ================= small helpers =================
    private boolean over(int mx, int my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    /** Raised, Lunar-style button: lighter top edge, darker bottom edge, tracked-out label. */
    private void button(Draw d, int x, int y, int w, int h, String label, int color, int hoverColor, int textColor,
                        int spacing, int mx, int my, Runnable r) {
        boolean hov = over(mx, my, x, y, w, h);
        int c = hov ? hoverColor : color;
        d.glass(x, y, x + w, y + h, 2, c);
        d.rect(x + 1, y, x + w - 1, y + 1, Draw.lerpColor(c, 0xFFFFFFFF, 0.18f));
        d.rect(x + 1, y + h - 1, x + w - 1, y + h, Draw.lerpColor(c, 0xFF000000, 0.35f));
        d.spacedCenter(label, x + w / 2, y + (h - d.lineHeight()) / 2 + 1, textColor, spacing);
        if (r != null) hits.add(new Hit(x, y, x + w, y + h, r));
    }

    private void grayButton(Draw d, int x, int y, int w, int h, String label, int mx, int my, Runnable r) {
        button(d, x, y, w, h, label, BTN, BTN_HOVER, TEXT, 1, mx, my, r);
    }

    private void gear(Draw d, int cx, int cy, int c) {
        d.glass(cx - 3, cy - 3, cx + 4, cy + 4, 3, c);
        d.rect(cx - 1, cy - 5, cx + 2, cy + 6, c);
        d.rect(cx - 5, cy - 1, cx + 6, cy + 2, c);
        d.glass(cx - 1, cy - 1, cx + 2, cy + 2, 1, BTN);
    }

    private void toggle(Draw d, int x, int y, float t, Runnable r) {
        d.glass(x, y, x + 26, y + 12, 6, Draw.lerpColor(0xFF34414E, accent, t));
        int kx = x + 2 + Math.round(t * 14);
        d.glass(kx, y + 2, kx + 8, y + 10, 4, 0xFFFFFFFF);
        hits.add(new Hit(x - 2, y - 2, x + 28, y + 14, r));
    }

    private float animate(Module m) {
        float target = m.enabled ? 1f : 0f;
        if (!Theme.animations) { m.anim = target; return target; }
        m.anim += (target - m.anim) * 0.35f;
        if (Math.abs(target - m.anim) < 0.02f) m.anim = target;
        return m.anim;
    }

    // ================= main render =================
    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        hits.clear();
        Draw d = new Draw(g, minecraft);
        accent = Theme.accent();
        accentDim = Theme.dim();

        float t = 1f;
        if (Theme.animations) {
            t = Math.min(1f, (System.currentTimeMillis() - openedAt) / 200f);
            t = 1f - (1f - t) * (1f - t) * (1f - t);
        }
        py = basePy + Math.round((1f - t) * 18f);
        d.rect(0, 0, width, height, ((int) (0x90 * t) << 24));

        d.glass(px - 1, py - 1, px + pw + 1, py + ph + 1, 4, BORDER);
        d.glass(px, py, px + pw, py + ph, 3, BG);

        drawHeader(d, mx, my);
        drawProfiles(d, mx, my);

        int cx = px + 84, cw = pw - 92;
        if (tab.equals("SETTINGS")) drawTheme(d, cx, py + 44, cw, mx, my);
        else if (open != null) drawSettings(d, cx, py + 44, cw, mx, my);
        else drawMods(d, cx, py + 40, cw, mx, my);
    }

    // ================= header =================
    private void drawHeader(Draw d, int mx, int my) {
        d.glass(px, py, px + pw, py + 34, 3, HEADER);
        d.rect(px, py + 30, px + pw, py + 34, HEADER);
        if (Theme.rgb) {
            for (int x = 0; x < pw; x += 4) d.rect(px + x, py + 34, Math.min(px + x + 4, px + pw), py + 35, Draw.rainbow(x / (float) pw));
        } else {
            d.rect(px, py + 34, px + pw, py + 35, accentDim);
        }
        d.texture(LOGO, px + 8, py + 3, 34, 27, 372, 300);
        d.textScaled("VALKYR", px + 46, py + 11, TEXT, 1.2f);
        d.text("CLIENT", px + 46 + d.width("VALKYR") + 6, py + 12, MUTED);

        int tx = px + 160;
        for (String t : TABS) {
            int w = d.spacedWidth(t, 2) + 18;
            boolean sel = t.equals(tab);
            final String tt = t;
            button(d, tx, py + 9, w, 16, t, sel ? BTN_HOVER : 0xFF353432, BTN, sel ? TEXT : MUTED, 2, mx, my,
                    () -> { tab = tt; open = null; scrollRow = 0; searchFocused = false; });
            tx += w + 4;
        }
        grayButton(d, px + pw - 24, py + 8, 18, 18, "X", mx, my, this::onClose);
    }

    // ================= profiles column =================
    private void drawProfiles(Draw d, int mx, int my) {
        d.glass(px + 6, py + 40, px + 78, py + ph - 6, 3, DARK);
        int y = py + 44;
        var mgr = ValkyrClient.modules;
        for (String name : new ArrayList<>(mgr.profiles.keySet())) {
            if (y > py + ph - 56) break;
            boolean sel = name.equals(mgr.profile);
            boolean canDelete = !name.equals("Default");
            int w = canDelete ? 52 : 68;
            final String n = name;
            button(d, px + 8, y, w, 15, trim(d, name, w - 6), sel ? accentDim : 0xFF2E2D2B, BTN, sel ? accent : MUTED, 0, mx, my,
                    () -> mgr.switchProfile(n, minecraft));
            if (canDelete) button(d, px + 62, y, 14, 15, "x", 0xFF3A2D2C, RED, 0xFFFFB0B0, 0, mx, my,
                    () -> mgr.deleteProfile(n, minecraft));
            y += 18;
        }
        button(d, px + 8, py + ph - 44, 68, 15, "NEW PROFILE", BTN, BTN_HOVER, MUTED, 0, mx, my,
                () -> ValkyrClient.modules.saveAsNewProfile());
        button(d, px + 8, py + ph - 25, 68, 17, "EDIT HUD", accentDim, accent, TEXT, 1, mx, my,
                () -> minecraft.gui.setScreen(new HudEditorScreen(this)));
    }

    private String trim(Draw d, String s, int maxW) {
        if (d.width(s) <= maxW) return s;
        while (s.length() > 1 && d.width(s + "..") > maxW) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    // ================= MODS tab =================
    private List<Module> visible() {
        List<Module> out = new ArrayList<>();
        String q = search.toLowerCase(Locale.ROOT);
        for (Module m : ValkyrClient.modules.all) {
            if (!cat.equals("All") && !m.category.equals(cat)) continue;
            if (!q.isEmpty() && !m.name.toLowerCase(Locale.ROOT).contains(q)) continue;
            out.add(m);
        }
        return out;
    }

    private void drawMods(Draw d, int cx, int top, int cw, int mx, int my) {
        // filter chips
        int spacing = 1;
        int total = 0;
        for (String c : CHIPS) total += d.spacedWidth(c.toUpperCase(Locale.ROOT), spacing) + 10 + 3;
        if (total > cw - 64) spacing = 0;
        int x = cx;
        for (String c : CHIPS) {
            String label = c.toUpperCase(Locale.ROOT);
            int w = d.spacedWidth(label, spacing) + 10;
            boolean sel = c.equals(cat);
            final String cc = c;
            button(d, x, top, w, 14, label, sel ? accent : CHIP, sel ? accent : CHIP_HOVER, sel ? 0xFF001418 : TEXT, spacing,
                    mx, my, () -> { cat = cc; scrollRow = 0; });
            x += w + 3;
        }
        // search box
        int sx = x + 2, sw = cx + cw - sx;
        if (sw >= 40) {
            d.glass(sx, top, sx + sw, top + 14, 2, searchFocused ? 0xFF2B2A28 : 0xFF232221);
            d.outline(sx, top, sx + sw, top + 14, searchFocused ? accent : BORDER);
            boolean caret = searchFocused && (System.currentTimeMillis() / 500) % 2 == 0;
            String shown = search.isEmpty() && !searchFocused ? "Search" : search + (caret ? "_" : "");
            d.text(trim(d, shown, sw - 8), sx + 4, top + 3, search.isEmpty() && !searchFocused ? MUTED : TEXT);
            hits.add(new Hit(sx, top, sx + sw, top + 14, () -> searchFocused = true));
        }

        // card grid
        List<Module> mods = visible();
        int gridTop = top + 20, gridBottom = py + ph - 8;
        int cols = 3, gap = 4, barW = 6, cardH = 76;
        int cardW = (cw - barW - gap * (cols - 1)) / cols;
        int rowsVisible = Math.max(1, (gridBottom - gridTop + gap) / (cardH + gap));
        int totalRows = (mods.size() + cols - 1) / cols;
        scrollRow = Math.max(0, Math.min(scrollRow, Math.max(0, totalRows - rowsVisible)));

        if (mods.isEmpty()) d.text("No mods match your search.", cx + 6, gridTop + 6, MUTED);

        for (int i = 0; i < mods.size(); i++) {
            int row = i / cols - scrollRow;
            if (row < 0 || row >= rowsVisible) continue;
            Module m = mods.get(i);
            int x0 = cx + (i % cols) * (cardW + gap), y0 = gridTop + row * (cardH + gap);
            drawCard(d, m, x0, y0, cardW, cardH, mx, my);
        }

        // scrollbar
        int trackX = cx + cw - barW + 2, trackH = gridBottom - gridTop;
        d.glass(trackX, gridTop, trackX + 3, gridBottom, 1, 0xFF2A2927);
        if (totalRows > rowsVisible) {
            int thumbH = Math.max(14, trackH * rowsVisible / totalRows);
            int thumbY = gridTop + (trackH - thumbH) * scrollRow / (totalRows - rowsVisible);
            d.glass(trackX, thumbY, trackX + 3, thumbY + thumbH, 1, BTN_HOVER);
        }
    }

    private void drawCard(Draw d, Module m, int x, int y, int w, int h, int mx, int my) {
        boolean hov = over(mx, my, x, y, w, h);
        float ht = hov ? 1f : 0f;
        if (Theme.animations) { m.hover += (ht - m.hover) * 0.3f; ht = m.hover; } else m.hover = ht;
        d.glass(x, y, x + w, y + h, 3, BORDER);
        d.glass(x + 1, y + 1, x + w - 1, y + h - 1, 3, Draw.lerpColor(CARD, CARD_HOVER, ht));

        // big icon (the mod's initial) and name
        d.textScaled(m.name.substring(0, 1), x + w / 2 - 6, y + 8, ICON, 2.4f);
        String name = trim(d, m.name, w - 8);
        d.text(name, x + (w - d.width(name)) / 2, y + 32, MUTED);

        // OPTIONS + gear
        int by = y + 44;
        Runnable openIt = () -> open = m;
        button(d, x + 3, by, w - 22, 13, "OPTIONS", BTN, BTN_HOVER, TEXT, 2, mx, my, openIt);
        button(d, x + w - 18, by, 15, 13, "", BTN, BTN_HOVER, TEXT, 0, mx, my, openIt);
        gear(d, x + w - 10, by + 6, TEXT);

        // ENABLED / DISABLED
        float a = animate(m);
        int c = Draw.lerpColor(RED, GREEN, a);
        button(d, x + 3, y + 59, w - 6, 13, m.enabled ? "ENABLED" : "DISABLED", c,
                Draw.lerpColor(c, 0xFFFFFFFF, 0.15f), TEXT, 2, mx, my, () -> m.toggle(minecraft));
    }

    // ================= shared settings widgets =================
    private int switchGrid(Draw d, int cx, int cw, int y, List<Sw> list) {
        int colW = cw / 2;
        for (int i = 0; i < list.size(); i++) {
            Sw s = list.get(i);
            int x0 = cx + (i % 2) * colW, yy = y + (i / 2) * 20;
            d.text(s.label(), x0, yy + 2, TEXT);
            toggle(d, x0 + colW - 34, yy, s.value() ? 1f : 0f, s.flip());
        }
        return y + ((list.size() + 1) / 2) * 20;
    }

    private void stepper(Draw d, int x0, int colW, int y, String label, Runnable minus, Runnable plus, int mx, int my) {
        d.text(label, x0, y + 3, TEXT);
        grayButton(d, x0 + colW - 40, y, 16, 15, "-", mx, my, minus);
        grayButton(d, x0 + colW - 22, y, 16, 15, "+", mx, my, plus);
    }

    // ================= per-mod OPTIONS page =================
    private void drawSettings(Draw d, int cx, int top, int cw, int mx, int my) {
        Module m = open;
        grayButton(d, cx, top - 2, 46, 15, "< BACK", mx, my, () -> open = null);
        d.textScaled(m.name, cx + 54, top, TEXT, 1.4f);
        d.text(m.description, cx, top + 18, MUTED);

        List<Sw> sw = new ArrayList<>();
        sw.add(new Sw("Enabled", m.enabled, () -> m.toggle(minecraft)));
        if (m.isHud()) {
            sw.add(new Sw("Rainbow (RGB)", m.rgb, () -> m.rgb = !m.rgb));
            sw.add(new Sw("Background", m.background, () -> m.background = !m.background));
        }
        for (Module.Opt o : m.opts) sw.add(new Sw(o.label, o.value, () -> o.value = !o.value));

        int y = switchGrid(d, cx, cw, top + 34, sw) + 4;
        animate(m);

        if (m.isHud()) {
            d.text("Color", cx, y + 3, TEXT);
            for (int i = 0; i < PALETTE.length; i++) {
                int sx = cx + 50 + i * 18, c = PALETTE[i];
                if (m.color == c && !m.rgb) d.glass(sx - 2, y - 2, sx + 16, y + 16, 3, TEXT);
                d.glass(sx, y, sx + 14, y + 14, 2, c);
                hits.add(new Hit(sx, y, sx + 14, y + 14, () -> { m.color = c; m.rgb = false; }));
            }
            y += 22;
            int colW = cw / 2;
            stepper(d, cx, colW, y, String.format("Scale  %.1fx", m.scale),
                    () -> m.scale = Math.max(0.5f, Math.round((m.scale - 0.1f) * 10f) / 10f),
                    () -> m.scale = Math.min(3.0f, Math.round((m.scale + 0.1f) * 10f) / 10f), mx, my);
            stepper(d, cx + colW, colW, y, String.format("Opacity  %d%%", Math.round(m.opacity * 100)),
                    () -> m.opacity = Math.max(0.1f, Math.round((m.opacity - 0.1f) * 10f) / 10f),
                    () -> m.opacity = Math.min(1.0f, Math.round((m.opacity + 0.1f) * 10f) / 10f), mx, my);
            y += 22;
            grayButton(d, cx, y, 100, 15, "RESET POSITION", mx, my, () -> { m.x = m.defX; m.y = m.defY; m.scale = 1f; });
        }
    }

    // ================= SETTINGS tab =================
    private void drawTheme(Draw d, int cx, int top, int cw, int mx, int my) {
        d.textScaled("Settings", cx, top - 2, TEXT, 1.4f);
        d.text("Customize how Valkyr Client looks.", cx, top + 14, MUTED);

        int y = top + 32;
        d.text("Accent color", cx, y + 3, TEXT);
        for (int i = 0; i < ACCENTS.length; i++) {
            int sx = cx + 70 + i * 18, c = ACCENTS[i];
            if (Theme.accent == c && !Theme.rgb) d.glass(sx - 2, y - 2, sx + 16, y + 16, 3, TEXT);
            d.glass(sx, y, sx + 14, y + 14, 2, c);
            hits.add(new Hit(sx, y, sx + 14, y + 14, () -> { Theme.accent = c; Theme.rgb = false; }));
        }
        y += 24;
        List<Sw> sw = new ArrayList<>();
        sw.add(new Sw("RGB accent", Theme.rgb, () -> Theme.rgb = !Theme.rgb));
        sw.add(new Sw("Menu animations", Theme.animations, () -> Theme.animations = !Theme.animations));
        y = switchGrid(d, cx, cw, y, sw) + 4;

        stepper(d, cx, cw / 2, y, String.format("RGB speed  %.1fx", Theme.rgbSpeed),
                () -> Theme.rgbSpeed = Math.max(0.5f, Math.round((Theme.rgbSpeed - 0.5f) * 10f) / 10f),
                () -> Theme.rgbSpeed = Math.min(4.0f, Math.round((Theme.rgbSpeed + 0.5f) * 10f) / 10f), mx, my);
        y += 28;
        d.text("Per-mod colors, RGB, opacity and scale: open a mod's OPTIONS.", cx, y, MUTED);
        d.text("Profiles (left) save your whole setup. Settings save automatically.", cx, y + 12, MUTED);
    }

    // ================= input =================
    @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        boolean wasFocused = searchFocused;
        searchFocused = false; // a hit on the search box turns it back on
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (e.x() >= h.x1() && e.x() < h.x2() && e.y() >= h.y1() && e.y() < h.y2()) {
                h.run().run();
                return true;
            }
        }
        return super.mouseClicked(e, dbl);
    }

    @Override public boolean charTyped(CharacterEvent e) {
        if (searchFocused && tab.equals("MODS") && open == null && e.codepoint() >= 32 && search.length() < 24) {
            search += new String(Character.toChars(e.codepoint()));
            scrollRow = 0;
            return true;
        }
        return super.charTyped(e);
    }

    @Override public boolean keyPressed(KeyEvent e) {
        if (searchFocused) {
            if (e.key() == 259) { // backspace
                if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
                scrollRow = 0;
                return true;
            }
            if (e.key() == 256 || e.key() == 257) { searchFocused = false; return true; } // esc / enter
        }
        return super.keyPressed(e);
    }

    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (tab.equals("MODS") && open == null) { scrollRow -= (int) Math.signum(sy); return true; }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override public void onClose() {
        ValkyrClient.modules.save();
        minecraft.gui.setScreen(null);
    }
}
