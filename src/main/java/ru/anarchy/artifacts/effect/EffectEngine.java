package ru.anarchy.artifacts.effect;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import ru.anarchy.artifacts.AnarchyArtifactsPlugin;
import ru.anarchy.artifacts.config.ArtifactDefinition;
import ru.anarchy.artifacts.config.ArtifactRegistry;
import ru.anarchy.artifacts.config.ArtifactType;
import ru.anarchy.artifacts.config.PluginConfig;
import ru.anarchy.artifacts.config.Trigger;
import ru.anarchy.artifacts.item.ArtifactFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class EffectEngine {

    private static final List<Attribute> USED_ATTRIBUTES = List.of(
            Attribute.ARMOR,
            Attribute.MAX_HEALTH,
            Attribute.MOVEMENT_SPEED,
            Attribute.ATTACK_DAMAGE,
            Attribute.ATTACK_SPEED,
            Attribute.KNOCKBACK_RESISTANCE
    );

    private final AnarchyArtifactsPlugin plugin;
    private final ArtifactRegistry registry;
    private final PluginConfig config;
    private final ArtifactFactory factory;
    private final String modifierNamespace;

    private final Map<UUID, PlayerState> states = new HashMap<>();
    private final Set<UUID> pendingScans = new HashSet<>();
    private BukkitTask task;

    public EffectEngine(AnarchyArtifactsPlugin plugin, ArtifactRegistry registry, PluginConfig config, ArtifactFactory factory) {
        this.plugin = plugin;
        this.registry = registry;
        this.config = config;
        this.factory = factory;
        this.modifierNamespace = plugin.getName().toLowerCase(Locale.ROOT);
    }

    public void start() {
        stopTask();
        for (Player player : Bukkit.getOnlinePlayers()) {
            scan(player);
        }
        long interval = Math.max(5, config.scanIntervalTicks());
        this.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                scan(player);
            }
        }, 20L, interval);
    }

    public void reload() {
        shutdown();
        start();
    }

    public void shutdown() {
        stopTask();
        for (Player player : Bukkit.getOnlinePlayers()) {
            removeModifiers(player);
            PlayerState state = states.get(player.getUniqueId());
            if (state != null && state.nightVision) {
                player.removePotionEffect(PotionEffectType.NIGHT_VISION);
            }
        }
        states.clear();
        pendingScans.clear();
    }

    private void stopTask() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public void schedule(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        UUID uuid = player.getUniqueId();
        if (!pendingScans.add(uuid)) {
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> {
            pendingScans.remove(uuid);
            if (player.isOnline()) {
                scan(player);
            }
        });
    }

    public List<ArtifactDefinition> getActiveDefinitions(Player player) {
        if (player == null) {
            return List.of();
        }
        return collectActive(player);
    }

    public void handleQuit(Player player) {
        UUID uuid = player.getUniqueId();
        removeModifiers(player);
        PlayerState state = states.remove(uuid);
        if (state != null && state.nightVision) {
            player.removePotionEffect(PotionEffectType.NIGHT_VISION);
        }
        pendingScans.remove(uuid);
    }

    public void handleDeath(Player player) {
        removeModifiers(player);
        PlayerState state = states.get(player.getUniqueId());
        if (state != null) {
            state.signature = "";
            state.active = List.of();
            state.nextRegen = 0L;
            state.nightVision = false;
        }
    }

    public void handleRespawn(Player player) {
        removeModifiers(player);
        states.remove(player.getUniqueId());
        schedule(player);
    }

    private void scan(Player player) {
        if (!player.isOnline() || player.isDead()) {
            return;
        }

        List<ArtifactDefinition> active = collectActive(player);
        PlayerState state = states.computeIfAbsent(player.getUniqueId(), ignored -> new PlayerState());
        String signature = active.stream().map(definition -> definition.id).collect(Collectors.joining(","));

        if (!signature.equals(state.signature)) {
            removeModifiers(player);
            applyModifiers(player, active);
            clampHealth(player);
            state.signature = signature;
        }
        state.active = active;

        applyNightVision(player, active, state);
        applyRegeneration(player, active, state);
    }

    private void applyNightVision(Player player, List<ArtifactDefinition> active, PlayerState state) {
        boolean inEnd = player.getWorld().getEnvironment() == World.Environment.THE_END;
        boolean wanted = inEnd && active.stream().anyMatch(definition -> definition.nightVisionInEnd);

        if (wanted) {
            PotionEffect current = player.getPotionEffect(PotionEffectType.NIGHT_VISION);
            if (!state.nightVision || current == null || current.getDuration() < 100) {
                player.addPotionEffect(new PotionEffect(
                        PotionEffectType.NIGHT_VISION,
                        20 * 30,
                        0,
                        true,
                        false,
                        false
                ));
            }
            state.nightVision = true;
        } else if (state.nightVision) {
            player.removePotionEffect(PotionEffectType.NIGHT_VISION);
            state.nightVision = false;
        }
    }

    private void applyRegeneration(Player player, List<ArtifactDefinition> active, PlayerState state) {
        double amount = active.stream()
                .mapToDouble(definition -> definition.regenerationAmount)
                .sum();

        if (amount <= 0.0) {
            state.nextRegen = 0L;
            return;
        }

        int intervalSeconds = active.stream()
                .filter(definition -> definition.regenerationAmount > 0.0)
                .mapToInt(definition -> definition.regenerationIntervalSeconds)
                .min()
                .orElse(4);

        long now = System.currentTimeMillis();
        if (state.nextRegen != 0L && now < state.nextRegen) {
            return;
        }

        AttributeInstance maxHealthAttribute = player.getAttribute(Attribute.MAX_HEALTH);
        double maxHealth = maxHealthAttribute != null ? maxHealthAttribute.getValue() : 20.0;
        double newHealth = Math.min(maxHealth, player.getHealth() + amount);
        if (newHealth > player.getHealth()) {
            player.setHealth(newHealth);
        }
        state.nextRegen = now + intervalSeconds * 1000L;
    }

    private void applyModifiers(Player player, List<ArtifactDefinition> active) {
        for (ArtifactDefinition definition : active) {
            addModifier(player, Attribute.ARMOR, definition.armor, AttributeModifier.Operation.ADD_NUMBER, definition.id, "armor");
            addModifier(player, Attribute.MAX_HEALTH, definition.maxHealthHearts * 2.0, AttributeModifier.Operation.ADD_NUMBER, definition.id, "health");
            addModifier(player, Attribute.MOVEMENT_SPEED, definition.movementSpeed, AttributeModifier.Operation.ADD_SCALAR, definition.id, "speed");
            addModifier(player, Attribute.ATTACK_DAMAGE, definition.attackDamage, AttributeModifier.Operation.ADD_NUMBER, definition.id, "damage");
            addModifier(player, Attribute.ATTACK_DAMAGE, definition.attackDamagePercent, AttributeModifier.Operation.ADD_SCALAR, definition.id, "damage_percent");
            addModifier(player, Attribute.ATTACK_SPEED, definition.attackSpeed, AttributeModifier.Operation.ADD_SCALAR, definition.id, "attack_speed");
            addModifier(player, Attribute.ATTACK_SPEED, definition.attackSpeedFlat, AttributeModifier.Operation.ADD_NUMBER, definition.id, "attack_speed_flat");
            addModifier(player, Attribute.KNOCKBACK_RESISTANCE, definition.knockbackResistance, AttributeModifier.Operation.ADD_NUMBER, definition.id, "knockback");
        }
    }

    private void addModifier(Player player, Attribute attribute, double amount,
                             AttributeModifier.Operation operation, String artifactId, String suffix) {
        if (Math.abs(amount) < 0.000001) {
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        NamespacedKey key = new NamespacedKey(plugin, (artifactId + "_" + suffix).toLowerCase(Locale.ROOT));
        instance.addModifier(new AttributeModifier(key, amount, operation));
    }

    private void removeModifiers(Player player) {
        for (Attribute attribute : USED_ATTRIBUTES) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) {
                continue;
            }
            for (AttributeModifier modifier : new ArrayList<>(instance.getModifiers())) {
                NamespacedKey key = modifier.getKey();
                if (key != null && this.modifierNamespace.equals(key.getNamespace())) {
                    instance.removeModifier(modifier);
                }
            }
        }
    }

    private void clampHealth(Player player) {
        AttributeInstance maxHealthAttribute = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealthAttribute == null) {
            return;
        }
        double maxHealth = maxHealthAttribute.getValue();
        if (maxHealth <= 0.0) {
            return;
        }
        double health = Math.min(player.getHealth(), maxHealth);
        if (health < 1.0 && maxHealth >= 1.0) {
            health = 1.0;
        }
        player.setHealth(health);
    }

    private List<ArtifactDefinition> collectActive(Player player) {
        List<ActiveArtifact> active = new ArrayList<>();
        active.addAll(collectType(player, ArtifactType.SPHERE, config.sphereTrigger(), config.maxActiveSpheres()));
        active.addAll(collectType(player, ArtifactType.TALISMAN, config.talismanTrigger(), config.maxActiveTalismans()));
        return active.stream().map(ActiveArtifact::definition).toList();
    }

    private List<ActiveArtifact> collectType(Player player, ArtifactType type, Trigger trigger, int maxActive) {
        if (trigger == Trigger.DISABLED) {
            return List.of();
        }

        Map<String, Integer> found = new LinkedHashMap<>();
        switch (trigger) {
            case INVENTORY -> scanInventory(player, type, found);
            case HAND -> scanHands(player, type, found);
            case OFFHAND -> scanOffhand(player, type, found);
            default -> {
                return List.of();
            }
        }

        List<ActiveArtifact> result = new ArrayList<>();
        for (ArtifactDefinition definition : registry.byType(type)) {
            Integer slot = found.get(definition.id);
            if (slot != null) {
                result.add(new ActiveArtifact(definition, slot));
            }
        }

        result.sort(Comparator
                .comparingInt((ActiveArtifact active) -> active.definition.priority)
                .reversed()
                .thenComparingInt(active -> active.slot));

        if (maxActive > 0 && result.size() > maxActive) {
            result = new ArrayList<>(result.subList(0, maxActive));
        }
        return result;
    }

    private void scanInventory(Player player, ArtifactType type, Map<String, Integer> found) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int slot = 0; slot < contents.length; slot++) {
            remember(found, type, factory.getArtifactId(contents[slot]), slot);
        }
    }

    private void scanHands(Player player, ArtifactType type, Map<String, Integer> found) {
        PlayerInventory inventory = player.getInventory();
        remember(found, type, factory.getArtifactId(inventory.getItemInMainHand()), inventory.getHeldItemSlot());
        remember(found, type, factory.getArtifactId(inventory.getItemInOffHand()), 40);
    }

    private void scanOffhand(Player player, ArtifactType type, Map<String, Integer> found) {
        remember(found, type, factory.getArtifactId(player.getInventory().getItemInOffHand()), 40);
    }

    private void remember(Map<String, Integer> found, ArtifactType type, String artifactId, int slot) {
        if (artifactId == null) {
            return;
        }
        ArtifactDefinition definition = registry.get(artifactId);
        if (definition == null || definition.type != type) {
            return;
        }
        found.putIfAbsent(definition.id, slot);
    }

    private record ActiveArtifact(ArtifactDefinition definition, int slot) {
    }

    private static final class PlayerState {
        private String signature = "";
        private List<ArtifactDefinition> active = List.of();
        private boolean nightVision;
        private long nextRegen;
    }
}
