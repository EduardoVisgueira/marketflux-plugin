package com.bey.marketflux.config;

import com.bey.marketflux.MarketFlux;
import com.bey.marketflux.core.objects.MarketEvent;
import com.bey.marketflux.core.objects.Modifier;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public class EventLoader {

    private final MarketFlux plugin;
    private final Map<String, MarketEvent> loadedEvents = new HashMap<>();

    public EventLoader(MarketFlux plugin) {
        this.plugin = plugin;
    }

    public void load() {
        loadedEvents.clear();
        File folder = new File(plugin.getDataFolder(), "events");

        // 1. Cria a pasta se não existir
        if (!folder.exists()) {
            folder.mkdirs();
        }

        // 2. Cria o arquivo de exemplo se não existir
        File exampleFile = new File(folder, "example_rain.yml");
        if (!exampleFile.exists()) {
            try {
                plugin.saveResource("events/example_rain.yml", false);
                plugin.getLogger().info("Arquivo 'example_rain.yml' criado com sucesso.");
            } catch (IllegalArgumentException e) {
                // Se der erro, é pq o arquivo não está no resources do JAR (ainda)
                plugin.getLogger().warning("Nao foi possivel criar example_rain.yml (Verifique se ele esta na pasta resources do projeto)");
            }
        }

        File[] files = folder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;

        for (File file : files) {
            try {
                loadEventFile(file);
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Erro ao carregar evento: " + file.getName(), e);
            }
        }
        plugin.getLogger().info("Total de eventos carregados: " + loadedEvents.size());
    }

    private void loadEventFile(File file) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        String id = file.getName().replace(".yml", "");
        String displayName = config.getString("display-name", id);
        double chance = config.getDouble("trigger.chance", 0.0);
        String bossBarMsg = config.getString("visuals.bossbar", "");

        List<Modifier> modifiers = new ArrayList<>();

        // --- CORREÇÃO AQUI ---
        // Antes verificávamos getConfigurationSection, que retorna NULL para Listas.
        // Agora verificamos se a chave existe e pegamos a lista direto.
        if (config.contains("modifiers")) {
            List<Map<?, ?>> rawList = config.getMapList("modifiers");

            for (Map<?, ?> map : rawList) {
                try {
                    String group = (String) map.get("group");
                    String operationStr = (String) map.get("action");
                    Object valueObj = map.get("value");

                    double value = 0.0;
                    if (valueObj instanceof Number) {
                        value = ((Number) valueObj).doubleValue();
                    }

                    Modifier.Operation op = Modifier.Operation.valueOf(operationStr.toUpperCase());

                    // Cria o modificador e adiciona na lista
                    modifiers.add(new Modifier(group, op, value, Modifier.Type.BOTH));

                    // Debug no console pra confirmar que leu
                    // System.out.println("[Debug] Carregado modificador: " + group + " -> " + value);

                } catch (Exception ex) {
                    plugin.getLogger().warning("Erro ao ler um modificador no arquivo " + file.getName() + ": " + ex.getMessage());
                }
            }
        }

        MarketEvent event = new MarketEvent(id, displayName, modifiers, chance, bossBarMsg);
        loadedEvents.put(id, event);
    }

    public MarketEvent getEvent(String id) {
        return loadedEvents.get(id);
    }

    public Map<String, MarketEvent> getLoadedEvents() {
        return loadedEvents;
    }
}