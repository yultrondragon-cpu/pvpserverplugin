package dev.practice.plugin;

import dev.practice.plugin.command.PracticeCommands;
import dev.practice.plugin.config.ConfigurationManager;
import dev.practice.plugin.config.MessageService;
import org.bukkit.plugin.java.JavaPlugin;

public final class PracticePlugin extends JavaPlugin {

    private ConfigurationManager configurationManager;
    private MessageService messageService;

    @Override
    public void onEnable() {
        configurationManager = new ConfigurationManager(this);
        configurationManager.load();
        messageService = new MessageService(configurationManager);
        new PracticeCommands(this).register();
        getLogger().info("PracticePlugin enabled (stages 1-2: configuration + commands).");
    }

    @Override
    public void onDisable() {
        getLogger().info("PracticePlugin disabled.");
    }

    public ConfigurationManager configuration() {
        return configurationManager;
    }

    public MessageService messages() {
        return messageService;
    }
}
