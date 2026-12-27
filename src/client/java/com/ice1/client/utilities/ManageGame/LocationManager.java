package com.ice1.client.utilities.ManageGame;

import com.ice1.client.constants.Locations;
import net.minecraft.client.Minecraft;

public class LocationManager {
    private static LocationManager locator = null;
    Minecraft client = Minecraft.getInstance();

    public void teleportLobby(){
        client.getConnection().sendCommand("teleport " + Locations.lobbyX + " " + Locations.lobbyY + " " + Locations.lobbyZ);
    }

    public static LocationManager getInstance(){
        if(locator == null){
            locator = new LocationManager();
        }
        return locator;
    }
}
