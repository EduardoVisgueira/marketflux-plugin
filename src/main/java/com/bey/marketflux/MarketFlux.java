package com.bey.marketflux;

import com.bey.marketflux.config.EventLoader;
import com.bey.marketflux.config.GroupsLoader;
import com.bey.marketflux.core.engine.EventEngine;
import com.bey.marketflux.core.scheduler.FoliaScheduler;
import com.bey.marketflux.core.scheduler.PaperScheduler;
import com.bey.marketflux.core.scheduler.TaskScheduler;
import org.bukkit.plugin.java.JavaPlugin;

public final class MarketFlux extends JavaPlugin {

    private static MarketFlux instance;
    private GroupsLoader groupsLoader;
    private EventEngine eventEngine;
    private TaskScheduler scheduler;
    private EventLoader eventLoader; // NOVO
    @Override
    public void onEnable() {
        instance = this;
        setupScheduler();
        saveDefaultConfig(); // Salva config.yml padrão

        // 1. Carregar Grupos
        this.groupsLoader = new GroupsLoader(this);
        this.groupsLoader.load();

        // 2. Carregar Eventos (NOVO)
        this.eventLoader = new EventLoader(this);
        this.eventLoader.load();

        // 3. Iniciar Engine
        this.eventEngine = new EventEngine(this);


        // 4. Registrar Comandos
        getCommand("mfdebug").setExecutor(new com.bey.marketflux.commands.DebugCommand());
        getCommand("marketflux").setExecutor(new com.bey.marketflux.commands.AdminCommand()); // NOVO
        // 5. Registrar Hooks (NOVO)
        if (getServer().getPluginManager().getPlugin("EconomyShopGUI") != null) {
            getLogger().info("EconomyShopGUI encontrado! Ativando Hook...");
            getServer().getPluginManager().registerEvents(new com.bey.marketflux.hooks.types.EconomyShopGUIHook(this), this);
        }
    }

    // Adicione o Getter
    public EventLoader getEventLoader() { return eventLoader; }

    @Override
    public void onDisable() {
        getLogger().info("Desligando MarketFlux...");
        // Salvar dados se necessário
    }

    private void setupScheduler() {
        boolean isFolia = false;
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            isFolia = true;
        } catch (ClassNotFoundException e) {
            isFolia = false;
        }

        if (isFolia) {
            this.scheduler = new FoliaScheduler(this);
            getLogger().info("Folia detectado! Usando GlobalRegionScheduler.");
        } else {
            this.scheduler = new PaperScheduler(this);
            getLogger().info("Paper/Spigot detectado! Usando BukkitScheduler.");
        }
    }

    // Getters Estáticos para facilitar o acesso (Singleton Pattern)
    public static MarketFlux getInstance() { return instance; }
    public GroupsLoader getGroupsLoader() { return groupsLoader; }
    public EventEngine getEventEngine() { return eventEngine; }
    public TaskScheduler getScheduler() { return scheduler; }
}