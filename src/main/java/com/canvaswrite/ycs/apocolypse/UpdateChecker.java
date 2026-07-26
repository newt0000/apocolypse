package com.canvaswrite.ycs.apocolypse;


import org.bukkit.Bukkit;

import java.io.IOException;
import java.net.URL;
import java.util.Scanner;
import java.util.function.Consumer;
import java.io.InputStream;
public class UpdateChecker {
    private Apocolypse plugin;
    private int resourceID;

    public UpdateChecker(Apocolypse plugin, int resourceID) {
        this.plugin = plugin;
        this.resourceID = resourceID;
    }

    public void getLatestVersion(Consumer<String> consumer) {
        Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () -> {
            try (InputStream inputStream = new URL("https://api.spigotmc.org/legacy/update.php?resource=" + this.resourceID).openStream();
                 Scanner scanner = new Scanner(inputStream)) {
                if(scanner.hasNext()) {
                    consumer.accept(scanner.next());
                }
            } catch (IOException exception) {
                plugin.getLogger().info("[WorldPoints] Could not find any updates, exception log:" + exception.getMessage());
            }
        });
    }
}

/* put this in on enable
new UpdateChecker(this,114990).getLatestVersion(version -> {
            if(this.getDescription().getVersion().equalsIgnoreCase(version)) {
                plugin.getLogger().info("[WorldPoints] Plugin up to date!");
                Bukkit.broadcastMessage("§b[WorldPoints] §aPlugin up to date! version: §6"+version);
            } else {
                plugin.getLogger().warning("[WorldPoints] Plugin has an update available!");
                Bukkit.broadcastMessage("§b[WorldPoints] §cPlugin has an update available! version: §6"+version);
            }
        });
 */