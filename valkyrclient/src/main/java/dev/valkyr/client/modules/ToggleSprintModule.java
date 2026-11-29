package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import net.minecraft.client.Minecraft;

public class ToggleSprintModule extends Module {
    public ToggleSprintModule() { super("togglesprint", "Toggle Sprint", true, 0, 0); }
    @Override public boolean isHud() { return false; }

    @Override public void tick(Minecraft mc) {
        if (mc.gui.screen() == null && mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()) {
            mc.options.keySprint.setDown(true);
        }
    }
}
