package org.xfurkanadenia.xsellwands;

import org.bukkit.plugin.java.JavaPlugin;
import org.xfurkanadenia.xsellwands.command.MainCommand;
import org.xfurkanadenia.xsellwands.file.DataFile;
import org.xfurkanadenia.xsellwands.file.Locale;
import org.xfurkanadenia.xsellwands.integration.VaultIntegration;
import org.xfurkanadenia.xsellwands.listener.ClickListener;
import org.xfurkanadenia.xsellwands.manager.SellwandManager;

public final class XSellWands extends JavaPlugin {
    private Locale<XSellWands> locale;
    private SellwandManager sellwandManager;

    private VaultIntegration vaultIntegration;
    @Override
    public void onEnable() {
        this.locale = new Locale<>(this);
        this.vaultIntegration = new VaultIntegration();
        this.sellwandManager = new SellwandManager();

        if(!vaultIntegration.setupEconomy()) {
            Logger.Error("Economy can't setup!");
            Logger.Error("Plugin disabing...");
            this.getServer().getPluginManager().disablePlugin(this);
            return;
        }

        reloadPlugin();

        this.getServer().getPluginManager().registerEvents(new ClickListener(), this);
    }

    public void reloadPlugin() {
        this.saveDefaultConfig();
        this.reloadConfig();
        DataFile itemsFile = new DataFile("items.yml");
        DataFile sellWandsFile = new DataFile("sellWands.yml");
        itemsFile.saveDefaultConfig();
        itemsFile.reloadConfig();
        sellWandsFile.saveDefaultConfig();
        sellWandsFile.reloadConfig();
        this.locale.loadLocale(this.getConfig().getString("locale",  "en_US"));
        this.sellwandManager.loadItems();
        this.sellwandManager.loadSellWands();
        this.getCommand("xsellWands").setExecutor(new MainCommand());
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public static XSellWands getInstance() {
        return getPlugin(XSellWands.class);
    }

    public Locale getLocale() {
        return locale;
    }

    public VaultIntegration getVaultIntegration() {
        return vaultIntegration;
    }

    public SellwandManager getSellwandManager() {
        return sellwandManager;
    }
}
