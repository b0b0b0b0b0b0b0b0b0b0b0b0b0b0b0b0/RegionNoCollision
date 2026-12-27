package bm.b0b0b0.SoulRNC.regionNoCollision.collision;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Server;
import org.bukkit.entity.Player;

public final class CollisionService {

    private final Server server;
    private final List<CollisionController> controllers;
    private final Set<UUID> protectedPlayers = new HashSet<>();
    private boolean closed;

    public CollisionService(Server server, List<CollisionController> controllers) {
        this.server = server;
        this.controllers = List.copyOf(controllers);
    }

    public void update(Player player, boolean deniedByRegion) {
        if (closed) {
            return;
        }
        boolean changed = deniedByRegion
                ? protectedPlayers.add(player.getUniqueId())
                : protectedPlayers.remove(player.getUniqueId());
        if (changed) {
            apply(player);
        }
    }

    public void synchronize() {
        server.getOnlinePlayers().forEach(this::apply);
        controllers.forEach(CollisionController::refresh);
    }

    public void forget(Player player) {
        protectedPlayers.remove(player.getUniqueId());
        apply(player);
    }

    public void close() {
        closed = true;
        protectedPlayers.clear();
        controllers.forEach(CollisionController::close);
    }

    private void apply(Player player) {
        boolean isProtected = protectedPlayers.contains(player.getUniqueId());
        for (CollisionController controller : controllers) {
            if (isProtected) {
                controller.disableCollision(player);
            } else {
                controller.restoreCollision(player);
            }
        }
    }
}
