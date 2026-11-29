package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ArmorModule extends Module {
    private static final EquipmentSlot[] SLOTS =
            {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public ArmorModule() { super("armor", "Armor Status", true, 4, 220); }

    @Override public void render(Draw d) {
        int row = 0;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack s = d.mc.player.getItemBySlot(slot);
            if (s.isEmpty()) continue;
            d.item(s, 0, row * 18);
            if (s.isDamageableItem()) {
                String dur = String.valueOf(s.getMaxDamage() - s.getDamageValue());
                d.text(dur, 20, row * 18 + 5, 0xFFFFFFFF);
            }
            row++;
        }
    }
    @Override public int width(Draw d) { return 50; }
    @Override public int height(Draw d) { return 72; }
}
