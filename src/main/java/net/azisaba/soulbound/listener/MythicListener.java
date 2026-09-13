package net.azisaba.soulbound.listener;

import net.azisaba.soulbound.Soulbound;
import net.azisaba.soulbound.util.ItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class MythicListener implements Listener {
    private final Soulbound plugin;

    public MythicListener(Soulbound plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!e.getPlayer().isOnline()) return;
            Inventory inventory = e.getPlayer().getInventory();
            for (int i = 0; i < inventory.getSize(); i++) {
                ItemStack item = inventory.getItem(i);
                if (item == null) continue;
                if (plugin.getSoulboundMythicItems().contains(ItemUtil.getMythicType(item))) {
                    ItemStack applied = ItemUtil.applySoulbound(item, e.getPlayer().getUniqueId());
                    inventory.setItem(i, applied);
                }
            }
        }, 20 * 5);
    }
}
