package dev.valkyr.client.modules;

import net.minecraft.client.Minecraft;

/** Aggressive performance mode: everything FPS Boost does, harder, plus visual-effect cuts. */
public class PotatoModule extends OptionBoostModule {
    public static boolean active = false;

    private final Opt lowDist = opt("lowdist", "Lowest render distance (4)", true);
    private final Opt effects = opt("effects", "Cut view bob, hurt cam & FOV effects", true);
    private final Opt mips = opt("mips", "Mipmaps off", true);

    public PotatoModule() { super("potato", "Potato Mode"); }

    @Override protected void applyAll(Minecraft mc, boolean master) {
        active = master;
        var o = mc.options;
        apply("rd", o.renderDistance(), master && lowDist.value, v -> Math.min(v, 4));
        apply("sd", o.simulationDistance(), master, v -> Math.min(v, 5));
        apply("shadow", o.entityShadows(), master, v -> false);
        apply("blend", o.biomeBlendRadius(), master, v -> 0);
        apply("scale", o.entityDistanceScaling(), master, v -> Math.min(v, 0.5));
        apply("vsync", o.enableVsync(), master, v -> false);
        apply("fps", o.framerateLimit(), master && uncap.value, v -> 260);
        apply("mips", o.mipmapLevels(), master && mips.value, v -> 0);
        apply("bob", o.bobView(), master && effects.value, v -> false);
        apply("fovfx", o.fovEffectScale(), master && effects.value, v -> 0.0);
        apply("screenfx", o.screenEffectScale(), master && effects.value, v -> 0.0);
        apply("hurt", o.damageTiltStrength(), master && effects.value, v -> 0.0);
    }
}
