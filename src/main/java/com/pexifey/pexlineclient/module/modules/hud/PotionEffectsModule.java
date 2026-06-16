package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class PotionEffectsModule extends Module {

    private final BooleanSetting showAmplifier = new BooleanSetting("Show Amplifier", "Show effect level",    true);
    private final BooleanSetting showDuration  = new BooleanSetting("Show Duration",  "Show time remaining",  true);
    private final BooleanSetting compact       = new BooleanSetting("Compact",        "Compact single-line display", false);

    public PotionEffectsModule() {
        super("Potion Effects", "Shows active potion effects", Category.HUD, false);
        addSetting(showAmplifier);
        addSetting(showDuration);
        addSetting(compact);
        setX(5);
        setY(220);
    }

    @Override
    public void onRender(ScaledResolution res) {
        if (mc.thePlayer == null) return;

        Collection<PotionEffect> effects = mc.thePlayer.getActivePotionEffects();
        if (effects == null || effects.isEmpty()) return;

        List<PotionEffect> list = new ArrayList<>(effects);
        int x = getX();
        int y = getY();
        int rowH = compact.getValue() ? 12 : 14;

        for (int i = 0; i < list.size(); i++) {
            PotionEffect effect = list.get(i);
            int pid = effect.getPotionID();
            if (pid < 0 || pid >= Potion.potionTypes.length) continue;
            Potion potion = Potion.potionTypes[pid];
            if (potion == null) continue;

            String name = potion.getName();
            // Translate potion name (strip "potion.effect." prefix if present)
            if (name.startsWith("potion.")) {
                name = name.substring(name.lastIndexOf('.') + 1);
                name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            }

            StringBuilder sb = new StringBuilder(name);
            if (showAmplifier.getValue() && effect.getAmplifier() > 0) {
                sb.append(" ").append(effect.getAmplifier() + 1);
            }
            if (showDuration.getValue()) {
                int secs = effect.getDuration() / 20;
                int mm = secs / 60;
                int ss = secs % 60;
                sb.append(" ").append(String.format("%d:%02d", mm, ss));
            }

            String text = sb.toString();
            int ry = y + i * rowH;
            int w  = FontUtil.getStringWidth(text) + 8;

            // Background per row
            RenderUtil.drawRoundedRect(x, ry, w, rowH - 1, 2, 0xCC16213E);
            RenderUtil.drawBorder(x, ry, w, rowH - 1, 1, 0x66AA88FF);

            // Color by potion type
            int potCol = potion.getLiquidColor();
            int alpha  = 0xFF;
            int textCol = (alpha << 24) | (potCol & 0x00FFFFFF);

            FontUtil.drawStringWithShadow(text, x + 4, ry + (rowH - 1 - FontUtil.getFontHeight()) / 2, textCol);
        }
    }

    @Override
    public int getWidth()  { return 120; }
    @Override
    public int getHeight() {
        if (mc.thePlayer == null) return 14;
        int cnt = mc.thePlayer.getActivePotionEffects().size();
        return Math.max(1, cnt) * (compact.getValue() ? 12 : 14);
    }
}
