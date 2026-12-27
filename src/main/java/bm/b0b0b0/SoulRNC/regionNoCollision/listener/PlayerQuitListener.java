package bm.b0b0b0.SoulRNC.regionNoCollision.listener;

import bm.b0b0b0.SoulRNC.regionNoCollision.collision.CollisionService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerQuitListener implements Listener {

    private final CollisionService collisionService;

    public PlayerQuitListener(CollisionService collisionService) {
        this.collisionService = collisionService;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        collisionService.forget(event.getPlayer());
    }
}
