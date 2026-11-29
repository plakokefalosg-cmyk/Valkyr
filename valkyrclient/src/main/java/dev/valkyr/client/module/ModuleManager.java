package dev.valkyr.client.module;

import com.google.gson.*;
import dev.valkyr.client.modules.*;
import dev.valkyr.client.util.Cps;
import dev.valkyr.client.util.Draw;
import dev.valkyr.client.util.Stats;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import dev.valkyr.client.util.Theme;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ModuleManager {
    public final List<Module> all = new ArrayList<>();
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("valkyr.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public StreamerModule streamer;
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
                "HUD", "Shows your X, Y and Z position.").sensitive = true;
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
        }), "HUD", "The address of the server you are on.").sensitive = true;
        add(new TextModule("session", "Session Timer", false, 4, y += 14, () -> {
            long s = (System.currentTimeMillis() - Stats.sessionStart) / 1000;
            return String.format("Session: %d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60);
        }), "HUD", "How long you have been playing this session.");

        add(new TextModule("status", "Status Display", false, 4, y += 14, () -> mc.player == null ? "" :
                mc.player.isSprinting() ? "[Sprinting]" : mc.player.isShiftKeyDown() ? "[Sneaking]" : "[Walking]"),
                "HUD", "Shows whether you are walking, sprinting or sneaking.");
        add(new TextModule("players", "Player Count", false, 4, y += 14, () -> {
            var c = mc.getConnection();
            return "Players: " + (c == null ? 0 : c.getOnlinePlayers().size());
        }), "HUD", "How many players are online.");
        add(new TextModule("held", "Held Item", false, 4, y += 14, () -> {
            if (mc.player == null) return "";
            ItemStack h = mc.player.getMainHandItem();
            if (h.isEmpty()) return "Hand: empty";
            String n = h.getHoverName().getString();
            return h.isDamageableItem() ? n + " (" + (h.getMaxDamage() - h.getDamageValue()) + ")" : n;
        }), "HUD", "Your held item and its durability.");
        add(new TextModule("itemcount", "Item Counter", false, 4, y += 14, () -> {
            if (mc.player == null) return "";
            ItemStack h = mc.player.getMainHandItem();
            if (h.isEmpty()) return "Items: -";
            int n = 0;
            var inv = mc.player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack st = inv.getItem(i);
                if (ItemStack.isSameItem(st, h)) n += st.getCount();
            }
            return h.getHoverName().getString() + ": " + n;
        }), "HUD", "Counts how many of your held item you carry.");
        add(new WaypointModule(), "HUD", "Press N to drop a waypoint, Shift+N to clear. Shows distance.").sensitive = true;

        add(new KeystrokesModule(), "PvP", "WASD, mouse buttons and space with live CPS.");
        add(new ArmorModule(), "PvP", "Your armor pieces and their durability.");
        add(new PotionModule(), "PvP", "Active potion effects and time left.");
        add(new TextModule("reach", "Reach Display", false, 4, 160, () -> String.format("Reach: %.2f", Stats.lastReach)),
                "PvP", "Distance of your last hit.");
        add(new TextModule("combo", "Combo Counter", false, 4, 174, () -> "Combo: " + Stats.combo),
                "PvP", "Hits in a row without being hit back.");

        int cy = 4;
        counter("totems", "Totem Counter", "Totems", Items.TOTEM_OF_UNDYING, cy);
        counter("crystals", "Crystal Counter", "Crystals", Items.END_CRYSTAL, cy += 14);
        counter("anchors", "Anchor Counter", "Anchors", Items.RESPAWN_ANCHOR, cy += 14);
        counter("glowstone", "Glowstone Counter", "Glowstone", Items.GLOWSTONE, cy += 14);
        counter("pearls", "Pearl Counter", "Pearls", Items.ENDER_PEARL, cy += 14);
        counter("gapples", "Gapple Counter", "Gapples", Items.GOLDEN_APPLE, cy += 14);

        add(new ToggleSprintModule(), "Utility", "Automatically sprint while moving forward.");
        add(new ToggleSneakModule(), "Utility", "Press G to start or stop sneaking. Rebind in Controls.");
        add(new ZoomModule(), "Utility", "Hold C to zoom in.");
        add(new FullbrightModule(), "Utility", "See in the dark. Visual only.");

        add(new FpsBoostModule(), "Performance", "Lowers costly settings for more FPS. Your originals are restored when off.");
        add(new PotatoModule(), "Performance", "Maximum FPS: tiny render distance and no visual effects. Looks rough, runs fast.");

        Module wm = add(new TextModule("watermark", "Watermark", false, 4, 4, () -> "Valkyr Client"),
                "Streamer", "Shows a Valkyr Client tag on your HUD. Great with RGB on.");
        wm.rgb = true;
        streamer = (StreamerModule) add(new StreamerModule(), "Streamer",
                "Hides coordinates, server IP and waypoints so they never show on stream.");
    }

    private void counter(String id, String name, String label, Item item, int y) {
        Minecraft mc = Minecraft.getInstance();
        add(new TextModule(id, name, false, 110, y, () -> {
            if (mc.player == null) return "";
            int n = 0;
            var inv = mc.player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack st = inv.getItem(i);
                if (st.is(item)) n += st.getCount();
            }
            return label + ": " + n;
        }), "PvP", "Counts how many " + label.toLowerCase() + " are in your inventory.");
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
        boolean hideSensitive = streamer != null && streamer.enabled && streamer.hide.value;
        for (Module m : all) {
            if (!m.enabled || !m.isHud()) continue;
            if (hideSensitive && m.sensitive) continue;
            var pose = d.g.pose();
            pose.pushMatrix();
            pose.translate(m.x, m.y);
            pose.scale(m.scale, m.scale);
            m.render(d);
            pose.popMatrix();
        }
    }

    // ---------- profiles & config ----------
    public final java.util.LinkedHashMap<String, JsonObject> profiles = new java.util.LinkedHashMap<>();
    public String profile = "Default";

    private JsonObject moduleJson(Module m) {
        JsonObject o = new JsonObject();
        o.addProperty("enabled", m.enabled); o.addProperty("x", m.x);
        o.addProperty("y", m.y); o.addProperty("scale", m.scale);
        o.addProperty("color", m.color); o.addProperty("background", m.background);
        o.addProperty("rgb", m.rgb); o.addProperty("opacity", m.opacity);
        JsonObject oo = new JsonObject();
        for (Module.Opt op : m.opts) oo.addProperty(op.key, op.value);
        o.add("opts", oo);
        return o;
    }

    private void applyModule(Module m, JsonObject o) {
        if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
        if (o.has("x")) m.x = o.get("x").getAsInt();
        if (o.has("y")) m.y = o.get("y").getAsInt();
        if (o.has("scale")) m.scale = o.get("scale").getAsFloat();
        if (o.has("color")) m.color = o.get("color").getAsInt();
        if (o.has("background")) m.background = o.get("background").getAsBoolean();
        if (o.has("rgb")) m.rgb = o.get("rgb").getAsBoolean();
        if (o.has("opacity")) m.opacity = o.get("opacity").getAsFloat();
        if (o.has("opts")) {
            JsonObject oo = o.getAsJsonObject("opts");
            for (Module.Opt op : m.opts) if (oo.has(op.key)) op.value = oo.get(op.key).getAsBoolean();
        }
    }

    private JsonObject snapshot() {
        JsonObject root = new JsonObject();
        for (Module m : all) root.add(m.id, moduleJson(m));
        return root;
    }

    private void applySnapshot(JsonObject root, Minecraft mc) {
        for (Module m : all) {
            boolean was = m.enabled;
            if (root.has(m.id)) applyModule(m, root.getAsJsonObject(m.id));
            if (was && !m.enabled) { try { m.onDisable(mc); } catch (Exception ignored) {} }
        }
    }

    public void switchProfile(String name, Minecraft mc) {
        if (!profiles.containsKey(name) || name.equals(profile)) return;
        profiles.put(profile, snapshot());
        profile = name;
        applySnapshot(profiles.get(name), mc);
        save();
    }

    public void saveAsNewProfile() {
        profiles.put(profile, snapshot());
        int n = profiles.size();
        String name = "Profile " + n;
        while (profiles.containsKey(name)) name = "Profile " + (++n);
        profiles.put(name, snapshot());
        profile = name;
        save();
    }

    public void deleteProfile(String name, Minecraft mc) {
        if (name.equals("Default") || !profiles.containsKey(name)) return;
        profiles.remove(name);
        if (profile.equals(name)) {
            profile = "Default";
            applySnapshot(profiles.get("Default"), mc);
        }
        save();
    }

    public void load() {
        try {
            if (Files.exists(file)) {
                JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                if (root.has("_theme")) {
                    JsonObject t = root.getAsJsonObject("_theme");
                    if (t.has("accent")) Theme.accent = t.get("accent").getAsInt();
                    if (t.has("rgb")) Theme.rgb = t.get("rgb").getAsBoolean();
                    if (t.has("animations")) Theme.animations = t.get("animations").getAsBoolean();
                    if (t.has("speed")) Theme.rgbSpeed = t.get("speed").getAsFloat();
                }
                for (Module m : all) if (root.has(m.id)) applyModule(m, root.getAsJsonObject(m.id));
                if (root.has("_profile")) profile = root.get("_profile").getAsString();
                if (root.has("_profiles")) {
                    JsonObject ps = root.getAsJsonObject("_profiles");
                    for (var e : ps.entrySet()) profiles.put(e.getKey(), e.getValue().getAsJsonObject());
                }
            }
        } catch (Exception ignored) {}
        if (!profiles.containsKey("Default")) {
            java.util.LinkedHashMap<String, JsonObject> copy = new java.util.LinkedHashMap<>(profiles);
            profiles.clear();
            profiles.put("Default", snapshot());
            profiles.putAll(copy);
        }
        if (!profiles.containsKey(profile)) profile = "Default";
    }

    public void save() {
        profiles.put(profile, snapshot());
        JsonObject root = snapshot();
        JsonObject t = new JsonObject();
        t.addProperty("accent", Theme.accent); t.addProperty("rgb", Theme.rgb);
        t.addProperty("animations", Theme.animations); t.addProperty("speed", Theme.rgbSpeed);
        root.add("_theme", t);
        root.addProperty("_profile", profile);
        JsonObject ps = new JsonObject();
        for (var e : profiles.entrySet()) ps.add(e.getKey(), e.getValue());
        root.add("_profiles", ps);
        try { Files.writeString(file, gson.toJson(root)); } catch (IOException ignored) {}
    }

    /** Called when the game closes: save, then restore anything we changed (FOV, options...). */
    public void shutdown(Minecraft mc) {
        save();
        for (Module m : all) if (m.enabled) { try { m.onDisable(mc); } catch (Exception ignored) {} }
    }
}
