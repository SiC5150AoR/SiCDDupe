package com.custom.sicddupe;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SiCDDupe extends JavaPlugin implements Listener {

    private final Map<UUID, Long> lastRotated = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("SiCDDupe loaded! Dupe enabled: " + isDupeEnabled());
    }

    private boolean isDupeEnabled() {
        return getConfig().getBoolean("enabled", true);
    }

    private void setDupeEnabled(boolean state) {
        getConfig().set("enabled", state);
        saveConfig();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFrameRotate(PlayerInteractEntityEvent event) {
        if (!isDupeEnabled()) return;

        Entity entity = event.getRightClicked();
        if (entity instanceof ItemFrame frame) {
            ItemStack item = frame.getItem();
            if (item != null && item.getType() != Material.AIR) {
                lastRotated.put(frame.getUniqueId(), System.currentTimeMillis());
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFrameHit(EntityDamageByEntityEvent event) {
        if (!isDupeEnabled()) return;
        if (!(event.getDamager() instanceof Player)) return;

        if (event.getEntity() instanceof ItemFrame frame) {
            tryDuplicate(frame);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFrameBreak(HangingBreakByEntityEvent event) {
        if (!isDupeEnabled()) return;
        if (!(event.getRemover() instanceof Player)) return;

        if (event.getEntity() instanceof ItemFrame frame) {
            tryDuplicate(frame);
        }
    }

    private void tryDuplicate(ItemFrame frame) {
        UUID id = frame.getUniqueId();
        Long rotatedAt = lastRotated.remove(id);
        if (rotatedAt == null) return;

        long window = getConfig().getLong("window-ms", 250L);
        if (System.currentTimeMillis() - rotatedAt <= window) {
            ItemStack item = frame.getItem();
            if (item != null && item.getType() != Material.AIR) {
                frame.getWorld().dropItemNaturally(frame.getLocation(), item.clone());
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String cmd = command.getName().toLowerCase();

        if (cmd.equals("not2b2t")) {
            setDupeEnabled(true);
            sender.sendMessage(ChatColor.GREEN + "[SiCDDupe] Item frame dupe is now ENABLED.");
            return true;
        }

        if (cmd.equals("yea2b2t")) {
            setDupeEnabled(false);
            lastRotated.clear();
            sender.sendMessage(ChatColor.RED + "[SiCDDupe] Item frame dupe is now DISABLED.");
            return true;
        }

        return false;
    }
}
