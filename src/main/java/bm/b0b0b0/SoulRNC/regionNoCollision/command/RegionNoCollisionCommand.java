package bm.b0b0b0.SoulRNC.regionNoCollision.command;

import bm.b0b0b0.SoulRNC.regionNoCollision.message.MessageService;
import bm.b0b0b0.SoulRNC.regionNoCollision.message.Placeholder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.util.StringUtil;

public final class RegionNoCollisionCommand implements TabExecutor {

    private static final String HELP = "help";

    private final MessageService messages;
    private final List<SubCommand> subCommands;

    public RegionNoCollisionCommand(MessageService messages, ReloadCommand reload, StatusCommand status) {
        this.messages = messages;
        this.subCommands = List.of(status, reload);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] arguments) {
        if (subCommands.stream().noneMatch(subCommand -> sender.hasPermission(subCommand.permission()))) {
            messages.send(sender, lang -> lang.command.noPermission);
            return true;
        }
        if (arguments.length == 0 || arguments[0].equalsIgnoreCase(HELP)) {
            messages.sendLines(sender, lang -> lang.command.help, Placeholder.label(label));
            return true;
        }
        Optional<SubCommand> subCommand = find(arguments[0]);
        if (subCommand.isEmpty()) {
            messages.send(sender, lang -> lang.command.unknown, Placeholder.label(label));
        } else if (!sender.hasPermission(subCommand.get().permission())) {
            messages.send(sender, lang -> lang.command.noPermission);
        } else {
            subCommand.get().execute(sender, label, tail(arguments));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] arguments) {
        List<SubCommand> available = subCommands.stream()
                .filter(subCommand -> sender.hasPermission(subCommand.permission()))
                .toList();
        if (available.isEmpty()) {
            return List.of();
        }
        List<String> options = new ArrayList<>();
        if (arguments.length == 1) {
            options.add(HELP);
            available.forEach(subCommand -> options.add(subCommand.name()));
        } else {
            find(arguments[0])
                    .filter(available::contains)
                    .ifPresent(subCommand -> options.addAll(subCommand.complete(sender, tail(arguments))));
        }
        return StringUtil.copyPartialMatches(arguments[arguments.length - 1], options, new ArrayList<>());
    }

    private Optional<SubCommand> find(String name) {
        return subCommands.stream().filter(subCommand -> subCommand.name().equalsIgnoreCase(name)).findFirst();
    }

    private static List<String> tail(String[] arguments) {
        return Arrays.asList(arguments).subList(1, arguments.length);
    }
}
