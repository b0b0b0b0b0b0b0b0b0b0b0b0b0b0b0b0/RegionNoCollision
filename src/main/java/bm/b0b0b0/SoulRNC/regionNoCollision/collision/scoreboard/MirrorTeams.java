package bm.b0b0b0.SoulRNC.regionNoCollision.collision.scoreboard;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

final class MirrorTeams {

    private static final String SUFFIX = "~rnc";
    private static final List<Team.Option> COPIED_OPTIONS = List.of(
            Team.Option.NAME_TAG_VISIBILITY,
            Team.Option.DEATH_MESSAGE_VISIBILITY
    );

    private final Scoreboard scoreboard;

    MirrorTeams(Scoreboard scoreboard) {
        this.scoreboard = scoreboard;
    }

    void capture(String entry) {
        Team current = scoreboard.getEntryTeam(entry);
        if (current == null) {
            obtain("").addEntry(entry);
            return;
        }
        if (isMirror(current)) {
            forbidCollision(current);
            return;
        }
        if (current.getOption(Team.Option.COLLISION_RULE) == Team.OptionStatus.NEVER) {
            return;
        }
        Team mirror = obtain(current.getName());
        copyAppearance(current, mirror);
        mirror.addEntry(entry);
    }

    void release(String entry) {
        Team current = scoreboard.getEntryTeam(entry);
        if (current == null || !isMirror(current)) {
            return;
        }
        returnToSource(current, entry);
        if (current.getEntries().isEmpty()) {
            current.unregister();
        }
    }

    void refresh() {
        for (Team mirror : mirrors()) {
            Team source = sourceOf(mirror);
            if (source != null) {
                copyAppearance(source, mirror);
            } else if (!sourceName(mirror).isEmpty()) {
                dissolve(mirror);
            }
        }
    }

    void clear() {
        mirrors().forEach(this::dissolve);
    }

    private void dissolve(Team mirror) {
        for (String entry : List.copyOf(mirror.getEntries())) {
            returnToSource(mirror, entry);
        }
        mirror.unregister();
    }

    private void returnToSource(Team mirror, String entry) {
        Team source = sourceOf(mirror);
        if (source != null) {
            source.addEntry(entry);
        } else {
            mirror.removeEntry(entry);
        }
    }

    private Team obtain(String sourceName) {
        String name = sourceName + SUFFIX;
        Team mirror = scoreboard.getTeam(name);
        if (mirror == null) {
            mirror = scoreboard.registerNewTeam(name);
        }
        forbidCollision(mirror);
        return mirror;
    }

    private List<Team> mirrors() {
        return scoreboard.getTeams().stream().filter(MirrorTeams::isMirror).toList();
    }

    private Team sourceOf(Team mirror) {
        String name = sourceName(mirror);
        return name.isEmpty() ? null : scoreboard.getTeam(name);
    }

    private static String sourceName(Team mirror) {
        String name = mirror.getName();
        return name.substring(0, name.length() - SUFFIX.length());
    }

    private static boolean isMirror(Team team) {
        return team.getName().endsWith(SUFFIX);
    }

    private static void forbidCollision(Team team) {
        copyOption(team, Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
    }

    private static void copyAppearance(Team source, Team mirror) {
        copy(source, mirror, Team::displayName, Team::displayName);
        copy(source, mirror, Team::prefix, Team::prefix);
        copy(source, mirror, Team::suffix, Team::suffix);
        copy(source, mirror, MirrorTeams::color, Team::color);
        copy(source, mirror, Team::allowFriendlyFire, Team::setAllowFriendlyFire);
        copy(source, mirror, Team::canSeeFriendlyInvisibles, Team::setCanSeeFriendlyInvisibles);
        for (Team.Option option : COPIED_OPTIONS) {
            copyOption(mirror, option, source.getOption(option));
        }
    }

    private static void copyOption(Team target, Team.Option option, Team.OptionStatus status) {
        if (target.getOption(option) != status) {
            target.setOption(option, status);
        }
    }

    private static <T> void copy(Team source, Team target, Function<Team, T> getter, BiConsumer<Team, T> setter) {
        T value = getter.apply(source);
        if (!Objects.equals(value, getter.apply(target))) {
            setter.accept(target, value);
        }
    }

    private static NamedTextColor color(Team team) {
        return team.hasColor() ? NamedTextColor.nearestTo(team.color()) : null;
    }
}
