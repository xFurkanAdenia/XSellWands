package org.xfurkanadenia.xsellwands.manager;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.xfurkanadenia.xsellwands.Logger;
import org.xfurkanadenia.xsellwands.file.DataFile;
import org.xfurkanadenia.xsellwands.api.model.Item;
import org.xfurkanadenia.xsellwands.api.model.SellWand;

import java.util.HashMap;
import java.util.Map;

public class SellwandManager {
    private Map<ItemStack, Item> items;
    private Map<String, SellWand> sellWands;
    public SellwandManager() {
        items = new HashMap<>();
        sellWands = new HashMap<>();
    }
    public void loadItems() {
        FileConfiguration config = new DataFile("items.yml").getConfig();
        items.clear();
        for (String key : config.getKeys(false)) {
            Item item = new Item(key);
            if (item.getItem() == null) {
                Logger.Error("Item " + key + " is not valid!");
                continue;
            }
            items.put(item.getItem(), item);
            Logger.info("&aLoaded Item :&b" + key);
        }
    }

    public void loadSellWands() {
        FileConfiguration config = new DataFile("sellWands.yml").getConfig();
        sellWands.clear();
        for (String key : config.getKeys(false)) {
            SellWand sellWand = new SellWand(key);
            if (sellWand.getItemStack() == null) {
                Logger.Error("Item " + key + " is not valid!");
                continue;
            }
            sellWands.put(key, sellWand);
            Logger.info("&aLoaded sell wand :&b" + key);
        }
    }

    public Map<ItemStack, Item> getItems() {
        return items;
    }

    public Map<String, SellWand> getSellWands() {
        return sellWands;
    }
}
