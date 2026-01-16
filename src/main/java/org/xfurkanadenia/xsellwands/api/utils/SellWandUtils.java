package org.xfurkanadenia.xsellwands.api.utils;

import org.bukkit.NamespacedKey;
import org.bukkit.block.Container;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.xfurkanadenia.xsellwands.XSellWands;
import org.xfurkanadenia.xsellwands.api.model.SellWand;

public class SellWandUtils {
    public static String getSellWandId(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer container = meta.getPersistentDataContainer();
        NamespacedKey wandNameKey = new NamespacedKey(XSellWands.getInstance(), "sellwand.name");
        if(container.has(wandNameKey, PersistentDataType.STRING)) return null;
        return container.get(wandNameKey, PersistentDataType.STRING);
     }
     public static Long getContainerUseCost(Container container) {
        if(container == null) return null;
        XSellWands plugin = XSellWands.getInstance();
        FileConfiguration config = plugin.getConfig();
         ConfigurationSection section = config.getConfigurationSection("containers");
         if(section.contains(container.getType() + ".uses-per-sell")) {
                long usagesVal = section.getLong(container.getType() + ".uses-per-sell");
             if(usagesVal == -1) return config.getLong("usages-per-sell", 1);
             else return usagesVal;
         } else
             return config.getLong("uses-per-sell");
     }
     public static double getTotalSellMultiplier(SellWand sellWand, Container container) {
        if(sellWand == null) return 1.0;
        if(container == null) return sellWand.getSellMultiplier();
        XSellWands plugin = XSellWands.getInstance();
        FileConfiguration config = plugin.getConfig();
        ConfigurationSection section = config.getConfigurationSection("containers");
         assert section != null;
         if(!section.contains(container.getType().toString())) return sellWand.getSellMultiplier();
        double totalSellMultiplier = 0;
        ConfigurationSection containerSection = section.getConfigurationSection(container.getType().toString());
        if (containerSection.contains("sell-multiplier")) {
            double multiplierVal = containerSection.getDouble("sell-multiplier");
            if(multiplierVal == -1) totalSellMultiplier = sellWand.getSellMultiplier();
            else totalSellMultiplier = multiplierVal;
        }
        else totalSellMultiplier = sellWand.getSellMultiplier();
        totalSellMultiplier += containerSection.getDouble("extra-sell-multiplier", 0.0);
        return totalSellMultiplier;
     }
}
