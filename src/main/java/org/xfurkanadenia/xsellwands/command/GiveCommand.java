package org.xfurkanadenia.xsellwands.command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.xfurkanadenia.customexecutor.SubCommand;
import org.xfurkanadenia.xsellwands.XSellWands;
import org.xfurkanadenia.xsellwands.file.Locale;
import org.xfurkanadenia.xsellwands.api.model.SellWand;
import org.xfurkanadenia.xsellwands.utils.Utils;

import java.util.List;
import java.util.stream.Collectors;

public class GiveCommand extends SubCommand {
    public GiveCommand() {
        super("give");
    }

    @Override
    public void execute(CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        XSellWands plugin = XSellWands.getInstance();
        Locale locale = plugin.getLocale();
        int amount = 1;
        if(args.length < 2) {
            locale.sendMessage(sender, "usages.give");
            return;
        } else {
            if (args.length >= 3) {
                Utils.ValidateInteger(sender, args[2]);
            }
        }
        SellWand sellWand = new SellWand(args[0]);

        if(sellWand == null) return;
        sellWand.give((Player) sender, 1);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if(args.length == 1) return XSellWands.getInstance().getSellwandManager().getSellWands().keySet().stream().toList();
        if (args.length == 2) return Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
        if (args.length == 3) return List.of("1", "2", "3", "32", "64");
        return List.of();
    }
}
