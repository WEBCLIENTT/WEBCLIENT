package de.websmp.spawnershop;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

public class SpawnerShop extends JavaPlugin implements CommandExecutor, Listener {

    private File shardFile;

    @Override
    public void onEnable() {
        shardFile = new File("plugins/WebSMPWorth/shard.yml");
        getCommand("spawners").setExecutor(this);
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    private int getGems(Player player) {
        if (!shardFile.exists()) return 0;
        FileConfiguration cfg = YamlConfiguration.loadConfiguration(shardFile);
        return cfg.getInt(player.getUniqueId().toString(), 0);
    }

    private void removeGems(Player player, int amount) {
        if (!shardFile.exists()) return;
        FileConfiguration cfg = YamlConfiguration.loadConfiguration(shardFile);
        int current = cfg.getInt(player.getUniqueId().toString(), 0);
        cfg.set(player.getUniqueId().toString(), Math.max(0, current - amount));
        try {
            cfg.save(shardFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;

        int gems = getGems(player);
        Inventory inv = Bukkit.createInventory(null, 27, ChatColor.DARK_GRAY + "Spawner Shop (" + ChatColor.AQUA + gems + " Gems" + ChatColor.DARK_GRAY + ")");

        ItemStack glass = createItem(Material.BLACK_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 27; i++) inv.setItem(i, glass);

        inv.setItem(10, createItem(Material.CHICKEN_SPAWN_EGG, "§f§lHuhn Spawner", "§7Preis: §b200 Gems", "", "§eKlicke zum Kaufen!"));
        inv.setItem(11, createItem(Material.PIG_SPAWN_EGG, "§d§lSchwein Spawner", "§7Preis: §b250 Gems", "", "§eKlicke zum Kaufen!"));
        inv.setItem(12, createItem(Material.COW_SPAWN_EGG, "§6§lKuh Spawner", "§7Preis: §b350 Gems", "", "§eKlicke zum Kaufen!"));
        inv.setItem(13, createItem(Material.ZOMBIE_HEAD, "§2§lZombie Spawner", "§7Preis: §b500 Gems", "", "§eKlicke zum Kaufen!"));
        inv.setItem(14, createItem(Material.CREEPER_HEAD, "§a§lCreeper Spawner", "§7Preis: §b600 Gems", "", "§eKlicke zum Kaufen!"));
        inv.setItem(15, createItem(Material.BLAZE_ROD, "§e§lBlaze Spawner", "§7Preis: §b700 Gems", "", "§eKlicke zum Kaufen!"));
        inv.setItem(16, createItem(Material.SKELETON_SKULL, "§f§lSkeleton Spawner §c(Teuerster)", "§7Preis: §b800 Gems", "", "§eKlicke zum Kaufen!"));

        player.openInventory(inv);
        return true;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!e.getView().getTitle().startsWith(ChatColor.DARK_GRAY + "Spawner Shop")) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player player)) return;

        int preis;
        String mob;
        String name;

        switch (e.getRawSlot()) {
            case 10 -> { preis = 200; mob = "chicken"; name = "§fHuhn Spawner"; }
            case 11 -> { preis = 250; mob = "pig"; name = "§dSchwein Spawner"; }
            case 12 -> { preis = 350; mob = "cow"; name = "§6Kuh Spawner"; }
            case 13 -> { preis = 500; mob = "zombie"; name = "§2Zombie Spawner"; }
            case 14 -> { preis = 600; mob = "creeper"; name = "§aCreeper Spawner"; }
            case 15 -> { preis = 700; mob = "blaze"; name = "§eBlaze Spawner"; }
            case 16 -> { preis = 800; mob = "skeleton"; name = "§fSkeleton Spawner"; }
            default -> { return; }
        }

        int gems = getGems(player);
        if (gems >= preis) {
            removeGems(player, preis);
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "ss give " + player.getName() + " " + mob + " 1");
            player.sendMessage("§aDu hast einen " + name + " §afuer §b" + preis + " Gems §agekauft!");
            player.closeInventory();
        } else {
            player.sendMessage("§cNicht genug Gems! (Benoetigt: §b" + preis + " Gems§c, du hast: §b" + gems + "§c)");
        }
    }

    private ItemStack createItem(Material mat, String name, String... lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore.length > 0) meta.setLore(Arrays.asList(lore));
            item.setItemMeta(meta);
        }
        return item;
    }
}
