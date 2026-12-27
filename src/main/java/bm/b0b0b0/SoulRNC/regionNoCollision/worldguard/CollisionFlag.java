package bm.b0b0b0.SoulRNC.regionNoCollision.worldguard;

import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;

public final class CollisionFlag {

    public static final String NAME = "player-collision";

    private final StateFlag flag;

    private CollisionFlag(StateFlag flag) {
        this.flag = flag;
    }

    public static CollisionFlag register(FlagRegistry registry) {
        Flag<?> existing = registry.get(NAME);
        if (existing == null) {
            StateFlag created = new StateFlag(NAME, true);
            registry.register(created);
            return new CollisionFlag(created);
        }
        if (existing instanceof StateFlag stateFlag) {
            return new CollisionFlag(stateFlag);
        }
        throw new IllegalStateException("Flag " + NAME + " is already used by another plugin");
    }

    public boolean isDenied(LocalPlayer player, ApplicableRegionSet regions) {
        return regions.queryState(player, flag) == StateFlag.State.DENY;
    }
}
