package com.joias.plugin.gui;

import com.joias.plugin.gems.GemType;
import com.joias.plugin.manager.GemManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class GemGUI {

    public static final String TITLE = "§5§lJóias Místicas";
    private static final int SIZE = 27;

    // Slots onde cada joia (na ordem do enum) aparece dentro do menu
    private static final int[] SLOTS = {10, 11, 12, 13, 14, 15, 16, 20, 21, 22};

    private final GemManager gemManager;

    public GemGUI(GemManager gemManager) {
        this.gemManager = gemManager;
    }

    public void open(Player player) {
        Inventory inventory = Bukkit.createInventory(null, SIZE, TITLE);
        GemType equipped = gemManager.getEquipped(player);
        GemType[] types = GemType.values();

        for (int i = 0; i < types.length && i < SLOTS.length; i++) {
            GemType type = types[i];
            inventory.setItem(SLOTS[i], buildIcon(player, type, type == equipped));
        }

        player.openInventory(inventory);
    }

    /**
     * Retorna o GemType associado ao slot clicado, ou null se não for um slot de joia.
     */
    public GemType getGemAt(int slot) {
        for (int i = 0; i < SLOTS.length; i++) {
            if (SLOTS[i] == slot) {
                return GemType.values()[i];
            }
        }
        return null;
    }

    private ItemStack buildIcon(Player player, GemType type, boolean isEquipped) {
        ItemStack item = new ItemStack(type.getIcon());
        ItemMeta meta = item.getItemMeta();

        boolean owns = gemManager.playerHasGemItem(player, type);
        String status;
        if (isEquipped) {
            status = "§a✔ Equipada §7(clique para desequipar)";
        } else if (owns) {
            status = "§eClique para equipar";
        } else {
            status = "§cVocê não possui esta joia";
        }

        meta.setDisplayName(type.getDisplayName() + " §8- §7Joia Mística");
        List<String> lore = new ArrayList<>();
        lore.add("");
        lore.add(type.getPassiveDescription());
        lore.add(type.getActiveDescription());
        lore.add("");
        lore.add(status);
        meta.setLore(lore);

        if (isEquipped) {
            meta.setEnchantmentGlintOverride(true);
        }

        item.setItemMeta(meta);
        return item;
    }
}
