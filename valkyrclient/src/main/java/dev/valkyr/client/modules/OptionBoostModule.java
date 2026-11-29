package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;

import java.util.HashMap;
import java.util.Map;
import java.util.function.UnaryOperator;

/** Base for modules that temporarily change video options and restore the originals afterwards. */
public abstract class OptionBoostModule extends Module {
    /** Original values, shared so FPS Boost and Potato Mode never overwrite each other's backup. */
    protected static final Map<String, Object> saved = new HashMap<>();

    protected OptionBoostModule(String id, String name) { super(id, name, false, 0, 0); }
    @Override public boolean isHud() { return false; }

    @SuppressWarnings("unchecked")
    protected <T> void apply(String key, OptionInstance<T> inst, boolean on, UnaryOperator<T> f) {
        if (on) {
            if (!saved.containsKey(key)) saved.put(key, inst.get());
            T target = f.apply((T) saved.get(key));
            if (!target.equals(inst.get())) inst.set(target);
        } else if (saved.containsKey(key)) {
            inst.set((T) saved.remove(key));
        }
    }

    protected abstract void applyAll(Minecraft mc, boolean on);

    @Override public void tick(Minecraft mc) { applyAll(mc, true); }
    @Override public void onDisable(Minecraft mc) { applyAll(mc, false); }
}
