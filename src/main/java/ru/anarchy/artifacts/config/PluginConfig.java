package ru.anarchy.artifacts.config;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.Plugin;
import ru.anarchy.artifacts.util.Text;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class PluginConfig {

    private final Plugin plugin;

    private int scanIntervalTicks;
    private Trigger sphereTrigger;
    private Trigger talismanTrigger;
    private int maxActiveSpheres;
    private int maxActiveTalismans;

    private boolean endShardEnabled;
    private Material endShardMaterial;
    private NamespacedKey endShardItemModel;
    private String endShardName;
    private List<String> endShardLore;
    private double endShardBaseChance;
    private int endShardMin;
    private int endShardMax;
    private boolean endShardOnlyInEnd;
    private Set<EntityType> endShardMobs;

    public PluginConfig(Plugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        this.scanIntervalTicks = Math.max(5, plugin.getConfig().getInt("settings.scan-interval-ticks", 10));
        this.sphereTrigger = Trigger.parse(plugin.getConfig().getString("settings.sphere-trigger"), Trigger.INVENTORY);
        this.talismanTrigger = Trigger.parse(plugin.getConfig().getString("settings.talisman-trigger"), Trigger.HAND);
        this.maxActiveSpheres = Math.max(0, plugin.getConfig().getInt("settings.max-active-spheres", 1));
        this.maxActiveTalismans = Math.max(0, plugin.getConfig().getInt("settings.max-active-talismans", 1));

        this.endShardEnabled = plugin.getConfig().getBoolean("settings.end-shard.enabled", true);
        Material material = Material.matchMaterial(plugin.getConfig().getString("settings.end-shard.material", "PRISMARINE_SHARD"));
        this.endShardMaterial = material != null ? material : Material.PRISMARINE_SHARD;
        NamespacedKey model = NamespacedKey.fromString(plugin.getConfig().getString("settings.end-shard.item-model", "anarchyartifacts:end_shard"));
        this.endShardItemModel = model != null ? model : new NamespacedKey(plugin, "end_shard");
        this.endShardName = plugin.getConfig().getString("settings.end-shard.name", "<#A78BFA>Осколок Энда");
        this.endShardLore = List.copyOf(plugin.getConfig().getStringList("settings.end-shard.lore"));
        this.endShardBaseChance = Math.max(0.0, Math.min(1.0, plugin.getConfig().getDouble("settings.end-shard.base-drop-chance", 0.10)));
        this.endShardMin = Math.max(1, plugin.getConfig().getInt("settings.end-shard.amount-min", 1));
        this.endShardMax = Math.max(this.endShardMin, plugin.getConfig().getInt("settings.end-shard.amount-max", 2));
        this.endShardOnlyInEnd = plugin.getConfig().getBoolean("settings.end-shard.only-in-end", true);

        Set<EntityType> mobs = EnumSet.noneOf(EntityType.class);
        for (String rawMob : plugin.getConfig().getStringList("settings.end-shard.mobs")) {
            try {
                mobs.add(EntityType.valueOf(rawMob.toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Неизвестный моб в settings.end-shard.mobs: " + rawMob);
            }
        }
        if (mobs.isEmpty()) {
            mobs.add(EntityType.ENDERMAN);
            mobs.add(EntityType.SHULKER);
            mobs.add(EntityType.ENDERMITE);
            mobs.add(EntityType.ENDER_DRAGON);
        }
        this.endShardMobs = Set.copyOf(mobs);
    }

    public Component message(String key, String... placeholders) {
        String prefix = plugin.getConfig().getString("messages.prefix", "");
        String raw = plugin.getConfig().getString("messages." + key, "<#FF8A9B>Нет сообщения: " + key);
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            raw = raw.replace("{" + placeholders[i] + "}", placeholders[i + 1]);
        }
        return Text.mm(prefix).append(Text.mm(raw));
    }

    public int scanIntervalTicks() {
        return scanIntervalTicks;
    }

    public Trigger sphereTrigger() {
        return sphereTrigger;
    }

    public Trigger talismanTrigger() {
        return talismanTrigger;
    }

    public int maxActiveSpheres() {
        return maxActiveSpheres;
    }

    public int maxActiveTalismans() {
        return maxActiveTalismans;
    }

    public boolean endShardEnabled() {
        return endShardEnabled;
    }

    public Material endShardMaterial() {
        return endShardMaterial;
    }

    public NamespacedKey endShardItemModel() {
        return endShardItemModel;
    }

    public String endShardName() {
        return endShardName;
    }

    public List<String> endShardLore() {
        return endShardLore;
    }

    public double endShardBaseChance() {
        return endShardBaseChance;
    }

    public int endShardMin() {
        return endShardMin;
    }

    public int endShardMax() {
        return endShardMax;
    }

    public boolean endShardOnlyInEnd() {
        return endShardOnlyInEnd;
    }

    public Set<EntityType> endShardMobs() {
        return endShardMobs;
    }
}
