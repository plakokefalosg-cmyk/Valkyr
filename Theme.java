package dev.valkyr.client.util;

/** Global look-and-feel settings, saved in valkyr.json. */
public class Theme {
    public static int accent = 0xFF3FD0D0;
    public static boolean rgb = false;
    public static boolean animations = true;
    public static float rgbSpeed = 1f;

    public static int accent() { return rgb ? Draw.rainbow(0f) : accent; }
    public static int dim() { return Draw.lerpColor(0xFF0B1117, accent(), 0.22f); }
}
