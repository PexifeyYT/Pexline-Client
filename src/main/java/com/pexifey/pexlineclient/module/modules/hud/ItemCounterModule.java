package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.ColorSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemCounterModule extends Module {

    private final BooleanSetting showLabel  = new BooleanSetting("Show Label",  "Show item name label", true);
    private final BooleanSetting background = new BooleanSetting("Background",  "Draw background",      true);
    private final ColorSetting   color      = new ColorSetting  ("Color",       "Text color", 170, 136, 255, 255);

    public ItemCounterModule() {
        super("Item Counter", "Shows count of held item across inventory", Category.HUD, false);
        addSetting(showLabel);
        addSetting(background);
        addSetting(color);
        setX(5);
        setY(200);
    }

    @Override
    public void onRender(ScaledResolution res) {
        if (mc.thePlayer == null) return;

        ItemStack held = mc.thePlayer.inventory.getCurrentItem();
        if (held == null) {
            return;
        }

        Item heldItem = held.getItem();
        int heldMeta  = held.getMetadata();
        int count     = 0;

        // Count in hotbar (slots 0-8) and main inventory (slots 9-35)
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.thePlayer.inventory.mainInventory[i];
            if (stack != null && stack.getItem() == heldItem && stack.getMetadata() == heldMeta) {
                count += stack.stackSize;
            }
        }

        String itemName = held.getDisplayName();
        String text;
        if (showLabel.getValue()) {
            text = "x" + count + " " + itemName;
        } else {
            text = "x" + count;
        }

        int x = getX();
        int y = getY();
        int w = FontUtil.getStringWidth(text) + 8;
        int h = 14;

        if (background.getValue()) {
            RenderUtil.drawRoundedRect(x, y, w, h, 3, 0xCC000000);
            RenderUtil.drawBorder(x, y, w, h, 1, color.getRGB());
        }

        FontUtil.drawStringWithShadow(text, x + 4, y + 3, color.getRGB());
    }

    @Override
    public int getWidth()  { return 90; }
    @Override
    public int getHeight() { return 14; }
}
