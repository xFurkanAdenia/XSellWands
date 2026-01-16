package org.xfurkanadenia.xsellwands.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.xfurkanadenia.customexecutor.SubCommand;
import org.xfurkanadenia.xsellwands.XSellWands;
import org.xfurkanadenia.xsellwands.file.Locale;

public class ReloadCommand extends SubCommand {
    public ReloadCommand() {
        super("reload");
    }

    @Override
    public void execute(CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        XSellWands plugin = XSellWands.getInstance();
        Locale locale = plugin.getLocale();
        if(!sender.hasPermission("xsellwands.reload")) {
            locale.sendMessage(sender, "no-permission");
        }
        locale.sendMessage(sender, "reloaded");
        plugin.reloadPlugin();
    }
}
