package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;

/** When on, hides coordinates, server address and waypoints from the HUD so they never show on stream. */
public class StreamerModule extends Module {
    public final Opt hide = opt("hide", "Hide coordinates, server IP & waypoints", true);

    public StreamerModule() { super("streamer", "Streamer Mode", false, 0, 0); }
    @Override public boolean isHud() { return false; }
}
