package com.joias.plugin.gems;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.List;

public class GemItemFactory {

    private static NamespacedKey gemKey;

    public static void init(Plugin plugin) {
        gemKey = new NamespacedKey(plugin, "gem_type");
    }

    public static NamespacedKey getGemKey() {
        return gemKey;
    }

    /**
     * Cria o ItemStack físico de uma joia, já marcado com sua tag identificadora.
     */
    public static ItemStack createGemItem(GemType type) {
        ItemStack item = new ItemStack(type.getIcon());
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(type.getDisplayName() + " §8- §7Joia Mística");
        meta.setLore(List.of(
                "",
                type.getPassiveDescription(),
                type.getActiveDescription(),
                "",
                "§8Use /joia menu para equipar"
        ));
        meta.setEnchantmentGlintOverride(true);

        meta.getPersistentDataContainer().set(gemKey, PersistentDataType.STRING, type.name());
        item.setItemMeta(meta);
        return item;
    }

    /**
     * Retorna o tipo de joia representado por esse item, ou null caso não seja uma joia.
     */
    public static GemType getGemType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        String value = meta.getPersistentDataContainer().get(gemKey, PersistentDataType.STRING);
        if (value == null) {
            return null;
        }
        try {
            return GemType.valueOf(value);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
