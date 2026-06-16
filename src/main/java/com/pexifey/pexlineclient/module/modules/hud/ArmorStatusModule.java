package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public class ArmorStatusModule extends Module {

    private final BooleanSetting showIcons      = new BooleanSetting("Show Icons",      "Show armor piece name", true);
    private final BooleanSetting showDurability = new BooleanSetting("Show Durability", "Show durability bars",  true);

    // Slot name labels: index 3=Helmet, 2=Chest, 1=Legs, 0=Boots
    private static final String[] SLOT_LABELS = {"Boots", "Legs", "Chest", "Helmet"};

    public ArmorStatusModule() {
        super("Armor Status", "Shows armor durability", Category.HUD, false);
        addSetting(showIcons);
        addSetting(showDurability);
        setX(5);
        setY(150);
    }

    @Override
    public void onRender(ScaledResolution res) {
        if (mc.thePlayer == null) return;

        ItemStack[] armor = mc.thePlayer.inventory.armorInventory;
        int x = getX();
        int y = getY();
        int barW = 60;
        int rowH = 13;

        int drawn = 0;
        // Draw from helmet (3) down to boots (0)
        for (int slot = 3; slot >= 0; slot--) {
            ItemStack stack = armor[slot];
            if (stack == null) continue;

            int ry = y + drawn * rowH;

            String label = showIcons.getValue() ? SLOT_LABELS[slot] : "";

            if (showDurability.getValue() && stack.isItemStackDamageable()) {
                int maxDur = stack.getMaxDamage();
                int curDur = maxDur - stack.getItemDamage();
                float pct   = (float) curDur / maxDur;

                // Bar color: green -> yellow -> red
                int barColor;
                if (pct > 0.6f) {
                    barColor = 0xFF55FF55;
                } else if (pct > 0.3f) {
                    barColor = 0xFFFFFF55;
                } else {
                    barColor = 0xFFFF5555;
                }

                int filledW = (int)(barW * pct);

                // Background
                RenderUtil.drawRoundedRect(x, ry, barW + (label.isEmpty() ? 0 : FontUtil.getStringWidth(label) + 4), rowH - 1, 2, 0xCC000000);

                // Bar bg
                RenderUtil.drawRect(x + 2, ry + 3, barW, 4, 0xFF333333);
                // Bar fill
                if (filledW > 0) RenderUtil.drawRect(x + 2, ry + 3, filledW, 4, barColor);

                int textX = x + barW + 6;
                if (!label.isEmpty()) {
                    FontUtil.drawStringWithShadow(label, textX, ry + 2, 0xFFDDCCFF);
                }
            } else {
                // Just show label
                int w = FontUtil.getStringWidth(label) + 8;
                RenderUtil.drawRoundedRect(x, ry, w, rowH - 1, 2, 0xCC000000);
                if (!label.isEmpty()) {
                    FontUtil.drawStringWithShadow(label, x + 4, ry + 2, 0xFFDDCCFF);
                }
            }

            drawn++;
        }

        if (drawn == 0) {
            FontUtil.drawStringWithShadow("No Armor", x + 4, y + 3, 0xFF888888);
        }
    }

    @Override
    public int getWidth()  { return 70 + FontUtil.getStringWidth("Helmet") + 4; }
    @Override
    public int getHeight() { return 4 * 13; }
}
