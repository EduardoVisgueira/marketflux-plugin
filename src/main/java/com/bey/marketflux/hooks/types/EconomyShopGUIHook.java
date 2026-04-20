package com.bey.marketflux.hooks.types;

import com.bey.marketflux.MarketFlux;
import me.gypopo.economyshopgui.api.events.PreTransactionEvent;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

public class EconomyShopGUIHook implements Listener {

    private final MarketFlux plugin;

    public EconomyShopGUIHook(MarketFlux plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onTransaction(PreTransactionEvent event) {
        // --- TÁTICA DO TEXTO (STRING) ---
        // Pegamos o tipo da transação e transformamos em texto.
        // Isso evita ter que importar a classe 'TransactionType' que está dando erro.
        String typeName = event.getTransactionType().toString();

        // Verificamos se o nome NÃO contém "SELL".
        // Se não tiver SELL no nome (ex: BUY_SCREEN), nós cancelamos (return).
        if (!typeName.contains("SELL")) {
            return;
        }

        ItemStack item = event.getItemStack();
        if (item == null) return;

        Material mat = item.getType();

        // 1. Pergunta para a Engine: "Qual o multiplicador desse item agora?"
        double multiplier = plugin.getEventEngine().getPriceMultiplier(mat);

        // 2. Se o multiplicador for 1.0 (preço normal), o plugin não faz nada.
        if (multiplier == 1.0) return;

        // 3. Aplica a matemática
        double originalPrice = event.getPrice();
        double newPrice = originalPrice * multiplier;

        // 4. Altera o preço final na loja
        event.setPrice(newPrice);

        // (Opcional) Debug no console para você ver acontecendo
         System.out.println("[MarketFlux] Preço alterado de " + originalPrice + " para " + newPrice);
    }
}