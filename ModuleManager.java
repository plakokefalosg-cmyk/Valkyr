package dev.valkyr.client.module;

import com.google.gson.*;
import dev.valkyr.client.modules.*;
import dev.valkyr.client.util.Cps;
import dev.valkyr.client.util.Draw;
import dev.valkyr.client.util.Stats;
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

    private Module add(Module m, String category, String desc) {
        m.category = category; m.description = desc; all.add(m); return m;
    }

    public ModuleManager() {
        Minecraft mc = Minecraft.getInstance();
        int y = 4;

        add(new TextModule("fps", "FPS", true, 4, y, () -> "FPS: " + mc.getFps()), "HUD", "Shows your current frames per second.");
        add(new TextModule("cps", "CPS", true, 4, y += 14, () -> "CPS: " + Cps.left() + " | " + Cps.right()), "HUD", "Clicks per second for left and right mouse buttons.");
        add(new TextModule("ping", "Ping", true, 4, y += 14, () -> {
            var c = mc.getConnection();
            var info = (c != null && mc.player != null) ? c.getPlayerInfo(mc.player.getUUID()) : null;
            return "Ping: " + (info == null ? "-" : info.getLatency() + " ms");
        }), "HUD", "Your latency to the server.");
        add(new TextModule("coords", "Coordinates", true, 4, y += 14, () -> mc.player == null ? "" :
                String.format("XYZ: %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ())),
                "HUD", "Shows your X, Y and Z position.");
        add(new TextModule("direction", "Direction", false, 4, y += 14, () -> mc.player == null ? "" :
                "Facing: " + cap(mc.player.getDirection().getName())), "HUD", "The compass direction you are facing.");
        add(new TextModule("speed", "Speed", false, 4, y += 14, () -> String.format("Speed: %.2f b/s", speedBps)),
                "HUD", "Your movement speed in blocks per second.");
        add(new TextModule("clock", "Clock", false, 4, y += 14, () ->
                LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))), "HUD", "Your real-world time.");
        add(new TextModule("memory", "Memory", false, 4, y += 14, () -> {
            Runtime r = Runtime.getRuntime();
            long used = (r.totalMemory() - r.freeMemory()) / 1048576L;
            return "Mem: " + used + "/" + (r.maxMemory() / 1048576L) + " MB";
        }), "HUD", "Memory used by the game.");
        add(new TextModule("day", "Day Counter", false, 4, y += 14, () ->
                mc.level == null ? "" : "Day: " + (mc.level.getGameTime() / 24000L + 1)), "HUD", "How many in-game days have passed.");
        add(new TextModule("saturation", "Saturation", false, 4, y += 14, () -> mc.player == null ? "" :
                String.format("Food: %d  Sat: %.1f", mc.player.getFoodData().getFoodLevel(),
                        mc.player.getFoodData().getSaturationLevel())), "HUD", "Hunger and saturation levels.");
        add(new TextModule("server", "Server", false, 4, y += 14, () -> {
            var s = mc.getCurrentServer();
            return s == null ? "Singleplayer" : s.ip;
        }), "HUD", "The address of the server you are on.");
        add(new TextModule("session", "Session Timer", false, 4, y += 14, () -> {
            long s = (System.currentTimeMillis() - Stats.sessionStart) / 1000;
            return String.format("Session: %d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60);
        }), "HUD", "How long you have been playing this session.");

        add(new KeystrokesModule(), "PvP", "WASD, mouse buttons and space with live CPS.");
        add(new ArmorModule(), "PvP", "Your armor pieces and their durability.");
        add(new PotionModule(), "PvP", "Active potion effects and time left.");
        add(new TextModule("reach", "Reach Display", false, 4, 160, () -> String.format("Reach: %.2f", Stats.lastReach)),
                "PvP", "Distance of your last hit.");
        add(new TextModule("combo", "Combo Counter", false, 4, 174, () -> "Combo: " + Stats.combo),
                "PvP", "Hits in a row without being hit back.");

        add(new ToggleSprintModule(), "Utility", "Automatically sprint while moving forward.");
        add(new ToggleSneakModule(), "Utility", "Press G to start or stop sneaking. Rebind in Controls.");
        add(new ZoomModule(), "Utility", "Hold C to zoom in.");
        add(new FullbrightModule(), "Utility", "See in the dark. Visual only.");
    }

    private static String cap(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }

    public void tick(Minecraft mc) {
        double dx = mc.player.getX() - lx, dz = mc.player.getZ() - lz;
        speedBps = Math.sqrt(dx * dx + dz * dz) * 20.0;
        lx = mc.player.getX(); lz = mc.player.getZ();
        Stats.tick(mc);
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
                if (o.has("color")) m.color = o.get("color").getAsInt();
                if (o.has("background")) m.background = o.get("background").getAsBoolean();
            }
        } catch (Exception ignored) {}
    }

    public void save() {
        JsonObject root = new JsonObject();
        for (Module m : all) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled); o.addProperty("x", m.x);
            o.addProperty("y", m.y); o.addProperty("scale", m.scale);
            o.addProperty("color", m.color); o.addProperty("background", m.background);
            root.add(m.id, o);
        }
        try { Files.writeString(file, gson.toJson(root)); } catch (IOException ignored) {}
    }
}
