package bm.b0b0b0.SoulRNC.regionNoCollision.collision.tab;

import bm.b0b0b0.SoulRNC.regionNoCollision.collision.CollisionController;
import java.util.Optional;
import org.bukkit.plugin.PluginManager;

public final class TabSupport {

    private static final String API_CLASS = "me.neznamy.tab.api.nametag.NameTagManager";

    private TabSupport() {
    }

    public static Optional<CollisionController> create(PluginManager plugins) {
        if (!plugins.isPluginEnabled("TAB") || !isApiAvailable()) {
            return Optional.empty();
        }
        return Optional.of(new TabCollisionController());
    }

    private static boolean isApiAvailable() {
        try {
            Class.forName(API_CLASS);
            return true;
        } catch (ClassNotFoundException exception) {
            return false;
        }
    }
}
