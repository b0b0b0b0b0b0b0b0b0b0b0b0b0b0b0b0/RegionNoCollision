package bm.b0b0b0.SoulRNC.regionNoCollision.worldguard;

import bm.b0b0b0.SoulRNC.regionNoCollision.collision.CollisionService;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.session.Session;
import com.sk89q.worldguard.session.SessionManager;
import java.util.Collection;
import org.bukkit.entity.Player;

public final class RegionTracker {

    private final SessionManager sessions;
    private final CollisionFlagHandler.Factory handlerFactory;

    public RegionTracker(SessionManager sessions, CollisionFlag flag, CollisionService collisionService) {
        this.sessions = sessions;
        this.handlerFactory = new CollisionFlagHandler.Factory(flag, collisionService);
    }

    public void start(Collection<? extends Player> onlinePlayers) {
        sessions.registerHandler(handlerFactory, null);
        for (Player player : onlinePlayers) {
            attachToExistingSession(WorldGuardPlugin.inst().wrapPlayer(player));
        }
    }

    public void stop() {
        sessions.unregisterHandler(handlerFactory);
    }

    private void attachToExistingSession(LocalPlayer player) {
        Session session = sessions.getIfPresent(player);
        if (session != null) {
            session.register(handlerFactory.create(session));
        }
    }
}
