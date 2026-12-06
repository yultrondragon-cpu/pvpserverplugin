package dev.practice.plugin.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Creates the plugin folder layout and loads the core YAML files. */
public final class ConfigurationManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;
    private FileConfiguration messages;
    private FileConfiguration menus;

    public ConfigurationManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        createFolders();
        config = loadYaml("config.yml");
        messages = loadYaml("messages.yml");
        menus = loadYaml("menus.yml");
    }

    public void reload() {
        load();
    }

    private void createFolders() {
        File root = plugin.getDataFolder();
        for (String name : new String[]{"arenas", "gamemodes", "kits", "playerdata"}) {
            File dir = new File(root, name);
            if (!dir.exists() && !dir.mkdirs()) {
                plugin.getLogger().warning("Could not create folder: " + dir.getPath());
            }
        }
    }

    /** Copies the bundled default if missing, then loads it with the bundled file as fallback. */
    private FileConfiguration loadYaml(String name) {
        File file = new File(plugin.getDataFolder(), name);
        if (!file.exists()) {
            plugin.saveResource(name, false);
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        try (InputStream in = plugin.getResource(name)) {
            if (in != null) {
                yaml.setDefaults(YamlConfiguration.loadConfiguration(
                        new InputStreamReader(in, StandardCharsets.UTF_8)));
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Could not read defaults for " + name + ": " + e.getMessage());
        }
        return yaml;
    }

    public FileConfiguration config() { return config; }
    public FileConfiguration messages() { return messages; }
    public FileConfiguration menus() { return menus; }

    public File arenasDir() { return new File(plugin.getDataFolder(), "arenas"); }
    public File gamemodesDir() { return new File(plugin.getDataFolder(), "gamemodes"); }
    public File kitsDir() { return new File(plugin.getDataFolder(), "kits"); }
    public File playerDataDir() { return new File(plugin.getDataFolder(), "playerdata"); }
}
