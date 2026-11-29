package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Client-side night vision. Purely visual; the server never sees it. */
public class FullbrightModule extends Module {
    public FullbrightModule() { super("fullbright", "Fullbright", false, 0, 0); }
    @Override public boolean isHud() { return false; }

    @Override public void tick(Minecraft mc) {
        var cur = mc.player.getEffect(MobEffects.NIGHT_VISION);
        if (cur == null || cur.getDuration() < 400) {
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1000, 0, false, false, false));
        }
    }

    @Override public void onDisable(Minecraft mc) {
        if (mc.player != null) mc.player.removeEffect(MobEffects.NIGHT_VISION);
    }
}
