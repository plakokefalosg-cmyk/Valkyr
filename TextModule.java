package dev.valkyr.client.module;

import dev.valkyr.client.util.Draw;
import java.util.function.Supplier;

/** A one-line text readout, e.g. "FPS: 240". */
public class TextModule extends Module {
    private final Supplier<String> text;

    public TextModule(String id, String name, boolean on, int x, int y, Supplier<String> text) {
        super(id, name, on, x, y);
        this.text = text;
    }

    @Override public void render(Draw d) {
        String s = text.get();
        if (background) d.rect(-2, -2, d.width(s) + 2, d.lineHeight() + 1, 0x70000000);
        d.text(s, 0, 0, color);
    }
    @Override public int width(Draw d) { return d.width(text.get()) + 4; }
    @Override public int height(Draw d) { return d.lineHeight() + 3; }
}
