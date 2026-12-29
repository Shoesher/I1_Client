package com.ice1.constants;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;

public class RaceMap {
    private static RaceMap race = null;

    //RaceID map
    public Map<Block, Integer> isReverse = Map.ofEntries(
            Map.entry(Blocks.GLAZED_TERRACOTTA.cyan(), 4), //beach 1
            Map.entry(Blocks.CHISELED_SULFUR, 4), //desert 1
            Map.entry(Blocks.CHISELED_CINNABAR, 4), //mountain 1

            Map.entry(Blocks.DEEPSLATE_COPPER_ORE, 6), //beach 2
            Map.entry(Blocks.COPPER_BULB.waxed().oxidized(), 6), //desert 2
            Map.entry(Blocks.GLAZED_TERRACOTTA.orange(), 6), //mountain 2

            Map.entry(Blocks.WET_SPONGE, 7), //desert reverse
            Map.entry(Blocks.CHISELED_COPPER.waxed().weathered(), 8), //beach 3
            Map.entry(Blocks.GILDED_BLACKSTONE, 7), //mountain reverse
            Map.entry(Blocks.NETHER_QUARTZ_ORE, 7), //beach reverse

            Map.entry(Blocks.REINFORCED_DEEPSLATE, 8), //desert 3
            Map.entry(Blocks.DEEPSLATE_EMERALD_ORE, 8), //mountain 3
            Map.entry(Blocks.CHISELED_RESIN_BRICKS, 8) //beach 4
    );

    private final BlockPos desertFCoords= new BlockPos(286, 8, 648);
    private final BlockPos desertRCoords= new BlockPos(286, 8, 652);

    private final BlockPos beachFCoords= new BlockPos(311, 8, 42);
    private final BlockPos beachRCoords= new BlockPos(308, 8, 42);

    private final BlockPos mountainFCoords= new BlockPos(680, 8, 257);
    private final BlockPos mountainRCoords= new BlockPos(680, 8, 654);

    //constructor with objects
    public Map<String, BlockPos> sourceBlocks = Map.ofEntries(
            Map.entry("beachF", beachFCoords),
            Map.entry("beachR", beachRCoords),
            Map.entry("desertF", desertFCoords),
            Map.entry("desertR", desertRCoords),
            Map.entry("mountainF", mountainFCoords),
            Map.entry("mountainR", mountainRCoords)
    );

    public static RaceMap getInstance(){
        if(race == null){
            race = new RaceMap();
        }
        return race;
    }
}
