package ru.anarchy.artifacts.command;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import ru.anarchy.artifacts.AnarchyArtifactsPlugin;
import ru.anarchy.artifacts.config.ArtifactDefinition;
import ru.anarchy.artifacts.util.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ArtifactsCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("help", "list", "give", "giveall", "shard", "reload");

    private final AnarchyArtifactsPlugin plugin;

    public ArtifactsCommand(AnarchyArtifactsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(sender, label);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "list" -> handleList(sender);
            case "give" -> handleGive(sender, args);
            case "giveall" -> handleGiveAll(sender, args);
            case "shard" -> handleShard(sender, args);
            case "reload" -> handleReload(sender);
            default -> sendHelp(sender, label);
        }
        return true;
    }

    private void sendHelp(CommandSender sender, String label) {
        sender.sendMessage(Text.mm("<#16384A>━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        sender.sendMessage(Text.mm("<gradient:#7FE7FF:#38BDF8><bold>Артефакты</bold></gradient> <#6E8CA8>— сферы и талисманы"));
        sender.sendMessage(Text.mm("<#7FE7FF>/" + label + " list <#6E8CA8>— список артефактов"));
        sender.sendMessage(Text.mm("<#7FE7FF>/" + label + " give <игрок> <id> [кол-во] <#6E8CA8>— выдать артефакт"));
        sender.sendMessage(Text.mm("<#7FE7FF>/" + label + " giveall <игрок> <#6E8CA8>— выдать все артефакты"));
        sender.sendMessage(Text.mm("<#7FE7FF>/" + label + " shard <игрок> [кол-во] <#6E8CA8>— выдать осколки Энда"));
        sender.sendMessage(Text.mm("<#7FE7FF>/" + label + " reload <#6E8CA8>— перезагрузить конфигурацию"));
        sender.sendMessage(Text.mm("<#16384A>━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
    }

    private void handleList(CommandSender sender) {
        if (!sender.hasPermission("anarchyartifacts.use")) {
            sender.sendMessage(plugin.pluginConfig().message("no-permission"));
            return;
        }
        sender.sendMessage(Text.mm("<#16384A>━━━━━━ <gradient:#7FE7FF:#38BDF8><bold>Сферы</bold></gradient> <#16384A>━━━━━━"));
        for (ArtifactDefinition definition : plugin.registry().all()) {
            if (definition.type != ru.anarchy.artifacts.config.ArtifactType.SPHERE) {
                continue;
            }
            sender.sendMessage(Text.mm("<#7FE7FF>" + definition.id + " <#6E8CA8>— ")
                    .append(definition.displayName));
        }
        sender.sendMessage(Text.mm("<#16384A>━━━━━━ <gradient:#FFE8A3:#F59E0B><bold>Талисманы</bold></gradient> <#16384A>━━━━━━"));
        for (ArtifactDefinition definition : plugin.registry().all()) {
            if (definition.type != ru.anarchy.artifacts.config.ArtifactType.TALISMAN) {
                continue;
            }
            sender.sendMessage(Text.mm("<#FFE8A3>" + definition.id + " <#6E8CA8>— ")
                    .append(definition.displayName));
        }
    }

    private void handleGive(CommandSender sender, String[] args) {
        if (!sender.hasPermission("anarchyartifacts.give")) {
            sender.sendMessage(plugin.pluginConfig().message("no-permission"));
            return;
        }
        if (args.length < 3) {
            sender.sendMessage(Text.mm("<#FF8A9B>✕</#FF8A9B> <#C7D7E5>Использование: <#FFFFFF>/artifacts give <игрок> <id> [кол-во]</#FFFFFF></#C7D7E5>"));
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(plugin.pluginConfig().message("player-not-found", "player", args[1]));
            return;
        }

        ArtifactDefinition definition = plugin.registry().get(args[2]);
        if (definition == null) {
            sender.sendMessage(plugin.pluginConfig().message("artifact-not-found", "id", args[2]));
            return;
        }

        int amount = 1;
        if (args.length >= 4) {
            try {
                amount = Integer.parseInt(args[3]);
            } catch (NumberFormatException exception) {
                sender.sendMessage(plugin.pluginConfig().message("invalid-amount"));
                return;
            }
        }
        if (amount < 1 || amount > 64) {
            sender.sendMessage(plugin.pluginConfig().message("invalid-amount"));
            return;
        }

        giveItem(target, plugin.factory().create(definition, amount));
        sender.sendMessage(plugin.pluginConfig().message("given",
                "amount", String.valueOf(amount),
                "artifact", definition.id,
                "player", target.getName()));
        if (!sender.equals(target)) {
            target.sendMessage(plugin.pluginConfig().message("received",
                    "amount", String.valueOf(amount),
                    "artifact", definition.id));
        }
    }

    private void handleGiveAll(CommandSender sender, String[] args) {
        if (!sender.hasPermission("anarchyartifacts.give")) {
            sender.sendMessage(plugin.pluginConfig().message("no-permission"));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(Text.mm("<#FF8A9B>✕</#FF8A9B> <#C7D7E5>Использование: <#FFFFFF>/artifacts giveall <игрок></#FFFFFF></#C7D7E5>"));
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(plugin.pluginConfig().message("player-not-found", "player", args[1]));
            return;
        }

        int count = 0;
        for (ArtifactDefinition definition : plugin.registry().all()) {
            giveItem(target, plugin.factory().create(definition, 1));
            count++;
        }
        sender.sendMessage(Text.mm("<#5EEAD4>●</#5EEAD4> <#C7D7E5>Выдано <#FFFFFF>" + count
                + "</#FFFFFF> артефактов игроку <#7FE7FF>" + target.getName() + "</#7FE7FF>.</#C7D7E5>"));
        target.sendMessage(Text.mm("<#5EEAD4>●</#5EEAD4> <#C7D7E5>Вы получили все артефакты.</#C7D7E5>"));
    }

    private void handleShard(CommandSender sender, String[] args) {
        if (!sender.hasPermission("anarchyartifacts.give")) {
            sender.sendMessage(plugin.pluginConfig().message("no-permission"));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(Text.mm("<#FF8A9B>✕</#FF8A9B> <#C7D7E5>Использование: <#FFFFFF>/artifacts shard <игрок> [кол-во]</#FFFFFF></#C7D7E5>"));
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(plugin.pluginConfig().message("player-not-found", "player", args[1]));
            return;
        }

        int amount = 1;
        if (args.length >= 3) {
            try {
                amount = Integer.parseInt(args[2]);
            } catch (NumberFormatException exception) {
                sender.sendMessage(plugin.pluginConfig().message("invalid-amount"));
                return;
            }
        }
        if (amount < 1 || amount > 64) {
            sender.sendMessage(plugin.pluginConfig().message("invalid-amount"));
            return;
        }

        giveItem(target, plugin.endShardService().create(amount));
        sender.sendMessage(plugin.pluginConfig().message("shard-given",
                "amount", String.valueOf(amount),
                "player", target.getName()));
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("anarchyartifacts.reload")) {
            sender.sendMessage(plugin.pluginConfig().message("no-permission"));
            return;
        }
        plugin.reloadEverything();
        sender.sendMessage(plugin.pluginConfig().message("reloaded",
                "count", String.valueOf(plugin.registry().all().size())));
    }

    private void giveItem(Player target, ItemStack item) {
        var leftovers = target.getInventory().addItem(item);
        if (!leftovers.isEmpty()) {
            for (ItemStack leftover : leftovers.values()) {
                target.getWorld().dropItemNaturally(target.getLocation(), leftover);
            }
            target.sendMessage(plugin.pluginConfig().message("inventory-full"));
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(SUBCOMMANDS, args[0]);
        }
        if (args.length == 2) {
            return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList(), args[1]);
        }
        if (args.length == 3 && (args[0].equalsIgnoreCase("give"))) {
            return filter(new ArrayList<>(plugin.registry().ids()), args[2]);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("shard")) {
            return filter(List.of("1", "8", "16", "32", "64"), args[2]);
        }
        if (args.length == 4 && args[0].equalsIgnoreCase("give")) {
            return filter(List.of("1", "2", "4", "8", "16", "32", "64"), args[3]);
        }
        return List.of();
    }

    private List<String> filter(List<String> values, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        return values.stream()
                .filter(value -> value.toLowerCase(Locale.ROOT).startsWith(lower))
                .sorted()
                .toList();
    }
}
