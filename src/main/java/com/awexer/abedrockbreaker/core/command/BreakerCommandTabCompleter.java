package com.awexer.abedrockbreaker.core.command;

import com.awexer.abedrockbreaker.ABedrockBreaker;
import com.awexer.abedrockbreaker.core.item.BreakerItem;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class BreakerCommandTabCompleter implements TabCompleter {
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        final List<String> completions = new ArrayList<>();

        if (!sender.hasPermission("abedrockbreaker.admin"))
            return completions;

        final int length = args.length;

        switch (length) {
            case (1):
                completions.add("reload");
                completions.add("give");
                completions.add("get");

                return filterCompletions(completions, args[0]);
            case (2):
                if (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("get")) {
                    final List<String> items = ABedrockBreaker.getInstance().getItemManager().getItems().stream()
                            .map(BreakerItem::getId)
                            .collect(Collectors.toList());

                    completions.addAll(items);
                }

                return filterCompletions(completions, args[1]);
            case (3):
                if (args[0].equalsIgnoreCase("give")) {
                    final List<String> playerNames = Bukkit.getOnlinePlayers().stream()
                            .map(Player::getName)
                            .collect(Collectors.toList());

                    completions.addAll(playerNames);
                }

                return filterCompletions(completions, args[2]);
        }

        return completions;
    }

    private List<String> filterCompletions(@NotNull final List<String> completions, @NotNull final String input) {
        final List<String> result = new ArrayList<>();
        final String inputLower = input.toLowerCase(Locale.ENGLISH);

        for (final String completion : completions)
            if (completion.toLowerCase().startsWith(inputLower))
                result.add(completion);

        return result;
    }
}
