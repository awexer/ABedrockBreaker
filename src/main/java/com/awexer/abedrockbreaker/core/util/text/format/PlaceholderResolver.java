package com.awexer.abedrockbreaker.core.util.text.format;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

public interface PlaceholderResolver {
    String resolvePlaceholders(Player player, String text);

    String resolvePlaceholders(String text);

    Component resolve(Player player, String text);

    Component resolve(String text);

    boolean isPapiAvailable();
}