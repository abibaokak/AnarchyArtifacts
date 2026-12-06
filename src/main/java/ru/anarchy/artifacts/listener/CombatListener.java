package ru.anarchy.artifacts.listener;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.projectiles.ProjectileSource;
import ru.anarchy.artifacts.AnarchyArtifactsPlugin;
import ru.anarchy.artifacts.config.ArtifactDefinition;

public final class CombatListener implements Listener {

    private final AnarchyArtifactsPlugin plugin;

    public CombatListener(AnarchyArtifactsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        Player attacker = resolveAttacker(event.getDamager());
        if (attacker == null) {
            return;
        }

        Entity victim = event.getEntity();
        if (!(victim instanceof LivingEntity living)) {
            return;
        }
        if (living instanceof Player) {
            return;
        }

        double bonus = 0.0;
        for (ArtifactDefinition definition : plugin.effectEngine().getActiveDefinitions(attacker)) {
            bonus += definition.damageVsMobs;
        }
        if (bonus <= 0.0) {
            return;
        }

        double multiplier = 1.0 + bonus;
        event.setDamage(event.getDamage() * multiplier);
    }

    private Player resolveAttacker(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof Projectile projectile) {
            ProjectileSource source = projectile.getShooter();
            if (source instanceof Player player) {
                return player;
            }
        }
        return null;
    }
}
