package name.modid;

import name.modid.access.ServerPlayerAccess;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;

public class CombatBarManager {
    private static final HashMap<ServerPlayer, CombatBar> combatBars = new HashMap<>();

    public static void updateCombatBar(ServerPlayer player, float progress) {
        CombatBar combatBar;

        if (combatBars.containsKey(player)) {
            combatBar = combatBars.get(player);
        } else {
            combatBar = new CombatBar(player);
            combatBars.put(player, combatBar);
        }

        combatBar.update(progress);
    }

    public static void remove(ServerPlayer player) {
        CombatBar combatBar = combatBars.remove(player);
        if (combatBar != null) combatBar.remove();
    }

    public static void tickCombatBars(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayerAccess combatAccessor = (ServerPlayerAccess) player;

            if (combatAccessor.combat_tag$inCombat()) {
                float progress = combatAccessor.combat_tag$getProgress();
                updateCombatBar(player, progress);
            } else {
                remove(player);
            }
        }
    }
}
