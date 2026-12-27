package bm.b0b0b0.SoulRNC.regionNoCollision.collision.scoreboard;

import bm.b0b0b0.SoulRNC.regionNoCollision.collision.CollisionController;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;

public final class ScoreboardCollisionController implements CollisionController {

    private final Server server;
    private int refreshCursor;

    public ScoreboardCollisionController(Server server) {
        this.server = server;
        new MirrorTeams(mainScoreboard()).clear();
    }

    @Override
    public void disableCollision(Player player) {
        for (Scoreboard scoreboard : visibleScoreboards()) {
            new MirrorTeams(scoreboard).capture(player.getName());
        }
    }

    @Override
    public void restoreCollision(Player player) {
        for (Scoreboard scoreboard : visibleScoreboards()) {
            new MirrorTeams(scoreboard).release(player.getName());
        }
    }

    @Override
    public void refresh() {
        List<Scoreboard> scoreboards = List.copyOf(visibleScoreboards());
        refreshCursor = (refreshCursor + 1) % scoreboards.size();
        new MirrorTeams(scoreboards.get(refreshCursor)).refresh();
    }

    @Override
    public void close() {
        for (Scoreboard scoreboard : visibleScoreboards()) {
            new MirrorTeams(scoreboard).clear();
        }
    }

    private Set<Scoreboard> visibleScoreboards() {
        Set<Scoreboard> scoreboards = new LinkedHashSet<>();
        scoreboards.add(mainScoreboard());
        for (Player viewer : server.getOnlinePlayers()) {
            scoreboards.add(viewer.getScoreboard());
        }
        return scoreboards;
    }

    private Scoreboard mainScoreboard() {
        return server.getScoreboardManager().getMainScoreboard();
    }
}
