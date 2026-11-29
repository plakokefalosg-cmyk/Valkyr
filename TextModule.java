package dev.valkyr.client.module;

import dev.valkyr.client.util.Draw;
import java.util.function.Supplier;

/** A one-line text readout, e.g. "FPS: 240", drawn on a rounded panel with an accent bar. */
public class TextModule extends Module {
    private static final int ACCENT = 0xFF3FD0D0;
    private final Supplier<String> text;
    private final Opt bar = opt("bar", "Accent bar", true);

    public TextModule(String id, String name, boolean on, int x, int y, Supplier<String> text) {
        super(id, name, on, x, y);
        this.text = text;
    }

    @Override public void render(Draw d) {
        String s = text.get();
        int w = d.width(s), h = d.lineHeight();
        if (background) {
            d.rrect(-3, -3, w + 3, h + 2, 2, 0xA00E141B);
            if (bar.value) d.rect(-3, -1, -2, h, ACCENT);
        }
        d.text(s, 0, 0, color);
    }
    @Override public int width(Draw d) { return d.width(text.get()) + 6; }
    @Override public int height(Draw d) { return d.lineHeight() + 5; }
}
