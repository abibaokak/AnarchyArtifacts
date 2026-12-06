package ru.anarchy.artifacts.item;

import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import ru.anarchy.artifacts.config.PluginConfig;
import ru.anarchy.artifacts.util.Text;

import java.util.List;

public final class EndShardService {

    private final Plugin plugin;
    private final PluginConfig config;
    private final ArtifactFactory factory;

    public EndShardService(Plugin plugin, PluginConfig config, ArtifactFactory factory) {
        this.plugin = plugin;
        this.config = config;
        this.factory = factory;
    }

    public ItemStack create(int amount) {
        int clamped = Math.max(1, Math.min(64, amount));
        ItemStack item = new ItemStack(config.endShardMaterial(), clamped);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }

        meta.displayName(Text.item(Text.mm(config.endShardName())));
        List<net.kyori.adventure.text.Component> lore = config.endShardLore().stream()
                .map(line -> Text.item(Text.mm(line)))
                .toList();
        meta.lore(lore);
        meta.setItemModel(config.endShardItemModel());
        meta.setRarity(ItemRarity.RARE);
        meta.setEnchantmentGlintOverride(true);
        meta.setMaxStackSize(64);
        meta.getPersistentDataContainer().set(factory.endShardKey(), PersistentDataType.STRING, "1");
        item.setItemMeta(meta);
        return item;
    }
}
