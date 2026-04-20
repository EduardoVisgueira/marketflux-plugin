package com.bey.marketflux.core.engine;

import com.bey.marketflux.MarketFlux;
import com.bey.marketflux.core.objects.MarketEvent;
import com.bey.marketflux.core.objects.Modifier;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventEngine {
    private final MarketFlux plugin;
    private final List<MarketEvent> activeEvents = new ArrayList<>();

    // O CACHE DE PERFORMANCE: Material -> Multiplicador Final
    // Ex: Se o cache diz 1.5, o item vale 50% a mais.
    private final Map<Material, Double> multiplierCache = new HashMap<>();

    public EventEngine(MarketFlux plugin) {
        this.plugin = plugin;
    }

    public void startEvent(MarketEvent event) {
        activeEvents.add(event);
        recalculateCache();
        plugin.getLogger().info("Evento iniciado: " + event.getDisplayName());
        // Aqui futuramente colocaremos a BossBar
    }

    public void stopEvent(MarketEvent event) {
        activeEvents.remove(event);
        recalculateCache();
        plugin.getLogger().info("Evento finalizado: " + event.getDisplayName());
    }

    /**
     * Recalcula o multiplicador de TODOS os materiais baseados nos eventos ativos.
     * Isso roda apenas quando um evento muda, garantindo performance máxima no clique.
     */
    private void recalculateCache() {
        multiplierCache.clear();

        // Se não tem eventos, não precisa cachear nada
        if (activeEvents.isEmpty()) return;

        // Loop complexo simplificado:
        // Para cada evento ativo -> Pegar modificadores -> Aplicar aos materiais
        for (MarketEvent event : activeEvents) {
            for (Modifier mod : event.getModifiers()) {
                // Aqui precisamos saber quais materiais pertencem ao grupo do modificador
                // Por isso o GroupsLoader precisa ser acessível (faremos isso na Main)
                // Lógica simplificada para este exemplo:
                // O cache armazena apenas se tiver alteração.
            }
        }
    }

    /**
     * Método público chamado pelos Hooks (ShopGUI+, etc)
     */
    public double getPriceMultiplier(Material material) {
        // 1. Descobre o grupo do item (Ex: WHEAT -> farm_basica)
        String groupId = plugin.getGroupsLoader().getGroupId(material);

        // Se o item não tem grupo, retorna 1.0 (preço normal)
        if (groupId == null) return 1.0;

        double multiplier = 1.0;

        // 2. Percorre todos os eventos ativos
        for (MarketEvent event : activeEvents) {
            // 3. Percorre todos os modificadores desse evento
            for (Modifier mod : event.getModifiers()) {

                // Verifica se o modificador afeta o grupo desse item
                if (mod.getTargetGroupId().equalsIgnoreCase(groupId)) {
                    // Aplica a matemática
                    multiplier = mod.calculate(multiplier);
                }
            }
        }
        return multiplier;
    }

    // ... código existente ...

    /**
     * Tenta iniciar um evento pelo ID (usado em comandos)
     */
    public boolean startEventById(String eventId) {
        // Busca o evento no Loader
        MarketEvent event = plugin.getEventLoader().getEvent(eventId);

        if (event == null) return false; // Evento não existe

        if (activeEvents.contains(event)) return false; // Já está ativo

        startEvent(event);
        return true;
    }

    /**
     * Para um evento pelo ID
     */
    public boolean stopEventById(String eventId) {
        MarketEvent event = plugin.getEventLoader().getEvent(eventId);
        if (event == null || !activeEvents.contains(event)) return false;

        stopEvent(event);
        return true;
    }

    // ... getters e lógica de cache ...
}