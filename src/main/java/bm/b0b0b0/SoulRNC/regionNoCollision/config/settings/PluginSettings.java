package bm.b0b0b0.SoulRNC.regionNoCollision.config.settings;

import net.elytrium.serializer.annotations.Comment;
import net.elytrium.serializer.annotations.CommentValue;
import net.elytrium.serializer.annotations.NewLine;
import net.elytrium.serializer.language.object.YamlSerializable;

public final class PluginSettings extends YamlSerializable {

    @Comment({
            @CommentValue("=== HOW TO USE ==="),
            @CommentValue("Disable pushing in a region:  /rg flag <region> player-collision deny"),
            @CommentValue("Return vanilla pushing:       /rg flag <region> player-collision"),
            @CommentValue("Apply changes of this file:   /rnc reload"),
            @CommentValue(""),
            @CommentValue("=== LANGUAGE ===")
    })
    public LocaleSettings locale = new LocaleSettings();

    @NewLine
    @Comment({
            @CommentValue("=== NOTIFICATIONS ==="),
            @CommentValue("Tell the player when pushing is turned off or on."),
            @CommentValue("Allowed: NONE, CHAT, ACTION_BAR. Texts are in lang/<code>.yml")
    })
    public NotificationMode notifications = NotificationMode.NONE;

    @NewLine
    @Comment({
            @CommentValue("=== BYPASS ==="),
            @CommentValue("true: players with regionnocollision.bypass keep vanilla pushing everywhere."),
            @CommentValue("Keep in mind that the * permission includes this node as well.")
    })
    public boolean bypassEnabled = false;

    @NewLine
    @Comment({
            @CommentValue("=== SCOREBOARD CHECK ==="),
            @CommentValue("How often (in ticks) to verify teams, in case another plugin changed them."),
            @CommentValue("20 ticks = 1 second. Entering and leaving a region is always handled instantly.")
    })
    public int syncIntervalTicks = 20;

    public PluginSettings() {
        super(PluginSerializerConfig.INSTANCE);
    }

    public static final class LocaleSettings {

        @Comment({
                @CommentValue("CLIENT: every player sees the language of their Minecraft client."),
                @CommentValue("SERVER: everyone sees the language from server-locale.")
        })
        public LocaleMode mode = LocaleMode.CLIENT;

        @Comment({
                @CommentValue("Used for everyone in SERVER mode, and in CLIENT mode for the console"),
                @CommentValue("and for players whose language has no file."),
                @CommentValue("Bundled: ru, en. Copy lang/en.yml to lang/<code>.yml to add your own.")
        })
        public String serverLocale = "ru";
    }
}
