package com.ice1.client.utilities.ManageGame;

import com.ice1.client.constants.Formatting;
import net.minecraft.client.Minecraft;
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

    public static LeaderboardManager getInstance(){
        if(board == null){
            board = new LeaderboardManager();
        }
        return board;
    }
}
