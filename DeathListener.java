package com.joias.plugin.listeners;

import com.joias.plugin.manager.GemManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

public class DeathListener implements Listener {

    private final GemManager gemManager;

    public DeathListener(GemManager gemManager) {
        this.gemManager = gemManager;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        ItemStack gemItem = gemManager.clearOnDeath(victim);
        if (gemItem != null) {
            victim.getWorld().dropItemNaturally(victim.getLocation(), gemItem);
        }
    }
}
