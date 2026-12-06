package ru.anarchy.artifacts.item;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import ru.anarchy.artifacts.config.ArtifactDefinition;
import ru.anarchy.artifacts.util.Text;

import java.util.List;

public final class ArtifactFactory {

    private final NamespacedKey artifactIdKey;
    private final NamespacedKey artifactTypeKey;
    private final NamespacedKey endShardKey;

    public ArtifactFactory(Plugin plugin) {
        this.artifactIdKey = new NamespacedKey(plugin, "artifact_id");
        this.artifactTypeKey = new NamespacedKey(plugin, "artifact_type");
        this.endShardKey = new NamespacedKey(plugin, "end_shard");
    }

    public ItemStack create(ArtifactDefinition definition, int amount) {
        int clamped = Math.max(1, Math.min(amount, definition.maxStackSize));
        ItemStack item = new ItemStack(definition.material, clamped);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        meta.displayName(Text.item(definition.displayName));
        List<net.kyori.adventure.text.Component> lore = definition.lore.stream().map(Text::item).toList();
        meta.lore(lore);
        meta.setUnbreakable(definition.unbreakable);
        meta.setFireResistant(definition.fireResistant);
        meta.setMaxStackSize(definition.maxStackSize);
        meta.setRarity(definition.rarity);
        if (definition.itemModel != null) {
            meta.setItemModel(definition.itemModel);
        }
        meta.setEnchantmentGlintOverride(definition.glow ? Boolean.TRUE : null);

        meta.getPersistentDataContainer().set(this.artifactIdKey, PersistentDataType.STRING, definition.id);
        meta.getPersistentDataContainer().set(this.artifactTypeKey, PersistentDataType.STRING, definition.type.name());

        item.setItemMeta(meta);
        return item;
    }

    public String getArtifactId(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        return meta.getPersistentDataContainer().get(this.artifactIdKey, PersistentDataType.STRING);
    }

    public boolean isArtifact(ItemStack item) {
        return getArtifactId(item) != null;
    }

    public NamespacedKey endShardKey() {
        return endShardKey;
    }
}
