package com.awexer.abedrockbreaker.api.event;

import com.awexer.abedrockbreaker.core.item.BreakerItem;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

@AllArgsConstructor
@Getter
public class BreakerUseContext {
    private final BreakerItem item;
    private final Player player;
    private final PlayerInteractEvent event;
}
