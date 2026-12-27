package bm.b0b0b0.SoulRNC.regionNoCollision.command;

import bm.b0b0b0.SoulRNC.regionNoCollision.PluginPermissions;
import bm.b0b0b0.SoulRNC.regionNoCollision.message.MessageService;
import java.util.List;
import java.util.function.BooleanSupplier;
import org.bukkit.command.CommandSender;

public final class ReloadCommand implements SubCommand {

    private final BooleanSupplier reloadAction;
    private final MessageService messages;

    public ReloadCommand(BooleanSupplier reloadAction, MessageService messages) {
        this.reloadAction = reloadAction;
        this.messages = messages;
    }

    @Override
    public String name() {
        return "reload";
    }

    @Override
    public String permission() {
        return PluginPermissions.RELOAD;
    }

    @Override
    public void execute(CommandSender sender, String label, List<String> arguments) {
        if (reloadAction.getAsBoolean()) {
            messages.send(sender, lang -> lang.command.reloadSuccess);
        } else {
            messages.send(sender, lang -> lang.command.reloadFailed);
        }
    }
}
