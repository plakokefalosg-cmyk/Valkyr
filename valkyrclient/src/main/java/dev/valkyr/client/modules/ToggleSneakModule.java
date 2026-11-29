package dev.valkyr.client.modules;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import net.minecraft.client.Minecraft;

/** Press the Toggle Sneak key (default G) to start/stop sneaking without holding shift. */
public class ToggleSneakModule extends Module {
    private boolean sneaking, forced;

    public ToggleSneakModule() { super("togglesneak", "Toggle Sneak", false, 0, 0); }
    @Override public boolean isHud() { return false; }

    @Override public void tick(Minecraft mc) {
        while (ValkyrClient.sneakKey.consumeClick()) sneaking = !sneaking;
        if (sneaking && mc.gui.screen() == null) {
            mc.options.keyShift.setDown(true);
            forced = true;
        } else if (forced) {
            forced = false;
            mc.options.keyShift.setDown(false);
        }
    }

    @Override public void onDisable(Minecraft mc) {
        if (forced) mc.options.keyShift.setDown(false);
        forced = false; sneaking = false;
    }
}
