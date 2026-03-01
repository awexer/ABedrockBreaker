package com.awexer.abedrockbreaker.api;

import com.awexer.abedrockbreaker.ABedrockBreaker;
import com.awexer.abedrockbreaker.core.effect.Effect;
import com.awexer.abedrockbreaker.core.effect.EffectContext;
import com.awexer.abedrockbreaker.core.effect.provider.EffectProvider;
import com.awexer.abedrockbreaker.core.item.BreakerItem;
import com.awexer.abedrockbreaker.core.util.item.ItemUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@RequiredArgsConstructor
public class BedrockBreakerAPI {
    private final ABedrockBreaker plugin;

    public boolean registerEffectProvider(@NotNull final EffectProvider provider) {
        return plugin.getEffectManager().registerProvider(provider);
    }

    public boolean unregisterEffectProvider(@NotNull final EffectProvider provider) {
        return plugin.getEffectManager().unregisterProvider(provider);
    }

    public boolean unregisterEffectProvider(@NotNull final String id) {
        return plugin.getEffectManager().unregisterProvider(id);
    }

    public @Nullable EffectProvider getEffectProviderById(@NotNull final String id) {
        return plugin.getEffectManager().getProvider(id);
    }

    public @NotNull List<EffectProvider> getEffectProviders() {
        return plugin.getEffectManager().getProviders();
    }

    public void useEffect(@NotNull final Effect effect, @NotNull final EffectContext context) {
        plugin.getEffectManager().useEffect(effect, context);
    }

    public boolean registerItem(@NotNull final BreakerItem item) {
        return plugin.getItemManager().registerItem(item);
    }

    public boolean unregisterItem(@NotNull final BreakerItem item) {
        return plugin.getItemManager().unregisterItem(item);
    }

    public boolean unregisterItem(@NotNull final String id) {
        return plugin.getItemManager().unregisterItem(id);
    }

    public @Nullable BreakerItem getItemById(@NotNull final String id) {
        return plugin.getItemManager().getItem(id);
    }

    public boolean isBreakerItem(@NotNull final ItemStack item) {
        return ItemUtil.isBreakerItem(item);
    }
}
