package com.joias.plugin.listeners;

import com.joias.plugin.gems.AbilityExecutor;
import com.joias.plugin.gems.GemType;
import com.joias.plugin.manager.GemManager;
import com.joias.plugin.util.AbilityUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

public class ActiveAbilityListener implements Listener {

    private final GemManager gemManager;
    private final AbilityExecutor abilityExecutor = new AbilityExecutor();

    public ActiveAbilityListener(GemManager gemManager) {
        this.gemManager = gemManager;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return; // evita disparar duas vezes (mão principal + secundária)
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        if (!AbilityUtils.isHoldingSword(player)) {
            return;
        }

        GemType equipped = gemManager.getEquipped(player);
        if (equipped == null) {
            return;
        }

        if (gemManager.isOnCooldown(player, equipped)) {
            long remaining = gemManager.getRemainingCooldown(player, equipped);
            player.sendActionBar("§c" + equipped.getDisplayName() + " §7em recarga: §f"
                    + AbilityUtils.formatSeconds(remaining));
            event.setCancelled(true);
            return;
        }

        event.setCancelled(true);
        gemManager.triggerCooldown(player);
        abilityExecutor.execute(equipped, player);
        player.sendActionBar(equipped.getDisplayName() + " §7ativada!");
    }
}
