package org.xfurkanadenia.xsellwands.api.model;

import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.xfurkanadenia.xsellwands.Logger;
import org.xfurkanadenia.xsellwands.XSellWands;
import org.xfurkanadenia.xsellwands.file.DataFile;
import org.xfurkanadenia.xsellwands.manager.SellwandManager;
import org.xfurkanadenia.xsellwands.utils.ItemUtils;
import org.xfurkanadenia.xsellwands.utils.Utils;

import java.util.List;
import java.util.Map;

public class SellWand {

    private long maxUsage;
    private long remainingUsage;
    private double sellMultiplier;
    private ItemStack itemStack;

    private String displayName;
    private List<String> lore;

    private String wandName; // yeni: sellWand.name değerini tutacak

    /**
     * Config'ten yeni bir wand oluşturur.
     */
    public SellWand(String sellWandKey) {
        XSellWands plugin = XSellWands.getInstance();
        FileConfiguration sellWandsCfg = new DataFile("sellWands.yml").getConfig();

        if (sellWandsCfg.getConfigurationSection(sellWandKey) == null) {
            Logger.Error("SellWand " + sellWandKey + " does not exist!");
            return;
        }

        this.wandName = sellWandKey;
        this.maxUsage = sellWandsCfg.getLong(sellWandKey + ".max-uses", -1);
        this.remainingUsage = this.maxUsage;
        this.sellMultiplier = sellWandsCfg.getDouble(sellWandKey + ".sell-multiplier", 1.0);

        this.itemStack = ItemUtils.getItem(sellWandsCfg.getConfigurationSection(sellWandKey));
        if (this.itemStack == null) {
            Logger.Error("SellWand " + sellWandKey + " does not exist!");
            return;
        }

        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            this.displayName = meta.getDisplayName();
            this.lore = meta.getLore();

            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey nameKey = new NamespacedKey(plugin, "sellWand.name");
            NamespacedKey maxKey = new NamespacedKey(plugin, "sellWand.maxUsage");
            NamespacedKey remKey = new NamespacedKey(plugin, "sellWand.remainingUsage");

            container.set(nameKey, PersistentDataType.STRING, sellWandKey);
            container.set(maxKey, PersistentDataType.LONG, maxUsage);
            container.set(remKey, PersistentDataType.LONG, remainingUsage);

            itemStack.setItemMeta(meta);
        }
    }

    /**
     * Elindeki item'den wand oluşturur (NBT'den verileri çeker)
     */
    public SellWand(ItemStack itemStack) {
        if (itemStack == null || !itemStack.hasItemMeta()) return;

        ItemMeta meta = itemStack.getItemMeta();
        XSellWands plugin = XSellWands.getInstance();
        SellwandManager sellwandManager = plugin.getSellwandManager();

        PersistentDataContainer container = meta.getPersistentDataContainer();
        NamespacedKey nameKey = new NamespacedKey(plugin, "sellWand.name");
        NamespacedKey maxKey = new NamespacedKey(plugin, "sellWand.maxUsage");
        NamespacedKey remKey = new NamespacedKey(plugin, "sellWand.remainingUsage");

        this.wandName = container.get(nameKey, PersistentDataType.STRING);
        this.maxUsage = container.getOrDefault(maxKey, PersistentDataType.LONG, -1L);
        this.remainingUsage = container.getOrDefault(remKey, PersistentDataType.LONG, -1L);

        // Eğer config'ten multiplier çekmek istiyorsak:
        if(wandName == null) return;
        FileConfiguration sellWandsCfg = new DataFile("sellWands.yml").getConfig();
        this.sellMultiplier = sellWandsCfg.getDouble(wandName + ".sell-multiplier", 1.0);


        this.displayName = sellwandManager.getSellWands().get(container.get(nameKey, PersistentDataType.STRING)).getDisplayName();
        this.lore = sellwandManager.getSellWands().get(container.get(nameKey, PersistentDataType.STRING)).getLore();
        this.itemStack = itemStack;
    }

    public void give(Player player, int amount) {
        itemStack.setAmount(amount);
        player.getInventory().addItem(Utils.getFormattedItem(itemStack, player, Utils.getSellWandPlaceholders(this, Map.of())));
    }

    public void damage(long amount) {
        setUses(remainingUsage - amount);
    }

    public void setUses(long amount) {
        XSellWands plugin = XSellWands.getInstance();
        ItemMeta meta = itemStack.getItemMeta();

        PersistentDataContainer container = meta.getPersistentDataContainer();
        NamespacedKey remainingUsageKey = new NamespacedKey(plugin, "sellWand.remainingUsage");

        this.remainingUsage = amount;
        container.set(remainingUsageKey, PersistentDataType.LONG, amount);

        // Lore & DisplayName güncellemesi
        if (displayName != null)
            meta.setDisplayName(Utils.getFormatted(displayName, Utils.getSellWandPlaceholders(this, Map.of())));
        if (lore != null)
            meta.setLore(Utils.getFormatted(List.copyOf(lore), Utils.getSellWandPlaceholders(this, Map.of()))); // kopya oluştur

        itemStack.setItemMeta(meta);
    }



    public double getSellMultiplier() {
        return sellMultiplier;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public long getMaxUsage() {
        return maxUsage;
    }

    public long getRemainingUsage() {
        return remainingUsage;
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<String> getLore() {
        return lore;
    }

    public String getWandName() {
        return wandName;
    }
}
