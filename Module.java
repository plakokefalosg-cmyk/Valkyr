package dev.valkyr.client.module;

import dev.valkyr.client.util.Draw;
import net.minecraft.client.Minecraft;
import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String id, name;
    public boolean enabled;
    public int x, y, defX, defY;
    public float scale = 1f;
    public int color = 0xFFFFFFFF;
    public boolean background = true;
    public String category = "HUD";
    public String description = "";
    public float anim = 0f;   // menu switch animation
    public float hover = 0f;  // menu card hover animation
    public boolean rgb = false;
    public float opacity = 0.9f;
    public boolean sensitive = false; // hidden by Streamer Mode

    /** The text colour to use right now (rainbow if RGB is on). */
    public int col() { return rgb ? Draw.rainbow(0f) : color; }

    /** A simple on/off sub-setting shown on the module's settings page. */
    public static class Opt {
        public final String key, label;
        public boolean value;
        Opt(String key, String label, boolean value) { this.key = key; this.label = label; this.value = value; }
    }
    public final List<Opt> opts = new ArrayList<>();
    protected Opt opt(String key, String label, boolean def) {
        Opt o = new Opt(key, label, def); opts.add(o); return o;
    }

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
