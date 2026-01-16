package org.xfurkanadenia.xsellwands;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;

public class Logger {
    public static void info(String message) {
        Bukkit.getConsoleSender().sendMessage(ChatColor.translateAlternateColorCodes('&', message));
    }
    public static void fine(String message) {
        Bukkit.getConsoleSender().sendMessage(ChatColor.GREEN + message);
    }
    public static void warn(String message) {
        Bukkit.getConsoleSender().sendMessage(ChatColor.YELLOW + message);
    }
    public static void Error(String message) {
        Bukkit.getConsoleSender().sendMessage(ChatColor.RED + message);
    }
}
