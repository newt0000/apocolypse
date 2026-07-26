package com.canvaswrite.ycs.apocolypse;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

public class LightLevelChecker {

    public int getBlockLightLevel(Location location) {
        World world = location.getWorld();
        if (world != null) {
            Block block = world.getBlockAt(location);
            return block.getLightLevel();
        } else {
            // Handle if the world is null (this should not happen in normal circumstances)
            return 0;
        }
    }
}
