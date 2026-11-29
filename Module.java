package dev.valkyr.client.module;

import dev.valkyr.client.util.Draw;
import net.minecraft.client.Minecraft;

public abstract class Module {
    public final String id, name;
    public boolean enabled;
    public int x, y, defX, defY;
    public float scale = 1f;
    public int color = 0xFFFFFFFF;
    public boolean background = true;
    public String category = "HUD";
    public String description = "";

    protected Module(String id, String name, boolean enabledByDefault, int x, int y) {
        this.id = id; this.name = name; this.enabled = enabledByDefault;
        this.x = x; this.y = y; this.defX = x; this.defY = y;
    }

    public void tick(Minecraft mc) {}
    public void onDisable(Minecraft mc) {}
    public void render(Draw d) {}
    public boolean isHud() { return true; }
    public int width(Draw d) { return 60; }
    public int height(Draw d) { return 10; }

    public void toggle(Minecraft mc) {
        enabled = !enabled;
        if (!enabled) onDisable(mc);
    }
}
