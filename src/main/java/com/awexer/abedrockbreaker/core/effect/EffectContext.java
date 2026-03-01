package com.awexer.abedrockbreaker.core.effect;

import lombok.Data;
import org.bukkit.Location;

@Data
public class EffectContext {
    private final Location playerLocation;
    private final Location blockLocation;
}
