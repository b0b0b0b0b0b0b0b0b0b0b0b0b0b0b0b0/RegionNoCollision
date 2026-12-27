package bm.b0b0b0.SoulRNC.regionNoCollision.bootstrap;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.ConsoleCommandSender;

public final class StartupLog {

    private static final String LINE = "==============================";
    private static final Component PREFIX = Component.text("[", NamedTextColor.GRAY)
            .append(Component.text("RegionNoCollision", NamedTextColor.DARK_GRAY))
            .append(Component.text("] ", NamedTextColor.GRAY));

    private final ConsoleCommandSender console;

    public StartupLog(ConsoleCommandSender console) {
        this.console = console;
    }

    public void bannerStart(String version) {
        print(Component.text(LINE));
        print(Component.text("Version: " + version + " | Author: b0b0b0"));
    }

    public void bannerSuccess() {
        print(Component.text("RegionNoCollision enabled successfully", NamedTextColor.GREEN));
        print(Component.text(LINE));
    }

    public void bannerFailure(String reason) {
        print(Component.text(reason, NamedTextColor.RED));
        print(Component.text(LINE));
    }

    public void stepOk(String message) {
        print(Component.text("+ ", NamedTextColor.GREEN).append(Component.text(message, NamedTextColor.WHITE)));
    }

    public void stepSkipped(String message) {
        print(Component.text("- " + message, NamedTextColor.DARK_GRAY));
    }

    private void print(Component message) {
        console.sendMessage(PREFIX.append(message));
    }
}
