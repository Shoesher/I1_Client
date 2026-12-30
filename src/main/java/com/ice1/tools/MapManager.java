package com.ice1.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.;
import net.minecraft.world.entity.ai.attributes.Attribute;

import java.util.Map;

public class MapManager {
    private static MapManager map = null;

    public static final Holder<Attribute> laps;

    public static void init(){
        laps = Registry.registerForHolder(
                BuiltInRegistries.ATTRIBUTE,
                ResourceLocation.fromNamespaceAndPath("examplemod", "laps"),
                new RangedAttribute("attribute.name.examplemod.laps", 0.0, 0.0, 1024.0)
                        .setSyncable(true)
        );

    }

    public static MapManager getInstance(){
        if(map == null){
            map = new MapManager();
        }
        return map;
    }
}
