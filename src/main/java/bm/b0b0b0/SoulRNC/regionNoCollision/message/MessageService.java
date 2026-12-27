package bm.b0b0b0.SoulRNC.regionNoCollision.message;

import bm.b0b0b0.SoulRNC.regionNoCollision.config.LoadedConfiguration;
import bm.b0b0b0.SoulRNC.regionNoCollision.config.settings.LangSettings;
import bm.b0b0b0.SoulRNC.regionNoCollision.config.settings.LocaleMode;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class MessageService {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .build();

    private LoadedConfiguration configuration;

    public MessageService(LoadedConfiguration configuration) {
        this.configuration = configuration;
    }

    public void configure(LoadedConfiguration configuration) {
        this.configuration = configuration;
    }

    public void send(CommandSender receiver, Function<LangSettings, String> message, Placeholder... placeholders) {
        LangSettings language = language(receiver);
        receiver.sendMessage(render(language.prefix + message.apply(language), placeholders));
    }

    public void sendLines(
            CommandSender receiver,
            Function<LangSettings, List<String>> lines,
            Placeholder... placeholders
    ) {
        for (String line : lines.apply(language(receiver))) {
            receiver.sendMessage(render(line, placeholders));
        }
    }

    public void sendActionBar(Player receiver, Function<LangSettings, String> message) {
        receiver.sendActionBar(render(message.apply(language(receiver))));
    }

    private LangSettings language(CommandSender receiver) {
        if (receiver instanceof Player player && configuration.settings().locale.mode == LocaleMode.CLIENT) {
            LangSettings clientLanguage = clientLanguage(player.locale());
            if (clientLanguage != null) {
                return clientLanguage;
            }
        }
        String serverLocale = configuration.settings().locale.serverLocale.toLowerCase(Locale.ROOT);
        LangSettings serverLanguage = configuration.languages().get(serverLocale);
        return serverLanguage != null ? serverLanguage : configuration.languages().get("en");
    }

    private LangSettings clientLanguage(Locale locale) {
        LangSettings exact = configuration.languages().get(locale.toString().toLowerCase(Locale.ROOT));
        return exact != null ? exact : configuration.languages().get(locale.getLanguage());
    }

    private static Component render(String template, Placeholder... placeholders) {
        String text = template;
        for (Placeholder placeholder : placeholders) {
            text = placeholder.apply(text);
        }
        return SERIALIZER.deserialize(text);
    }
}
