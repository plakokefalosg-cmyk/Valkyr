package dev.valkyr.client.module;

import dev.valkyr.client.util.Draw;
import dev.valkyr.client.util.Theme;
import java.util.function.Supplier;

/** A one-line text readout, e.g. "FPS: 240", drawn on a rounded panel with an accent bar. */
public class TextModule extends Module {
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
            int a = (int) (0xB0 * opacity) & 0xFF;
            d.glass(-3, -3, w + 3, h + 2, 2, (a << 24) | 0x0E141B);
            if (bar.value) d.rect(-3, -1, -2, h, Theme.accent());
        }
        d.text(s, 0, 0, col());
    }
    @Override public int width(Draw d) { return d.width(text.get()) + 6; }
    @Override public int height(Draw d) { return d.lineHeight() + 5; }
}
