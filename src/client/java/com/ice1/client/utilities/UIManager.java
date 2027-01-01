package com.ice1.client.utilities;

import com.ice1.client.utilities.ManageGame.CamManager;
import com.ice1.client.utilities.ManageGame.LapManager;
import com.ice1.client.utilities.ManageGame.LeaderboardManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;

import java.util.List;

public class UIManager {
    private static UIManager ui = null;

    Minecraft client = Minecraft.getInstance();
    private List<String> rankings = null;

    public void setRankings(List<String> names){
        rankings = names;
    }

    //Display
    public void displayLeaderboard(GuiGraphicsExtractor graphics){
        //style
        drawPanel(graphics);
        drawCam(graphics);
        drawLeaderboard(graphics);
    }

    private void drawCam(GuiGraphicsExtractor graphics){
        if(CamManager.getInstance().camActive){
            String label = "Active";
            int dotSize = 6;
            int boxWidth = 8 + dotSize + 6 + client.font.width(label) + 8;
            int boxHeight = 20;
            int x = graphics.guiWidth() - boxWidth - 10;
            int y = 10;

            graphics.fill(x, y, x + boxWidth, y + boxHeight, ARGB.color(150, 0, 0, 0));

            // flashing red dot (two overlapping rects give it rounded corners)
            if((System.currentTimeMillis() / 500) % 2 == 0){
                int red = ARGB.color(255, 255, 30, 30);
                int dotX = x + 8;
                int dotY = y + 7;
                graphics.fill(dotX + 1, dotY, dotX + dotSize - 1, dotY + dotSize, red);
                graphics.fill(dotX, dotY + 1, dotX + dotSize, dotY + dotSize - 1, red);
            }

            graphics.text(client.font, label, x + 8 + dotSize + 6, y + 6, ARGB.color(255, 255, 255, 255));
        }
    }

    private void drawPanel(GuiGraphicsExtractor graphics){
        String username = client.getUser().getName();
        String posText = String.valueOf(LeaderboardManager.getInstance().finalPos);
        String lapText = LapManager.getInstance().playerLaps + "/" + LapManager.getInstance().targetLaps;

        int panelX = 10;
        int panelY = 10;
        int panelHeight = 20;
        int posBoxWidth = 24;
        int nameBoxWidth = client.font.width(username) + 20;

        int lapFractionWidth = client.font.width(lapText);
        int timerGap = 14;
        int estimatedTimerWidth = client.font.width("Lap 00:00.000");
        int lapBoxWidth = lapFractionWidth + timerGap + estimatedTimerWidth + 16;

        int accentColor = getPositionAccentColor(LeaderboardManager.getInstance().finalPos);
        int nameBg = ARGB.color(120, 10, 10, 14);
        int lapBg = ARGB.color(150, 0, 0, 0);

        assert client.player.getVehicle() != null;
        double speed = VehicleManager.getInstance().getVel(client.player.getVehicle());
        String speedText = String.valueOf(Math.round(Math.abs(speed)));
        String speedUnit = "m/s";

        // fixed widths so the panel doesn't jitter as the speed changes
        int speedNumberWidth = client.font.width("888");
        int speedBoxWidth = speedNumberWidth + 4 + client.font.width(speedUnit) + 16;

        int nameX = panelX + posBoxWidth;
        int lapX = nameX + nameBoxWidth;
        int speedX = lapX + lapBoxWidth;
        int panelRight = speedX + speedBoxWidth;

        graphics.fill(panelX, panelY, nameX, panelY + panelHeight, accentColor);
        graphics.fill(nameX, panelY, lapX, panelY + panelHeight, nameBg);
        graphics.fill(lapX, panelY, lapX + lapBoxWidth, panelY + panelHeight, lapBg);
        graphics.fill(speedX, panelY, panelRight, panelY + panelHeight, lapBg);
        graphics.fill(speedX, panelY + 4, speedX + 1, panelY + panelHeight - 4, ARGB.color(90, 255, 255, 255)); // divider
        graphics.fill(panelX, panelY + panelHeight, panelRight, panelY + panelHeight + 2, accentColor);

        graphics.text(client.font, posText, panelX + (posBoxWidth / 2) - (client.font.width(posText) / 2), panelY + 6, ARGB.color(255, 20, 20, 20));
        graphics.text(client.font, username, nameX + 8, panelY + 6, ARGB.color(255, 255, 255, 255));
        graphics.text(client.font, lapText, lapX + 8, panelY + 6, ARGB.color(255, 255, 255, 255));

        // speed, right-aligned against the unit
        int speedRight = speedX + 8 + speedNumberWidth;
        graphics.text(client.font, speedText, speedRight - client.font.width(speedText), panelY + 6, ARGB.color(255, 255, 255, 255));
        graphics.text(client.font, speedUnit, speedRight + 4, panelY + 6, ARGB.color(255, 150, 150, 150));

        int timerX = lapX + 8 + lapFractionWidth + timerGap;
        LapManager.getInstance().startTimer(graphics, client.getDeltaTracker(), timerX, panelY + 6);
    }

    private void drawLeaderboard(GuiGraphicsExtractor graphics){
        if(rankings == null || rankings.isEmpty()) return; // blank

        int x = 10;
        int y = 38; // just below the top panel
        int rowHeight = 14;
        int posBoxWidth = 24;

        int nameWidth = 0;
        for(String name : rankings){
            nameWidth = Math.max(nameWidth, client.font.width(name));
        }
        int right = x + posBoxWidth + nameWidth + 16;

        for(int i = 0; i < rankings.size(); i++){
            String name = rankings.get(i);
            String pos = String.valueOf(i + 1);
            int rowY = y + i * rowHeight;
            boolean isMe = name.equals(client.getUser().getName());

            graphics.fill(x, rowY, x + posBoxWidth, rowY + rowHeight, getPositionAccentColor(i + 1));
            graphics.fill(x + posBoxWidth, rowY, right, rowY + rowHeight,
                    ARGB.color(isMe ? 200 : 120, 10, 10, 14));

            graphics.text(client.font, pos, x + (posBoxWidth - client.font.width(pos)) / 2, rowY + 3,
                    ARGB.color(255, 20, 20, 20));
            graphics.text(client.font, name, x + posBoxWidth + 8, rowY + 3,
                    ARGB.color(255, 255, 255, 255));
        }
    }

    private int getPositionAccentColor(int pos){
        return switch (pos) {
            case 1 -> ARGB.color(255, 255, 215, 0);
            case 2 -> ARGB.color(255, 200, 200, 200);
            case 3 -> ARGB.color(255, 205, 127, 50);
            default -> ARGB.color(255, 210, 30, 30);
        };
    }

    public static UIManager getInstance(){
        if(ui == null){
            ui = new UIManager();
        }
        return ui;
    }
}