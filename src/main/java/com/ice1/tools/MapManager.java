package com.ice1.tools;

public class MapManager {
    private static MapManager map = null;

    public static MapManager getInstance(){
        if(map == null){
            map = new MapManager();
        }
        return map;
    }
}
