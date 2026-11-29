package dev.valkyr.client.modules;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

/** Press N to drop a waypoint at your position. Shift+N clears them. Shows distance on the HUD. */
public class WaypointModule extends Module {
    private final List<double[]> pts = new ArrayList<>();

    public WaypointModule() { super("waypoints", "Waypoints", false, 4, 190); }

    @Override public void tick(Minecraft mc) {
        while (ValkyrClient.waypointKey.consumeClick()) {
            if (mc.player.isShiftKeyDown()) pts.clear();
            else pts.add(new double[]{mc.player.getX(), mc.player.getY(), mc.player.getZ()});
        }
    }

    @Override public void render(Draw d) {
        var p = d.mc.player;
        if (pts.isEmpty()) { d.text("No waypoints (press N)", 0, 0, 0xFF8A99A8); return; }
        for (int i = 0; i < Math.min(6, pts.size()); i++) {
            double[] w = pts.get(i);
            double dx = w[0] - p.getX(), dy = w[1] - p.getY(), dz = w[2] - p.getZ();
            int dist = (int) Math.sqrt(dx * dx + dy * dy + dz * dz);
            d.text("WP" + (i + 1) + ": " + dist + "m  (" + (int) w[0] + ", " + (int) w[1] + ", " + (int) w[2] + ")",
                    0, i * 11, col());
        }
    }
    @Override public int width(Draw d) { return 130; }
    @Override public int height(Draw d) { return 40; }
}
