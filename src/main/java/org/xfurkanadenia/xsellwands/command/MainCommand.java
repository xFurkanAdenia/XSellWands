package org.xfurkanadenia.xsellwands.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.xfurkanadenia.customexecutor.cTabExecutor;

import java.util.List;

public class MainCommand extends cTabExecutor {
    public MainCommand() {
        register(new ReloadCommand());
        register(new GiveCommand());
        register(new DamageCommand());
    }

    @Override
    public boolean execute(CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        return false;
    }

    @Override
    public List<String> tabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        return List.of();
    }
}
