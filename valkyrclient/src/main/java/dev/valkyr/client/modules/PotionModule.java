package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import net.minecraft.world.effect.MobEffectInstance;

public class PotionModule extends Module {
    public PotionModule() { super("potions", "Potion Status", true, 4, 300); }

    @Override public void render(Draw d) {
        int row = 0;
        for (MobEffectInstance e : d.mc.player.getActiveEffects()) {
            String name = e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1);
            int secs = e.getDuration() / 20;
            String time = e.isInfiniteDuration() ? "**:**" : String.format("%d:%02d", secs / 60, secs % 60);
            int color = (!e.isInfiniteDuration() && secs < 10) ? 0xFFFF5555 : 0xFFFFFFFF;
            d.text(name + " (" + time + ")", 0, row * 11, color);
            row++;
        }
    }
    @Override public int width(Draw d) { return 110; }
    @Override public int height(Draw d) { return 40; }
}
