package ru.anarchy.artifacts;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import ru.anarchy.artifacts.command.ArtifactsCommand;
import ru.anarchy.artifacts.config.ArtifactRegistry;
import ru.anarchy.artifacts.config.PluginConfig;
import ru.anarchy.artifacts.effect.EffectEngine;
import ru.anarchy.artifacts.item.ArtifactFactory;
import ru.anarchy.artifacts.item.EndShardService;
import ru.anarchy.artifacts.listener.CombatListener;
import ru.anarchy.artifacts.listener.EndShardListener;
import ru.anarchy.artifacts.listener.PlayerListener;

public final class AnarchyArtifactsPlugin extends JavaPlugin {

    private PluginConfig pluginConfig;
    private ArtifactRegistry registry;
    private ArtifactFactory factory;
    private EndShardService endShardService;
    private EffectEngine effectEngine;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.pluginConfig = new PluginConfig(this);
        this.registry = new ArtifactRegistry(this);
        this.factory = new ArtifactFactory(this);
        this.endShardService = new EndShardService(this, pluginConfig, factory);
        this.effectEngine = new EffectEngine(this, registry, pluginConfig, factory);
        this.registry.reload();

        Bukkit.getPluginManager().registerEvents(new PlayerListener(this), this);
        Bukkit.getPluginManager().registerEvents(new CombatListener(this), this);
        Bukkit.getPluginManager().registerEvents(new EndShardListener(this), this);

        ArtifactsCommand command = new ArtifactsCommand(this);
        if (getCommand("artifacts") != null) {
            getCommand("artifacts").setExecutor(command);
            getCommand("artifacts").setTabCompleter(command);
        }

        this.effectEngine.start();
        getLogger().info("AnarchyArtifacts включён. Сферы и талисманы готовы.");
    }

    @Override
    public void onDisable() {
        if (effectEngine != null) {
            effectEngine.shutdown();
        }
    }

    public void reloadEverything() {
        reloadConfig();
        pluginConfig.reload();
        registry.reload();
        effectEngine.reload();
    }

    public PluginConfig pluginConfig() {
        return pluginConfig;
    }

    public ArtifactRegistry registry() {
        return registry;
    }

    public ArtifactFactory factory() {
        return factory;
    }

    public EndShardService endShardService() {
        return endShardService;
    }

    public EffectEngine effectEngine() {
        return effectEngine;
    }
}
