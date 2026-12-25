package name.modid;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.scores.PlayerTeam;

import java.util.UUID;

/** The Minecraft calls that differ between versions. */
public class VersionCompat {
    public static void setRed(PlayerTeam team) {
        team.setColor(ChatFormatting.RED);
    }

    public static ServerBossEvent createRedBar(Component name) {
        return new ServerBossEvent(UUID.randomUUID(), name, BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    }
}
