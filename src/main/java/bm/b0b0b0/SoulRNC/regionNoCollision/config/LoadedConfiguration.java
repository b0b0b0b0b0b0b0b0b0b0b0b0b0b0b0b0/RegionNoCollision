package bm.b0b0b0.SoulRNC.regionNoCollision.config;

import bm.b0b0b0.SoulRNC.regionNoCollision.config.settings.LangSettings;
import bm.b0b0b0.SoulRNC.regionNoCollision.config.settings.PluginSettings;
import java.util.Map;

public record LoadedConfiguration(PluginSettings settings, Map<String, LangSettings> languages) {

    public LoadedConfiguration {
        languages = Map.copyOf(languages);
    }
}
