package org.xfurkanadenia.xsellwands.utils;


import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.xfurkanadenia.xsellwands.XSellWands;


import java.text.NumberFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.clip.placeholderapi.PlaceholderAPI;
import org.xfurkanadenia.xsellwands.file.Locale;
import org.xfurkanadenia.xsellwands.api.model.SellWand;

public class Utils {
    public static List<String> translateColorCodes(List<String> list) {
        List<String> _list = new ArrayList<>(list);
        for(String line : _list) {
            line = String.valueOf(line);
            int index = _list.indexOf(line);
            _list.set(index, Utils.translateColorCodes(line));
        }
        return _list;
    }
    public static String translateColorCodes(String message) {
        if (message == null) return "";

        Pattern pattern = Pattern.compile("&#[a-fA-F0-9]{6}");
        Matcher matcher = pattern.matcher(message);

        while (matcher.find()) {
            String hexCode = matcher.group(); // Örn: &#FFAA00
            String color = hexCode.substring(1); // '#' ile başlasın: #FFAA00
            message = message.replace(hexCode, ChatColor.of(color).toString());
            matcher = pattern.matcher(message);
        }

        return ChatColor.translateAlternateColorCodes('&', message);
    }

    public static String placeholders(String txt, Map<String, String> vars) {
        txt = txt.replaceAll("%prefix%", translateColorCodes(XSellWands.getInstance().getConfig().getString("prefix")));
        txt = txt
                .replaceAll("%prefix%", translateColorCodes(XSellWands.getInstance().getConfig().getString("prefix")));
        for (Map.Entry<String, String> entry : vars.entrySet()) {
            txt = txt.replaceAll("%" + entry.getKey() + "%", String.valueOf(entry.getValue()));
        }
        return txt;
    }
    public static String placeholders(String txt, CommandSender sender, Map<String, String> vars) {
        if (XSellWands.getInstance().getServer().getPluginManager().getPlugin("PlaceHolderAPI") != null && sender instanceof Player) {
            boolean parse = true;
            String pMsg = txt;

            while (parse) {
                pMsg = PlaceholderAPI.setPlaceholders((Player) sender, pMsg);
                if (txt.equalsIgnoreCase(pMsg)) {
                    parse = false;
                }
                txt = pMsg;
            }
        }

        txt = txt
                .replaceAll("%player%", sender.getName())
                .replaceAll("%prefix%", translateColorCodes(XSellWands.getInstance().getConfig().getString("prefix")));

        for (Map.Entry<String, String> entry : vars.entrySet()) {
            txt = txt.replace("%" + entry.getKey() + "%", String.valueOf(entry.getValue()));
        }
        return txt;
    }

    public static List<String> getFormatted(List<String> list, Map<String, String> vars) {
        List<String> formatted = new ArrayList<>();
        for (String txt : list) {
            formatted.add(getFormatted(txt, vars));
        }
        return formatted;
    }
    public static List<String> getFormatted(List<String> list, Player player, Map<String, String> vars) {
        List<String> formatted = new ArrayList<>();
        for (String txt : list) {
            formatted.add(getFormatted(txt, player, vars));
        }
        return formatted;
    }

    public static String getPermissionMessage() {
        return getFormatted(XSellWands.getInstance().getLocale().getMessage("no-permission"), Map.of());
    }

    public static String getFormatted(String text, Map<String, String> vars) {
        String processed = placeholders(text, vars);

        return translateColorCodes(processed);
    }

    public static String getFormatted(String text, CommandSender sender, Map<String, String> vars) {
        String processed = placeholders(text, sender, vars);

        return translateColorCodes(processed);
    }

    public static ItemStack getFormattedItem(ItemStack i, Player p, Map<String, String> vars) {
        return getFormattedItem(i, p, vars, true);
    }
    public static ItemStack getFormattedItem(ItemStack i, Player p, Map<String, String> vars, boolean hide) {
        ItemStack item = i.clone();
        ItemMeta itemMeta = item.getItemMeta();
        if (itemMeta.hasDisplayName()) itemMeta.setDisplayName(getFormatted(itemMeta.getDisplayName(), p, vars));
        if (itemMeta.hasLore()) {
            List<String> lore = itemMeta.getLore();
            lore.forEach(txt ->
                    lore.set(lore.indexOf(txt), getFormatted(txt, p, vars))
            );
            itemMeta.setLore(lore);
        }
        if(hide) itemMeta.addItemFlags(ItemFlag.values());
        item.setItemMeta(itemMeta);
        return item;
    }

