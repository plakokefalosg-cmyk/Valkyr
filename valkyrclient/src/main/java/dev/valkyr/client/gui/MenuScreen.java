package dev.valkyr.client.gui;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Mod menu: click a module to toggle it. "Edit HUD" opens the drag editor. */
public class MenuScreen extends Screen {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("valkyr", "textures/gui/logo.png");

    public MenuScreen() { super(Component.literal("Valkyr Client")); }

    @Override protected void init() {
        int cols = 3, bw = 120, bh = 20, gap = 6;
        int totalW = cols * bw + (cols - 1) * gap;
        int x0 = (width - totalW) / 2, y0 = 110, i = 0;
        for (Module m : ValkyrClient.modules.all) {
            int cx = x0 + (i % cols) * (bw + gap), cy = y0 + (i / cols) * (bh + gap);
            addRenderableWidget(Button.builder(label(m), b -> {
                m.toggle(minecraft);
                b.setMessage(label(m));
            }).bounds(cx, cy, bw, bh).build());
            i++;
        }
        int by = y0 + ((i + cols - 1) / cols) * (bh + gap) + 10;
        addRenderableWidget(Button.builder(Component.literal("Edit HUD Layout"),
                b -> minecraft.gui.setScreen(new HudEditorScreen(this)))
                .bounds(width / 2 - 100, by, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 - 100, by + 26, 200, 20).build());
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        new Draw(g, minecraft).texture(LOGO, width / 2 - 62, 4, 124, 100, 372, 300);
    }

    private Component label(Module m) {
        return Component.literal(m.name + ": " + (m.enabled ? "ON" : "OFF"));
    }

    @Override public void onClose() {
        ValkyrClient.modules.save();
        minecraft.gui.setScreen(null);
    }
}
