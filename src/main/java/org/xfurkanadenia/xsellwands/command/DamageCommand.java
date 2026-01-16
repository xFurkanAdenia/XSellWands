package org.xfurkanadenia.xsellwands.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.xfurkanadenia.customexecutor.SubCommand;
import org.xfurkanadenia.xsellwands.api.model.SellWand;

public class DamageCommand extends SubCommand {
    public DamageCommand() {
        super("damage");
    }

    @Override
    public void execute(CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        new SellWand(((Player) sender).getInventory().getItemInMainHand()).damage(Integer.parseInt(args[0]));
    }
}
