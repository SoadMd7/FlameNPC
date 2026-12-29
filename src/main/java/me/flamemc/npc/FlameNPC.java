
package me.flamemc.npc;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public final class FlameNPC extends JavaPlugin implements Listener {

    private NamespacedKey npcKey;

    @Override
    public void onEnable() {
        npcKey = new NamespacedKey(this, "npc_name");
        saveDefaultConfig();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("FlameNPC Enabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd,
                             String label, String[] args) {

        if (!sender.hasPermission("flamenpc.admin")) {
            sender.sendMessage("No permission!");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage("/fnpc create <name>");
            sender.sendMessage("/fnpc remove <name>");
            sender.sendMessage("/fnpc list");
            return true;
        }

        if (args[0].equalsIgnoreCase("create")) {
            if (!(sender instanceof org.bukkit.entity.Player p)) return true;
            if (args.length < 2) return true;

            String name = args[1];

            Villager npc = (Villager) p.getWorld()
                    .spawnEntity(p.getLocation(), EntityType.VILLAGER);

            setupNPC(npc, name);

            String path = "npcs." + name;
            getConfig().set(path + ".uuid", npc.getUniqueId().toString());
            getConfig().set(path + ".world", p.getWorld().getName());
            getConfig().set(path + ".x", p.getLocation().getX());
            getConfig().set(path + ".y", p.getLocation().getY());
            getConfig().set(path + ".z", p.getLocation().getZ());

            saveConfig();
            p.sendMessage("§aNPC created: " + name);
            return true;
        }

        if (args[0].equalsIgnoreCase("remove")) {
            if (args.length < 2) return true;

            String path = "npcs." + args[1];
            String uuidText = getConfig().getString(path + ".uuid");

            if (uuidText != null) {
                Entity entity = Bukkit.getEntity(UUID.fromString(uuidText));
                if (entity != null) entity.remove();

                getConfig().set(path, null);
                saveConfig();
                sender.sendMessage("§cNPC removed!");
            } else {
                sender.sendMessage("§cNPC not found!");
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("list")) {
            ConfigurationSection section =
                    getConfig().getConfigurationSection("npcs");

            sender.sendMessage("§6FlameNPC List:");

            if (section != null) {
                for (String name : section.getKeys(false)) {
                    sender.sendMessage("§e- " + name);
                }
            }
            return true;
        }

        return true;
    }

    private void setupNPC(Villager npc, String name) {
        npc.setAI(false);
        npc.setInvulnerable(true);
        npc.setSilent(true);
        npc.setCustomName(ChatColor.YELLOW + name);
        npc.setCustomNameVisible(true);
        npc.setRemoveWhenFarAway(false);

        npc.getPersistentDataContainer().set(
                npcKey,
                PersistentDataType.STRING,
                name
        );
    }

    @EventHandler
    public void onClick(PlayerInteractEntityEvent event) {
        Entity entity = event.getRightClicked();

        String name = entity.getPersistentDataContainer().get(
                npcKey,
                PersistentDataType.STRING
        );

        if (name == null) return;

        event.setCancelled(true);

        String command = getConfig().getString(
                "npcs." + name + ".command", ""
        );

        if (!command.isEmpty()) {
            Bukkit.dispatchCommand(event.getPlayer(), command);
        }
    }
}
