package dk.martinersej.salib.command;

import dk.martinersej.salib.SALib;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class SALibCommand implements CommandExecutor {

    private final SALib plugin;

    public SALibCommand(SALib plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§aSALib §7v" + plugin.getDescription().getVersion());
            sender.sendMessage("§7Usage: /salib reload");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("salib.reload")) {
                sender.sendMessage("§cYou don't have permission to do that.");
                return true;
            }
            plugin.reload();
            sender.sendMessage("§aSALib config reloaded.");
            return true;
        }

        sender.sendMessage("§cUnknown subcommand. Usage: /salib reload");
        return true;
    }
}
