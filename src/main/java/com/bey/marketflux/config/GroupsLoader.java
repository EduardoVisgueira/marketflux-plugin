package com.bey.marketflux.config;

import com.bey.marketflux.MarketFlux;
import com.bey.marketflux.core.objects.ItemGroup;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public class GroupsLoader {
    private final MarketFlux plugin;
    private final Map<String, ItemGroup> groups = new HashMap<>();
    // Cache reverso: Material -> Lista de Grupos que ele pertence
    private final Map<Material, String> materialGroupCache = new HashMap<>();

    public GroupsLoader(MarketFlux plugin) {
        this.plugin = plugin;
    }

    public void load() {
        File file = new File(plugin.getDataFolder(), "groups.yml");
        if (!file.exists()) plugin.saveResource("groups.yml", false);

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = config.getConfigurationSection("groups");

        if (section == null) return;

        for (String key : section.getKeys(false)) {
            String displayName = section.getString(key + ".display_name", key);
            ItemGroup group = new ItemGroup(key, displayName);

            List<String> items = section.getStringList(key + ".items");
            for (String itemName : items) {
                try {
                    Material mat = Material.valueOf(itemName.toUpperCase());
                    group.addMaterial(mat);
                    materialGroupCache.put(mat, key); // Mapeia item -> grupo
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().log(Level.WARNING, "Material invalido em groups.yml: " + itemName);
                }
            }
            groups.put(key, group);
        }
        plugin.getLogger().info("Carregados " + groups.size() + " grupos de itens.");
    }

    public String getGroupId(Material mat) {
        return materialGroupCache.get(mat);
    }
}