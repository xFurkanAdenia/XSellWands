package org.xfurkanadenia.customexecutor;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class cCommandExecutor implements CommandExecutor {
    public Map<String, SubCommand> subCommands = new HashMap<>();
    public void register(SubCommand cmd) {
        subCommands.put(cmd.getName().toLowerCase(), cmd);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if(args.length == 0) return execute(sender, command, label, args);
        else if(subCommands.containsKey(args[0])) {
            SubCommand cmd = subCommands.get(args[0]);
            if (
                    cmd.getPermission() == null
                            || sender.hasPermission(cmd.getPermission())
            )
                cmd.execute(sender, command, label, Arrays.copyOfRange(args, 1, args.length));
            else if (cmd.getPermissionMessage() != null) sender.sendMessage(cmd.getPermissionMessage());
        }
        return false;
    }

    public abstract boolean execute(CommandSender sender, @NotNull Command command, @NotNull String label, String[] args);
}
