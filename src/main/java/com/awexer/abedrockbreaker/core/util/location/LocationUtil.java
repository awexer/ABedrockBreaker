package com.awexer.abedrockbreaker.core.util.location;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public class LocationUtil {
    public static @NotNull Location normalize(@NotNull final Location origin) {
        return origin.clone().add(0.5, 0, 0.5);
    }
}
