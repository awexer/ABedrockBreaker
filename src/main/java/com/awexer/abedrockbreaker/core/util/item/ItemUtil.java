package com.awexer.abedrockbreaker.core.util.item;

import com.awexer.abedrockbreaker.ABedrockBreaker;
import com.awexer.abedrockbreaker.core.effect.Effect;
import com.awexer.abedrockbreaker.core.item.BreakerItem;
import com.awexer.abedrockbreaker.core.util.Constants;
import com.awexer.abedrockbreaker.core.util.text.builder.TextBuilder;
import com.awexer.abedrockbreaker.core.util.text.placeholders.Placeholder;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

public class ItemUtil {
    public static boolean isBreakerItem(@NotNull final ItemStack item) {
        final ItemMeta meta = item.getItemMeta();
        if (meta == null)
            return false;


        final boolean hasId = meta.getPersistentDataContainer().has(Constants.BEDROCK_BREAKER, PersistentDataType.STRING);
        final boolean hasUses = meta.getPersistentDataContainer().has(Constants.BEDROCK_BREAKER_USES, PersistentDataType.INTEGER);

        return hasId && hasUses;
    }

    public static @Nullable BreakerItem getBreakerFromItemStack(@NotNull final ItemStack item) {
        if (!isBreakerItem(item))
            return null;

        final ItemMeta meta = item.getItemMeta();
        if (meta == null)
            return null;

        final String id = meta.getPersistentDataContainer().get(Constants.BEDROCK_BREAKER, PersistentDataType.STRING);

        if (id == null)
            return null;


        return ABedrockBreaker.getInstance().getItemManager().getItem(id);
    }

    public static @Nullable BreakerItem createItemFromConfigurationSection(@NotNull final ConfigurationSection section) {
        final String itemId = section.getName();

        try {
            final String materialString = section.getString("material", "");

            final Material material = Material.matchMaterial(materialString.toUpperCase(Locale.ENGLISH));

            if (material == null)
                return null;

            final int maxUses = section.getInt("max_uses", 1);

            final ItemStack item = new ItemStack(material);
            final ItemMeta meta = item.getItemMeta();

            final String uses = maxUses == -1 ? "∞" : String.valueOf(maxUses);

            final Placeholder<String> usesPlaceholder = new Placeholder<>("%uses%", uses);
            final Placeholder<String> maxUsesPlaceholder = new Placeholder<>("%maxUses%", uses);

            final String name = section.getString("name");

            if (name != null) {
                try {
                    final Component displayName = TextBuilder.builder()
                            .text(name)
                            .placeholders(usesPlaceholder, maxUsesPlaceholder)
                            .parsePapi(true)
                            .build();
                    meta.displayName(displayName);
                } catch (Exception ignored) {}
            }

            final List<String> lore = section.getStringList("lore");

            if (!lore.isEmpty()) {
                try {
                    final List<Component> componentLore = lore.stream()
                            .map(s -> TextBuilder.builder()
                                    .text(s)
                                    .placeholders(usesPlaceholder, maxUsesPlaceholder)
                                    .parsePapi(true)
                                    .build())
                            .collect(Collectors.toList());

                    meta.lore(componentLore);
                } catch (Exception ignore) {}
            }

            final Map<Enchantment, Integer> enchantments = parseEnchantments(section.getStringList("enchantments"));

            if (!enchantments.isEmpty()) {
                enchantments.forEach((key, value) ->
                        meta.addEnchant(key, value, true));
            }

            final List<ItemFlag> flags = section.getStringList("item-flags")
                    .stream()
                    .map(s -> {
                        try {
                            return ItemFlag.valueOf(s.toUpperCase(Locale.ENGLISH));
                        } catch (IllegalArgumentException e) {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            if (!flags.isEmpty())
                flags.forEach(meta::addItemFlags);

            final boolean unbreakable = section.getBoolean("unbreakable", false);
            meta.setUnbreakable(unbreakable);

            meta.getPersistentDataContainer().set(Constants.BEDROCK_BREAKER, PersistentDataType.STRING, itemId);
            meta.getPersistentDataContainer().set(Constants.BEDROCK_BREAKER_USES, PersistentDataType.INTEGER, maxUses);

            item.setItemMeta(meta);

            final ConfigurationSection effectsSection = section.getConfigurationSection("effects");
            List<Effect> effects = new ArrayList<>();

            if (effectsSection != null)
                effects = parseEffects(effectsSection);

            final BreakerItem.BreakerItemCache cache = new BreakerItem.BreakerItemCache(lore, name, maxUses);

            final boolean update = section.getBoolean("update", false);
            final boolean drop = section.getBoolean("drop-bedrock", false);

            return new BreakerItem(
                    section.getName(),
                    item,
                    maxUses,
                    effects,
                    update,
                    drop,
                    cache
            );

        } catch (Exception e) {
            return null;
        }
    }

    private static @NotNull List<Effect> parseEffects(@NotNull final ConfigurationSection parentSection) {
        final List<Effect> effects = new ArrayList<>();

        for (final String key : parentSection.getKeys(false)) {
            try {
                final ConfigurationSection section = parentSection.getConfigurationSection(key);
                if (section == null)
                    continue;

                final String type = section.getString("type");
                if (type == null)
                    continue;

                final String locationType = section.getString("location");
                if (locationType == null)
                    continue;

                final Map<String, Object> data = new HashMap<>();
                final ConfigurationSection dataSection = section.getConfigurationSection("data");
                if (dataSection != null) {
                    for (final String s : dataSection.getKeys(true)) {
                        final Object value = dataSection.get(s);
                        data.put(s, value);
                    }
                }

                final Effect effect = new Effect(key, type, locationType, data);
                effects.add(effect);
            } catch (Exception ignore) {}
        }

        return effects;
    }

    private static @NotNull Map<Enchantment, Integer> parseEnchantments(@NotNull final List<String> targetList) {
        final Map<Enchantment, Integer> enchantments = new HashMap<>();

        for (final String s : targetList) {
            try {
                final String[] split = s.split(";", 2);

                if (split.length < 2)
                    continue;

                final String enchName = split[0].trim().toUpperCase(Locale.ENGLISH);
                final String enchLevel = split[1].trim();

                final Enchantment ench = Enchantment.getByName(enchName);
                if (ench == null)
                    continue;

                final int enchLvl = Math.max(1, Integer.parseInt(enchLevel));

                enchantments.put(ench, enchLvl);
            } catch (Exception ignore) {}
        }

        return enchantments;
    }
}