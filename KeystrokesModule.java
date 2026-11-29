package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Cps;
import dev.valkyr.client.util.Draw;

import java.util.HashMap;
import java.util.Map;

public class KeystrokesModule extends Module {
    private static final int S = 22, GAP = 2;
    private final Opt mouse = opt("mouse", "Mouse buttons", true);
    private final Opt cps = opt("cps", "Show CPS on buttons", true);
    private final Opt space = opt("space", "Space bar", true);
    private final Opt extra = opt("extra", "Shift & Sprint keys", false);
    private final Opt fade = opt("fade", "Press fade animation", true);
    private final Map<String, Float> fades = new HashMap<>();

    public KeystrokesModule() {
        super("keystrokes", "Keystrokes", true, 4, 130);
        color = 0xFF3FD0D0; // pressed-key colour
    }

    @Override public void render(Draw d) {
        var o = d.mc.options;
        int w = S * 3 + GAP * 2;
        key(d, "w", "W", S + GAP, 0, S, S, o.keyUp.isDown());
        key(d, "a", "A", 0, S + GAP, S, S, o.keyLeft.isDown());
        key(d, "s", "S", S + GAP, S + GAP, S, S, o.keyDown.isDown());
        key(d, "d", "D", 2 * (S + GAP), S + GAP, S, S, o.keyRight.isDown());
        int y = 2 * (S + GAP), half = (w - GAP) / 2;
        if (mouse.value) {
            key(d, "lmb", "LMB" + (cps.value ? " " + Cps.left() : ""), 0, y, half, 18, o.keyAttack.isDown());
            key(d, "rmb", "RMB" + (cps.value ? " " + Cps.right() : ""), half + GAP, y, half, 18, o.keyUse.isDown());
            y += 20;
        }
        if (extra.value) {
            key(d, "shift", "SHIFT", 0, y, half, 18, o.keyShift.isDown());
            key(d, "sprint", "SPRINT", half + GAP, y, half, 18, o.keySprint.isDown());
            y += 20;
        }
        if (space.value) key(d, "space", "SPACE", 0, y, w, 12, o.keyJump.isDown());
    }

    private void key(Draw d, String id, String label, int x, int y, int w, int h, boolean down) {
        float f = fades.getOrDefault(id, 0f);
        f += ((down ? 1f : 0f) - f) * (fade.value ? 0.35f : 1f);
        if (Math.abs((down ? 1f : 0f) - f) < 0.02f) f = down ? 1f : 0f;
        fades.put(id, f);

        int pressed = col();
        int rgbPart = Draw.lerpColor(0xFF0E141B, pressed, f) & 0xFFFFFF;
        int alpha = (int) ((background ? 0xA0 * opacity / 0.9f : 0x30) + (0xE0 - 0xA0) * f) & 0xFF;
        d.glass(x, y, x + w, y + h, 2, (alpha << 24) | rgbPart);
        int text = Draw.lerpColor(0xFFFFFFFF, 0xFF001418, f);
        d.text(label, x + (w - d.width(label)) / 2, y + (h - d.lineHeight()) / 2 + 1, text);
    }

    @Override public int width(Draw d) { return S * 3 + GAP * 2; }
    @Override public int height(Draw d) {
        return 2 * (S + GAP) + (mouse.value ? 20 : 0) + (extra.value ? 20 : 0) + (space.value ? 14 : 0);
    }
}
