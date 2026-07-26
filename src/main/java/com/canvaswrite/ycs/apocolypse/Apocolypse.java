package com.canvaswrite.ycs.apocolypse;

import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BellRingEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;



public final class Apocolypse extends JavaPlugin implements Listener {
public int spigID = 116278;
    private Random random = new Random();

public String prefix() {
    return "§e[§6Apocolypse§e]§f ";
}
    private boolean daymessageSent = false;
    private boolean nightmessageSent = false;
public static Apocolypse plugin;
    @Override
    public void onEnable() {
        //todo make more customizable via the config
        plugin = this;
        saveDefaultConfig();
        this.getServer().getPluginManager().registerEvents(this, this);
        // Initialize the map to store mossy cobblestone blocks and their corresponding netherite blocks


        //---- register recipes
        registerRecipes();


            Bukkit.broadcastMessage(prefix()+ColorKey("&7Targetted World: &e&l" + dim().getName()));
        new UpdateChecker(this,spigID).getLatestVersion(version -> {
            String yourVersion = this.getDescription().getVersion();
            if(yourVersion.equalsIgnoreCase(version)) {
                plugin.getLogger().info("[Apocolypse] Plugin up to date!");
                srv("&aPlugin up to date! version: &6"+version);
            } else {
                plugin.getLogger().warning("[Apocolypse] Plugin has an update available!");
  srv("&cPlugin has an update available!\n&c                 current: &6"+yourVersion+"&c new version: &6"+version);
            }
        });
        BukkitScheduler scheduler = getServer().getScheduler();
        scheduler.scheduleSyncRepeatingTask(this, new Runnable() {
            @Override
            public void run() {
                if (!daymessageSent && isDay()) {
                    broadcastToWorld("&aYou survived the night, take time to prepare for the next!",dim());
                    daymessageSent = true;
                    nightmessageSent = false;
                } else if (!nightmessageSent && isNight()) {
                    broadcastToWorld("&cThe night has arrived the dead walk amongst you.",dim());
                    daymessageSent = false; // Reset the flag when it's night
                    nightmessageSent = true;
                }

                //set follow range for zombies in apocolypse world to follow_range
                for (Entity entity : dim().getEntities()) {
                    // Check if the entity is a zombie
                    if (entity.getType() == EntityType.valueOf(getEntityConf())) {
                        // Cast the entity to a Zombie
                        Zombie zombie = (Zombie) entity;
                            setTeamColor(zombie,ChatColor.valueOf(teamColor()));
                        // Set the follow range of the zombie to 150 blocks
                        zombie.getAttribute(Attribute.GENERIC_FOLLOW_RANGE).setBaseValue(follow_range());
                    }
                }
                if(plugin.WillInsanity()) {
                //insanity effects
                int min = getMin();
                int max = getMax();

                //check world for insanity parameter
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        if (player.getWorld() == dim()) {
                            if (Objects.equals(getpdc(player, "insane"), "false")) {
                                giveBossBar(player, player.getUniqueId());
                                setpdc(player, "insane", "true");
                                if (!Objects.equals(getpdc(player, "saved-insanity"), null)) {
                                    setInsanity(player, getpdc(player, "saved-insanity"));
                                }
                            }
                        }
                    }


                // Create an instance of the Random class
                Random random = new Random();


                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.getWorld().equals(dim())) {
                        //get player sanity level
                        double sanity = Double.parseDouble(getpdc(player, "sanity"));
                        // Generate a random number within the specified range
                        int randomNumber = random.nextInt(max - min + 1) + min;
                        double dec = getConfig().getDouble("recovery_rate");
                        if (sanity > 0.0 && sanity < 0.5) {
                            decreaseInsanity(player, String.valueOf(dec));
                        }

                        if (sanity < 0.5) {
                            player.removePotionEffect(PotionEffectType.HUNGER);
                            player.removePotionEffect(PotionEffectType.CONFUSION);
                            player.removePotionEffect(PotionEffectType.BLINDNESS);
                        } else if (sanity < 0.75) {
                            player.removePotionEffect(PotionEffectType.CONFUSION);
                            player.removePotionEffect(PotionEffectType.BLINDNESS);
                        } else if (sanity < 0.9) {
                            player.removePotionEffect(PotionEffectType.BLINDNESS);
                        }

                        if (sanity >= 0.9) {
                            if (randomNumber >= 150 && randomNumber <= 400) {
                                decreaseInsanity(player, String.valueOf(dec + 0.01));
                                player.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, 2000, 1, false, false));
                                player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 3000, 2, false, false));
                                player.addPotionEffect(new PotionEffect(PotionEffectType.HUNGER, 1000, 2, false, false));
                            }
                        } else if (sanity >= 0.75) {
                            decreaseInsanity(player, String.valueOf(dec + 0.005));
                            if (randomNumber >= 150 && randomNumber <= 300) {
                                player.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, 2000, 1, false, false));
                                player.addPotionEffect(new PotionEffect(PotionEffectType.HUNGER, 1000, 2, false, false));
                            }
                        } else if (sanity >= 0.5) {
                            decreaseInsanity(player, String.valueOf(dec + 0.002));
                            if (randomNumber >= 150 && randomNumber <= 200) {
                                player.addPotionEffect(new PotionEffect(PotionEffectType.HUNGER, 1000, 2, false, false));
                            }
                        }

                    }
                }
                }
                //check multiblock armorstands
                checkNetherrackBelowArmorStands();

                //check siegestone age
                checkSiegeAge();
            }

        }, 0L, 20L); // Check every second (20 ticks)
        scheduler.scheduleSyncRepeatingTask(this, new Runnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.getWorld().equals(dim())) {
                        rndm(player);
                        //broadcastToWorld("running... for "+player.getName(),dim());
                    }
                }

            }
        }, 0L, getSeconds()*20L); // Check every second (20 ticks)
        scheduler.scheduleSyncRepeatingTask(this, new Runnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.getWorld().equals(dim())) {
                        if(!armorStandUUIDs.isEmpty()) {
                            makeArmorStandLookAtNearestPlayer();
                        }
                    }
                }

            }
        }, 0L, 1L);
        beginSiegeLoop();
        for(Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p,Sound.BLOCK_BEACON_ACTIVATE,100,1);
        }
        srv("&a&lEnabled "+this.getDescription().getVersion());
    }
    @EventHandler
    public void onjoin(PlayerJoinEvent e) {
        Player player = (Player) e.getPlayer();
        if(player.isOp()) {
            new UpdateChecker(this,spigID).getLatestVersion(version -> {
                String yourVersion = this.getDescription().getVersion();
                if(yourVersion.equalsIgnoreCase(version)) {
                    plugin.getLogger().info("[Apocolypse] Plugin up to date!");
                    player.sendMessage(prefix()+ColorKey("&aPlugin up to date! version: &6"+version));
                } else {
                    plugin.getLogger().warning("[Apocolypse] Plugin has an update available!");
                    player.sendMessage(prefix()+ColorKey("&cPlugin has an update available!\n&c                 current: &6"+yourVersion+"&c new version: &6"+version));
                }
            });
        }
    }
    public void reloadRecipes() {

        removeRecipes();
        registerRecipes();
        srv("&a&lreloaded Recipes");
    }
    int siegeTaskId = 0;
    public void beginSiegeLoop() {
        BukkitScheduler scheduler = getServer().getScheduler();
         siegeTaskId = scheduler.scheduleSyncRepeatingTask(this, new Runnable() {
            @Override
            public void run() {
                //summon custom zombie at random loc
                summonRandomZombieWithCustomSkin();
            }
        }, 0L, getSiegeRate());
        srv("&aSiege Task Schedulers Initiated");
    }
    public void cancelSiegeLoop() {
        Bukkit.getServer().getScheduler().cancelTask(siegeTaskId);
        srv("&cSiege Task Schedulers Canceled");
    }
    private ItemStack createSanityJuice() {
        // Create a new water bottle ItemStack
        ItemStack sanityJuice = new ItemStack(Material.POTION);
        // Set the display name of the water bottle
        PotionMeta meta = (PotionMeta) sanityJuice.getItemMeta();
        meta.setDisplayName(ChatColor.RESET + juiceName());
        List<String> lore = Collections.singletonList(ColorKey("&dConsume to reduce insanity"));
        meta.setLore(lore);
        meta.addItemFlags(ItemFlag.HIDE_POTION_EFFECTS);
        meta.setColor(juiceColor());
        sanityJuice.setItemMeta(meta);
        return sanityJuice;
    }
    private ItemStack createRevertJerky() {
        ItemStack JerkyRev = new ItemStack(Material.DRIED_KELP);
        ItemMeta meta = JerkyRev.getItemMeta();
        meta.setDisplayName(jerkyName());
        List<String> lore = Collections.singletonList(ColorKey("&dsafe to consume"));
        meta.setLore(lore);
        JerkyRev.setItemMeta(meta);
        JerkyRev.setAmount(9);
        return JerkyRev;
    }
    public ItemStack jerkyBlock() {
        ItemStack jerkyBlockItem = new ItemStack(Material.DRIED_KELP_BLOCK);
        ItemMeta jerkyBlockItemMeta = jerkyBlockItem.getItemMeta();
        jerkyBlockItemMeta.setDisplayName(jerkyName()+" Block");
        jerkyBlockItem.setItemMeta(jerkyBlockItemMeta);
        return jerkyBlockItem;
    }
    public ItemStack jerky() {
        ItemStack jerkyItem = new ItemStack(Material.DRIED_KELP);
        ItemMeta jerkyItemMeta = jerkyItem.getItemMeta();
        jerkyItemMeta.setDisplayName(jerkyName());
        jerkyItemMeta.setLore(SafeLore());
        jerkyItem.setItemMeta(jerkyItemMeta);
        return jerkyItem;
    }
    public List<String> SafeLore() {
        return Collections.singletonList(ColorKey("&dsafe to consume"));
    }
    public void registerRecipes() {

        NamespacedKey key = new NamespacedKey(this, "sanity_juice");
        ShapelessRecipe recipe = new ShapelessRecipe(key, createSanityJuice());

        NamespacedKey key2 = new NamespacedKey(this, "jerky");
        ShapelessRecipe recipe2 = new ShapelessRecipe(key2, jerky());

        NamespacedKey key3 = new NamespacedKey(this,"jerky_Block");
        ShapelessRecipe recipe3 = new ShapelessRecipe(key3,jerkyBlock());

        NamespacedKey key4 = new NamespacedKey(this, "JerkyRev");
        ShapelessRecipe recipe4 = new ShapelessRecipe(key4,createRevertJerky());

        // Define the recipe pattern (shape) and ingredients jerky
        recipe2.addIngredient(9,Material.ROTTEN_FLESH);
        // Define the recipe pattern (shape) and ingredients
        recipe3.addIngredient(9, jerky()); //this needs to require a dried kelp item with a custom name
        recipe4.addIngredient(1, jerkyBlock()); //this needs to require a kelp block with a custom name
        recipe.addIngredient(2, Material.valueOf(getJuicer()));
        if(bucket()) {
            recipe.addIngredient(1, Material.WATER_BUCKET);
        } else {
            recipe.addIngredient(1, Material.POTION);
        }

        // Add the recipes to the server
        Bukkit.getServer().addRecipe(recipe,true);
        srv("&aRegistered recipe &e"+key);
        Bukkit.getServer().addRecipe(recipe2,true);
        srv("&aRegistered recipe &e"+key2);
        Bukkit.getServer().addRecipe(recipe3,true);
        srv("&aRegistered recipe &e"+key3);
        Bukkit.getServer().addRecipe(recipe4,true);
        srv("&aRegistered recipe &e"+key4);
        Bukkit.broadcastMessage("-----------------------------------------");
        giveRecipeToAllPlayers(recipe);
        srv("&aDiscovered recipe &e"+key);
        giveRecipeToAllPlayers(recipe2);
        srv("&aDiscovered recipe &e"+key2);
        giveRecipeToAllPlayers(recipe3);
        srv("&aDiscovered recipe &e"+key3);
        giveRecipeToAllPlayers(recipe4);
        srv("&aDiscovered recipe &e"+key4);
    }
    public void giveRecipeToAllPlayers(ShapelessRecipe recipe) {
        // Get all online players
        for (Player player : Bukkit.getOnlinePlayers()) {
            // Check if the player already knows the recipe
            if (!player.hasDiscoveredRecipe(recipe.getKey())) {
                // If not, add the recipe to the player's recipe book
                player.discoverRecipe(recipe.getKey());
                player.sendMessage("You have received a new recipe: " + recipe.getKey().getKey());
            }
        }
    }
    public void removeRecipeToAllPlayers(ShapelessRecipe recipe) {
        // Get all online players
        for (Player player : Bukkit.getOnlinePlayers()) {
            // Check if the player already knows the recipe
            if (player.hasDiscoveredRecipe(recipe.getKey())) {
                // If not, add the recipe to the player's recipe book
                player.undiscoverRecipe(recipe.getKey());
                player.sendMessage("You have lost a new recipe: " + recipe.getKey().getKey());
            } else {
                player.sendMessage("You don't know the recipe: " + recipe.getKey().getKey());
            }
        }
    }
    public void recolorSanityJuiceInDimension(World world) {
        // Get all players in the specified dimension
        List<Player> players = world.getPlayers();

        // Iterate over each player
        for (Player player : players) {
            // Get the player's inventory
            Inventory inventory = player.getInventory();

            // Iterate over each item in the player's inventory
            for (ItemStack item : inventory.getContents()) {
                // Check if the item is a Sanity Juice
                if (isSanityJuice(item)) {
                    // Recolor the Sanity Juice
                    recolorSanityJuice(item);
                    //player.sendMessage(prefix()+ColorKey("&aitem got &e"+item));
                }
            }
        }
        broadcastToWorld("&aRecolored all sanity juices",dim());
    }

    // Check if the item is Sanity Juice
    private boolean isSanityJuice(ItemStack item) {
        if (item != null && item.getType() == Material.POTION) {
            PotionMeta potionMeta = (PotionMeta) item.getItemMeta();
            if (potionMeta != null && potionMeta.hasDisplayName() && potionMeta.getDisplayName().equals(juiceName())) {
                return true;
            }
        }
        return false;
    }

    // Recolor the Sanity Juice item
    private void recolorSanityJuice(ItemStack item) {
        PotionMeta potionMeta = (PotionMeta) item.getItemMeta();
        if (potionMeta != null) {
            potionMeta.setColor(juiceColor());
            item.setItemMeta(potionMeta);
        }
    }
    public void checkSvd(Player player) {
        if(plugin.WillInsanity()) {
            if (!Objects.equals(getpdc(player, "saved-insanity"), null)) {
                String svd = getpdc(player, "saved-insanity");
                //for(double i = 0.0; i < Double.parseDouble(svd); i+=0.000003 ) {
                setInsanity(player, svd);
                //}
            } else {
                broadcastToWorld("&cno saved insanity level found refering to default minimum", dim());
            }
        }
    }


    @EventHandler
    public void onBellPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlockPlaced();
        Material material = block.getType();

        // Check if the placed block is a bell and the world matches the specified dimension
        if (material == Material.BELL && block.getWorld().equals(dim())) {
            // Display text above the bell
            displayTextAboveBell(block.getLocation(), getBellText());
        }
    }

    @EventHandler
    public void onBellBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        Material material = block.getType();

        // Check if the broken block is a bell and if it's in the specified dimension's world
        if (material == Material.BELL && block.getWorld().equals(dim())) {
            // Remove the text display above the bell
            removeTextAboveBell(block.getLocation());
        }
    }

    private void displayTextAboveBell(Location location, String text) {
        // Create an armor stand at the location above the bell
        ArmorStand armorStand = (ArmorStand) location.getWorld().spawnEntity(location.add(0.5, 0.2, 0.5), EntityType.ARMOR_STAND);
        armorStand.setCustomNameVisible(true);
        armorStand.setCustomName(ChatColor.valueOf(teamColor()) +ColorKey("&l")+ text);
        armorStand.setGravity(false);
        armorStand.setVisible(false); // Hide the armor stand model
        armorStand.setSmall(true); // Make the armor stand smaller
    }

    private void removeTextAboveBell(Location location) {
        // Get nearby armor stands and remove them
        for (ArmorStand entity : location.getWorld().getEntitiesByClass(ArmorStand.class)) {
            if (entity.getLocation().distanceSquared(location) <= 1) {
                entity.remove();
            }
        }
    }
    private void spawnFogParticles(World world) {
        // Define the location where fog particles will be spawned
        // You can adjust the location based on your needs
        Location centerLocation = new Location(world, 0, 64, 0);

        // Spawn fog particles around the center location
        int particleCount = 1000; // Adjust the number of particles as needed
        double particleOffset = 10; // Adjust the offset radius of particles
        double particleSpeed = 0; // Adjust the speed of particles

        for (int i = 0; i < particleCount; i++) {
            // Calculate random offsets within the specified range
            double offsetX = random.nextDouble() * particleOffset * 2 - particleOffset;
            double offsetY = random.nextDouble() * particleOffset * 2 - particleOffset;
            double offsetZ = random.nextDouble() * particleOffset * 2 - particleOffset;

            // Spawn fog particles at the adjusted location
            Location particleLocation = centerLocation.clone().add(offsetX, offsetY, offsetZ);
            world.spawnParticle(Particle.CLOUD, particleLocation, 1, 0, 0, 0, particleSpeed);
        }
    }
    public boolean onCommand(@NotNull CommandSender sender, Command cmd, @NotNull String label, String[] args) {
            if (cmd.getName().equalsIgnoreCase("removeinsanity") && sender instanceof Player) {
                Player sentby = (Player) sender;
                if(plugin.WillInsanity()) {
                    if (args.length < 1) {
                        return false;
                    } else {
                        Player player = getServer().getPlayer(args[0]);
                        if (player != null) {
                            removeBossBar(player, player.getUniqueId());
                            sentby.sendMessage("reset insanity bars for " + args[0]);
                        } else {
                            sentby.sendMessage("Player " + args[0] + " not found");
                        }
                    }
                } else {
                    broadcastToWorld("&cInsanity is not enabled...",dim());
                }
            }
        if (cmd.getName().equalsIgnoreCase("textdisp") && sender instanceof Player) {
            Player player = (Player) sender;
            if(args.length < 3) {
                srv("&cError");
                return false;
            } else {
                String t = args[0];
                int time = Integer.parseInt(args[1]);
                int scale = Integer.parseInt(args[2]);
                Color color = Color.RED;
                Location here = player.getLocation().add(0, 2, 0);
                createTextDisplay(here,t,time,scale,color);
            }
        }
        if (cmd.getName().equalsIgnoreCase("apoc-reload") && sender instanceof Player) {
            Player player = (Player) sender;
            reloadConfig();
            removeSiegeStones();
            cancelSiegeLoop();
            reloadRecipes();
            recolorSanityJuiceInDimension(Objects.requireNonNull(dim()));

                forAll(this::reloadInsanity);

            beginSiegeLoop();
            player.sendMessage(prefix()+ColorKey("&a1 Config reloaded"));

        }
        if (cmd.getName().equalsIgnoreCase("setinsanity") && sender instanceof Player) {
            Player player = (Player) sender;
            Player target = Bukkit.getServer().getPlayer(args[0]);
            if(plugin.WillInsanity()) {
                if (args.length < 2) {
                    return false;
                } else if (target == null) {
                    player.sendMessage(prefix() + ColorKey("&cTarget cannot be null, they must be online to use this."));
                } else {
                    setInsanity(target, args[1]);
                }
            } else {
                broadcastToWorld("&cInsanity is not enabled...",dim());
            }
        }
        if (cmd.getName().equalsIgnoreCase("prep-enable") && sender instanceof Player) {
            Player player = (Player) sender;
            if(Objects.equals(getpdc(player,"dev"),"true")) {
                onEnable();
            } else {
                player.sendMessage(prefix()+ColorKey("&cThis dev command is disabled in post"));
            }
        }
        if (cmd.getName().equalsIgnoreCase("prep-disable") && sender instanceof Player) {
            Player player = (Player) sender;
            if(Objects.equals(getpdc(player,"dev"),"true")) {
                onDisable();
            } else {
                player.sendMessage(prefix()+ColorKey("&cThis dev command is disabled in post"));
            }
        }
        if (cmd.getName().equalsIgnoreCase("checkinsanity") && sender instanceof Player) {
            Player player = (Player) sender;
            Player target = Bukkit.getServer().getPlayer(args[0]);
            if(plugin.WillInsanity()) {
                if (args.length < 1) {
                    return false;
                } else {
                    checkSvd(target);
                    player.sendMessage(prefix() + ColorKey("&aChecked and set &e&l" + target.getName() + "'s &asaved insanity level"));
                }
            } else {
                broadcastToWorld("&cInsanity is not enabled...",dim());
            }
        }
        if (cmd.getName().equalsIgnoreCase("getapocdata") && sender instanceof Player) {
            Player player = (Player) sender;
            Player target = Bukkit.getServer().getPlayer(args[0]);
            if(args.length < 2) {
                return false;
            } else {
                String key = args[1];
                String val = getpdc(target,key);
                player.sendMessage(prefix()+"fetched data set:\nplayer: "+target.getName()+"\nkey: "+key+"\nvalue: "+val);
            }
        }
        if (cmd.getName().equalsIgnoreCase("setapocdata") && sender instanceof Player) {
            Player player = (Player) sender;
            Player target = Bukkit.getServer().getPlayer(args[0]);
            if(args.length < 3) {
                return false;
            } else {
                String key = args[1];
                String value = args[2];
                String current = getpdc(target,key);
                setpdc(target,key,value);
                player.sendMessage(prefix()+"new data set:\nplayer: "+target.getName()+"\nkey: "+key+"\nfrom: "+current+"\nto: "+value);
            }
        }
        if (cmd.getName().equalsIgnoreCase("giveinsanity") && sender instanceof Player) {
            Player player = (Player) sender;
            Player target = Bukkit.getServer().getPlayer(args[0]);
            giveBossBar(target,target.getUniqueId());
        }
            return true;
        }
    @EventHandler
    public void onMobDeath(EntityDeathEvent e) {
        Entity mob = e.getEntity();
        Player killer = null;
        if(e.getEntity().getKiller() != null) {
            killer = e.getEntity().getKiller();


            if (e.getEntity().getKiller().getType() == EntityType.PLAYER) {

                if (mob.getType() == EntityType.valueOf(getEntityConf())) {
                    if(plugin.WillInsanity()) {
                        //add to the insanity meter
                        double increment = getConfig().getDouble("insanity_add");
                        if (increment >= 0.0) {
                            increaseInsanity(killer, String.valueOf(increment));
                        } else {
                            broadcastToWorld("&cinsanity_add not set in config...", dim());
                        }
                    }
                }
            }
        }
    }
    public  void reloadInsanity(Player player) {
        removeBossBar(player, player.getUniqueId());
        if(plugin.WillInsanity()) {
            setpdc(player, "saved-insanity", getpdc(player, "sanity"));

            giveBossBar(player, player.getUniqueId());
            new BukkitRunnable() {
                @Override
                public void run() {
                    checkSvd(player);
                    player.sendMessage(prefix() + ColorKey("&aReloaded Insanity Bar"));
                }
            }.runTaskLater(this, 2L * 20);
        }
    }
        public void increaseInsanity(Player target,String value) {
            if(plugin.WillInsanity()) {
                double amount = Double.parseDouble(value);
                double current = Double.parseDouble(getpdc(target, "sanity"));
                double maths = current + amount;
                if (maths < 0.0) {
                } else if (maths > 1.0) {
                    setInsanity(target, String.valueOf(1.0));
                } else {
                    double n = current + amount;
                    setpdc(target, "sanity", String.valueOf(n));
                    setInsanity(target, String.valueOf(n));
                }
            }
        }
        public void decreaseInsanity(Player target, String value) {
            if(plugin.WillInsanity()) {
                double amount = Double.parseDouble(value);
                double current = Double.parseDouble(getpdc(target, "sanity"));
                double maths = current - amount;
                if (maths < 0.0) {
                    setInsanity(target, String.valueOf(0.0));
                } else {
                    double n = current - amount;
                    setpdc(target, "sanity", String.valueOf(n));
                    setInsanity(target, String.valueOf(n));
                }
            }
        }
        public void setInsanity(Player target, String amount) {
            if(plugin.WillInsanity()) {
                try {
                    double value = Double.parseDouble(amount); // Parse args[1] to double

                    // Ensure value is within valid range (0.0 to 1.0)
                    if (value < 0.0 || value > 1.0) {
                        target.sendMessage(prefix() + ColorKey("&cValue must be between 0.0 and 1.0"));
                    }

                    // Set the sanity value directly without any arithmetic
                    setpdc(target, "sanity", String.valueOf(value));
                    //player.sendMessage(prefix() + "Sanity value for " + target.getName() + " set to: " + value);
                    updateBossBarValue(target.getUniqueId(), value);
                } catch (NumberFormatException e) {
                    target.sendMessage(prefix() + ColorKey("&cInvalid value! Please enter a valid number."));
                }
            }
        }
    private boolean isDay() {
        long time = Bukkit.getWorld(dim().getName()).getTime(); // Assuming there's only one world
        return time >= 0 && time < 12300; // Adjust the range according to your server's day cycle
    }

    private boolean isNight() {
        long time = Bukkit.getWorld(dim().getName()).getTime(); // Assuming there's only one world
        return time >= 13281 && time < 23850; // Adjust the range according to your server's day cycle
    }
    //Insanity values
    private static final Map<UUID, BossBar> bossBars = new HashMap<>();

        //Insanity Handlers
        public void giveBossBar(Player player, UUID bossBarId){
            if(plugin.WillInsanity()) {
            // Check if the player already has a boss bar with the given ID
            BossBar existingBossBar = bossBars.get(bossBarId);
            if (existingBossBar != null) {
                // If the player already has a boss bar with the given ID, remove it first
                existingBossBar.removePlayer(player);
            }

            // Create a new boss bar with the provided parameters
            BossBar bossBar = Bukkit.createBossBar("Insanity", BarColor.valueOf(barColor()), BarStyle.SEGMENTED_20);

            // Add the player to the boss bar
            bossBar.addPlayer(player);

            // Store the boss bar with the given ID
            bossBars.put(bossBarId, bossBar);
            setInsanity(player, String.valueOf(0.0));
        }
    }

    public void removeBossBar(Player player, UUID bossBarId) {
        BossBar bossBar = bossBars.get(bossBarId);
        if (bossBar != null) {
            // Remove the player from the boss bar
            bossBar.removePlayer(player);
            player.removePotionEffect(PotionEffectType.CONFUSION);
            player.removePotionEffect(PotionEffectType.HUNGER);
            player.removePotionEffect(PotionEffectType.BLINDNESS);
            // Check if there are no more players associated with the boss bar
            if (bossBar.getPlayers().isEmpty()) {
                // If no players are left, remove the boss bar completely
                bossBar.removeAll();
                bossBars.remove(bossBarId);
            }
        }
    }
    public void updateBossBarValue(UUID bossBarId, double progress) {
        BossBar bossBar = bossBars.get(bossBarId);
        double sanity = Double.parseDouble(getpdc(getServer().getPlayer(bossBarId),"sanity"));
        if (bossBar != null) {
            //check if sanity already has a value
            if(sanity > 0.0) {
                bossBar.setProgress(sanity);
            }
            // Check if progress is within valid range (0.0 to 1.0)
            if (progress >= 0.0 && progress <= 1.0) {
                // Set the progress value of the boss bar
                bossBar.setProgress(progress);
            } else if(progress >= 1.0) {
                setpdc(getServer().getPlayer(bossBarId),"sanity","1.0");
                bossBar.setProgress(1.0);
            } else if(progress <= 0.0) {
                setpdc(getServer().getPlayer(bossBarId),"sanity","0.0");
                bossBar.setProgress(0.0);
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player player = (Player) e.getPlayer();
        //add player to bossbar insanity scorekeeper
        if(player.getWorld() == dim()) {
            if(!Objects.equals(getpdc(player,"insane"),"true")) {
                giveBossBar(player,player.getUniqueId());
                setpdc(player,"insane","true");
            }
        } else {
            if(Objects.equals(getpdc(player,"insane"),"true")) {
                removeBossBar(player,player.getUniqueId());
                setpdc(player,"insane","false");
            }
        }
    }
    @EventHandler
    public void onConsume(PlayerItemConsumeEvent e) {
        Player player = e.getPlayer();
        ItemStack item = e.getItem();

        // Check if the consumed item is the specified item
        if (item != null && item.getType() == Material.ROTTEN_FLESH && player.getWorld() == dim()) {
            if(WillInsanity()) {
                // Handle the event for consuming the specified item
                player.sendMessage(prefix() + "You just consumed Flesh!");
                // Add your custom logic here
                increaseInsanity(player, "0.04");
            }
        } else if(item != null && item.getType() == Material.POTION && player.getWorld() == dim()) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null && meta.hasDisplayName() && meta.getDisplayName().equalsIgnoreCase(ColorKey(juiceName()))) {
                // Player consumed a water bottle named "sanity juice"
                // Add your custom logic here
                if(WillInsanity()) {
                    Double reco = Double.parseDouble(getRecovery()) + Double.parseDouble(juiceRate());
                    ;
                    player.sendMessage(prefix() + ColorKey("&6You consumed Sanity Juice! Your insanity has been decreased by &e&l" + reco));
                    player.getInventory().removeItem(player.getInventory().getItemInMainHand());

                    // Add your further actions here
                    decreaseInsanity(player, String.valueOf(reco));
                }
            }
        }
    }
    public void dropItemAtPlayerFeet(Player player, Material material) {
        // Get the player's location
        Location playerLocation = player.getLocation();
        World world = player.getWorld();

        // Create an ItemStack of the specified material
        ItemStack itemStack = new ItemStack(material);

        // Drop the item at the player's location
        Item droppedItem = world.dropItem(playerLocation, itemStack);

        // Set the pickup delay to 0 so that the item can be picked up immediately
        droppedItem.setPickupDelay(10);
    }
    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player player = e.getEntity();
        Player killer = e.getPlayer();
        Location deathLocation = player.getLocation();
        if(player instanceof Zombie) {

        }
        // Iterate over nearby entities to check if any of them are zombies
        for (Entity entity : deathLocation.getWorld().getNearbyEntities(deathLocation, 10, 10, 10)) {
            if (entity instanceof Zombie) {
                broadcastToWorld("&6&l" + player.getName() + "&c did not survive the night.",dim());
                return; // Exit the loop once a zombie is found
            }
        }

        // If no zombies were found, print a generic message
        broadcastToWorld("killed by: unknown (no zombies found)",dim());
    }
    public void setpdc(Player player, String key, String value) {
        NamespacedKey thiskey = new NamespacedKey(plugin, key);
        assert player != null;
        player.getPersistentDataContainer().set(thiskey, PersistentDataType.STRING, value);
    }

    public String getpdc(Player player, String key) {
        NamespacedKey thiskey = new NamespacedKey(plugin, key);
        String value = player.getPersistentDataContainer().get(thiskey, PersistentDataType.STRING);
        return value;
    }




        @EventHandler
        public void onEntitySpawn(EntitySpawnEvent event) {
            Entity entity = event.getEntity();

            // Check if the entity is of the type you want to assign a team color
            if (entity.getType() == EntityType.valueOf(getEntityConf())) {
                // Assign a team color for zombies
                setTeamColor(entity, ChatColor.valueOf(teamColor()));
            }
            // Add more conditions for other entity types as needed
        }

        public void setTeamColor(Entity entity, ChatColor color) {
            // Get the scoreboard
            Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();

            // Get or create a team for the entity type
            Team team = scoreboard.getTeam(entity.getType().name());
            if (team == null) {
                team = scoreboard.registerNewTeam(entity.getType().name());
            }

            // Set the team color
            team.setColor(color);

            // Add the entity to the team
            team.addEntry(entity.getUniqueId().toString());
        }

    public String getBellText() {
            String bb =  getConfig().getString("bell_text");
            String entityConf = getEntityConf();
            String firstCharacter = entityConf.substring(0, 1); // Get the first character
            String lowerEntity = entityConf.substring(1).toLowerCase(); // Get the rest of the string and convert it to lowercase
            String fullLowerEntity = firstCharacter + lowerEntity;
            if(bb.contains("%s")) {
                bb = bb.replace("%s",fullLowerEntity);
            }
            return bb;
    }
    public Color juiceColor() {
            String col = getConfig().getString("juice_color");
            if (Objects.equals(col, "AQUA")) {
                return Color.AQUA;
            } else if (Objects.equals(col, "BLACK")) {
                return Color.BLACK;
            } else if (Objects.equals(col, "BLUE")) {
                return Color.BLUE;
            } else if (Objects.equals(col, "FUCHSIA")) {
                return Color.FUCHSIA;
            } else if (Objects.equals(col, "GRAY")) {
                return Color.GRAY;
            } else if (Objects.equals(col, "GREEN")) {
                return Color.GREEN;
            } else if (Objects.equals(col, "LIME")) {
                return Color.LIME;
            } else if (Objects.equals(col, "MAROON")) {
                return Color.MAROON;
            } else if (Objects.equals(col, "NAVY")) {
                return Color.NAVY;
            } else if (Objects.equals(col, "OLIVE")) {
                return Color.OLIVE;
            } else if (Objects.equals(col, "ORANGE")) {
                return Color.ORANGE;
            } else if (Objects.equals(col, "PURPLE")) {
                return Color.PURPLE;
            } else if (Objects.equals(col, "RED")) {
                return Color.RED;
            } else if (Objects.equals(col, "SILVER")) {
                return Color.SILVER;
            } else if (Objects.equals(col, "TEAL")) {
                return Color.TEAL;
            } else if (Objects.equals(col, "WHITE")) {
                return Color.WHITE;
            } else if (Objects.equals(col, "YELLOW")) {
                return Color.YELLOW;
            } else {
                return Color.RED;
            }
    }
    public String jerkyName() {
            return ColorKey(getConfig().getString("jerky_name","&6Jerky"));
    }
    public Sound getSound() {
            Sound newSound = Sound.valueOf(getConfig().getString("resonate"));
            return newSound;
    }
    public boolean bucket() {
            return getConfig().getBoolean("bucket");
    }
    public boolean returnActive() {
            return getConfig().getBoolean("return");
    }
    public String getJuicer() {
            return getConfig().getString("juiceItem","DIAMOND");
    }
    public String juiceRate() {
            return getConfig().getString("juice_rate","0.06");
    }
    public String juiceName() {
            return ColorKey(getConfig().getString("juice","&bSanity Juice"));
    }
    public String getRecovery() {
            return getConfig().getString("recovery_rate");
    }
    public String barColor() {
            return getConfig().getString("bar_color","PURPLE");
    }
    public String teamColor() {
            return getConfig().getString("glow_color","RED");
    }
    public int getRadius() {
            return getConfig().getInt("glow_radius",60);
    }
    public int getGlowDuration() {
            return getConfig().getInt("glow_duration",300);
    }
    public int getRange1() {
        return getConfig().getInt("range1",20);
    }
    public int getRange2() {
        return getConfig().getInt("range2",40);
    }
    public int getMin() {
        return getConfig().getInt("min",1);
    }
    public int getMax() {
        return getConfig().getInt("max",1000);
    }
    public int getSiegeRate() {
            return getConfig().getInt("siege_rate",20);
    }
    public int getLightLevel() {
        return getConfig().getInt("minLight",6);
    }
    public int getSpawnRange() {
        return getConfig().getInt("spawnRange",50);
    }
    public int getSpawnMax() {
        return getConfig().getInt("maxSpawn",150);
    }
    public int getSpawnMin() {
        return getConfig().getInt("minSpawn",15);
    }
    public long getTime() {
        return Bukkit.getWorld(dim().getName()).getTime();
    }
    public boolean WillInsanity() {
            return getConfig().getBoolean("insanity",true);
    }
    public int getSeconds() {
        return getConfig().getInt("interval",5);
    }
    public int follow_range() {
            return getConfig().getInt("follow_range",150);
    }
    public int getAge() {
            return getConfig().getInt("siege_time",120);
    }
    public int getPitch() {
            return getConfig().getInt("pitch");
    }
    public @Nullable String getEntityConf() {
        return getConfig().getString("entity","ZOMBIE");
    }
    public World dim() {
        String target = getConfig().getString("world","world");
        World world;
        if (target == null) {
            srv("&cWorld name is not specified in the plugin configuration.");
            return null;
        } else {
            world = getServer().getWorld(target);
            if (world == null) {
                srv("&cWorld &e&l'" + target + "'&c does not exist.");
                forAll(player -> srv("&6your current world is: &e&l" + player.getWorld().getName()));
            }
        }

        return world;
    }
    public void srv(String msg) {
        Bukkit.broadcastMessage(prefix()+ColorKey(msg));
    }
    @FunctionalInterface
    interface PlayerAction {
        void perform(Player player);
    }
    public void forAll(PlayerAction action) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if(Objects.equals(player.getWorld().getName(),dim().getName())){
                action.perform(player);
            }
        }
    }
    public String ColorKey(String t) {
        char searchChar = '&';  // Character to search for
        char replacementChar = '§';  // Character to replace with
        StringBuilder sb = new StringBuilder(t);
        // Search for the character in the StringBuilder
        int index = sb.indexOf(String.valueOf(searchChar));

        // Replace the character if found
        for (int j = 0; j < sb.length(); j++) {
            if (sb.charAt(j) == searchChar) {
                sb.setCharAt(j, replacementChar);
            }
        }
        return sb.toString();
    }



        public void rndm(Player player) {
            // Define the range for generating a random number
            int min = getMin();
            int max = getMax();

            // Create an instance of the Random class
            Random random = new Random();

            // Generate a random number within the specified range
            int randomNumber = random.nextInt(max - min + 1) + min;

            // Print the generated random number
            //srv("Random number: " + randomNumber);

            // Define another range to check if the random number falls within it
            int rangeStart = getRange1();
            int rangeEnd = getRange2();

            // Check if the random number falls within the specified range
            if (randomNumber >= rangeStart && randomNumber <= rangeEnd) {
                //srv("Random number is within the range [" + rangeStart + ", " + rangeEnd + "]");
                spawnEntities(player);
            } else {
                //srv("Random number is outside the range [" + rangeStart + ", " + rangeEnd + "]");
            }
        }
    private LightLevelChecker lightLevelChecker;

    public void spawnEntities(Player player) {
        World world = player.getWorld();
        Random random = new Random();
        int minAmount = getSpawnMin();
        int maxAmount = getSpawnMax();

        EntityType entityType = EntityType.valueOf(getEntityConf());
        int count = 0;
        for (int i = 0; i < random.nextInt(maxAmount - minAmount + 1) + minAmount; i++) {
            Location spawnLocation = getRandomLocation(player.getLocation(), getSpawnRange());
            int lightLevel = player.getWorld().getBlockAt(spawnLocation).getLightLevel()-2;
            if (lightLevel < getLightLevel()) {
                count++;
                world.spawnEntity(spawnLocation, entityType);
            }
        }
        if(count >= 1) {
            broadcastToWorld("&cA herd of &6" + String.valueOf(count) + " " + getEntityConf() + "'s&c has appeared",dim());
        } else {
            log().info("[Apocolypse] no valid dark spots to spawn herd were found, will retry in "+getSeconds()+" seconds");
        }
    }
    @EventHandler
    public void onPlayerChangeWorld(PlayerChangedWorldEvent event) {
        // Get the player who changed worlds
        Player player = event.getPlayer();

        // Get the world the player moved from and the world the player moved to
        String fromWorld = event.getFrom().getName();
        World toWorld = player.getWorld();

        // Perform actions based on the world change
        // Add your custom logic here
        //player.sendMessage("You moved from " + fromWorld + " to " + toWorld.getName());
        if (toWorld == dim()) {
            //player.sendMessage("recalling saved insanity level in 5 seconds hopefully");
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (player != null && player.isOnline()) {
                        // Your logic here
                        //player.sendMessage("Task executed after delay!");
                        checkSvd(player);
                        //player.performCommand("checkinsanity " + player.getName());
                    }
                }
            }.runTaskLater(this, 2L * 20); // 5 seconds converted to ticks (20 ticks per second)
        } else {
            //player.sendMessage("saved insanity level");
            setpdc(player, "saved-insanity", getpdc(player, "sanity"));
            if(returnActive()) {
                Effect(player,PotionEffectType.SATURATION,50,200,false);
                Effect(player,PotionEffectType.REGENERATION,50,255,false);
            }
        }
    }

    @EventHandler
    public void onRing(BellRingEvent e) {
        Block b = e.getBlock();
        if(b.getWorld() == dim()) {
            glowup(e.getBlock().getLocation());
            e.setCancelled(true);
        }
    }
    public void Effect(Player p, PotionEffectType pe,int d,int a, boolean particles) {
        p.addPotionEffect(new PotionEffect(pe,d,a,false,particles));
    }
    public void glowup(Location eloc) {

            // Get the location of the bell ring

        // Get the entity type from configuration
            EntityType entityType = EntityType.valueOf(getEntityConf());

            // Get the radius from configuration
            double radius = getRadius();

            // Get the world defined as dim()
            World world = dim();

            if (world == null) {
                // Return if the dim world is null
                return;
            }

            // Get entities of the specified type within the specified radius from the location
            List<Entity> entitiesInRadius = (List<Entity>) world.getNearbyEntities(eloc, radius, radius, radius);
            List<LivingEntity> entitiesOfType = entitiesInRadius.stream()
                .filter(entity -> entity instanceof LivingEntity && entity.getType() == entityType)
                .map(entity -> (LivingEntity) entity)
                    .toList();
            List<Player> playersInRadius = entitiesInRadius.stream()
                .filter(entity -> entity instanceof Player)
                .map(entity -> (Player) entity)
                .collect(Collectors.toList());

        // Apply glowing effect to entities for the specified duration
        for (LivingEntity entity : entitiesOfType) {
            entity.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, getGlowDuration(), 0, false, false));
        }
        for (Player p : playersInRadius) {
            p.playSound(eloc,getSound(),100, getPitch());
        }
            // Now you have the list of entities of the specified type within the specified radius
            // You can further process these entities as needed
        }

    @EventHandler
    public void onPlayerBedEnter(PlayerBedEnterEvent event) {
        // Get the world where the player is trying to sleep
        World world = event.getBed().getWorld();

        // Check if you want to disable sleeping in this world
        if (world.getName().equals(dim().getName())) {
            // Cancel the sleep event to prevent the player from sleeping
            event.setCancelled(true);
            broadcastToWorld("&cSorry but its not that easy!\n &7&l| &6&lYou can not skip the night here\n &7&l| &6&lBut your spawn point has been set",dim());
        }
    }
    public @NotNull Logger log() {
        return plugin.getLogger();
    }
    public void broadcastToWorld(String message, World world) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getWorld().equals(world)) {
                player.sendMessage(prefix()+ColorKey(message));
            }
        }
    }
    private Location getRandomLocation(Location center, int range) {
        Random random = new Random();
        int x = center.getBlockX() + random.nextInt(range * 2 + 1) - range;
        int z = center.getBlockZ() + random.nextInt(range * 2 + 1) - range;
        int y = center.getWorld().getHighestBlockYAt(x, z)+1;

        return new Location(center.getWorld(), x, y, z);
    }
    //Multiblock logic bellow
    List<UUID> armorStandUUIDs = new ArrayList<>();
    @EventHandler
    public void onBlocPlace(BlockPlaceEvent event) {
        final boolean[] good = {false};
        Block placedBlock = event.getBlock();
        Material blockType = placedBlock.getType();

        if(blockType == Material.CARVED_PUMPKIN) {
            Block under = placedBlock.getRelative(BlockFace.DOWN);
            Block underunder = under.getRelative(BlockFace.DOWN);
            Location spot = underunder.getLocation();
            if(under.getType() == Material.DRIED_KELP_BLOCK) {
                if(underunder.getType() == Material.DRIED_KELP_BLOCK) {
                    Zombie jombie = (Zombie) dim().spawnEntity(spot.add(0.5,0.1,0.5), EntityType.ZOMBIE);
                    jombie.setShouldBurnInDay(false);
                    jombie.getAttribute(Attribute.GENERIC_ARMOR).setBaseValue(100);
                    underunder.setType(Material.AIR);
                    under.setType(Material.AIR);
                    placedBlock.setType(Material.AIR);
                    dim().playSound(spot,Sound.ENTITY_HORSE_DEATH,50,0);
                    dim().spawnParticle(Particle.DRIP_WATER,spot,100,0.5,-2,0.5,0);
                }
            }
        }
        Block blockUnderPlacedBlock = placedBlock.getRelative(BlockFace.DOWN);
    if(placedBlock.getWorld() == dim()) {
        if (placedBlock.getType() == Material.NETHERRACK) {
            Block netherrackBlock = placedBlock;
            if (checkNetherrackWithRedstoneTorch(netherrackBlock)) {
                // Check if a mossy cobblestone block is placed
                if (blockUnderPlacedBlock.getType() == Material.MOSSY_COBBLESTONE) {
                    // Check if the surrounding blocks are gold blocks
                    if (checkSurroundingGoldBlocks(placedBlock.getRelative(BlockFace.DOWN))) {
                        // Multiblock detected, summon lightning at the position of the netherrack block
                        dim().getBlockAt(netherrackBlock.getLocation()).setType(Material.SOUL_SOIL);
                        dim().getBlockAt(netherrackBlock.getLocation().add(0, 1, 0)).setType(Material.SOUL_FIRE);
                        netherrackBlock.getWorld().strikeLightning(netherrackBlock.getLocation().add(0.5, 1, 0.5));
                        for (Player p : Bukkit.getOnlinePlayers()) {
                            p.playSound(placedBlock.getLocation(), Sound.BLOCK_END_PORTAL_SPAWN, 100, 0);
                        }
                        if (getConfig().getBoolean("weather", true)) {
                            dim().setStorm(true);
                            dim().setWeatherDuration(getAge() * 20);
                        }
                        Entity boom = null;
                        final int[] boomticks = {(getAge() * 20) + 10};
                        TextDisplay tim = null;

                        //set hollow bottomless glass cap around summoned tnt ot align it to the center of the siege stone
                        Block P = dim().getBlockAt(placedBlock.getLocation().add(0, 30, 0));
                        P.setType(Material.STONE);
                        for (BlockFace k : BlockFace.values()) {
                            if (k == BlockFace.DOWN) continue;
                            Block adjacentBlock = P.getRelative(k);
                            adjacentBlock.setType(Material.GLASS);
                        }
                        P.setType(Material.AIR);
                        //summon tnt 30 blocks above SS
                        tim = (TextDisplay) dim().spawn(placedBlock.getLocation().add(0.5, 10, 0.5), TextDisplay.class);
                        tim.isSeeThrough();
                        tim.isGlowing();
                        tim.setGlowing(true);
                        tim.setGlowColorOverride(Color.AQUA);
                        tim.setBillboard(Display.Billboard.CENTER);
                        Transformation transformation = tim.getTransformation();
                        transformation = new Transformation(
                                transformation.getTranslation(),
                                transformation.getLeftRotation(),
                                transformation.getScale().add(5, 5, 5),
                                transformation.getRightRotation());
                        tim.setTransformation(transformation);


                        //tim.setTransformation();
                        if (getConfig().getBoolean("explode", false)) {
                            TNTPrimed booh = (TNTPrimed) dim().spawnEntity(placedBlock.getLocation().add(0.5, 30, 0.5), EntityType.PRIMED_TNT);
                            booh.setFuseTicks(boomticks[0]);
                            booh.setGravity(true);
                            boom = booh;
                        } else {
                            Item boob = (Item) dim().spawnEntity(placedBlock.getLocation().add(0.5, 30, 0.5), EntityType.DROPPED_ITEM);
                            boob.setVelocity(new Vector(0, 0, 0));
                            boob.setItemStack(new ItemStack(Material.AIR));
                            boob.setGravity(true);
                            boom = boob;

                        }
                        //remove glass cap after X amount of seconds
                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                Block P = dim().getBlockAt(placedBlock.getLocation().add(0, 30, 0));
                                P.setType(Material.STONE);
                                for (BlockFace k : BlockFace.values()) {
                                    if (k == BlockFace.DOWN) continue;
                                    Block adjacentBlock = P.getRelative(k);
                                    adjacentBlock.setType(Material.AIR);
                                }
                            }
                        }.runTaskLater(plugin, 20);

                        Entity finalBoom = boom;
                        TextDisplay finalTim = tim;
                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                if (boomticks[0] > 0) {
                                    boomticks[0]--;

                                    finalBoom.setCustomName(ColorKey("&6&l---- &c&l" + boomticks[0] / 20 + " &6&l----"));
                                    finalBoom.setCustomNameVisible(true);
                                    finalTim.setText(ColorKey("&6&l[ &eSiege &c" + boomticks[0] / 20 + "&6&l ]"));
                                    //low timer warning
                                    if (boomticks[0] == 120) {
                                        dim().playSound(placedBlock.getLocation(), Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 100, 1);
                                    } else if (boomticks[0] == 100) {
                                        dim().playSound(placedBlock.getLocation(), Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 100, 1);
                                    } else if (boomticks[0] == 80) {
                                        dim().playSound(placedBlock.getLocation(), Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 100, 1);
                                    } else if (boomticks[0] == 60) {
                                        dim().playSound(placedBlock.getLocation(), Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 100, 1);
                                    } else if (boomticks[0] == 40) {
                                        dim().playSound(placedBlock.getLocation(), Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 100, 1);
                                    } else if (boomticks[0] == 20) {
                                        if (getConfig().getBoolean("explode", false)) {
                                            good[0] = true;
                                            finalBoom.setGravity(true);
                                        }
                                        dim().playSound(placedBlock.getLocation(), Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 100, 1);
                                    } else if (boomticks[0] <= 10) {
                                        dim().playSound(placedBlock.getLocation(), Sound.BLOCK_NOTE_BLOCK_BIT, 100, 0);
                                    }
                                    //set vector for position of SS
                                    Vector3d g = new Vector3d(finalBoom.getLocation().getX(), finalBoom.getLocation().getY(), finalBoom.getLocation().getZ());
                                    spawnParticle(g.add(0, 0.5, 0), Particle.ASH);
                                    //stop tnt at 4.7 blocks above SS center if good is true
                                    if (finalBoom.getLocation().getY() <= (placedBlock.getLocation().getY() + 4.7) && !good[0]) {
                                        // If the Y-coordinate of finalBoom is less than or equal to placedBlock's Y-coordinate plus 16
                                        finalBoom.setVelocity(new Vector(0, 0, 0));
                                        finalBoom.setGravity(false); // Disable gravity
                                    }
                                    //if no tnt found cancel ticker
                                    if (finalBoom == null) {
                                        cancel();
                                    }
                                } else {
                                    //remove tim textdisplay and cancel ticker at end
                                    finalTim.remove();
                                    finalBoom.remove();
                                    cancel();
                                }
                            }
                        }.runTaskTimer(plugin, 0, 1);
                        if (getConfig().getBoolean("helix", false)) {
                            drawHelix(Particle.DRIP_LAVA, netherrackBlock.getLocation().add(0.5, 0, 0.5), netherrackBlock.getLocation().add(0.5, 40, 0.5), 0.05, 0.5, Math.PI / 20, 0.5, 0);
                        }
                        summonInvisibleArmorStand(placedBlock.getLocation().add(0.5, 1, 0.5));
                    }
                }
            }
        }
    }
    }
    public void createTextDisplay(Location loc, String text,int seconds /*if you remove the disappear function remove this too*/,int scale,Color bg) {
        World world = dim();
        TextDisplay y = (TextDisplay) Objects.requireNonNull(world).spawn(loc,TextDisplay.class);
        String tt = ColorKey(text);
        y.setText(tt);
        y.setBillboard(Display.Billboard.CENTER);
        y.isGlowing();
        y.setGlowing(true);
        y.setBackgroundColor(bg);

        Transformation transformation = y.getTransformation();
        transformation = new Transformation(
                transformation.getTranslation(),
                transformation.getLeftRotation(),
                transformation.getScale().add(scale, scale, scale),
                transformation.getRightRotation());
        y.setTransformation(transformation);
//keep this if you want it to disappear after a defined amount of time
        new BukkitRunnable() {
            @Override
            public void run() {
                for(Player p : Bukkit.getOnlinePlayers()) {
                    p.playEffect(loc,Effect.EXTINGUISH,1);
                }
                y.remove();

            }
        }.runTaskLater(plugin, seconds*20);
//--------------------------------------------------------------------
    }
    private boolean checkSurroundingGoldBlocks(Block mossyCobblestoneBlock) {
        // Loop through the surrounding blocks
        for (int xOffset = -1; xOffset <= 1; xOffset++) {
            for (int zOffset = -1; zOffset <= 1; zOffset++) {
                // Skip the center block (mossy cobblestone itself)
                if (xOffset == 0 && zOffset == 0) continue;

                // Get the block at the current offset
                Block adjacentBlock = mossyCobblestoneBlock.getRelative(xOffset, 0, zOffset);

                // Check if the adjacent block is a gold block
                if (adjacentBlock.getType() != Material.GOLD_BLOCK) {
                    return false; // Found a non-gold block, multiblock is not valid
                }
            }
        }
        return true; // All surrounding blocks are gold blocks
    }
    private boolean checkNetherrackWithRedstoneTorch(Block netherrackBlock) {
        // Check if the block above is netherrack
        if (netherrackBlock.getType() != Material.NETHERRACK) return false;
        // Check for redstone torches on all four sides
        int rel = 0;
        for (BlockFace face : BlockFace.values()) {
            if (face == BlockFace.UP || face == BlockFace.DOWN) continue; // Skip vertical faces
            Block adjacentBlock = netherrackBlock.getRelative(face);
            if (adjacentBlock.getType() != Material.REDSTONE_TORCH) {
                return false; // Redstone torch not found on this side
            } else {
                rel++;
                if(rel == 4) {
                    return true;
                }
            }

        }
        if(rel == 4) {
            return true; // Netherrack block with redstone torches on all four sides found
        }
        return true;
    }
    public void checkNetherrackBelowArmorStands() {
        World world = dim(); // Replace "your_world_name" with the actual world name
        UUID targ = null;
        Location armorStandLocation = null;
        Block blockBelow = null;
        Block blockAt = null;
        for (UUID uuid : armorStandUUIDs) {
            ArmorStand armorStand = (ArmorStand) world.getEntity(uuid);
            if (armorStand != null) {
                armorStandLocation = armorStand.getLocation();
                blockBelow = armorStandLocation.subtract(0, 1, 0).getBlock();
                blockAt = armorStandLocation.add(0,1,0).getBlock();
                targ = uuid;
                break;
            }
        }
        if(blockBelow != null) {
            if (blockBelow.getType() != Material.SOUL_SOIL) {
                // Netherrack block found below this armor stand
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.playEffect(armorStandLocation, Effect.END_GATEWAY_SPAWN, 1);
                    p.playEffect(armorStandLocation, Effect.DRAGON_BREATH, 1);
                }
                killSiegeZombies(armorStandLocation,50);
                dim().getEntity(targ).remove();
                armorStandUUIDs.remove(targ);
            }
        }
        if(blockAt != null) {
            if (blockAt.getType() != Material.SOUL_FIRE) {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.playEffect(armorStandLocation, Effect.END_GATEWAY_SPAWN, 1);
                    p.playEffect(armorStandLocation, Effect.DRAGON_BREATH, 1);
                }
                dim().getBlockAt(armorStandLocation.add(0, -1, 0)).setType(Material.AIR);
                killSiegeZombies(armorStandLocation,50);
                dim().getEntity(targ).remove();
                armorStandUUIDs.remove(targ);
            }
        }
    }
    public void summonRandomZombieWithCustomSkin() {
            // Generate a random number between 1 and 100
            Random random = new Random();
            int randomNumber = random.nextInt(100) + 1;
            // Check if the random number equals the specific value (e.g., 50)
            int specificValuemin = 50; // Change this to your desired specific value
            int specificValuemax = 80;
            if (randomNumber >= specificValuemin && randomNumber <= specificValuemax) {
                // Get the world of the target location
                World world = dim();
                //set location of list uuids
                Location targetLocation = null;
                for (UUID uuid : armorStandUUIDs) {
                    ArmorStand armorStand = (ArmorStand) world.getEntity(uuid);
                    if (armorStand != null) {
                        targetLocation = armorStand.getLocation();
                    }
                }


                // Generate a random location within a 30 block radius of the target location
                double radius = 30.0;
                Location spawnLocation = null;
                if(!armorStandUUIDs.isEmpty()) {
                    if (targetLocation != null) {
                        double randomX = targetLocation.getX() + (random.nextDouble() - 0.5) * radius * 2;
                        double randomZ = targetLocation.getZ() + (random.nextDouble() - 0.5) * radius * 2;
                        double ny = dim().getHighestBlockYAt((int) randomX,(int) randomZ)+3;
                        spawnLocation = new Location(world, randomX, ny, randomZ);


                    for (Player p : Bukkit.getOnlinePlayers()) {
                        p.spawnParticle(Particle.LAVA, targetLocation, 10, 0.5, 0.5, 0.5, 0);
                        p.playEffect(targetLocation, Effect.TRIAL_SPAWNER_DETECT_PLAYER, 1);
                        p.playEffect(spawnLocation, Effect.TRIAL_SPAWNER_SPAWN_MOB_AT, 1);
                    }
                }
                }
                if(spawnLocation != null) {
                // Summon a zombie with a custom skin at the random location
                Zombie zombie = (Zombie) world.spawnEntity(spawnLocation.subtract(0,1.9,0), EntityType.ZOMBIE);
                // Set the skull owner (player name and skin UUID)
                ItemStack skullItem = new ItemStack(Material.PLAYER_HEAD);
                Player playername = Bukkit.getPlayer("MHF_herobrine");
                SkullMeta skullMeta = (SkullMeta) skullItem.getItemMeta();
                skullMeta.setOwningPlayer(playername);
                skullItem.setItemMeta(skullMeta);
                zombie.getEquipment().setHelmet(skullItem);
                zombie.setShouldBurnInDay(false);
                setZombieDrop(zombie,Material.valueOf(getConfig().getString("drop","DIAMOND").toUpperCase()),getConfig().getDouble("drop_chance",100));
                zombie.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(0.6);
                zombie.getAttribute(Attribute.GENERIC_FOLLOW_RANGE).setBaseValue(200);
                zombie.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).setBaseValue(6);
                zombie.setCustomName(ColorKey("&6&lSiege Zombie"));
                zombie.setCustomNameVisible(true);
                zombie.setAI(false);
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        zombie.setAI(true);
                    }
                }.runTaskLater(plugin,55L);
                Location beamLoc = targetLocation;
                //summonParticleStringHelical(targetLocation,spawnLocation,Particle.FLAME,1,0.1,0.1,0.1,0,1,0);
                summonParticleStringBounding(targetLocation,zombie.getLocation(),Particle.SOUL_FIRE_FLAME,10,0,0,0,0,55);
                summonLightningBolt(targetLocation,spawnLocation,Particle.WAX_OFF,10,0,0,0,0);
                if(getConfig().getBoolean("helix",false)) {
                    drawHelix(Particle.DRAGON_BREATH, targetLocation, spawnLocation, 0.05, 1, Math.PI / 20, 0.5, 0);
                }
                //spawnBeam(beamLoc,beamLoc.add(0,20,0),30);
                // Set custom skin for the zombie (if you have a custom skin API/plugin)
                // Example: zombie.setCustomNameVisible(true); zombie.setCustomName("Your Custom Skin Name");
            }
            }
        }
    public void spawnBeam(Location sourceLocation, Location targetLocation, long duration) {
        Vector direction = targetLocation.toVector().subtract(sourceLocation.toVector()).normalize();
        double distance = sourceLocation.distance(targetLocation);

        new BukkitRunnable() {
            private long startTime = System.currentTimeMillis();

            @Override
            public void run() {
                long elapsedTime = System.currentTimeMillis() - startTime;
                if (elapsedTime >= duration) {
                    cancel();
                    return;
                }

                double progress = (double) elapsedTime / duration;
                Location currentLocation = sourceLocation.clone().add(direction.clone().multiply(progress * distance));

                spawnBeamSegment(currentLocation);
            }
        }.runTaskTimer(plugin, 0, 1);
    }
    private void spawnBeamSegment(Location location) {
        ArmorStand armorStand = (ArmorStand) dim().spawnEntity(location, EntityType.ARMOR_STAND);
        armorStand.setVisible(false);
        armorStand.setSmall(true);
        armorStand.setGravity(false);
        armorStand.setMarker(true);

        // Set the block above the armor stand to be colored glass
        Location glassLocation = location.clone().add(0, 1, 0);
        glassLocation.getBlock().setType(Material.WHITE_STAINED_GLASS);

        // Remove the armor stand and glass after a short delay
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            armorStand.remove();
            glassLocation.getBlock().setType(Material.AIR);
        }, getSeconds()); // Adjust the delay as needed
    }
    public void killSiegeZombies(Location targetLocation, double radius) {
        World world = dim();
        if (world == null) return;

        for (Entity entity : world.getNearbyEntities(targetLocation, radius, radius, radius)) {
            if(entity != null) {
                //srv("entity "+entity);
                Location loc = entity.getLocation();
                //srv("loc "+loc);
                String nam = entity.getName();
                //srv("name "+nam);
                if (entity instanceof Zombie) {
                    if(nam.equals(ColorKey("&6&lSiege Zombie"))) {
                        world.strikeLightning(loc);
                        entity.remove();
                    }
                }
            }
        }
    }
    public void summonParticleStringBounding(Location startLocation, Location endLocation, Particle particle, int count, double offsetX, double offsetY, double offsetZ, double speed, int points) {
        World world = dim();
        if (world == null) return; // Ensure the world is not null

        // Calculate control points
        Location controlPoint1 = startLocation.clone().add(startLocation.getDirection().multiply(startLocation.distance(endLocation) / 3));
        Location controlPoint2 = endLocation.clone().subtract(endLocation.getDirection().multiply(startLocation.distance(endLocation) / 3));

        // Generate particles along the curve
        new BukkitRunnable() {
            private double t = 0;

            @Override
            public void run() {
                if (t >= 1) {
                    cancel();
                    return;
                }

                // Calculate current position along the curve
                double u = 1 - t;
                double c = 3;
                double t2 = t * t;
                double u2 = u * u;
                double u3 = u2 * u;
                double t3 = t2 * t;
                double x = u3 * startLocation.getX() + c * u2 * t * controlPoint1.getX() + c * u * t2 * controlPoint2.getX() + t3 * endLocation.getX();
                double y = u3 * startLocation.getY() + c * u2 * t * controlPoint1.getY() + c * u * t2 * controlPoint2.getY() + t3 * endLocation.getY();
                double z = u3 * startLocation.getZ() + c * u2 * t * controlPoint1.getZ() + c * u * t2 * controlPoint2.getZ() + t3 * endLocation.getZ();
                Location particleLocation = new Location(world, x, y, z);

                // Spawn particle
                world.spawnParticle(particle, particleLocation, count, offsetX, offsetY, offsetZ, speed);

                // Increment parameter for next point
                t += 1.0 / points;
            }
        }.runTaskTimer(plugin, 0, 1);
    }
    private void drawHelix(Particle part, Location strt, Location nd, double step, double animationStep, double circleStep, double radius, double offset) {
        Vector3d start = new Vector3d(strt.getX(), strt.getY(), strt.getZ());
        Vector3d end = new Vector3d(nd.getX(), nd.getY(), nd.getZ());
        //start, end, obvious
        //step = how much to step along the line every rotation
        //circleStep how much to step in radians for every step (like how far to turn)
        //radius = helix radius
        //offset = offsets the angle. change this dynamically to animate it
        Vector3d delta = new Vector3d(end.x - start.x, end.y - start.y, end.z - start.z);
        double length = delta.length();
        double flatLength = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        //find yaw and pitch of the vector
        double yaw = Math.atan2(delta.z, delta.x) - Math.PI / 2;
        double pitch = Math.atan2(delta.y, flatLength);
        new BukkitRunnable() {
            List<Vector3d> cachedParticles = new ArrayList<>();
            double currentDistance = 0;
            double angle = offset;

            @Override
            public void run() {
                if (currentDistance >= length) cancel();

                for (Vector3d pos : cachedParticles) {
                    try {
                        spawnParticle(pos,part);
                    } catch (Exception ex) {
                        srv("&cERROR could not do the thing...\n&e"+ex);
                    }

                }

                for (double d = currentDistance; d < currentDistance + animationStep; d += step) {
                    //get the circle position
                    Vector3d circle = new Vector3d(Math.cos(angle) * radius, Math.sin(angle) * radius, 0);
                    double flatDistance = Math.sqrt(circle.x * circle.x + circle.y * circle.y);
                    //rotate it
                    Vector3d rotatedPitch = new Vector3d(circle.x, flatDistance * Math.sin(pitch) + circle.y * Math.cos(pitch), flatDistance * Math.cos(pitch) - circle.y * Math.sin(pitch));
                    Vector3d yawRotated = new Vector3d(rotatedPitch.x * Math.cos(yaw) - rotatedPitch.z * Math.sin(yaw), rotatedPitch.y, rotatedPitch.x * Math.sin(yaw) + rotatedPitch.z * Math.cos(yaw));
                    Vector3d pos = new Vector3d(start.x + delta.x * (d / delta.length()) + yawRotated.x, start.y + delta.y * (d / delta.length()) + yawRotated.y, start.z + delta.z * (d / delta.length()) + yawRotated.z);
                    cachedParticles.add(pos);
                    try {
                    spawnParticle(pos,part);
                } catch (Exception ex) {
                    srv("&cERROR could not do the thing...\n&e"+ex);
                }
                    angle += circleStep;
                }

                currentDistance += animationStep;
            }
        }.runTaskTimer(plugin,0,1);
    }
    private void spawnParticle(Vector3d pos,Particle part) {
        try {
            World world = dim();
            assert world != null;
            Location loc = new Location(world, pos.x, pos.y, pos.z);
            world.spawnParticle(part, loc, 1, 0, 0, 0, 0);
        } catch (Exception ex) {
            srv("&cERROR could not do the thing...\n&e"+ex);
        }
    }
    public void summonParticleStringHelical(Location startLocation, Location endLocation, Particle particle, int count, double offsetX, double offsetY, double offsetZ, double speed, double helixRadius, double helixPitch) {
        World world = dim();
        if (world == null) return; // Ensure the world is not null

        new BukkitRunnable() {
            private double distance = startLocation.distance(endLocation);
            private double traveled = 0;
            private Location currentLocation = startLocation.clone();
            private double deltaX = (endLocation.getX() - startLocation.getX()) / distance;
            private double deltaY = (endLocation.getY() - startLocation.getY()) / distance;
            private double deltaZ = (endLocation.getZ() - startLocation.getZ()) / distance;
            private double angle = 0;

            @Override
            public void run() {
                if (traveled >= distance) {
                    cancel();
                    return;
                }

                world.spawnParticle(particle, currentLocation, count, offsetX, offsetY, offsetZ, speed);

                // Calculate helix position
                double x = helixRadius * Math.cos(angle);
                double y = helixRadius * Math.sin(angle);
                double z = helixRadius * Math.sin(angle);
                Location helixLocation = currentLocation.clone().add(x, z, 0);

                // Spawn Flame particle at helix position
                //world.spawnParticle(Particle.DRAGON_BREATH, helixLocation, 10, 0, 0, 0, 0);

                // Move the current location along the direction towards the end location
                currentLocation.add(deltaX, deltaY, deltaZ);
                traveled += Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);

                // Increment angle for next helix position
                angle += Math.PI / 5; // Adjust the divisor to change the helix frequency
            }
        }.runTaskTimer(plugin, 0, 1); // Change 'plugin' to your plugin instance
    }
    public static void summonLightningBolt(Location startLocation, Location endLocation, Particle particle, int count, double offsetX, double offsetY, double offsetZ, double speed) {
        World world = startLocation.getWorld();
        if (world == null) return; // Ensure the world is not null

        double startX = startLocation.getX();
        double startY = startLocation.getY();
        double startZ = startLocation.getZ();

        double endX = endLocation.getX();
        double endY = endLocation.getY();
        double endZ = endLocation.getZ();

        double deltaX = endX - startX;
        double deltaY = endY - startY;
        double deltaZ = endZ - startZ;

        double distance = startLocation.distance(endLocation);
        double step = distance / count;

        new BukkitRunnable() {
            private double traveled = 0;
            private Random random = new Random();

            @Override
            public void run() {
                if (traveled >= distance) {
                    cancel();
                    return;
                }

                for (int i = 0; i < count; i++) {
                    double ratio = i / (double) count;
                    double x = startX + deltaX * ratio;
                    double y = startY + deltaY * ratio;
                    double z = startZ + deltaZ * ratio;

                    // Add randomness to the x and z coordinates
                    x += random.nextGaussian() * 0.3;
                    z += random.nextGaussian() * 0.3;

                    // Add some randomness to the y coordinate to create the lightning bolt effect
                    y += random.nextGaussian() * 0.2;

                    world.spawnParticle(particle, new Location(world, x, y, z), 1, offsetX, offsetY, offsetZ, speed);
                }

                traveled += step;
            }
        }.runTaskTimer(plugin, 0, 1);
    }
    public void checkSiegeAge() {
        ArmorStand armorStand = null;
        int maths = 0;
        UUID targ = null;
        if (!armorStandUUIDs.isEmpty()) {
            for (UUID uuid : armorStandUUIDs) {
                armorStand = (ArmorStand) dim().getEntity(uuid);
                int maxAge = getAge();
                maths = maxAge * 20;
                targ = uuid;
                break;
            }
        }
        if(armorStand != null ) {
        int lived = armorStand.getTicksLived();
        if (lived >= maths) {
            Location loc = armorStand.getLocation();
            if (dim().getBlockAt(loc).getType() == Material.SOUL_FIRE) {
                dim().getBlockAt(loc).setType(Material.AIR);
                dim().getBlockAt(loc.add(0, -1, 0)).setType(Material.AIR);

                if(getConfig().getBoolean("strike",true)) {
                    killSiegeZombies(loc, 50);
                }
            }
            armorStandUUIDs.remove(targ);
            armorStand.remove();
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.playEffect(loc, Effect.END_GATEWAY_SPAWN, 1);
                p.playEffect(loc, Effect.DRAGON_BREATH, 0);
                p.playSound(loc, Sound.BLOCK_BEACON_DEACTIVATE, 100, 0);

            }
        }
    }
    }
    public void setZombieDrop(Zombie zombie, Material drop, double dropChance) {
        // Set the drop item
        ItemStack it = new ItemStack(drop);
        zombie.getEquipment().setItemInMainHand(it);

        // Set the drop chance
        zombie.getEquipment().setItemInMainHandDropChance((float) dropChance);
    }
    public void removeSiegeStones()  {
        int c = 0;
        if(!armorStandUUIDs.isEmpty()) {
            for (UUID uuid : armorStandUUIDs) {
                Location loc = dim().getEntity(uuid).getLocation();
                dim().getBlockAt(loc).setType(Material.AIR);
                dim().getBlockAt(loc.add(0, -1, 0)).setType(Material.AIR);
                dim().getEntity(uuid).remove();
                c++;
            }
        }
        armorStandUUIDs.clear();
        if(!armorStandUUIDs.isEmpty()) {
            removeSiegeStones();
        } else {
            srv("&aRemoved &e" + c + "&c siege stones");
        }
    }
    public void summonInvisibleArmorStand(Location location) {
        ArmorStand armorStand = (ArmorStand) location.getWorld().spawnEntity(location, EntityType.ARMOR_STAND);
        UUID uniqueID = armorStand.getUniqueId();
        armorStand.setVisible(false);
        armorStand.setSmall(false); // Optional: make it small if needed
        armorStand.setCustomNameVisible(true); // Optional: hide the name if needed
        armorStand.setGravity(false); // Optional: disable gravity if needed
        armorStand.setAI(false); // Optional: disable AI if needed
        armorStand.setInvulnerable(true); // Optional: make it invulnerable if needed
        armorStand.setPersistent(true); // Optional: make it persistent if needed
        armorStand.setCollidable(false); // Optional: make it non-collidable if needed
        ItemStack skullItem = new ItemStack(Material.ZOMBIE_HEAD);
        Player playername = Bukkit.getPlayer("MHF_herobrine");
        SkullMeta skullMeta = (SkullMeta) skullItem.getItemMeta();
        skullMeta.setOwningPlayer(playername);
        skullItem.setItemMeta(skullMeta);
        armorStand.getEquipment().setHelmet(skullItem);
        armorStand.setCustomName(ColorKey("&6&lSiege Stone"));
        armorStandUUIDs.add(uniqueID);
    }
    public void makeArmorStandLookAtNearestPlayer() {
        //Location armorStandLocation = null;
        if (!armorStandUUIDs.isEmpty()) {
            for (UUID am : armorStandUUIDs) {
                Location armorStandLocation = dim().getEntity(am).getLocation();
                if (armorStandLocation != null) {
                    // Get all nearby entities within a 30-block radius
                    for (Entity entity : armorStandLocation.getWorld().getNearbyEntities(armorStandLocation, 30, 30, 30)) {
                        // Check if the entity is a player
                        if (entity instanceof Player) {

                            // Get the armor stand and update its head rotation
                            if (entity.getLocation().distance(armorStandLocation) <= 30) {
                                ArmorStand armorStand = (ArmorStand) dim().getEntity(am);
                                armorStand.setGravity(false); // Optional: Disable gravity so the armor stand doesn't fall
                                armorStand.setAI(false); // Optional: Disable AI so the armor stand doesn't move
                                // Calculate direction vector from armor stand to player
                                Vector direction = entity.getLocation().toVector().subtract(armorStandLocation.toVector()).normalize();
                                // Calculate yaw and pitch from direction vector
                                double yaw = Math.atan2(-direction.getX(), direction.getZ());
                                double pitch = Math.asin(direction.getY());
                                // Convert yaw and pitch to EulerAngle for head pose
                                EulerAngle headPose = new EulerAngle(-pitch, yaw, 0);
                                armorStand.setHeadPose(headPose);

                                // Set velocity to move armor stand towards player
                                armorStand.setVelocity(direction.multiply(0.5)); // Adjust speed as needed
                            }
                            return;
                        }
                    }
                }
            }
        }
    }
    //end multiblock logic
    public void removeRecipes() {
        NamespacedKey key = new NamespacedKey(this,"sanity_juice");
        getServer().removeRecipe(key);
        srv("&cremoved recipe &e"+key);
        NamespacedKey key2 = new NamespacedKey(this,"jerky");
        getServer().removeRecipe(key2);
        srv("&cremoved recipe &e"+key2);
        NamespacedKey key3 = new NamespacedKey(this,"jerky_Block");
        getServer().removeRecipe(key3);
        srv("&cremoved recipe &e"+key3);
        NamespacedKey key4 = new NamespacedKey(this,"jerkyRev");
        getServer().removeRecipe(key4);
        srv("&cremoved recipe &e"+key4);
    }
    @Override
    public void onDisable() {
        // Plugin shutdown logic
        if(!armorStandUUIDs.isEmpty()) {
            removeSiegeStones();
        }
        removeRecipes();
        cancelSiegeLoop();
        for (Player player : Bukkit.getOnlinePlayers()) {
                setpdc(player, "saved-insanity", getpdc(player, "sanity"));
                setpdc(player, "sanity", "0.0");
                setpdc(player, "insane", "false");
                player.removePotionEffect(PotionEffectType.CONFUSION);
                player.removePotionEffect(PotionEffectType.HUNGER);
                player.removePotionEffect(PotionEffectType.BLINDNESS);
                removeBossBar(player, player.getUniqueId());
                removeBossBar(player, player.getUniqueId());
        }
        for(Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p,Sound.BLOCK_BEACON_DEACTIVATE,100,1);
        }
        srv(prefix()+"&c&lDisabled");
    }


}
