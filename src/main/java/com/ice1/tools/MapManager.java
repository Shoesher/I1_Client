package com.ice1.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;

public class MapManager {
    private static MapManager map = null;

    public static MapManager getInstance(){
        if(map == null){
            map = new MapManager();
        }
        return map;
    }
}
