package com.bey.marketflux.commands;

import com.bey.marketflux.MarketFlux;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class AdminCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("marketflux.admin")) {
            sender.sendMessage("§cSem permissão.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§eMarketFlux Admin:");
            sender.sendMessage("§6/mf start <evento> §f- Inicia um evento");
            sender.sendMessage("§6/mf stop <evento> §f- Para um evento");
            sender.sendMessage("§6/mf reload §f- Recarrega configs");
            sender.sendMessage("§6/mf list §f- Lista eventos carregados");
            return true;
        }

        MarketFlux plugin = MarketFlux.getInstance();

        if (args[0].equalsIgnoreCase("reload")) {
            plugin.getGroupsLoader().load();
            plugin.getEventLoader().load();
            sender.sendMessage("§aConfigurações recarregadas!");
            return true;
        }

        if (args[0].equalsIgnoreCase("list")) {
            sender.sendMessage("§eEventos carregados:");
            plugin.getEventLoader().getLoadedEvents().keySet().forEach(id ->
                    sender.sendMessage("§7- " + id)
            );
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage("§cUso: /mf " + args[0] + " <nome_do_evento>");
            return true;
        }

        String eventId = args[1];

        if (args[0].equalsIgnoreCase("start")) {
            if (plugin.getEventEngine().startEventById(eventId)) {
                sender.sendMessage("§aEvento " + eventId + " iniciado com sucesso!");
            } else {
                sender.sendMessage("§cErro: Evento não existe ou já está ativo.");
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("stop")) {
            if (plugin.getEventEngine().stopEventById(eventId)) {
                sender.sendMessage("§aEvento " + eventId + " finalizado.");
            } else {
                sender.sendMessage("§cErro: Evento não está ativo.");
            }
            return true;
        }

        return true;
    }
}