package com.awexer.abedrockbreaker.core.effect.provider.impl;

import com.awexer.abedrockbreaker.core.effect.Effect;
import com.awexer.abedrockbreaker.core.effect.EffectContext;
import com.awexer.abedrockbreaker.core.effect.provider.EffectProvider;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public class ParticleEffectProvider implements EffectProvider {
    @Override
    public void onEffect(@NotNull final Effect effect,
                         @NotNull final EffectContext context) {
        try {
            final Object particleObj = effect.getEffectData().get("particle");

            if (particleObj == null)
                return;

            final String particleString = (String) particleObj;

            final String particleEnumName = particleString.toUpperCase(Locale.ENGLISH);

            final Particle particle = Particle.valueOf(particleEnumName);

            final Object countObj = effect.getEffectData().get("count");
            final Object speedObj = effect.getEffectData().get("speed");

            final int count = countObj instanceof Number ? ((Number) countObj).intValue() : 1;
            final int speed = speedObj instanceof Number ? ((Number) speedObj).intValue() : 0;

            final Object offsetXObj = effect.getEffectData().get("offset.x");
            final Object offsetYObj = effect.getEffectData().get("offset.y");
            final Object offsetZObj = effect.getEffectData().get("offset.z");

            final double offsetX = offsetXObj instanceof Number ? ((Number) offsetXObj).doubleValue() : 0.0;
            final double offsetY = offsetYObj instanceof Number ? ((Number) offsetYObj).doubleValue() : 0.0;
            final double offsetZ = offsetZObj instanceof Number ? ((Number) offsetZObj).doubleValue() : 0.0;

            final String locationType = effect.getLocationType().toLowerCase(Locale.ENGLISH);

            Location targetLocation;

            if (locationType.equals("player")) {
                targetLocation = context.getPlayerLocation();
            } else {
                targetLocation = context.getBlockLocation();
            }

            if (targetLocation == null)
                return;

            if (targetLocation.getWorld() == null)
                return;

            targetLocation.getWorld().spawnParticle(
                    particle,
                    targetLocation,
                    count,
                    offsetX,
                    offsetY,
                    offsetZ,
                    speed
            );
        } catch (Exception ignore) {}
    }

    @Override
    public @NotNull String getID() {
        return "PARTICLE";
    }
}