package com.awexer.abedrockbreaker.core.item;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ItemManager {
    @Getter private final ItemLoader loader;
    private final List<BreakerItem> items = new ArrayList<>();

    public ItemManager() {
        this.loader = new ItemLoader();

        reloadAll();
    }

    public boolean registerItem(@NotNull final BreakerItem item) {
        if (getItem(item.getId()) != null)
            return false;

        return items.add(item);
    }

    public boolean unregisterItem(@NotNull final BreakerItem item) {
        if (getItem(item.getId()) == null)
            return false;

        return items.remove(item);
    }

    public boolean unregisterItem(@NotNull final String id) {
        final BreakerItem item = getItem(id);

        if (item == null)
            return false;

        return items.remove(item);
    }

    public @Nullable BreakerItem getItem(@NotNull final String id) {
        return items.stream()
                .filter(i -> i.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public @NotNull List<BreakerItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void reloadAll() {
        this.items.clear();

        loader.reload();

        loader.loadItems()
                .forEach(this::registerItem);
    }
}
