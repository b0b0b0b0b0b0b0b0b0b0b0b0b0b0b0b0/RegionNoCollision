package bm.b0b0b0.SoulRNC.regionNoCollision.collision.tab;

import bm.b0b0b0.SoulRNC.regionNoCollision.collision.CollisionController;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import me.neznamy.tab.api.TabAPI;
import me.neznamy.tab.api.TabPlayer;
import me.neznamy.tab.api.nametag.NameTagManager;
import org.bukkit.entity.Player;

public final class TabCollisionController implements CollisionController {

    private final Set<UUID> overriddenPlayers = new HashSet<>();

    @Override
    public void disableCollision(Player player) {
        if (applyRule(player.getUniqueId(), Boolean.FALSE)) {
            overriddenPlayers.add(player.getUniqueId());
        }
    }

    @Override
    public void restoreCollision(Player player) {
        if (overriddenPlayers.remove(player.getUniqueId())) {
            applyRule(player.getUniqueId(), null);
        }
    }

    @Override
    public void close() {
        overriddenPlayers.forEach(playerId -> applyRule(playerId, null));
        overriddenPlayers.clear();
    }

    private static boolean applyRule(UUID playerId, Boolean rule) {
        NameTagManager nameTags = TabAPI.getInstance().getNameTagManager();
        TabPlayer tabPlayer = TabAPI.getInstance().getPlayer(playerId);
        if (nameTags == null || tabPlayer == null || !tabPlayer.isLoaded()) {
            return false;
        }
        if (rule == null || !rule.equals(nameTags.getCollisionRule(tabPlayer))) {
            nameTags.setCollisionRule(tabPlayer, rule);
        }
        return true;
    }
}
