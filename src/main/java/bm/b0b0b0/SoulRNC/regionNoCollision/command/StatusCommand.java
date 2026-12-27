package bm.b0b0b0.SoulRNC.regionNoCollision.command;

import bm.b0b0b0.SoulRNC.regionNoCollision.PluginPermissions;
import bm.b0b0b0.SoulRNC.regionNoCollision.collision.CollisionService;
import bm.b0b0b0.SoulRNC.regionNoCollision.message.MessageService;
import bm.b0b0b0.SoulRNC.regionNoCollision.message.Placeholder;
import java.util.List;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class StatusCommand implements SubCommand {

    private final Server server;
    private final CollisionService collisionService;
    private final MessageService messages;

    public StatusCommand(Server server, CollisionService collisionService, MessageService messages) {
        this.server = server;
        this.collisionService = collisionService;
        this.messages = messages;
    }

    @Override
    public String name() {
        return "status";
    }

    @Override
    public String permission() {
        return PluginPermissions.STATUS;
    }

    @Override
    public void execute(CommandSender sender, String label, List<String> arguments) {
        if (!arguments.isEmpty()) {
            Player target = server.getPlayerExact(arguments.get(0));
            if (target == null) {
                messages.send(sender, lang -> lang.command.playerNotFound, Placeholder.player(arguments.get(0)));
                return;
            }
            report(sender, target);
        } else if (sender instanceof Player player) {
            report(sender, player);
        } else {
            messages.send(sender, lang -> lang.command.playerRequired, Placeholder.label(label));
        }
    }

    @Override
    public List<String> complete(CommandSender sender, List<String> arguments) {
        if (arguments.size() != 1) {
            return List.of();
        }
        return server.getOnlinePlayers().stream()
                .filter(player -> !(sender instanceof Player viewer) || viewer.canSee(player))
                .map(Player::getName)
                .toList();
    }

    private void report(CommandSender sender, Player target) {
        Placeholder name = Placeholder.player(target.getName());
        if (collisionService.isProtected(target)) {
            messages.send(sender, lang -> lang.status.collisionOff, name);
        } else if (collisionService.hasBypass(target)) {
            messages.send(sender, lang -> lang.status.bypassed, name);
        } else {
            messages.send(sender, lang -> lang.status.collisionOn, name);
        }
    }
}
