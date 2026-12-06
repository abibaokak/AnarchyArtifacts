package ru.anarchy.artifacts.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ArtifactRegistry {

    private final Plugin plugin;
    private final Map<String, ArtifactDefinition> artifacts = new LinkedHashMap<>();
    private final Map<ArtifactType, List<ArtifactDefinition>> byType = new LinkedHashMap<>();

    public ArtifactRegistry(Plugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        artifacts.clear();
        byType.clear();
        byType.put(ArtifactType.SPHERE, new java.util.ArrayList<>());
        byType.put(ArtifactType.TALISMAN, new java.util.ArrayList<>());

        ConfigurationSection root = plugin.getConfig().getConfigurationSection("artifacts");
        if (root == null) {
            plugin.getLogger().warning("В config.yml нет секции artifacts.");
            return;
        }

        for (String rawId : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(rawId);
            if (section == null) {
                continue;
            }
            if (!section.getBoolean("enabled", true)) {
                continue;
            }
            ArtifactDefinition definition = new ArtifactDefinition(plugin, rawId, section, plugin.getLogger());
            artifacts.put(definition.id, definition);
            byType.get(definition.type).add(definition);
        }

        plugin.getLogger().info("Загружено артефактов: " + artifacts.size()
                + " (сферы: " + byType.get(ArtifactType.SPHERE).size()
                + ", талисманы: " + byType.get(ArtifactType.TALISMAN).size() + ").");
    }

    public ArtifactDefinition get(String id) {
        if (id == null) {
            return null;
        }
        return artifacts.get(id.toLowerCase(Locale.ROOT));
    }

    public Collection<ArtifactDefinition> all() {
        return List.copyOf(artifacts.values());
    }

    public List<ArtifactDefinition> byType(ArtifactType type) {
        return List.copyOf(byType.getOrDefault(type, List.of()));
    }

    public Collection<String> ids() {
        return List.copyOf(artifacts.keySet());
    }
}
