package name.modid;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;

public class CombatBar {
    private final ServerPlayer owner;
    private final ServerBossEvent bar;

    public CombatBar(ServerPlayer player) {
        owner = player;
        bar = VersionCompat.createRedBar(Component.literal("Combat Tag").withStyle(ChatFormatting.RED));
        bar.addPlayer(player);
    }

    public void update(float progress) {
        bar.setVisible(true);
        bar.addPlayer(owner);
        bar.setProgress(progress);
    }

    public boolean isVisible() {
        return bar.isVisible();
    }

    public void remove() {
        bar.setVisible(false);
        bar.removeAllPlayers();
    }
}
