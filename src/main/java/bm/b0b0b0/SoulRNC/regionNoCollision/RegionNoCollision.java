package bm.b0b0b0.SoulRNC.regionNoCollision;

import bm.b0b0b0.SoulRNC.regionNoCollision.bootstrap.StartupLog;
import bm.b0b0b0.SoulRNC.regionNoCollision.collision.CollisionController;
import bm.b0b0b0.SoulRNC.regionNoCollision.collision.CollisionService;
import bm.b0b0b0.SoulRNC.regionNoCollision.collision.scoreboard.ScoreboardCollisionController;
import bm.b0b0b0.SoulRNC.regionNoCollision.collision.tab.TabSupport;
import bm.b0b0b0.SoulRNC.regionNoCollision.command.RegionNoCollisionCommand;
import bm.b0b0b0.SoulRNC.regionNoCollision.command.ReloadCommand;
import bm.b0b0b0.SoulRNC.regionNoCollision.command.StatusCommand;
import bm.b0b0b0.SoulRNC.regionNoCollision.config.ConfigurationLoader;
import bm.b0b0b0.SoulRNC.regionNoCollision.config.LoadedConfiguration;
import bm.b0b0b0.SoulRNC.regionNoCollision.listener.PlayerQuitListener;
import bm.b0b0b0.SoulRNC.regionNoCollision.message.CollisionNotifier;
import bm.b0b0b0.SoulRNC.regionNoCollision.message.MessageService;
import bm.b0b0b0.SoulRNC.regionNoCollision.worldguard.CollisionFlag;
import bm.b0b0b0.SoulRNC.regionNoCollision.worldguard.RegionTracker;
import com.sk89q.worldguard.WorldGuard;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class RegionNoCollision extends JavaPlugin {

    private CollisionFlag collisionFlag;
    private ConfigurationLoader configurationLoader;
    private MessageService messages;
    private CollisionNotifier notifier;
    private CollisionService collisionService;
    private RegionTracker regionTracker;
    private BukkitTask syncTask;

    @Override
    public void onLoad() {
        collisionFlag = CollisionFlag.register(WorldGuard.getInstance().getFlagRegistry());
    }

    @Override
    public void onEnable() {
        StartupLog log = new StartupLog(getServer().getConsoleSender());
        log.bannerStart(getDescription().getVersion());
        if (collisionFlag == null) {
            log.bannerFailure("Flag " + CollisionFlag.NAME + " is not registered, see the error above");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        configurationLoader = new ConfigurationLoader(getDataFolder().toPath());
        LoadedConfiguration configuration;
        try {
            configuration = configurationLoader.load();
        } catch (IOException exception) {
            getLogger().log(Level.SEVERE, "Configuration error", exception);
            log.bannerFailure(exception.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        log.stepOk("Languages: " + String.join(", ", configuration.languages().keySet()));

        messages = new MessageService(configuration);
        notifier = new CollisionNotifier(messages, configuration.settings().notifications);
        collisionService = new CollisionService(
                getServer(),
                notifier,
                createControllers(log),
                configuration.settings().bypassEnabled
        );
        regionTracker = new RegionTracker(
                WorldGuard.getInstance().getPlatform().getSessionManager(),
                collisionFlag,
                collisionService
        );
        regionTracker.start(getServer().getOnlinePlayers());
        log.stepOk("WorldGuard flag: " + CollisionFlag.NAME);

        getServer().getPluginManager().registerEvents(new PlayerQuitListener(collisionService), this);
        registerCommand();
        startSynchronization(configuration.settings().syncIntervalTicks);
        log.bannerSuccess();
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

    private List<CollisionController> createControllers(StartupLog log) {
        List<CollisionController> controllers = new ArrayList<>();
        controllers.add(new ScoreboardCollisionController(getServer()));
        Optional<CollisionController> tab = TabSupport.create(getServer().getPluginManager());
        if (tab.isPresent()) {
            controllers.add(tab.get());
            log.stepOk("TAB support");
        } else {
            log.stepSkipped("TAB support: not needed or TAB is too old");
        }
        return controllers;
    }

    private void registerCommand() {
        PluginCommand command = Objects.requireNonNull(getCommand("regionnocollision"));
        RegionNoCollisionCommand executor = new RegionNoCollisionCommand(
                messages,
                new ReloadCommand(this::reloadConfiguration, messages),
                new StatusCommand(getServer(), collisionService, messages)
        );
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }

    private boolean reloadConfiguration() {
        LoadedConfiguration configuration;
        try {
            configuration = configurationLoader.load();
        } catch (IOException exception) {
            getLogger().log(Level.SEVERE, "Configuration error", exception);
            return false;
        }
        messages.configure(configuration);
        notifier.configure(configuration.settings().notifications);
        collisionService.configure(configuration.settings().bypassEnabled);
        startSynchronization(configuration.settings().syncIntervalTicks);
        return true;
    }

    private void startSynchronization(int intervalTicks) {
        if (syncTask != null) {
            syncTask.cancel();
        }
        long period = Math.max(1L, intervalTicks);
        syncTask = getServer().getScheduler().runTaskTimer(this, collisionService::synchronize, period, period);
    }
}
