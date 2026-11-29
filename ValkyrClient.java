package dev.valkyr.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.valkyr.client.gui.MenuScreen;
import dev.valkyr.client.module.ModuleManager;
import dev.valkyr.client.util.Draw;
import dev.valkyr.client.util.Stats;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.InteractionResult;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public class ValkyrClient implements ClientModInitializer {
    public static final String ID = "valkyr";
    public static ModuleManager modules;
    public static KeyMapping menuKey, zoomKey, sneakKey, waypointKey;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        modules.load();

        KeyMapping.Category cat = KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath(ID, "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.valkyr.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, cat));
        zoomKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.valkyr.zoom", InputConstants.Type.KEYSYM, InputConstants.KEY_C, cat));

        sneakKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.valkyr.sneak", InputConstants.Type.KEYSYM, InputConstants.KEY_G, cat));

        waypointKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.valkyr.waypoint", InputConstants.Type.KEYSYM, InputConstants.KEY_N, cat));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            Minecraft mc = Minecraft.getInstance();
            if (player == mc.player) {
                Stats.lastReach = Math.sqrt(entity.getBoundingBox().distanceToSqr(player.getEyePosition()));
                Stats.combo++;
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.consumeClick()) mc.setScreen(new MenuScreen());
            if (mc.player != null) modules.tick(mc);
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                ResourceLocation.fromNamespaceAndPath(ID, "hud"),
                (graphics, tickCounter) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null || mc.options.hideGui) return;
                    modules.renderHud(new Draw(graphics, mc));
                });

        ClientLifecycleEvents.CLIENT_STOPPING.register(modules::shutdown);
    }
}
