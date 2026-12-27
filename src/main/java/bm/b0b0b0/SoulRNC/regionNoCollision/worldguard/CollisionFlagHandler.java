package bm.b0b0b0.SoulRNC.regionNoCollision.worldguard;

import bm.b0b0b0.SoulRNC.regionNoCollision.collision.CollisionService;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.util.Location;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.session.MoveType;
import com.sk89q.worldguard.session.Session;
import com.sk89q.worldguard.session.handler.Handler;
import java.util.Set;
import org.bukkit.entity.Player;

public final class CollisionFlagHandler extends Handler {

    private final CollisionFlag flag;
    private final CollisionService collisionService;

    private CollisionFlagHandler(Session session, CollisionFlag flag, CollisionService collisionService) {
        super(session);
        this.flag = flag;
        this.collisionService = collisionService;
    }

    @Override
    public void initialize(LocalPlayer player, Location current, ApplicableRegionSet regions) {
        update(player, regions);
    }

    @Override
    public boolean onCrossBoundary(
            LocalPlayer player,
            Location from,
            Location to,
            ApplicableRegionSet regions,
            Set<ProtectedRegion> entered,
            Set<ProtectedRegion> exited,
            MoveType moveType
    ) {
        update(player, regions);
        return true;
    }

    @Override
    public void tick(LocalPlayer player, ApplicableRegionSet regions) {
        update(player, regions);
    }

    private void update(LocalPlayer localPlayer, ApplicableRegionSet regions) {
        Player player = BukkitAdapter.adapt(localPlayer);
        if (player != null) {
            collisionService.update(player, flag.isDenied(localPlayer, regions));
        }
    }

    public static final class Factory extends Handler.Factory<CollisionFlagHandler> {

        private final CollisionFlag flag;
        private final CollisionService collisionService;

        public Factory(CollisionFlag flag, CollisionService collisionService) {
            this.flag = flag;
            this.collisionService = collisionService;
        }

        @Override
        public CollisionFlagHandler create(Session session) {
            return new CollisionFlagHandler(session, flag, collisionService);
        }
    }
}
