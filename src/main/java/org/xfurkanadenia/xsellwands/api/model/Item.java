package org.xfurkanadenia.xsellwands.api.model;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.OminousBottleMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;
import org.xfurkanadenia.xsellwands.file.DataFile;

public class Item {
    private double price;
    private ItemStack item;

    public Item(String itemKey) {
        FileConfiguration config = new DataFile("items.yml").getConfig();

        if (!config.contains(itemKey)) {
            Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "Item not found in config: " + itemKey);
            Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "Skipping...");
            return;
        }

        String materialName = config.getString(itemKey + ".material");
        if (materialName == null || Material.getMaterial(materialName) == null) {
            Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "Invalid material for " + itemKey + ": " + materialName);
            Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "Skipping...");
            return;
        }

        this.price = config.getDouble(itemKey + ".price", 0.0);

        ItemStack itemStack = new ItemStack(Material.getMaterial(materialName));
        ItemMeta itemMeta = itemStack.getItemMeta();

        // CustomModelData
        if (config.contains(itemKey + ".customModelData")) {
            int customModelData = config.getInt(itemKey + ".customModelData");
            itemMeta.setCustomModelData(customModelData);
        }

        // Potion (POTION, SPLASH_POTION, LINGERING_POTION)
        if (itemMeta instanceof PotionMeta) {
            PotionMeta potionMeta = (PotionMeta) itemMeta;

            if (config.contains(itemKey + ".potionType")) {
                String potionTypeName = config.getString(itemKey + ".potionType");

                try {
                    PotionType potionType = PotionType.valueOf(potionTypeName);
                    potionMeta.setBasePotionType(potionType);
                } catch (IllegalArgumentException e) {
                    Bukkit.getConsoleSender().sendMessage(ChatColor.RED + "Invalid potion type: " + potionTypeName);
                }
            }

            itemMeta = potionMeta;
        }

        // Ominous Bottle
        if (itemMeta instanceof OminousBottleMeta) {
            OminousBottleMeta ominousMeta = (OminousBottleMeta) itemMeta;

            if (config.contains(itemKey + ".amplifier")) {
                int amplifier = config.getInt(itemKey + ".amplifier");
                ominousMeta.setAmplifier(amplifier);
            }

            itemMeta = ominousMeta;
        }

        itemStack.setItemMeta(itemMeta);
        this.item = itemStack;

        // DEBUG
        Bukkit.getConsoleSender().sendMessage(ChatColor.YELLOW + "=== ITEM DEBUG: " + itemKey + " ===");
        Bukkit.getConsoleSender().sendMessage(ChatColor.YELLOW + "Material: " + itemStack.getType());
        Bukkit.getConsoleSender().sendMessage(ChatColor.YELLOW + "Price: " + this.price);
        if (itemMeta instanceof PotionMeta) {
            PotionMeta pm = (PotionMeta) itemMeta;
            Bukkit.getConsoleSender().sendMessage(ChatColor.YELLOW + "Base Potion Type: " + pm.getBasePotionType());
        }
        if (itemMeta instanceof OminousBottleMeta) {
            OminousBottleMeta om = (OminousBottleMeta) itemMeta;
            Bukkit.getConsoleSender().sendMessage(ChatColor.YELLOW + "Ominous Amplifier: " + om.getAmplifier());
        }
        Bukkit.getConsoleSender().sendMessage(ChatColor.YELLOW + "=========================");
    }

    public double getPrice() {
        return price;
    }

    public ItemStack getItem() {
        return item;
    }
}