package dev.valkyr.client.modules;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import net.minecraft.client.Minecraft;

/** Hold the zoom key (default C). Implemented by temporarily lowering the FOV option. */
public class ZoomModule extends Module {
    private Integer saved = null;

    public ZoomModule() { super("zoom", "Zoom", true, 0, 0); }
    @Override public boolean isHud() { return false; }

    @Override public void tick(Minecraft mc) {
        boolean zooming = ValkyrClient.zoomKey.isDown() && mc.gui.screen() == null;
        if (zooming && saved == null) {
            saved = mc.options.fov().get();
            mc.options.fov().set(30);
        } else if (!zooming && saved != null) {
            mc.options.fov().set(saved);
            saved = null;
        }
    }

    @Override public void onDisable(Minecraft mc) {
        if (saved != null) { mc.options.fov().set(saved); saved = null; }
    }
}
