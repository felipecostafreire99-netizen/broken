package com.joias.plugin.listeners;

import com.joias.plugin.gems.GemItemFactory;
import com.joias.plugin.gems.GemType;
import com.joias.plugin.manager.GemManager;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class PassiveEventListener implements Listener {

    // Efeitos considerados "negativos" para a passiva da Obsidiana
    private static final Set<PotionEffectType> NEGATIVE_EFFECTS = Set.of(
            PotionEffectType.POISON, PotionEffectType.WITHER, PotionEffectType.SLOWNESS,
            PotionEffectType.WEAKNESS, PotionEffectType.BLINDNESS, PotionEffectType.NAUSEA,
            PotionEffectType.HUNGER, PotionEffectType.LEVITATION, PotionEffectType.UNLUCK,
            PotionEffectType.BAD_OMEN, PotionEffectType.DARKNESS
    );

    // Evita loop infinito ao reaplicar efeito reduzido da Obsidiana
    private final Set<java.util.UUID> processingObsidian = new HashSet<>();

    private final GemManager gemManager;

    public PassiveEventListener(GemManager gemManager) {
        this.gemManager = gemManager;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }

        gemManager.markCombat(victim);
        if (event.getDamager() instanceof Player attacker) {
            gemManager.markCombat(attacker);
        }

        GemType victimGem = gemManager.getEquipped(victim);
        if (victimGem == null) {
            return;
        }

        switch (victimGem) {
            case ONIX -> {
                if (ThreadLocalRandom.current().nextDouble() < 0.25) {
                    victim.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 1));
                }
            }
            case CITRINO -> victim.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 0));
            case GELO -> {
                if (ThreadLocalRandom.current().nextDouble() < 0.2
                        && event.getDamager() instanceof LivingEntity attacker) {
                    attacker.damage(2.0, victim);
                }
            }
            default -> {
            }
        }
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onFallDamage(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (gemManager.getEquipped(player) == GemType.AMETISTA) {
            event.setDamage(event.getDamage() * 0.5);
        }
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onPotionEffect(EntityPotionEffectEvent event) {
        if (event.getAction() != EntityPotionEffectEvent.Action.ADDED) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (processingObsidian.contains(player.getUniqueId())) {
            return;
        }
        if (gemManager.getEquipped(player) != GemType.OBSIDIANA) {
            return;
        }
        PotionEffect newEffect = event.getNewEffect();
        if (newEffect == null || !NEGATIVE_EFFECTS.contains(newEffect.getType())) {
            return;
        }

        event.setCancelled(true);
        int reducedDuration = Math.max(1, newEffect.getDuration() / 2);
        PotionEffect halved = new PotionEffect(
                newEffect.getType(), reducedDuration, newEffect.getAmplifier(),
                newEffect.isAmbient(), newEffect.hasParticles(), newEffect.hasIcon()
        );

        processingObsidian.add(player.getUniqueId());
        player.addPotionEffect(halved);
        processingObsidian.remove(player.getUniqueId());
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball snowball)) {
            return;
        }
        String tag = snowball.getPersistentDataContainer()
                .get(GemItemFactory.getGemKey(), PersistentDataType.STRING);
        if (!"GELO_ESTILHACO".equals(tag)) {
            return;
        }
        if (event.getHitEntity() instanceof LivingEntity target) {
            target.damage(4.0);
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1));
        }
    }
}
