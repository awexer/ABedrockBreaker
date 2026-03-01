package com.awexer.abedrockbreaker.core.util.text.placeholders;

import com.awexer.abedrockbreaker.core.util.text.format.DefaultPlaceholderResolver;
import com.awexer.abedrockbreaker.core.util.text.format.PlaceholderResolver;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

public final class Placeholders {

    private static final PlaceholderResolver RESOLVER = new DefaultPlaceholderResolver();

    private Placeholders() {}

    public static String resolve(Player player, String text) {
        return RESOLVER.resolvePlaceholders(player, text);
    }

    public static String resolve(String text) {
        return RESOLVER.resolvePlaceholders(text);
    }

    public static Component resolveComponent(Player player, String text) {
        return RESOLVER.resolve(player, text);
    }

    public static Component resolveComponent(String text) {
        return RESOLVER.resolve(text);
    }

    public static boolean isPapiAvailable() {
        return RESOLVER.isPapiAvailable();
    }

    public static PlaceholderResolver getResolver() {
        return RESOLVER;
    }
}