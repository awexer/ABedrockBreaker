package com.awexer.abedrockbreaker.core.item;

import com.awexer.abedrockbreaker.core.effect.Effect;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.bukkit.inventory.ItemStack;

import java.util.List;

@AllArgsConstructor
@RequiredArgsConstructor
@Data
public class BreakerItem {
    private final String id;
    private final ItemStack item;
    private final int maxUses;
    private final List<Effect> effects;
    private boolean updateOnUse;
    private boolean dropBedrock;
    private BreakerItemCache cache;

    @Data
    public static class BreakerItemCache {
        private final List<String> rawLore;
        private final String rawName;
        private final int maxUses;
    }
}
