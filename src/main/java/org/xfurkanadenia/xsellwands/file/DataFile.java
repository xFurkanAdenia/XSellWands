package org.xfurkanadenia.xsellwands.file;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.xfurkanadenia.xsellwands.XSellWands;

import java.io.File;
import java.io.InputStream;

public class DataFile {


    private File path;
    private String fileName;

    private FileConfiguration config;

    public DataFile(String fileName) {
        this.fileName = fileName;
    }

    public void reloadConfig() {
        if(this.path == null)
            this.path = new File(XSellWands.getInstance().getDataFolder(), fileName);
        config = YamlConfiguration.loadConfiguration(path);
        InputStream inputStream = XSellWands.getInstance().getResource(fileName);
    }

    public FileConfiguration getConfig() {
        if(config == null) reloadConfig();
        return config;
    }

    public void saveConfig() {
        if(config == null || path == null) return;

        try {
            config.save(this.path);
        } catch (Exception err) {
            XSellWands.getInstance().getLogger().severe(String.format("Config saving failed (%s): ", path) + err);
        }
    }

    public void saveDefaultConfig() {
        if(path == null)
            this.path = new File(XSellWands.getInstance().getDataFolder(), fileName);
        if(!this.path.exists())
            XSellWands.getInstance().saveResource(fileName, false);
    }

}
