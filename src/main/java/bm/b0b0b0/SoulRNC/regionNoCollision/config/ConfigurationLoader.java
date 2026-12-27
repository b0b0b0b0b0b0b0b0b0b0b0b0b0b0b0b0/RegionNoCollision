package bm.b0b0b0.SoulRNC.regionNoCollision.config;

import bm.b0b0b0.SoulRNC.regionNoCollision.config.settings.LangSettings;
import bm.b0b0b0.SoulRNC.regionNoCollision.config.settings.PluginSettings;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.elytrium.serializer.language.object.YamlSerializable;

public final class ConfigurationLoader {

    private static final String EXTENSION = ".yml";
    private static final Map<String, Supplier<LangSettings>> BUNDLED_LANGUAGES = Map.of(
            "ru", LangSettings::russian,
            "en", LangSettings::new
    );

    private final Path configFile;
    private final Path langDirectory;

    public ConfigurationLoader(Path dataDirectory) {
        this.configFile = dataDirectory.resolve("config" + EXTENSION);
        this.langDirectory = dataDirectory.resolve("lang");
    }

    public LoadedConfiguration load() throws IOException {
        Files.createDirectories(langDirectory);
        PluginSettings settings = reload(new PluginSettings(), configFile);
        return new LoadedConfiguration(settings, loadLanguages());
    }

    private Map<String, LangSettings> loadLanguages() throws IOException {
        Map<String, LangSettings> languages = new HashMap<>();
        for (Map.Entry<String, Supplier<LangSettings>> bundled : BUNDLED_LANGUAGES.entrySet()) {
            Path file = langDirectory.resolve(bundled.getKey() + EXTENSION);
            languages.put(bundled.getKey(), reload(bundled.getValue().get(), file));
        }
        for (Path file : customLanguageFiles()) {
            languages.put(languageCode(file), reload(new LangSettings(), file));
        }
        return languages;
    }

    private List<Path> customLanguageFiles() throws IOException {
        try (Stream<Path> files = Files.list(langDirectory)) {
            return files
                    .filter(file -> file.getFileName().toString().endsWith(EXTENSION))
                    .filter(file -> !BUNDLED_LANGUAGES.containsKey(languageCode(file)))
                    .toList();
        }
    }

    private static String languageCode(Path file) {
        String name = file.getFileName().toString();
        return name.substring(0, name.length() - EXTENSION.length()).toLowerCase(Locale.ROOT);
    }

    private static <T extends YamlSerializable> T reload(T target, Path file) throws IOException {
        try {
            target.reload(file);
            return target;
        } catch (RuntimeException exception) {
            throw new IOException("Failed to load " + file.getFileName(), exception);
        }
    }
}
