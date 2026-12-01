package com.joias.plugin.util;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class AbilityUtils {

    /**
     * Procura a entidade viva mais próxima que esteja no cone de mira do jogador,
     * dentro do alcance informado. Usada pelas habilidades ativas que miram em alvos.
     */
    public static LivingEntity getTargetEntity(Player player, double range) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();

        LivingEntity closest = null;
        double closestDistance = range;

        for (Entity entity : player.getNearbyEntities(range, range, range)) {
            if (!(entity instanceof LivingEntity living) || entity.equals(player)) {
                continue;
            }

            Vector toEntity = living.getEyeLocation().toVector().subtract(eye.toVector());
            double distance = toEntity.length();
            if (distance > range || distance < 0.1) {
                continue;
            }
            toEntity.normalize();

            double dot = direction.dot(toEntity);
            // dot > 0.85 equivale a um cone de mira estreito (~30 graus)
            if (dot > 0.85 && distance < closestDistance) {
                closestDistance = distance;
                closest = living;
            }
        }
        return closest;
    }

    public static boolean isHoldingSword(Player player) {
        var item = player.getInventory().getItemInMainHand();
        return item.getType().name().endsWith("_SWORD");
    }

    public static String formatSeconds(long millis) {
        long seconds = (millis + 999) / 1000;
        return seconds + "s";
    }
}
