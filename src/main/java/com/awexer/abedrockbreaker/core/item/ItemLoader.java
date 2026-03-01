package com.awexer.abedrockbreaker.core.item;

import com.awexer.abedrockbreaker.ABedrockBreaker;
import com.awexer.abedrockbreaker.core.util.item.ItemUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ItemLoader {
    private File file;
    private FileConfiguration config;
    private final ABedrockBreaker plugin;

    public ItemLoader() {
        this.plugin = ABedrockBreaker.getInstance();

        reload();
    }

    public @Nullable ConfigurationSection getSectionByItemId(@NotNull final String id) {
        if (file == null || config == null)
            return null;

        final String path = "items." + id;

        return config.getConfigurationSection(path);
    }

    public @NotNull List<BreakerItem> loadItems() {
        final List<BreakerItem> items = new ArrayList<>();

        if (file == null || config == null)
            return items;

        final ConfigurationSection itemsSection = config.getConfigurationSection("items");

        if (itemsSection == null)
            return items;

        for (final String key : itemsSection.getKeys(false)) {
            final ConfigurationSection itemSection = itemsSection.getConfigurationSection(key);

            if (itemSection == null)
                continue;

            final BreakerItem item =
                    ItemUtil.createItemFromConfigurationSection(itemSection);

            if (item == null)
                continue;

            items.add(item);
        }

        return items;
    }

    public void reload() {
        try {
            this.file = new File(plugin.getDataFolder(), "items.yml");
            if (!file.exists() || !file.isFile())
                plugin.saveResource("items.yml", false);

            this.config = YamlConfiguration.loadConfiguration(file);
        } catch (Exception ex) {
            plugin.getSLF4JLogger().error("Failed to load items.yml: {}", ex.getMessage(), ex);
        }
    }
}
