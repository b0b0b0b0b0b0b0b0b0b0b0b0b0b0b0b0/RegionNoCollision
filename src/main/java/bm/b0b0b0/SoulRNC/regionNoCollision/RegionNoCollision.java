package bm.b0b0b0.SoulRNC.regionNoCollision;

import bm.b0b0b0.SoulRNC.regionNoCollision.collision.CollisionController;
import bm.b0b0b0.SoulRNC.regionNoCollision.collision.CollisionService;
import bm.b0b0b0.SoulRNC.regionNoCollision.collision.scoreboard.ScoreboardCollisionController;
import bm.b0b0b0.SoulRNC.regionNoCollision.collision.tab.TabSupport;
import bm.b0b0b0.SoulRNC.regionNoCollision.listener.PlayerQuitListener;
import bm.b0b0b0.SoulRNC.regionNoCollision.worldguard.CollisionFlag;
import bm.b0b0b0.SoulRNC.regionNoCollision.worldguard.RegionTracker;
import com.sk89q.worldguard.WorldGuard;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.plugin.java.JavaPlugin;

public final class RegionNoCollision extends JavaPlugin {

    private static final long SYNC_INTERVAL_TICKS = 20L;

    private CollisionFlag collisionFlag;
    private CollisionService collisionService;
    private RegionTracker regionTracker;

    @Override
    public void onLoad() {
        collisionFlag = CollisionFlag.register(WorldGuard.getInstance().getFlagRegistry());
    }

    @Override
    public void onEnable() {
        if (collisionFlag == null) {
            getLogger().severe("Flag " + CollisionFlag.NAME + " is not registered, see the error above");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        collisionService = new CollisionService(getServer(), createControllers());
        regionTracker = new RegionTracker(
                WorldGuard.getInstance().getPlatform().getSessionManager(),
                collisionFlag,
                collisionService
        );
        regionTracker.start(getServer().getOnlinePlayers());
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(collisionService), this);
        getServer().getScheduler().runTaskTimer(
                this,
                collisionService::synchronize,
                SYNC_INTERVAL_TICKS,
                SYNC_INTERVAL_TICKS
        );
    }

    @Override
    public void onDisable() {
        if (regionTracker != null) {
            regionTracker.stop();
        }
        if (collisionService != null) {
            collisionService.close();
        }
    }

    private List<CollisionController> createControllers() {
        List<CollisionController> controllers = new ArrayList<>();
        controllers.add(new ScoreboardCollisionController(getServer()));
        TabSupport.create(getServer().getPluginManager()).ifPresent(controllers::add);
        return controllers;
    }
}
