package com.joias.plugin.gui;

import com.joias.plugin.gems.GemType;
import com.joias.plugin.manager.GemManager;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class GemGUIListener implements Listener {

    private final GemManager gemManager;
    private final GemGUI gemGUI;

    public GemGUIListener(GemManager gemManager, GemGUI gemGUI) {
        this.gemManager = gemManager;
        this.gemGUI = gemGUI;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!GemGUI.TITLE.equals(event.getView().getTitle())) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        GemType clicked = gemGUI.getGemAt(event.getRawSlot());
        if (clicked == null) {
            return;
        }

        GemType currentlyEquipped = gemManager.getEquipped(player);

        if (clicked == currentlyEquipped) {
            gemManager.unequip(player, true);
            player.sendMessage("§7Você desequipou " + clicked.getDisplayName() + "§7.");
            player.playSound(player.getLocation(), Sound.BLOCK_LEVER_CLICK, 1f, 1f);
        } else if (gemManager.playerHasGemItem(player, clicked)) {
            gemManager.equip(player, clicked);
            player.sendMessage("§aVocê equipou " + clicked.getDisplayName() + "§a!");
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.5f);
        } else {
            player.sendMessage("§cVocê não possui essa joia!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        gemGUI.open(player); // reabre atualizado
    }
}