    public static Map<String, String> getSellWandPlaceholders(SellWand sellWand, Map<String, String> vars) {
        Map<String, String> placeholders = new HashMap<>(vars);
        placeholders.putAll(Map.of(
                "usage_max", String.valueOf(sellWand.getMaxUsage()),
                "usage_max_formatted", NumberFormat.getCurrencyInstance().format(sellWand.getMaxUsage()),
                "usage_remaining", String.valueOf(sellWand.getRemainingUsage()),
                "usage_remaining_formatted", NumberFormat.getCurrencyInstance().format(sellWand.getRemainingUsage()),
                "sellMultiplier", String.valueOf(sellWand.getSellMultiplier()),
                "sellMultiplier_formatted", NumberFormat.getInstance().format(sellWand.getSellMultiplier())
        ));
        return placeholders;
    }

    public static boolean isInt(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isDouble(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isBooolean(String str) {
        return str.equalsIgnoreCase("true") || str.equalsIgnoreCase("false");
    }

    public static boolean ValidateInteger(CommandSender sender, String str) {
        XSellWands plugin = XSellWands.getInstance();
        Locale locale = plugin.getLocale();
        if(!isInt(str)) {
            locale.sendMessage(sender, "invalid-number");
            return false;
        }
        return true;
    }
    public static boolean ValidateDouble(Player player, String str) {
        XSellWands plugin = XSellWands.getInstance();
        Locale locale = plugin.getLocale();
        if(!isDouble(str)) {
            locale.sendMessage(player, "invalid-number");
            return false;
        }
        return true;
    }

    public static boolean ValidateBooolean(Player player, String str) {
        XSellWands plugin = XSellWands.getInstance();
        Locale locale = plugin.getLocale();
        if(!isBooolean(str)) {
            locale.sendMessage(player, "invalid-boolean");
            return false;
        }
        return true;
    }

    public boolean isPotion(ItemStack item) {
        return item.getType().toString().endsWith("POTION");
    }

    public static int getItemAmount(ItemStack i, Player p) {
        int amount = 0;
        for(ItemStack item : p.getInventory().getContents()) {
            if(item != null && item.isSimilar(i)) amount += item.getAmount();
        }
        return amount;
    }

    public static boolean hasSpace(Player player, ItemStack item, int amount) {
        int remaining = amount;
        ItemStack[] contents = player.getInventory().getStorageContents();

        for (ItemStack content : contents) {
            if (content == null || content.getType() == Material.AIR) {
                // Boş slot → maksimum stack size kadar yer var
                remaining -= item.getMaxStackSize();
            } else if (content.isSimilar(item)) {
                // Aynı item varsa, boş kalan kapasiteyi hesapla
                int availableSpace = item.getMaxStackSize() - content.getAmount();
                if (availableSpace > 0) {
                    remaining -= availableSpace;
                }
            }

            if (remaining <= 0) {
                return true; // Yeterli yer bulundu
            }
        }

        return remaining <= 0; // Son kontrol
    }

    public static String formatTime(long seconds) {
        XSellWands instance = XSellWands.getInstance();
        Locale locale = XSellWands.getInstance().getLocale();

        String pYear = locale.getMessage("year");
        String pMonth = locale.getMessage("month");
        String pWeek = locale.getMessage("week");
        String pDay = locale.getMessage("day");
        String pHour = locale.getMessage("hour");
        String pMinute = locale.getMessage("minute");
        String pSecond = locale.getMessage("second");
        long years = 0;
        long months = 0;
        long weeks = 0;
        long days = 0;
        long hours = 0;
        long minutes = 0;
        String str = "";

        if (seconds >= 31556926) {
            years = seconds / 31556926;
            seconds %= 31556926;
        }
        if (seconds >= 2629743) {
            months = seconds / 2629743;
            seconds %= 2629743;
        }
        if (seconds >= 604800) {
            weeks = seconds / 604800;
            seconds %= 604800;
        }
        if (seconds >= 86400) {
            days = seconds / 86400;
            seconds %= 86400;
        }
        if (seconds >= 3600) {
            hours = seconds / 3600;
            seconds %= 3600;
        }
        if (seconds >= 60) {
            minutes = seconds / 60;
            seconds %= 60;
        }
        if (years > 0) {
            str = (String) str + years + pYear;
        }
        if (months > 0) {
            str = years > 0 ? (String) str + " " + months + pMonth : (String) str + months + pMonth;
        }
        if (weeks > 0) {
            str = months > 0 ? (String) str + " " + weeks + pWeek : (String) str + weeks + pWeek;
        }
        if (days > 0) {
            str = weeks > 0 ? (String) str + " " + days + pDay : (String) str + days + pDay;
        }
        if (hours > 0) {
            str = days > 0 ? (String) str + " " + hours + pHour : (String) str + hours + pHour;
        }
        if (minutes > 0) {
            str = hours > 0 ? (String) str + " " + minutes + pMinute : (String) str + minutes + pMinute;
        }
        if (seconds > 0) {
            str = minutes > 0 ? (String) str + " " + seconds + pSecond : (String) str + seconds + pSecond;
        }

        return str;
    }

}