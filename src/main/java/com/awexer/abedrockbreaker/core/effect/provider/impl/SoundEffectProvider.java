package com.awexer.abedrockbreaker.core.effect.provider.impl;

import com.awexer.abedrockbreaker.core.effect.Effect;
import com.awexer.abedrockbreaker.core.effect.EffectContext;
import com.awexer.abedrockbreaker.core.effect.provider.EffectProvider;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public class SoundEffectProvider implements EffectProvider {
    @Override
    public void onEffect(@NotNull final Effect effect,
                         @NotNull final EffectContext context) {
        try {
            final Object soundObj = effect.getEffectData().get("sound");

            if (soundObj == null)
                return;

            final String soundString = (String) soundObj;

            final String soundEnumName = soundString.toUpperCase(Locale.ENGLISH);

            final Sound sound = Sound.valueOf(soundEnumName);

            final Object volumeObj = effect.getEffectData().get("volume");
            final Object pitchObj = effect.getEffectData().get("pitch");

            final float volume = volumeObj instanceof Number ? ((Number) volumeObj).floatValue() : 1.0f;
            final float pitch = pitchObj instanceof Number ? ((Number) pitchObj).floatValue() : 1.0f;

            final String locationType = effect.getLocationType().toLowerCase(Locale.ENGLISH);

            Location targetLocation;

            if (locationType.equals("player")) {
                targetLocation = context.getPlayerLocation();
            } else {
                targetLocation = context.getBlockLocation();
            }

            if (targetLocation.getWorld() == null)
                return;

            targetLocation.getWorld().playSound(
                    targetLocation,
                    sound,
                    volume,
                    pitch
            );
        } catch (Exception ignore) {}
    }

    @Override
    public @NotNull String getID() {
        return "SOUND";
    }
}