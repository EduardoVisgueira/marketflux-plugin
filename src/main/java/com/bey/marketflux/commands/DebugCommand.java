package com.bey.marketflux.commands;

import com.bey.marketflux.MarketFlux;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class DebugCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) return true;
        Player player = (Player) sender;

        ItemStack item = player.getInventory().getItemInMainHand();
        Material mat = item.getType();
        MarketFlux plugin = MarketFlux.getInstance();

        String groupId = plugin.getGroupsLoader().getGroupId(mat);
        // NOVO: Pega o multiplicador atual da Engine
        double multiplier = plugin.getEventEngine().getPriceMultiplier(mat);

        player.sendMessage("§e[MarketFlux Debug]");
        player.sendMessage("§fItem: §b" + mat.name());

        if (groupId != null) {
            player.sendMessage("§a✔ Grupo: " + groupId);

            if (multiplier != 1.0) {
                // Se for diferente de 1.0, tem evento ativo!
                player.sendMessage("§6⚡ Multiplicador Ativo: §l" + multiplier + "x");
                if (multiplier < 1.0) player.sendMessage("§c(Preço reduzido por evento)");
                else player.sendMessage("§a(Preço aumentado por evento)");
            } else {
                player.sendMessage("§7Nenhum evento afetando este item agora (1.0x).");
            }
        } else {
            player.sendMessage("§c✖ Item sem grupo configurado.");
        }

        return true;
    }
}