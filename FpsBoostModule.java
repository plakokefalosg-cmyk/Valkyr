package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;

import java.util.HashMap;
import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * Applies low-cost performance settings and puts your original values back when switched off
 * (or when the game closes).
 */
public class FpsBoostModule extends Module {
    private final Opt dist = opt("dist", "Render distance: max 8 chunks", true);
    private final Opt sim = opt("sim", "Simulation distance: max 6 chunks", true);
    private final Opt shadows = opt("shadows", "Disable entity shadows", true);
    private final Opt blend = opt("blend", "Biome blend off", true);
    private final Opt scaling = opt("scaling", "Entity distance: max 50%", true);
    private final Opt vsync = opt("vsync", "Disable VSync", true);
    private final Opt uncap = opt("uncap", "Unlimited FPS", false);

    private final Map<String, Object> saved = new HashMap<>();

    public FpsBoostModule() { super("fpsboost", "FPS Boost", false, 0, 0); }
    @Override public boolean isHud() { return false; }

    @SuppressWarnings("unchecked")
    private <T> void apply(String key, OptionInstance<T> inst, boolean on, UnaryOperator<T> f) {
        if (on) {
            if (!saved.containsKey(key)) saved.put(key, inst.get());
            T target = f.apply((T) saved.get(key));
            if (!target.equals(inst.get())) inst.set(target);
        } else if (saved.containsKey(key)) {
            inst.set((T) saved.remove(key));
        }
    }

    private void applyAll(Minecraft mc, boolean master) {
        var o = mc.options;
        apply("rd", o.renderDistance(), master && dist.value, v -> Math.min(v, 8));
        apply("sd", o.simulationDistance(), master && sim.value, v -> Math.min(v, 6));
        apply("shadow", o.entityShadows(), master && shadows.value, v -> false);
        apply("blend", o.biomeBlendRadius(), master && blend.value, v -> 0);
        apply("scale", o.entityDistanceScaling(), master && scaling.value, v -> Math.min(v, 0.5));
        apply("vsync", o.enableVsync(), master && vsync.value, v -> false);
        apply("fps", o.maxFps(), master && uncap.value, v -> 260);
    }

    @Override public void tick(Minecraft mc) { applyAll(mc, true); }
    @Override public void onDisable(Minecraft mc) { applyAll(mc, false); }
}
