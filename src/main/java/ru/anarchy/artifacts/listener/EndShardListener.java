package ru.anarchy.artifacts.listener;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import ru.anarchy.artifacts.AnarchyArtifactsPlugin;
import ru.anarchy.artifacts.config.ArtifactDefinition;
import ru.anarchy.artifacts.config.PluginConfig;

import java.util.concurrent.ThreadLocalRandom;

public final class EndShardListener implements Listener {

    private final AnarchyArtifactsPlugin plugin;

    public EndShardListener(AnarchyArtifactsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        PluginConfig config = plugin.pluginConfig();
        if (!config.endShardEnabled()) {
            return;
        }
        if (!config.endShardMobs().contains(event.getEntityType())) {
            return;
        }

        World world = event.getEntity().getWorld();
        if (config.endShardOnlyInEnd() && world.getEnvironment() != World.Environment.THE_END) {
            return;
        }

        Player killer = event.getEntity().getKiller();
        if (killer == null) {
            return;
        }

        double bonus = 0.0;
        for (ArtifactDefinition definition : plugin.effectEngine().getActiveDefinitions(killer)) {
            bonus += definition.endShardBonus;
        }

        double chance = Math.min(1.0, config.endShardBaseChance() + bonus);
        if (chance <= 0.0 || ThreadLocalRandom.current().nextDouble() >= chance) {
            return;
        }

        int min = config.endShardMin();
        int max = config.endShardMax();
        int amount = min + ThreadLocalRandom.current().nextInt(Math.max(1, max - min + 1));
        ItemStack shard = plugin.endShardService().create(amount);

        Location location = event.getEntity().getLocation();
        world.dropItemNaturally(location, shard);
    }
}
