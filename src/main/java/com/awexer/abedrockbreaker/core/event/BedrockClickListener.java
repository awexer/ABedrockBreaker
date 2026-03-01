package com.awexer.abedrockbreaker.core.event;

import com.awexer.abedrockbreaker.ABedrockBreaker;
import com.awexer.abedrockbreaker.api.event.BreakerUseContext;
import com.awexer.abedrockbreaker.api.event.BreakerUseEvent;
import com.awexer.abedrockbreaker.core.effect.EffectContext;
import com.awexer.abedrockbreaker.core.effect.manager.EffectManager;
import com.awexer.abedrockbreaker.core.item.BreakerItem;
import com.awexer.abedrockbreaker.core.util.Constants;
import com.awexer.abedrockbreaker.core.util.item.ItemUtil;
import com.awexer.abedrockbreaker.core.util.text.builder.TextBuilder;
import com.awexer.abedrockbreaker.core.util.text.placeholders.Placeholder;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Collectors;

import static com.awexer.abedrockbreaker.core.util.location.LocationUtil.normalize;

public class BedrockClickListener implements Listener {
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        final Player player = event.getPlayer();
        final Block clickedBlock = event.getClickedBlock();

        if (clickedBlock == null || !clickedBlock.getType().equals(Material.BEDROCK))
            return;

        final ItemStack itemInHand = player.getInventory().getItem(EquipmentSlot.HAND);

        if (itemInHand == null || !ItemUtil.isBreakerItem(itemInHand))
            return;

        final ItemMeta meta = itemInHand.getItemMeta();

        if (meta == null)
            return;

        final BreakerItem item = ItemUtil.getBreakerFromItemStack(itemInHand);

        if (item == null)
            return;

        final BreakerUseEvent breakerUseEvent = new BreakerUseEvent(new BreakerUseContext(item, player, event));

        if (breakerUseEvent.isCancelled())
            return;

        int uses = meta.getPersistentDataContainer().getOrDefault(Constants.BEDROCK_BREAKER_USES, PersistentDataType.INTEGER, 1);

        if (uses > 0)
            uses--;

        final EffectManager effectManager = ABedrockBreaker.getInstance().getEffectManager();
        final EffectContext context = new EffectContext(
                normalize(player.getLocation()),
                normalize(clickedBlock.getLocation())
        );

        item.getEffects().forEach(effect -> effectManager.useEffect(effect, context));

        meta.getPersistentDataContainer().set(Constants.BEDROCK_BREAKER_USES, PersistentDataType.INTEGER, uses);

        if (item.isUpdateOnUse())
            updateItem(item, uses, meta);

        itemInHand.setItemMeta(meta);
        player.updateInventory();

        if (item.isDropBedrock()) {
            clickedBlock.breakNaturally();
            clickedBlock.getWorld().dropItem(clickedBlock.getLocation(), new ItemStack(Material.BEDROCK));
        } else {
            clickedBlock.setType(Material.AIR);
        }

        if (uses == 0)
            itemInHand.setAmount(0);
    }

    private void updateItem(@NotNull final BreakerItem item, final int uses, @NotNull final ItemMeta meta) {
        final String name;
        final List<String> lore;
        final int maxUses;

        if (item.getCache() != null) {
            final BreakerItem.BreakerItemCache cache = item.getCache();

            name = cache.getRawName();
            lore = cache.getRawLore();
            maxUses = cache.getMaxUses();
        } else {
            final ConfigurationSection section = ABedrockBreaker.getInstance()
                    .getItemManager()
                    .getLoader()
                    .getSectionByItemId(item.getId());

            if (section == null)
                return;

            maxUses = section.getInt("max_uses", 1);

            name = section.getString("name");

            lore = section.getStringList("lore");
        }

        final Placeholder<String> usesPlaceholder = new Placeholder<>("%uses%", uses == -1 ? "∞" : String.valueOf(uses));
        final Placeholder<String> maxUsesPlaceholder = new Placeholder<>("%maxUses%", maxUses == -1 ? "∞" : String.valueOf(maxUses));

        if (name != null) {
            meta.displayName(TextBuilder.builder()
                    .text(name)
                    .placeholders(usesPlaceholder, maxUsesPlaceholder)
                    .parsePapi(true)
                    .build()
            );
        }

        if (!lore.isEmpty()) {
            final List<Component> componentLore = lore.stream()
                    .map(s -> TextBuilder.builder()
                            .text(s)
                            .placeholders(usesPlaceholder, maxUsesPlaceholder)
                            .parsePapi(true)
                            .build())
                    .collect(Collectors.toList());

            meta.lore(componentLore);
        }
    }
}
