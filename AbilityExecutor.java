package com.joias.plugin.gems;

import com.joias.plugin.util.AbilityUtils;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

/**
 * Executa o efeito de cada habilidade ATIVA (acionada com clique direito + espada).
 */
public class AbilityExecutor {

    public void execute(GemType type, Player player) {
        switch (type) {
            case RUBI -> rajadaIgnea(player);
            case TOPAZIO -> raio(player);
            case ONIX -> passoSombrio(player);
            case AMETISTA -> impulso(player);
            case ESMERALDA -> cura(player);
            case SAFIRA -> onda(player);
            case GELO -> estilhaco(player);
            case CITRINO -> rajadaVento(player);
            case OBSIDIANA -> toxina(player);
            case DIAMANTE -> fortaleza(player);
        }
    }

    private void rajadaIgnea(Player player) {
        LivingEntity target = AbilityUtils.getTargetEntity(player, 6);
        player.getWorld().spawnParticle(Particle.FLAME, player.getEyeLocation(), 20, 0.3, 0.3, 0.3, 0.02);
        player.playSound(player.getLocation(), Sound.ITEM_FIRECHARGE_USE, 1f, 1f);

        if (target != null) {
            target.damage(6.0, player);
            target.setFireTicks(100);
            target.getWorld().spawnParticle(Particle.FLAME, target.getLocation(), 30, 0.4, 0.6, 0.4, 0.03);
        }
    }

    private void raio(Player player) {
        LivingEntity target = AbilityUtils.getTargetEntity(player, 8);
        if (target != null) {
            target.getWorld().strikeLightningEffect(target.getLocation());
            target.damage(5.0, player);
        } else {
            player.sendMessage("§eNenhum alvo na mira.");
        }
    }

    private void passoSombrio(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();

        RayTraceResult hit = player.getWorld().rayTraceBlocks(eye, direction, 8, FluidCollisionMode.NEVER, true);
        double distance = hit != null ? Math.max(0.5, hit.getHitPosition().distance(eye.toVector()) - 0.5) : 8;

        Location destination = eye.clone().add(direction.multiply(distance));
        destination.setY(player.getLocation().getY());
        destination.setYaw(player.getLocation().getYaw());
        destination.setPitch(player.getLocation().getPitch());

        // Ajusta para não teleportar dentro de blocos sólidos
        World world = player.getWorld();
        Block feet = world.getBlockAt(destination);
        Block head = feet.getRelative(0, 1, 0);
        if (feet.getType().isSolid() || head.getType().isSolid()) {
            player.sendMessage("§cNão há espaço suficiente para o teleporte!");
            return;
        }

        player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation(), 30, 0.3, 0.5, 0.3, 0.1);
        player.teleport(destination);
        player.getWorld().spawnParticle(Particle.PORTAL, destination, 30, 0.3, 0.5, 0.3, 0.1);
        player.playSound(destination, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
    }

    private void impulso(Player player) {
        Vector direction = player.getLocation().getDirection().normalize().multiply(1.8);
        direction.setY(0.6);
        player.setVelocity(direction);
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 20, 0.3, 0.1, 0.3, 0.05);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1f, 1.5f);
    }

    private void cura(Player player) {
        double maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        double newHealth = Math.min(maxHealth, player.getHealth() + 8.0);
        player.setHealth(newHealth);
        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1, 0), 8, 0.4, 0.4, 0.4, 0);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.6f, 1.8f);
    }

    private void onda(Player player) {
        Location center = player.getLocation();
        player.getWorld().spawnParticle(Particle.SPLASH, center, 60, 2, 0.3, 2, 0.05);
        player.playSound(center, Sound.ENTITY_DOLPHIN_SPLASH, 1f, 1f);

        for (Entity entity : player.getNearbyEntities(4, 3, 4)) {
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }
            Vector push = living.getLocation().toVector().subtract(center.toVector());
            if (push.lengthSquared() < 0.01) {
                push = new Vector(1, 0, 0);
            }
            push.normalize().multiply(1.4);
            push.setY(0.35);
            living.setVelocity(living.getVelocity().add(push));
        }
    }

    private void estilhaco(Player player) {
        Snowball snowball = player.launchProjectile(Snowball.class);
        snowball.setVelocity(player.getLocation().getDirection().multiply(1.6));
        snowball.getPersistentDataContainer().set(
                GemItemFactory.getGemKey(), org.bukkit.persistence.PersistentDataType.STRING, "GELO_ESTILHACO"
        );
        player.playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 1f, 1.4f);
    }

    private void rajadaVento(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection().normalize();
        player.getWorld().spawnParticle(Particle.CLOUD, eye, 25, 0.5, 0.3, 0.5, 0.05);
        player.playSound(player.getLocation(), Sound.ITEM_TRIDENT_RIPTIDE_1, 1f, 1f);

        for (Entity entity : player.getNearbyEntities(5, 3, 5)) {
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }
            Vector toEntity = living.getLocation().toVector().subtract(player.getLocation().toVector());
            if (toEntity.lengthSquared() > 25) {
                continue;
            }
            toEntity.normalize();
            if (direction.dot(toEntity) < 0.5) {
                continue; // fora do cone frontal
            }
            Vector push = direction.clone().multiply(1.6);
            push.setY(0.3);
            living.setVelocity(living.getVelocity().add(push));
        }
    }

    private void toxina(Player player) {
        LivingEntity target = AbilityUtils.getTargetEntity(player, 6);
        if (target == null) {
            player.sendMessage("§eNenhum alvo na mira.");
            return;
        }
        target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 100, 1));
        target.getWorld().spawnParticle(Particle.WITCH, target.getLocation().add(0, 1, 0), 20, 0.3, 0.5, 0.3, 0.05);
        player.playSound(player.getLocation(), Sound.ENTITY_WITCH_THROW, 1f, 1f);
    }

    private void fortaleza(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 100, 2));
        player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1, 0), 25, 0.4, 0.8, 0.4, 0.02);
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.6f, 1.6f);
    }
}
