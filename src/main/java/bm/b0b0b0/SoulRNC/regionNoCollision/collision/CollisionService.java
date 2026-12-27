package bm.b0b0b0.SoulRNC.regionNoCollision.collision;

import bm.b0b0b0.SoulRNC.regionNoCollision.PluginPermissions;
import bm.b0b0b0.SoulRNC.regionNoCollision.message.CollisionNotifier;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Server;
import org.bukkit.entity.Player;

public final class CollisionService {

    private final Server server;
    private final CollisionNotifier notifier;
    private final List<CollisionController> controllers;
    private final Set<UUID> protectedPlayers = new HashSet<>();
    private boolean bypassEnabled;
    private boolean closed;

    public CollisionService(
            Server server,
            CollisionNotifier notifier,
            List<CollisionController> controllers,
            boolean bypassEnabled
    ) {
        this.server = server;
        this.notifier = notifier;
        this.controllers = List.copyOf(controllers);
        this.bypassEnabled = bypassEnabled;
    }

    public void configure(boolean bypassEnabled) {
        this.bypassEnabled = bypassEnabled;
    }

    public void update(Player player, boolean deniedByRegion) {
        if (closed) {
            return;
        }
        boolean shouldProtect = deniedByRegion && !hasBypass(player);
        if (shouldProtect == isProtected(player)) {
            return;
        }
        if (shouldProtect) {
            protectedPlayers.add(player.getUniqueId());
            controllers.forEach(controller -> controller.disableCollision(player));
            notifier.collisionDisabled(player);
        } else {
            protectedPlayers.remove(player.getUniqueId());
            controllers.forEach(controller -> controller.restoreCollision(player));
            notifier.collisionEnabled(player);
        }
    }

    public void synchronize() {
        for (Player player : server.getOnlinePlayers()) {
            for (CollisionController controller : controllers) {
                if (isProtected(player)) {
                    controller.disableCollision(player);
                } else {
                    controller.restoreCollision(player);
                }
            }
        }
        controllers.forEach(CollisionController::refresh);
    }

    public void forget(Player player) {
        protectedPlayers.remove(player.getUniqueId());
        controllers.forEach(controller -> controller.restoreCollision(player));
    }

    public boolean isProtected(Player player) {
        return protectedPlayers.contains(player.getUniqueId());
    }

    public boolean hasBypass(Player player) {
        return bypassEnabled && player.hasPermission(PluginPermissions.BYPASS);
    }

    public void close() {
        closed = true;
        protectedPlayers.clear();
        controllers.forEach(CollisionController::close);
    }
}
