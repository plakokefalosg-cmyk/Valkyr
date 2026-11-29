package dev.valkyr.client.module;

import com.google.gson.*;
import dev.valkyr.client.modules.*;
import dev.valkyr.client.util.Cps;
import dev.valkyr.client.util.Draw;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ModuleManager {
    public final List<Module> all = new ArrayList<>();
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("valkyr.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private double speedBps;
    private double lx, lz;

    public ModuleManager() {
        Minecraft mc = Minecraft.getInstance();
        all.add(new TextModule("fps", "FPS", true, 4, 4, () -> "FPS: " + mc.getFps()));
        all.add(new TextModule("cps", "CPS", true, 4, 18, () -> "CPS: " + Cps.left() + " | " + Cps.right()));
        all.add(new TextModule("ping", "Ping", true, 4, 32, () -> {
            var c = mc.getConnection();
            var info = (c != null && mc.player != null) ? c.getPlayerInfo(mc.player.getUUID()) : null;
            return "Ping: " + (info == null ? "-" : info.getLatency() + " ms");
        }));
        all.add(new TextModule("coords", "Coordinates", true, 4, 46, () -> mc.player == null ? "" :
                String.format("XYZ: %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ())));
        all.add(new TextModule("direction", "Direction", false, 4, 60, () -> mc.player == null ? "" :
                "Facing: " + capitalize(mc.player.getDirection().getName())));
        all.add(new TextModule("speed", "Speed (BPS)", false, 4, 74, () -> String.format("Speed: %.2f b/s", speedBps)));
        all.add(new TextModule("clock", "Clock", false, 4, 88, () ->
                LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))));
        all.add(new TextModule("memory", "Memory", false, 4, 102, () -> {
            Runtime r = Runtime.getRuntime();
            long used = (r.totalMemory() - r.freeMemory()) / 1048576L;
            return "Mem: " + used + "/" + (r.maxMemory() / 1048576L) + " MB";
        }));
        all.add(new KeystrokesModule());
        all.add(new ArmorModule());
        all.add(new PotionModule());
        all.add(new ToggleSprintModule());
        all.add(new ZoomModule());
        all.add(new FullbrightModule());
    }

    private static String capitalize(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }

    public void tick(Minecraft mc) {
        double dx = mc.player.getX() - lx, dz = mc.player.getZ() - lz;
        speedBps = Math.sqrt(dx * dx + dz * dz) * 20.0;
        lx = mc.player.getX(); lz = mc.player.getZ();
        for (Module m : all) if (m.enabled) m.tick(mc);
    }

    public void renderHud(Draw d) {
        Cps.poll(d.mc);
        for (Module m : all) {
            if (!m.enabled || !m.isHud()) continue;
            var pose = d.g.pose();
            pose.pushMatrix();
            pose.translate(m.x, m.y);
            pose.scale(m.scale, m.scale);
            m.render(d);
            pose.popMatrix();
        }
    }

    public void load() {
        try {
            if (!Files.exists(file)) return;
            JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            for (Module m : all) {
                if (!root.has(m.id)) continue;
                JsonObject o = root.getAsJsonObject(m.id);
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                if (o.has("x")) m.x = o.get("x").getAsInt();
                if (o.has("y")) m.y = o.get("y").getAsInt();
                if (o.has("scale")) m.scale = o.get("scale").getAsFloat();
            }
        } catch (Exception ignored) {}
    }

    public void save() {
        JsonObject root = new JsonObject();
        for (Module m : all) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled); o.addProperty("x", m.x);
            o.addProperty("y", m.y); o.addProperty("scale", m.scale);
            root.add(m.id, o);
        }
        try { Files.writeString(file, gson.toJson(root)); } catch (IOException ignored) {}
    }
}
