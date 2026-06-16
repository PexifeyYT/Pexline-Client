package com.pexifey.pexlineclient.module.modules.hud;

import com.pexifey.pexlineclient.module.Category;
import com.pexifey.pexlineclient.module.Module;
import com.pexifey.pexlineclient.settings.BooleanSetting;
import com.pexifey.pexlineclient.settings.SliderSetting;
import com.pexifey.pexlineclient.util.FontUtil;
import com.pexifey.pexlineclient.util.RenderUtil;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class ScoreboardModule extends Module {

    private final BooleanSetting background  = new BooleanSetting("Background",   "Draw panel background", true);
    private final SliderSetting  maxEntries  = new SliderSetting ("Max Entries",  "Max entries to show", 5, 1, 15, 1);

    public ScoreboardModule() {
        super("Scoreboard", "Custom scoreboard overlay", Category.HUD, false);
        addSetting(background);
        addSetting(maxEntries);
        setX(5);
        setY(300);
    }

    @Override
    public void onRender(ScaledResolution res) {
        if (mc.theWorld == null) return;

        Scoreboard sb = mc.theWorld.getScoreboard();
        ScoreObjective obj = sb.getObjectiveInDisplaySlot(1); // sidebar
        if (obj == null) return;

        Collection<Score> scores = sb.getSortedScores(obj);
        if (scores == null || scores.isEmpty()) return;

        List<Score> scoreList = new ArrayList<>(scores);
        // Scores are sorted ascending; we want descending (highest first)
        Collections.reverse(scoreList);

        int maxE = maxEntries.getValueI();
        if (scoreList.size() > maxE) {
            scoreList = scoreList.subList(0, maxE);
        }

        int x = getX();
        int y = getY();
        int rowH = 13;
        int panelW = 120;

        String title = obj.getDisplayName();
        int titleW = FontUtil.getStringWidth(title) + 8;
        if (titleW > panelW) panelW = titleW;

        // Compute max row width
        for (Score sc : scoreList) {
            String entry = sc.getPlayerName() + ": " + sc.getScorePoints();
            int ew = FontUtil.getStringWidth(entry) + 8;
            if (ew > panelW) panelW = ew;
        }

        int panelH = rowH + scoreList.size() * rowH + 2;

        if (background.getValue()) {
            RenderUtil.drawRoundedRect(x, y, panelW, panelH, 3, 0xCC16213E);
            RenderUtil.drawBorder(x, y, panelW, panelH, 1, 0xFFAA88FF);
        }

        // Title row
        RenderUtil.drawRect(x, y, panelW, rowH, 0x66AA88FF);
        FontUtil.drawCenteredString(title, x + panelW / 2, y + (rowH - FontUtil.getFontHeight()) / 2, 0xFFFFFFFF);

        for (int i = 0; i < scoreList.size(); i++) {
            Score sc = scoreList.get(i);
            String entry = sc.getPlayerName() + ": " + sc.getScorePoints();
            int ry = y + rowH + i * rowH;
            if (i % 2 == 0) {
                RenderUtil.drawRect(x, ry, panelW, rowH, 0x22FFFFFF);
            }
            FontUtil.drawStringWithShadow(entry, x + 4, ry + (rowH - FontUtil.getFontHeight()) / 2, 0xFFDDCCFF);
        }
    }

    @Override
    public int getWidth()  { return 120; }
    @Override
    public int getHeight() { return 13 + maxEntries.getValueI() * 13 + 2; }
}
