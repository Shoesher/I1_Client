package com.ice1.client.utilities.ManageGame;

import com.ice1.client.constants.BlocksMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.Block;

public class ScoreManager {
    private final Minecraft client = Minecraft.getInstance();
    private static ScoreManager score = null;
    private int playerPoints = 0;

    public void calcPoints(int finalPos, Block finishMaterial){
        //Get base points and add multiplier
        double calcedPoints = (BlocksMap.getInstance().pointMap.get(finalPos))*(BlocksMap.getInstance().pointsMultipliers.get(finishMaterial));
        playerPoints = (int) calcedPoints;
    }

    public void displayPoints(){
        client.getConnection().sendCommand("scoreboard players add " + client.getUser().getName() + " Points " + playerPoints);
    }

    public static ScoreManager getInstance(){
        if(score == null){
            score = new ScoreManager();
        }
        return score;
    }
}
