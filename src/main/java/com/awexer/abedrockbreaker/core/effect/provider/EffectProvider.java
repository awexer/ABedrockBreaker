package com.awexer.abedrockbreaker.core.effect.provider;

import com.awexer.abedrockbreaker.core.effect.Effect;
import com.awexer.abedrockbreaker.core.effect.EffectContext;
import org.jetbrains.annotations.NotNull;

public interface EffectProvider {
    void onEffect(@NotNull final Effect effect, @NotNull final EffectContext context);

    default void onRegister() {}
    default void onUnregister() {}

    @NotNull String getID();
}
