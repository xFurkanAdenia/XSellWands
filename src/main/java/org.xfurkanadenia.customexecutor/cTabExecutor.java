package org.xfurkanadenia.customexecutor;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class cTabExecutor implements TabExecutor {
    public Map<String, SubCommand> subCommands = new HashMap<>();
    public void register(SubCommand cmd) {
        subCommands.put(cmd.getName().toLowerCase(), cmd);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length != 0) {
            if(subCommands.containsKey(args[0])) {
                SubCommand cmd = subCommands.get(args[0]);
                if (
                        cmd.getPermission() == null
                                || sender.hasPermission(cmd.getPermission())
                )
                    cmd.execute(sender, command, label, Arrays.copyOfRange(args, 1, args.length));
                else if (cmd.getPermissionMessage() != null) sender.sendMessage(cmd.getPermissionMessage());
            }
        } else {
            return execute(sender, command, label, args);
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(args.length == 1) return tabComplete(sender, command, label, args);
        else if(
                subCommands.containsKey(args[0]) && (subCommands.get(args[0]).getPermission() == null
                || sender.hasPermission(subCommands.get(args[0]).getPermission()))
        ) {
            String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
            return subCommands.get(args[0]).tabComplete(sender, command, label, subArgs);
        }
        return List.of();
    }

    public abstract boolean execute(CommandSender sender, @NotNull Command command, @NotNull String label, String[] args);
    public abstract List<String> tabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args);
}
