package com.awexer.abedrockbreaker.core.effect.manager;

import com.awexer.abedrockbreaker.core.effect.Effect;
import com.awexer.abedrockbreaker.core.effect.EffectContext;
import com.awexer.abedrockbreaker.core.effect.provider.EffectProvider;
import com.awexer.abedrockbreaker.core.effect.provider.impl.ParticleEffectProvider;
import com.awexer.abedrockbreaker.core.effect.provider.impl.SoundEffectProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EffectManager {
    private final List<EffectProvider> providers = new ArrayList<>();

    public EffectManager() {
        registerProvider(new ParticleEffectProvider());
        registerProvider(new SoundEffectProvider());
    }

    public void useEffect(@NotNull final Effect effect, @NotNull final EffectContext context) {
        final EffectProvider provider = getProvider(effect.getType());

        if (provider == null)
            return;

        try {
            provider.onEffect(effect, context);
        } catch (Exception ignore) {}
    }

    public boolean registerProvider(@NotNull final EffectProvider provider) {
        if (getProvider(provider.getID()) != null)
            return false;

        try {
            provider.onRegister();
        } catch (Exception ignore) {}

        return providers.add(provider);
    }

    public boolean unregisterProvider(@NotNull final EffectProvider provider) {
        if (getProvider(provider.getID()) == null)
            return false;

        try {
            provider.onUnregister();
        } catch (Exception ignore) {}

        return providers.remove(provider);
    }

    public boolean unregisterProvider(@NotNull final String id) {
        final EffectProvider provider = getProvider(id);

        if (provider == null)
            return false;

        return unregisterProvider(provider);
    }

    public @Nullable EffectProvider getProvider(@NotNull final String id) {
        return providers.stream()
                .filter(p -> p.getID().equals(id))
                .findFirst()
                .orElse(null);
    }

    public @NotNull List<EffectProvider> getProviders() {
        return Collections.unmodifiableList(providers);
    }
}