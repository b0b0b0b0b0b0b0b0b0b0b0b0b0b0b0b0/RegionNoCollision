package bm.b0b0b0.SoulRNC.regionNoCollision.config.settings;

import java.util.List;
import net.elytrium.serializer.annotations.Comment;
import net.elytrium.serializer.annotations.CommentValue;
import net.elytrium.serializer.annotations.NewLine;
import net.elytrium.serializer.language.object.YamlSerializable;

public final class LangSettings extends YamlSerializable {

    @Comment(@CommentValue("Colors: &a, &l and hex &#D8B4FE"))
    public String prefix = "&#D8B4FE» ";

    @NewLine
    public CommandMessages command = new CommandMessages();

    @NewLine
    public StatusMessages status = new StatusMessages();

    @NewLine
    public NotificationMessages notification = new NotificationMessages();

    public LangSettings() {
        super(PluginSerializerConfig.INSTANCE);
    }

    public static LangSettings russian() {
        LangSettings lang = new LangSettings();
        lang.command.noPermission = "&#FF5555Недостаточно прав.";
        lang.command.unknown = "&#FF5555Неизвестная команда. &#9CA3AFСписок: &#E9D5FF/{label} help";
        lang.command.playerRequired = "&#FF5555Укажите игрока: &#E9D5FF/{label} status <игрок>";
        lang.command.playerNotFound = "&#FF5555Игрок &#E9D5FF{player} &#FF5555не в сети.";
        lang.command.reloadSuccess = "&#86EFACНастройки и языки перезагружены.";
        lang.command.reloadFailed = "&#FF5555Не удалось перезагрузить, работают прежние настройки. Подробности в консоли.";
        lang.command.help = List.of(
                "&#D8B4FERegionNoCollision",
                "&#E9D5FF/{label} status [игрок] &#9CA3AF- включено ли отталкивание у игрока",
                "&#E9D5FF/{label} reload &#9CA3AF- перезагрузить настройки и языки",
                "&#E9D5FF/rg flag <регион> player-collision deny &#9CA3AF- отключить отталкивание в регионе"
        );
        lang.status.collisionOff = "&#E9D5FF{player}&#9CA3AF: отталкивание &#86EFACотключено &#9CA3AFрегионом.";
        lang.status.collisionOn = "&#E9D5FF{player}&#9CA3AF: отталкивание &#FCD34Dобычное&#9CA3AF.";
        lang.status.bypassed = "&#E9D5FF{player}&#9CA3AF: отталкивание &#FCD34Dобычное&#9CA3AF, у игрока право обхода.";
        lang.notification.collisionOff = "&#86EFACЗдесь вас никто не толкнёт.";
        lang.notification.collisionOn = "&#FCD34DОтталкивание снова работает.";
        return lang;
    }

    public static final class CommandMessages {
        public String noPermission = "&#FF5555You do not have permission.";
        public String unknown = "&#FF5555Unknown command. &#9CA3AFSee &#E9D5FF/{label} help";
        public String playerRequired = "&#FF5555Specify a player: &#E9D5FF/{label} status <player>";
        public String playerNotFound = "&#FF5555Player &#E9D5FF{player} &#FF5555is not online.";
        public String reloadSuccess = "&#86EFACSettings and languages reloaded.";
        public String reloadFailed = "&#FF5555Reload failed, previous settings are still active. See the console.";
        public List<String> help = List.of(
                "&#D8B4FERegionNoCollision",
                "&#E9D5FF/{label} status [player] &#9CA3AF- check whether a player can be pushed",
                "&#E9D5FF/{label} reload &#9CA3AF- reload settings and languages",
                "&#E9D5FF/rg flag <region> player-collision deny &#9CA3AF- disable pushing in a region"
        );
    }

    public static final class StatusMessages {
        public String collisionOff = "&#E9D5FF{player}&#9CA3AF: pushing is &#86EFACdisabled &#9CA3AFby a region.";
        public String collisionOn = "&#E9D5FF{player}&#9CA3AF: pushing is &#FCD34Dvanilla&#9CA3AF.";
        public String bypassed = "&#E9D5FF{player}&#9CA3AF: pushing is &#FCD34Dvanilla&#9CA3AF, the player has the bypass permission.";
    }

    public static final class NotificationMessages {
        public String collisionOff = "&#86EFACNobody can push you here.";
        public String collisionOn = "&#FCD34DPushing is enabled again.";
    }
}
