package bm.b0b0b0.SoulRNC.regionNoCollision.command;

import java.util.List;
import org.bukkit.command.CommandSender;

interface SubCommand {

    String name();

    String permission();

    void execute(CommandSender sender, String label, List<String> arguments);

    default List<String> complete(CommandSender sender, List<String> arguments) {
        return List.of();
    }
}
