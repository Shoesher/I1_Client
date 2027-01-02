package com.ice1.client.utilities.ManageGame;

import com.ice1.I1;
import com.ice1.client.I1Client;
import com.ice1.client.constants.Formatting;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.Block;
import com.ice1.client.constants.BlocksMap;
import java.util.Timer;
import java.util.concurrent.atomic.AtomicBoolean;

public class LapManager {
    private static LapManager laps = null;

    public int playerLaps = 0;
    public int targetLaps = 0;
    private final Minecraft client = Minecraft.getInstance();
    private final BlocksMap mainBlockMap = BlocksMap.getInstance();
    private final LocationManager locator = LocationManager.getInstance();
    private final ScoreManager score = ScoreManager.getInstance();
    private final LeaderboardManager board = LeaderboardManager.getInstance();
    //The horse elevates the player by more than one block
    private Block standingBlock;
    private Block cachedBlock;
    private final AtomicBoolean isOnCooldown = new AtomicBoolean(false);
    private final Timer timer = new Timer();
    private final int targetTicks = 100;
    private int ticksCounter = targetTicks + 1;
    public boolean timerActive = false;
    private String time = "0:00";

    public String getLapData(){
        //Construct a message which includes all major race data
        String username = client.getUser().getName();
        return Formatting.PREFIX + Formatting.SEPERATOR + playerLaps;
    }

    private String getFinishData(){
        return Formatting.PREFIX + Formatting.SEPERATOR + (targetLaps + 1);
    }

    private void lapCooldownManager(){
        //flips a variable based on timing
        if(ticksCounter > targetTicks){
            isOnCooldown.set(false);
        }
        else{
            isOnCooldown.set(true);
        }
    }

    private void blockLapCounter(){
        ticksCounter++;
        targetLaps = mainBlockMap.raceBlocks.get(standingBlock);
        if (getValidBlock() && !isOnCooldown.get()){
            if(playerLaps < targetLaps) {
                //index player lap
                playerLaps += 1;
                ticksCounter = 0;
                timerActive = true;
                cacheBlock();
                client.getConnection().sendChat(getLapData());
                client.getConnection().sendChat(time);
                board.recordSelfLap(client.getUser().getName(), playerLaps);
                ClientPlayNetworking.send(new I1.LapPayload(playerLaps));   //send laps to the server
                ClientPlayNetworking.send(new I1.FinishPayload(false));
            }
            else{
                //post race cooldown
                ticksCounter = 0;
                isOnCooldown.set(true);
                client.getConnection().sendChat(getFinishData());
                client.getConnection().sendChat(time);
                board.recordSelfLap(client.getUser().getName(), targetLaps + 1);
                //score.calcPoints(board.finalPos, cachedBlock);
                locator.teleportLobby();
                //score.displayPoints();
                resetLapCounter();
                //tell server race is done
                ClientPlayNetworking.send(new I1.FinishPayload(true));
            }
        }
    }

    private void resetLapCounter(){
        //resets everything to the original starting point for the next race
        playerLaps = 0;
        targetLaps = 0;
        board.clearLapLogs();
        timerActive = false;
        isOnCooldown.set(false);
        time = "0:00";
    }

    public void resetLapsManual(){
        if(I1Client.resetKey.consumeClick()){
            resetLapCounter();
            ClientPlayNetworking.send(new I1.LapPayload(0));
        }
    }

    public void startTimer(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, int drawX, int drawY){
        String text = "Lap 0:00.000";

        if(timerActive){
            // 1 tick = 50 ms; the partial tick fills in the time between ticks
            float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
            long totalMillis = (long) ((ticksCounter + partialTick) * 50);

            long minutes = totalMillis / 60000;
            long seconds = (totalMillis / 1000) % 60;
            long millis = totalMillis % 1000;

            text = String.format("Lap %d:%02d.%03d", minutes, seconds, millis);
            time = text;
        }

        graphics.text(client.font, text, drawX, drawY, ARGB.color(255, 248, 205, 2));
    }

    public boolean getValidBlock(){
        boolean onValidBlock = false;
        BlockPos targetBlock = client.player.blockPosition();
        standingBlock = client.level.getBlockState(targetBlock).getBlock();
        return mainBlockMap.raceBlocks.containsKey(standingBlock);
    }

    private void cacheBlock(){
        BlockPos targetBlock = client.player.blockPosition().below(1);
        cachedBlock = client.level.getBlockState(targetBlock).getBlock();
    }

    //run periodically
    public void runLapCounter(){
        ticksCounter++;
        lapCooldownManager();
        if(!getValidBlock()){
            return;
        }
        blockLapCounter();
    }

    public static LapManager getInstance(){
        if(laps == null){
            laps = new LapManager();
        }
        return laps;
    }

    public Timer getTimer() {
        return timer;
    }
}