package org.xfurkanadenia.xsellwands.file;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.xfurkanadenia.xsellwands.utils.Utils;

import java.io.File;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Translation <T extends JavaPlugin> {
    private final List<String> Locales = List.of("tr_TR", "en_US");
    private Map<String, Object> messages;

    private final T plugin;
    private final Gson gson = new Gson();

    public Translation(T plugin) {
        this.plugin = plugin;
    }

    public void loadTranslation(String translation) {
        if (!Locales.contains(translation)) translation = "en_US";
        String dir = "translations/";
        try {
            if (plugin.getResource(dir + translation + ".json") != null) {
                File file = new File(plugin.getDataFolder(), dir + translation + ".json");
                if (!file.exists()) plugin.saveResource(dir + translation + ".json", false);

                // Dosyayı oku
                Type type = new TypeToken<Map<String, Object>>() {}.getType();
                messages = gson.fromJson(new FileReader(file), type);

                // Varsayılanları da yükle (resource üzerinden)
                Map<String, Object> defaults = gson.fromJson(
                        new InputStreamReader(Objects.requireNonNull(plugin.getResource(dir + translation + ".json"))),
                        type
                );
                // Eksik keyleri defaults ile tamamla
                defaults.forEach(messages::putIfAbsent);
            } else {
                plugin.getLogger().severe("Error while trying to load the " + translation + " translation! File not found in resources.");
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to load translation: " + e.getMessage());
        }
    }

    public Map<String, Object> getTranslation() {
        return messages;
    }

    public String getMessage(String key) {
        if (messages != null && messages.containsKey(key)) {
            Object value = messages.get(key);
            if (value instanceof String s) return s;
        }
        plugin.getLogger().warning("Message key not found: " + key);
        return "§cMessage not found: " + key;
    }

    public void sendMessage(CommandSender sender, String key) {
        sendMessage(sender, key, Map.of());
    }

    @SuppressWarnings("unchecked")
    public void sendMessage(CommandSender sender, String key, Map<String, String> vars) {
        Object message = messages.get(key);
        if (message instanceof List) {
            for (String line : (List<String>) message) {
                sender.sendMessage(Utils.getFormatted(line, sender, vars));
            }
        } else if (message instanceof String s) {
            sender.sendMessage(Utils.getFormatted(s, sender, vars));
        }
    }
}
