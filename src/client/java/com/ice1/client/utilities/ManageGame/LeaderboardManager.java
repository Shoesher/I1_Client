package com.ice1.client.utilities.ManageGame;

import com.ice1.client.constants.Formatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ARGB;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LeaderboardManager {
    private static LeaderboardManager board = null;
    Minecraft client = Minecraft.getInstance();
    public int finalPos = 1;
    private final Map<String, Integer> latestLapByUser = new LinkedHashMap<>();
    private final Map<String, Long> lapTimestampByUser = new LinkedHashMap<>(); // NEW: tiebreaker

    private final Pattern pattern = Pattern.compile(
            "<([^>]+)>\\s*" + Pattern.quote(Formatting.PREFIX) + Pattern.quote(Formatting.SEPERATOR) + "(\\d+)"
    );

    private LeaderboardManager(){}

    public void parseLapData(String rawMessage){
        Matcher matcher = pattern.matcher(rawMessage);
        if(!matcher.find()) return;

        String player = matcher.group(1);
        int lapCount = Integer.parseInt(matcher.group(2));

        latestLapByUser.put(player, lapCount);
        lapTimestampByUser.put(player, System.currentTimeMillis());
        updateLeaderboard();
    }

    public void recordSelfLap(String player, int lap){
        latestLapByUser.put(player, lap);
        lapTimestampByUser.put(player, System.currentTimeMillis());
        updateLeaderboard();
    }

    private void updateLeaderboard(){
        String selfUsername = client.getUser().getName();
        Integer userLap = latestLapByUser.get(selfUsername);
        if(userLap == null) return;

        Long selfTimestamp = lapTimestampByUser.get(selfUsername);
        if (selfTimestamp == null) return;

        int aheadCount = 0;
        for(Map.Entry<String, Integer> entry : latestLapByUser.entrySet()){
            String otherPlayer = entry.getKey();
            if(otherPlayer.equals(selfUsername)) continue;

            int otherLap = entry.getValue();
            long otherTimestamp = lapTimestampByUser.get(otherPlayer);

            boolean isAhead = otherLap > userLap || (otherLap == userLap && otherTimestamp < selfTimestamp);

            if(isAhead){
                aheadCount++;
            }
        }
        finalPos = 1 + aheadCount;
    }

    public void clearLapLogs(){
        latestLapByUser.clear();
        lapTimestampByUser.clear();
        finalPos = 1;
    }

    //Display
    public void displayLeaderboard(GuiGraphicsExtractor graphics){
        //style
        drawPanel(graphics);
    }

    private void drawPanel(GuiGraphicsExtractor graphics){
        String username = client.getUser().getName();
        String posText = String.valueOf(finalPos);
        String lapText = LapManager.getInstance().playerLaps + "/" + LapManager.getInstance().targetLaps;

        int panelX = 10;
        int panelY = 10;
        int panelHeight = 20;
        int posBoxWidth = 24;
        int nameBoxWidth = client.font.width(username) + 20;

        int lapFractionWidth = client.font.width(lapText);
        int timerGap = 14;
        int estimatedTimerWidth = client.font.width("Lap 0:00") + 10;
        int lapBoxWidth = lapFractionWidth + timerGap + estimatedTimerWidth + 16;

        int accentColor = getPositionAccentColor(finalPos);
        int nameBg = ARGB.color(120, 10, 10, 14);
        int lapBg = ARGB.color(150, 0, 0, 0);

        int nameX = panelX + posBoxWidth;
        int lapX = nameX + nameBoxWidth;

        graphics.fill(panelX, panelY, nameX, panelY + panelHeight, accentColor);
        graphics.fill(nameX, panelY, lapX, panelY + panelHeight, nameBg);
        graphics.fill(lapX, panelY, lapX + lapBoxWidth, panelY + panelHeight, lapBg);
        graphics.fill(panelX, panelY + panelHeight, lapX + lapBoxWidth, panelY + panelHeight + 2, accentColor);

        graphics.text(client.font, posText, panelX + (posBoxWidth / 2) - (client.font.width(posText) / 2), panelY + 6, ARGB.color(255, 20, 20, 20));
        graphics.text(client.font, username, nameX + 8, panelY + 6, ARGB.color(255, 255, 255, 255));
        graphics.text(client.font, lapText, lapX + 8, panelY + 6, ARGB.color(255, 255, 255, 255));

        int timerX = lapX + 8 + lapFractionWidth + timerGap;
        LapManager.getInstance().startTimer(graphics, client.getDeltaTracker(), timerX, panelY + 6);
    }

    private int getPositionAccentColor(int pos){
        switch (pos) {
            case 1: return ARGB.color(255, 255, 215, 0);
            case 2: return ARGB.color(255, 200, 200, 200);
            case 3: return ARGB.color(255, 205, 127, 50);
            default: return ARGB.color(255, 210, 30, 30);
        }
    }

    public static LeaderboardManager getInstance(){
        if(board == null){
            board = new LeaderboardManager();
        }
        return board;
    }
}
