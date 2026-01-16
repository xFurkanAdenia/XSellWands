package org.xfurkanadenia.xsellwands.integration;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.xfurkanadenia.xsellwands.XSellWands;

public class VaultIntegration {
    private Economy economy;
    public boolean setupEconomy() {
        XSellWands plugin = XSellWands.getInstance();
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if(rsp == null) return false;
        economy = rsp.getProvider();
        return true;
    }
    public Economy getEconomy() {
        return economy;
    }
}
