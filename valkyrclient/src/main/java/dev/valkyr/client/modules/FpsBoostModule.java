package dev.valkyr.client.modules;

import net.minecraft.client.Minecraft;

/** Mild performance tweaks. Switches itself off while Potato Mode is running. */
public class FpsBoostModule extends OptionBoostModule {
    private final Opt dist = opt("dist", "Render distance: max 8 chunks", true);
    private final Opt sim = opt("sim", "Simulation distance: max 6", true);
    private final Opt shadows = opt("shadows", "Disable entity shadows", true);
    private final Opt blend = opt("blend", "Biome blend off", true);
    private final Opt scaling = opt("scaling", "Entity distance: max 50%", true);
    private final Opt vsync = opt("vsync", "Disable VSync", true);
    private final Opt uncap = opt("uncap", "Unlimited FPS", false);

    public FpsBoostModule() { super("fpsboost", "FPS Boost"); }

    @Override protected void applyAll(Minecraft mc, boolean master) {
        if (PotatoModule.active && master) return;
        var o = mc.options;
        apply("rd", o.renderDistance(), master && dist.value, v -> Math.min(v, 8));
        apply("sd", o.simulationDistance(), master && sim.value, v -> Math.min(v, 6));
        apply("shadow", o.entityShadows(), master && shadows.value, v -> false);
        apply("blend", o.biomeBlendRadius(), master && blend.value, v -> 0);
        apply("scale", o.entityDistanceScaling(), master && scaling.value, v -> Math.min(v, 0.5));
        apply("vsync", o.enableVsync(), master && vsync.value, v -> false);
        apply("fps", o.framerateLimit(), master && uncap.value, v -> 260);
    }
}
