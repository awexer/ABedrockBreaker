package com.awexer.abedrockbreaker;

import com.awexer.abedrockbreaker.api.BedrockBreakerAPI;
import com.awexer.abedrockbreaker.core.command.BreakerCommand;
import com.awexer.abedrockbreaker.core.command.BreakerCommandTabCompleter;
import com.awexer.abedrockbreaker.core.effect.manager.EffectManager;
import com.awexer.abedrockbreaker.core.event.BedrockClickListener;
import com.awexer.abedrockbreaker.core.item.ItemManager;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class ABedrockBreaker extends JavaPlugin {
    @Getter
    private static ABedrockBreaker instance;
    private BedrockBreakerAPI api;
    private ItemManager itemManager;
    private EffectManager effectManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        this.effectManager = new EffectManager();
        this.itemManager = new ItemManager();

        this.api = new BedrockBreakerAPI(this);

        Bukkit.getPluginManager().registerEvents(new BedrockClickListener(), this);

        PluginCommand command = getCommand("abedrockbreaker");
        if (command != null) {
            command.setExecutor(new BreakerCommand());
            command.setTabCompleter(new BreakerCommandTabCompleter());
        }

        getSLF4JLogger().info("ABedrockBreaker v{} was successfully enabled!", getDescription().getVersion());
    }

    @Override
    public void onDisable() {
        getSLF4JLogger().info("ABedrockBreaker v{} was successfully disabled!", getDescription().getVersion());
    }

    @Override
    public void reloadConfig() {
        super.reloadConfig();

        if (itemManager != null)
            itemManager.reloadAll();
    }
}
