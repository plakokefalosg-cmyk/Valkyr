package dev.valkyr.client.module;

import dev.valkyr.client.util.Draw;
import net.minecraft.client.Minecraft;

public abstract class Module {
    public final String id, name;
    public boolean enabled;
    public int x, y;
    public float scale = 1f;

    protected Module(String id, String name, boolean enabledByDefault, int x, int y) {
        this.id = id; this.name = name; this.enabled = enabledByDefault; this.x = x; this.y = y;
    }

    /** Called every client tick while in a world. */
    public void tick(Minecraft mc) {}
    /** Called when the module is switched off. */
    public void onDisable(Minecraft mc) {}
    /** Draw at (0,0); the manager applies position/scale. Non-HUD modules leave this empty. */
    public void render(Draw d) {}
    public boolean isHud() { return true; }
    public int width(Draw d) { return 60; }
    public int height(Draw d) { return 10; }

    public void toggle(Minecraft mc) {
        enabled = !enabled;
        if (!enabled) onDisable(mc);
    }
}
