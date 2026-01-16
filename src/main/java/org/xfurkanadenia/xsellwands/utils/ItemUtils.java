package org.xfurkanadenia.xsellwands.utils;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.xfurkanadenia.xsellwands.Logger;

import java.io.File;
import java.util.*;

public class ItemUtils {
    private static final List<String> REQUIRED_ITEM_KEYS;
    public static Map<String, String> getItemKeyArgs(String key) {
        Map<String, String> args = new HashMap<>();
        String[] parts = key.split("&");
        for (String part : parts) {
            String[] keyParts = part.split("=");
            args.put(keyParts[0], keyParts[1]);
        }
        return args;
    }

    public static ItemStack getItem(ConfigurationSection itemCfg) {
        String fileName = (new File(itemCfg.getCurrentPath())).getName();
        String itemName = itemCfg.getName();
        if (!checkItem(itemName, fileName, itemCfg)) {
            return null;
        } else {
            Material material = Material.getMaterial(Objects.requireNonNull(itemCfg.getString("material")));
            if (material == null) {
                String var10000 = itemCfg.getString("material");
                Logger.Error("Material \"" + var10000 + "\" not found in " + itemCfg.getName());
                return null;
            } else {
                ItemStack item = new ItemStack(material);
                ItemMeta meta = item.getItemMeta();
                if (itemCfg.contains("displayName") && meta != null) {
                    meta.setDisplayName(itemCfg.getString("displayName"));
                }

                if (itemCfg.contains("lore") && meta != null) {
                    List<String> formattedLore = new ArrayList();

                    for(String line : itemCfg.getStringList("lore")) {
                        formattedLore.add(line);
                    }

                    meta.setLore(formattedLore);
                }

                if (itemCfg.contains("customModelData") && meta != null) {
                    meta.setCustomModelData(itemCfg.getInt("customModelData"));
                }

                if(itemCfg.getBoolean("hideAll", false)) {
                    assert meta != null;
                    meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ADDITIONAL_TOOLTIP, ItemFlag.HIDE_PLACED_ON, ItemFlag.HIDE_UNBREAKABLE, ItemFlag.HIDE_DYE});
                }
                else if(itemCfg.contains("itemFlags")) {
                    for(String flag : itemCfg.getStringList("itemFlags")) {
                        if(Arrays.stream(ItemFlag.values()).filter(v -> Objects.equals(v.toString(), flag.toUpperCase())).findFirst().orElse(null) == null) continue;
                    }
                }
                item.setItemMeta(meta);
                return item;
            }
        }
    }

    public static boolean checkItem(String itemName, String fileName, ConfigurationSection config) {
        for(String key : REQUIRED_ITEM_KEYS) {
            if (!config.contains(key)) {
                String var10000 = "Invalid Item Key (%s): ".formatted(config.getName());
                Logger.Error(var10000 + key);
                return false;
            }
        }

        return true;
    }

    static {
        REQUIRED_ITEM_KEYS = List.of("material");
    }
}
