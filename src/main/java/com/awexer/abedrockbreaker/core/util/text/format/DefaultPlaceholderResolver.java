package com.awexer.abedrockbreaker.core.util.text.format;

import com.awexer.abedrockbreaker.core.util.text.ColorParser;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class DefaultPlaceholderResolver implements PlaceholderResolver {
    private final boolean papiAvaliable;

    public DefaultPlaceholderResolver() {
        this.papiAvaliable = Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI");
    }

    @Override
    public String resolvePlaceholders(Player player, String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        String result = text;

        if (papiAvaliable && player != null)
            result = PlaceholderAPI.setPlaceholders(player, text);

        return result;
    }

    @Override
    public String resolvePlaceholders(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        String result = text;

        if (papiAvaliable)
            result = PlaceholderAPI.setPlaceholders(null, text);


        return result;
    }

    @Override
    public Component resolve(Player player, String text) {
        String resolved = resolvePlaceholders(player, text);
        return ColorParser.parse(resolved);
    }

    @Override
    public Component resolve(String text) {
        String resolved = resolvePlaceholders(text);
        return ColorParser.parse(resolved);
    }

    @Override
    public boolean isPapiAvailable() {
        return papiAvaliable;
    }
}
