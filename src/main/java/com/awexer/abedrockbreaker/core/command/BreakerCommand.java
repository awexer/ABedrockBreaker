package com.awexer.abedrockbreaker.core.command;

import com.awexer.abedrockbreaker.ABedrockBreaker;
import com.awexer.abedrockbreaker.core.item.BreakerItem;
import com.awexer.abedrockbreaker.core.util.text.builder.TextBuilder;
import com.awexer.abedrockbreaker.core.util.text.placeholders.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public class BreakerCommand implements CommandExecutor {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        final FileConfiguration config = ABedrockBreaker.getInstance().getConfig();

        if (!sender.hasPermission("abedrockbreaker.admin")) {
            sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.no-perm", "&#FF0000 You don't have permission to do this!")).build());
            return false;
        }

        if (args.length == 0) {
            sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.usage", "&#FF0000Invalid usage! Try /%alias% get/give/reload <id> [player]!")).placeholder(new Placeholder<>("%alias%", label)).build());
            return false;
        }

        final String subArg = args[0].toLowerCase(Locale.ENGLISH);

        switch (subArg) {
            case "reload":
                onReload(sender, config);

                break;
            case "get":
                onGet(sender, config, args, label);

                break;
            case "give":
                onGive(sender, config, args, label);

                break;
            default:
                sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.usage", "&#FF0000Invalid usage! Try /%alias% get/give/reload <id> [player]!")).placeholder(new Placeholder<>("%alias%", label)).build());
                break;
        }

        return false;
    }

    private void onReload(@NotNull final CommandSender sender, @NotNull final FileConfiguration config) {
        final long startMs = System.currentTimeMillis();

        ABedrockBreaker.getInstance().reloadConfig();

        sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.reloaded", "&#00FF00Config was successfully reloaded!(%time% ms.)")).placeholder(new Placeholder<>("%time%", System.currentTimeMillis()- startMs)).build());
    }

    private void onGet(@NotNull final CommandSender sender, @NotNull final FileConfiguration config, @NotNull final String @NotNull [] args, @NotNull final String label) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.only-player", "&#FF0000Only players can do this!")).build());
            return;
        }

        final Player senderPlayer = (Player) sender;

        if (args.length < 2) {
            sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.usage", "&#FF0000Invalid usage! Try /%alias% get/give/reload <id> [player]!")).placeholder(new Placeholder<>("%alias%", label)).build());
            return;
        }

        final String id = args[1];
        final BreakerItem item = ABedrockBreaker.getInstance().getItemManager()
                .getItem(id);

        if (item == null) {
            sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.bad-item", "&#FF0000Couldn't find item %id%!")).placeholder(new Placeholder<>("%id%", id)).build());
            return;
        }

        senderPlayer.getInventory().addItem(item.getItem());
        sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.breaker-receive", "&#00FF00You've received %id%!")).placeholder(new Placeholder<>("%id%", id)).build());
    }

    private void onGive(@NotNull final CommandSender sender, @NotNull final FileConfiguration config, @NotNull final String @NotNull [] args, @NotNull final String label) {
        if (args.length < 3) {
            sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.usage", "&#FF0000Invalid usage! Try /%alias% get/give/reload <id> [player]!")).placeholder(new Placeholder<>("%alias%", label)).build());
            return;
        }

        final String id = args[1];
        final BreakerItem item = ABedrockBreaker.getInstance().getItemManager()
                .getItem(id);

        if (item == null) {
            sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.bad-item", "&#FF0000Couldn't find item %id%!")).placeholder(new Placeholder<>("%id%", id)).build());
            return;
        }

        final String playerName = args[2];
        final Player player = Bukkit.getPlayer(playerName);

        if (player == null) {
            sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.bad-player", "&#FF0000Couldn't find player %player%!")).placeholder(new Placeholder<>("%player%", playerName)).build());
            return;
        }

        if (!player.isOnline()) {
            sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.offline-player", "&#FF0000Player %player% is currently offline!")).placeholder(new Placeholder<>("%player%", playerName)).build());
            return;
        }

        sender.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.breaker-give", "&#00FF00You've successfully given %id% to %player%!")).placeholders(new Placeholder<>("%player%", playerName), new Placeholder<>("%id%", id)).build());

        final int emptySlot = player.getInventory().firstEmpty();

        player.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.breaker-receive", "&#00FF00You've received %id%!")).placeholder(new Placeholder<>("%id%", id)).build());

        if (emptySlot >= 0) {
            player.getInventory().setItem(emptySlot, item.getItem());
        } else {
            player.getWorld().dropItem(player.getLocation(), item.getItem());

            player.sendMessage(TextBuilder.builder().text(config.getString("settings.messages.full-inventory", "&#FFFF00Your inventory was full so %id% dropped out next to you!")).placeholder(new Placeholder<>("%id%", id)).build());
        }
    }
}
