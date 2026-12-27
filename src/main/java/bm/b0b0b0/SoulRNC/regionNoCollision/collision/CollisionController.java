package bm.b0b0b0.SoulRNC.regionNoCollision.collision;

import org.bukkit.entity.Player;

public interface CollisionController {

    void disableCollision(Player player);

    void restoreCollision(Player player);

    default void refresh() {
    }

    void close();
}
