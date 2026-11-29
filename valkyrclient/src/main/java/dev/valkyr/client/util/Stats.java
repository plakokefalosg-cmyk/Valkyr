package dev.valkyr.client.util;

import net.minecraft.client.Minecraft;

/** Shared combat/session stats. */
public class Stats {
    public static double lastReach = 0;
    public static int combo = 0;
    public static final long sessionStart = System.currentTimeMillis();

    public static void tick(Minecraft mc) {
        if (mc.player != null && mc.player.hurtTime > 0) combo = 0;
    }
}
