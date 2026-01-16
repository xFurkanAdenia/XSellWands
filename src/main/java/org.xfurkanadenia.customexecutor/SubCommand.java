package org.xfurkanadenia.customexecutor;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public abstract class SubCommand {
    private final String name;
    private final String permission;
    private final String permissionMessage;
    public SubCommand(String name) {
        this(name, null, null);
    }
    public SubCommand(String name, String permission) {
        this(name, permission, null);
    }
    public SubCommand(String name, String permission, String permissionMessage) {
        this.name = name;
        this.permission = permission;
        this.permissionMessage = permissionMessage;
    }
    public String getName() {
        return name;
    }


    public abstract void execute(CommandSender sender, @NotNull Command command, @NotNull String label, String[] args);
    public List<String> tabComplete(CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        return List.of();
    }

    public String getPermission() {
        return permission;
    }

    public String getPermissionMessage() {
        return permissionMessage;
    }
}
