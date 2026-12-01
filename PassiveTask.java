package com.joias.plugin.listeners;

import com.joias.plugin.gems.GemType;
import com.joias.plugin.manager.GemManager;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Roda a cada segundo e reaplica os efeitos de vanilla que representam
 * as passivas "sempre ativas" enquanto a joia estiver equipada.
 * Usa efeitos ambientes e sem partículas para não poluir a tela.
 */
public class PassiveTask extends BukkitRunnable {

    private static final int DURATION_TICKS = 60; // um pouco mais que o intervalo da task
    private static final long OUT_OF_COMBAT_MS = 5000;

    private final GemManager gemManager;

    public PassiveTask(GemManager gemManager) {
        this.gemManager = gemManager;
    }

    @Override
    public void run() {
        for (Player player : org.bukkit.Bukkit.getOnlinePlayers()) {
            GemType type = gemManager.getEquipped(player);
            if (type == null) {
                continue;
            }

            switch (type) {
                case RUBI -> apply(player, PotionEffectType.STRENGTH, 0);
                case TOPAZIO -> apply(player, PotionEffectType.SPEED, 0);
                case DIAMANTE -> apply(player, PotionEffectType.RESISTANCE, 0);
                case SAFIRA -> {
                    if (player.isInWater() || player.getEyeLocation().getBlock().isLiquid()) {
                        apply(player, PotionEffectType.WATER_BREATHING, 0);
                        apply(player, PotionEffectType.SPEED, 0);
                    }
                }
                case ESMERALDA -> {
                    if (gemManager.isOutOfCombat(player, OUT_OF_COMBAT_MS)) {
                        apply(player, PotionEffectType.REGENERATION, 0);
                    }
                }
                default -> {
                    // Ônix, Ametista, Gelo, Citrino e Obsidiana são reativos a eventos,
                    // tratados em PassiveEventListener.
                }
            }
        }
    }

    private void apply(Player player, PotionEffectType type, int amplifier) {
        player.addPotionEffect(new PotionEffect(type, DURATION_TICKS, amplifier, true, false, false));
    }
}
