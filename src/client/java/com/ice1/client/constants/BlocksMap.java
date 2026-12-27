package com.ice1.client.constants;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BlocksMap {
    private static BlocksMap blockConstants = null;

    //key = finishline material based on race
    //value= # laps

    public Map<Block, Integer> raceBlocks = Map.ofEntries(
            Map.entry(Blocks.GLAZED_TERRACOTTA.cyan(), 3), //city 1
            Map.entry(Blocks.COPPER_GRATE.waxed().weathered(), 3), //snow 1
            Map.entry(Blocks.GLAZED_TERRACOTTA.pink(), 3), //jp 1
            Map.entry(Blocks.CHISELED_SULFUR, 3), //medieval 1
            Map.entry(Blocks.CHISELED_CINNABAR, 3), //jungle 1
            Map.entry(Blocks.DEEPSLATE_COPPER_ORE, 8), //highway 1

            Map.entry(Blocks.COPPER_BULB.waxed().oxidized(), 4), //medieval 2
            Map.entry(Blocks.GLAZED_TERRACOTTA.orange(), 4), //city 2
            Map.entry(Blocks.WET_SPONGE, 4), //jungle 2
            Map.entry(Blocks.CHISELED_COPPER.waxed().weathered(), 4), //jp 2
            Map.entry(Blocks.GILDED_BLACKSTONE, 2), //big
            Map.entry(Blocks.NETHER_QUARTZ_ORE, 1) //quali
    );

    public Map<Block, Double> pointsMultipliers = Map.ofEntries(
            Map.entry(Blocks.GLAZED_TERRACOTTA.cyan(), 0.9), //city 1
            Map.entry(Blocks.COPPER_GRATE.waxed().weathered(), 1.0), //snow 1
            Map.entry(Blocks.GLAZED_TERRACOTTA.pink(), 1.1), //jp 1
            Map.entry(Blocks.CHISELED_SULFUR, 1.2), //medieval 1
            Map.entry(Blocks.CHISELED_CINNABAR, 1.3), //jungle 1
            Map.entry(Blocks.DEEPSLATE_COPPER_ORE, 0.85), //highway 1

            Map.entry(Blocks.COPPER_BULB.waxed().oxidized(), 1.45), //medieval 2
            Map.entry(Blocks.GLAZED_TERRACOTTA.orange(), 1.55), //city 2
            Map.entry(Blocks.WET_SPONGE, 1.65), //jungle 2
            Map.entry(Blocks.CHISELED_COPPER.waxed().weathered(), 1.9), //jp 2
            Map.entry(Blocks.GILDED_BLACKSTONE, 2.35), //big
            Map.entry(Blocks.NETHER_QUARTZ_ORE, 0.0) //quali
    );

    public List<Block> pitRaces = List.of(Blocks.GLAZED_TERRACOTTA.cyan(), Blocks.GLAZED_TERRACOTTA.orange(), Blocks.GLAZED_TERRACOTTA.pink(), Blocks.CHISELED_COPPER.waxed().weathered());

    public Map<Integer, Integer> pointMap = new HashMap<>(
            Map.ofEntries(
                    Map.entry(0,0),
                    Map.entry(1, 120),
                    Map.entry(2, 102),
                    Map.entry(3, 84),
                    Map.entry(4, 70),
                    Map.entry(5, 58),
                    Map.entry(6, 48),
                    Map.entry(7, 40),
                    Map.entry(8, 32),
                    Map.entry(9, 26),
                    Map.entry(10, 20),
                    Map.entry(11, 16),
                    Map.entry(12, 12)
            )
    );

    public static BlocksMap getInstance(){
        if(blockConstants == null){
            blockConstants = new BlocksMap();
        }
        return blockConstants;
    }
}
