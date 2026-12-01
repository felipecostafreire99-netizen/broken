package com.joias.plugin.manager;

import com.joias.plugin.gems.GemItemFactory;
import com.joias.plugin.gems.GemType;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GemManager {

    private final Plugin plugin;
    private final File dataFile;
    private final YamlConfiguration data;

    // Jogador -> joia equipada
    private final Map<UUID, GemType> equipped = new HashMap<>();
    // Jogador -> timestamp (ms) da última ativação (cooldown da habilidade ativa)
    private final Map<UUID, Long> lastActiveUse = new HashMap<>();
    // Jogador -> timestamp (ms) do último dano dado/recebido (para Esmeralda)
    private final Map<UUID, Long> lastCombatTime = new HashMap<>();

    public GemManager(Plugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
        this.data = YamlConfiguration.loadConfiguration(dataFile);
        load();
    }

    // ---------- Persistência ----------

    public void load() {
        if (!dataFile.exists()) {
            return;
        }
        if (data.isConfigurationSection("equipped")) {
            for (String uuidStr : data.getConfigurationSection("equipped").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(uuidStr);
                    String gemId = data.getString("equipped." + uuidStr);
                    GemType type = GemType.fromId(gemId);
                    if (type != null) {
                        equipped.put(uuid, type);
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    public void save() {
        data.set("equipped", null);
        for (Map.Entry<UUID, GemType> entry : equipped.entrySet()) {
            data.set("equipped." + entry.getKey(), entry.getValue().getId());
        }
        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            data.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().warning("Não foi possível salvar data.yml: " + e.getMessage());
        }
    }

    // ---------- Estado das joias ----------

    public GemType getEquipped(Player player) {
        return equipped.get(player.getUniqueId());
    }

    public boolean hasEquipped(Player player) {
        return equipped.containsKey(player.getUniqueId());
    }

    /**
     * Tenta equipar a joia informada. O jogador precisa ter o item correspondente
     * no inventário. Se já houver outra joia equipada, ela é devolvida ao inventário.
     *
     * @return true se conseguiu equipar
     */
    public boolean equip(Player player, GemType type) {
        ItemStack found = findGemItem(player, type);
        if (found == null) {
            return false;
        }

        // Desequipa a joia atual, se houver
        unequip(player, true);

        found.setAmount(found.getAmount() - 1);
        equipped.put(player.getUniqueId(), type);
        save();
        return true;
    }

    /**
     * Remove a joia equipada, devolvendo o item físico ao inventário do jogador
     * (a menos que returnItem seja false, usado quando a joia vai ser dropada).
     */
    public void unequip(Player player, boolean returnItem) {
        GemType current = equipped.remove(player.getUniqueId());
        if (current == null) {
            return;
        }
        if (returnItem) {
            ItemStack item = GemItemFactory.createGemItem(current);
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(item);
            for (ItemStack extra : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), extra);
            }
        }
        save();
    }

    /**
     * Ao morrer: dropa a joia equipada no chão e limpa o estado (sem devolver ao inventário).
     */
    public ItemStack clearOnDeath(Player player) {
        GemType current = equipped.remove(player.getUniqueId());
        if (current == null) {
            return null;
        }
        save();
        return GemItemFactory.createGemItem(current);
    }

    private ItemStack findGemItem(Player player, GemType type) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && GemItemFactory.getGemType(item) == type) {
                return item;
            }
        }
        return null;
    }

    public boolean playerHasGemItem(Player player, GemType type) {
        return findGemItem(player, type) != null;
    }

    // ---------- Cooldown da habilidade ativa ----------

    public boolean isOnCooldown(Player player, GemType type) {
        return getRemainingCooldown(player, type) > 0;
    }

    public long getRemainingCooldown(Player player, GemType type) {
        Long last = lastActiveUse.get(player.getUniqueId());
        if (last == null) {
            return 0;
        }
        long elapsed = System.currentTimeMillis() - last;
        long cooldownMs = type.getCooldownSeconds() * 1000L;
        long remaining = cooldownMs - elapsed;
        return Math.max(0, remaining);
    }

    public void triggerCooldown(Player player) {
        lastActiveUse.put(player.getUniqueId(), System.currentTimeMillis());
    }

    // ---------- Rastreamento de combate (Esmeralda) ----------

    public void markCombat(Player player) {
        lastCombatTime.put(player.getUniqueId(), System.currentTimeMillis());
    }

    public boolean isOutOfCombat(Player player, long thresholdMs) {
        Long last = lastCombatTime.get(player.getUniqueId());
        if (last == null) {
            return true;
        }
        return (System.currentTimeMillis() - last) >= thresholdMs;
    }
}
