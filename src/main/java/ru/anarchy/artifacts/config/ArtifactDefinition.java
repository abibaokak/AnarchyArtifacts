package ru.anarchy.artifacts.config;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.plugin.Plugin;
import ru.anarchy.artifacts.util.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;

public final class ArtifactDefinition {

    public final String id;
    public final ArtifactType type;
    public final int priority;
    public final Material material;
    public final NamespacedKey itemModel;
    public final Component displayName;
    public final List<Component> lore;
    public final boolean glow;
    public final boolean unbreakable;
    public final boolean fireResistant;
    public final int maxStackSize;
    public final ItemRarity rarity;

    public final double armor;
    public final double maxHealthHearts;
    public final double movementSpeed;
    public final double attackDamage;
    public final double attackDamagePercent;
    public final double attackSpeed;
    public final double attackSpeedFlat;
    public final double knockbackResistance;

    public final boolean nightVisionInEnd;
    public final double regenerationAmount;
    public final int regenerationIntervalSeconds;
    public final double damageVsMobs;
    public final double endShardBonus;

    public ArtifactDefinition(Plugin plugin, String id, ConfigurationSection section, Logger logger) {
        this.id = id.toLowerCase(Locale.ROOT);

        ArtifactType parsedType;
        try {
            parsedType = ArtifactType.valueOf(section.getString("type", "SPHERE").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            logger.warning("Артефакт '" + id + "': неизвестный type, использую SPHERE.");
            parsedType = ArtifactType.SPHERE;
        }
        this.type = parsedType;
        this.priority = section.getInt("priority", 0);

        Material parsedMaterial = Material.matchMaterial(section.getString("material", "PAPER"));
        if (parsedMaterial == null) {
            logger.warning("Артефакт '" + id + "': неизвестный material, использую PAPER.");
            parsedMaterial = Material.PAPER;
        }
        this.material = parsedMaterial;

        String modelString = section.getString("item-model", "");
        NamespacedKey parsedModel = null;
        if (!modelString.isBlank() && !modelString.equalsIgnoreCase("vanilla")) {
            parsedModel = NamespacedKey.fromString(modelString);
            if (parsedModel == null) {
                logger.warning("Артефакт '" + id + "': некорректный item-model, использую " + plugin.getName().toLowerCase(Locale.ROOT) + ":" + id);
                parsedModel = new NamespacedKey(plugin, id);
            }
        }
        this.itemModel = parsedModel;

        String rawName = section.getString("name", id);
        this.displayName = Text.mm(rawName);
        List<Component> parsedLore = new ArrayList<>();
        for (String line : section.getStringList("lore")) {
            parsedLore.add(Text.mm(line));
        }
        this.lore = List.copyOf(parsedLore);

        this.glow = section.getBoolean("glow", true);
        this.unbreakable = section.getBoolean("unbreakable", true);
        this.fireResistant = section.getBoolean("fire-resistant", true);
        this.maxStackSize = Math.max(1, section.getInt("max-stack-size", 1));

        ItemRarity parsedRarity;
        try {
            parsedRarity = ItemRarity.valueOf(section.getString("rarity", "EPIC").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            parsedRarity = ItemRarity.EPIC;
        }
        this.rarity = parsedRarity;

        this.armor = section.getDouble("attributes.armor", 0.0);
        this.maxHealthHearts = section.getDouble("attributes.max-health-hearts", 0.0);
        this.movementSpeed = section.getDouble("attributes.movement-speed", 0.0);
        this.attackDamage = section.getDouble("attributes.attack-damage", 0.0);
        this.attackDamagePercent = section.getDouble("attributes.attack-damage-percent", 0.0);
        this.attackSpeed = section.getDouble("attributes.attack-speed", 0.0);
        this.attackSpeedFlat = section.getDouble("attributes.attack-speed-flat", 0.0);
        this.knockbackResistance = section.getDouble("attributes.knockback-resistance", 0.0);

        this.nightVisionInEnd = section.getBoolean("effects.night-vision-in-end", false);
        this.regenerationAmount = section.getDouble("effects.regeneration-amount", 0.0);
        this.regenerationIntervalSeconds = Math.max(1, section.getInt("effects.regeneration-interval-seconds", 4));
        this.damageVsMobs = section.getDouble("effects.damage-vs-mobs", 0.0);
        this.endShardBonus = section.getDouble("effects.end-shard-bonus", 0.0);
    }
}
