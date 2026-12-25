package name.modid;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.TeamColor;

import java.util.Optional;
import java.util.UUID;

/** The Minecraft calls that differ between versions. */
public class VersionCompat {
    public static void setRed(PlayerTeam team) {
        team.setColor(Optional.of(TeamColor.RED));
    }

    public static ServerBossEvent createRedBar(Component name) {
        return new ServerBossEvent(UUID.randomUUID(), name, BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    }
}
