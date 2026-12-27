package bm.b0b0b0.SoulRNC.regionNoCollision.message;

import bm.b0b0b0.SoulRNC.regionNoCollision.config.settings.LangSettings;
import bm.b0b0b0.SoulRNC.regionNoCollision.config.settings.NotificationMode;
import java.util.function.Function;
import org.bukkit.entity.Player;

public final class CollisionNotifier {

    private final MessageService messages;
    private NotificationMode mode;

    public CollisionNotifier(MessageService messages, NotificationMode mode) {
        this.messages = messages;
        this.mode = mode;
    }

    public void configure(NotificationMode mode) {
        this.mode = mode;
    }

    public void collisionDisabled(Player player) {
        notify(player, lang -> lang.notification.collisionOff);
    }

    public void collisionEnabled(Player player) {
        notify(player, lang -> lang.notification.collisionOn);
    }

    private void notify(Player player, Function<LangSettings, String> message) {
        switch (mode) {
            case CHAT -> messages.send(player, message);
            case ACTION_BAR -> messages.sendActionBar(player, message);
            case NONE -> {
            }
        }
    }
}
