package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Cps;
import dev.valkyr.client.util.Draw;

public class KeystrokesModule extends Module {
    private static final int S = 22, GAP = 2;

    public KeystrokesModule() { super("keystrokes", "Keystrokes", true, 4, 130); }

    @Override public void render(Draw d) {
        var o = d.mc.options;
        key(d, "W", S + GAP, 0, S, S, o.keyUp.isDown());
        key(d, "A", 0, S + GAP, S, S, o.keyLeft.isDown());
        key(d, "S", S + GAP, S + GAP, S, S, o.keyDown.isDown());
        key(d, "D", 2 * (S + GAP), S + GAP, S, S, o.keyRight.isDown());
        int w = (S * 3 + GAP * 2 - GAP) / 2;
        key(d, "LMB " + Cps.left(), 0, 2 * (S + GAP), w, 18, o.keyAttack.isDown());
        key(d, "RMB " + Cps.right(), w + GAP, 2 * (S + GAP), w, 18, o.keyUse.isDown());
        key(d, "SPACE", 0, 2 * (S + GAP) + 20, S * 3 + GAP * 2, 12, o.keyJump.isDown());
    }

    private void key(Draw d, String label, int x, int y, int w, int h, boolean down) {
        d.rect(x, y, x + w, y + h, down ? 0xB0FFFFFF : 0x70000000);
        int color = down ? 0xFF000000 : 0xFFFFFFFF;
        d.text(label, x + (w - d.width(label)) / 2, y + (h - d.lineHeight()) / 2 + 1, color);
    }

    @Override public int width(Draw d) { return S * 3 + GAP * 2; }
    @Override public int height(Draw d) { return 2 * (S + GAP) + 32; }
}
