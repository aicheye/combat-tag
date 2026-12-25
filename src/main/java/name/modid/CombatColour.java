package name.modid;

import name.modid.access.ServerPlayerAccess;

import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket.Action;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Clients take the name tag, tab list and glow colour from a player's team.
 * Each player in combat gets a red team that exists only in packets, so real teams are untouched.
 */
public class CombatColour {
    private record Colour(PlayerTeam realTeam, PlayerTeam redTeam) {}

    private static final Map<String, Colour> colours = new HashMap<>();

    public static void tick(MinecraftServer server) {
        for (String name : List.copyOf(colours.keySet())) {
            ServerPlayer player = server.getPlayerList().getPlayerByName(name);
            boolean inCombat = player != null && ((ServerPlayerAccess) player).combat_tag$inCombat();

            if (!inCombat || server.getScoreboard().getPlayersTeam(name) != colours.get(name).realTeam()) {
                clear(server, name);
            }
        }

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            String name = player.getScoreboardName();

            if (((ServerPlayerAccess) player).combat_tag$inCombat() && !colours.containsKey(name)) {
                PlayerTeam realTeam = server.getScoreboard().getPlayersTeam(name);
                PlayerTeam redTeam = createRedTeam(name, realTeam);

                colours.put(name, new Colour(realTeam, redTeam));
                server.getPlayerList().broadcastAll(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(redTeam, true));
            }
        }
    }

    /** Removes the colour and puts the player back on their real team on every client. */
    public static void clear(MinecraftServer server, String name) {
        Colour colour = colours.remove(name);
        if (colour == null) return;

        server.getPlayerList().broadcastAll(ClientboundSetPlayerTeamPacket.createRemovePacket(colour.redTeam()));

        PlayerTeam realTeam = server.getScoreboard().getPlayersTeam(name);
        if (realTeam != null) {
            server.getPlayerList().broadcastAll(ClientboundSetPlayerTeamPacket.createPlayerPacket(realTeam, name, Action.ADD));
        }
    }

    public static void sendTo(ServerPlayer viewer) {
        for (Colour colour : colours.values()) {
            viewer.connection.send(ClientboundSetPlayerTeamPacket.createAddOrModifyPacket(colour.redTeam(), true));
        }
    }

    public static void reset() {
        colours.clear();
    }

    /** Versions before 1.6.0 saved a real "combat" team in the world. */
    public static void removeOldTeam(MinecraftServer server) {
        PlayerTeam oldTeam = server.getScoreboard().getPlayerTeam("combat");
        if (Config.HAS_OLD_TEAM && oldTeam != null) {
            server.getScoreboard().removePlayerTeam(oldTeam);
        }
    }

    private static PlayerTeam createRedTeam(String name, PlayerTeam realTeam) {
        // The tab list sorts by team name, so start with the real one to keep the player's place.
        // Commands cannot create names with spaces, so this never matches a real team.
        String teamName = (realTeam == null ? "" : realTeam.getName()) + " combat " + name;
        PlayerTeam redTeam = new PlayerTeam(new Scoreboard(), teamName);

        if (realTeam != null) {
            redTeam.setDisplayName(realTeam.getDisplayName());
            redTeam.setPlayerPrefix(realTeam.getPlayerPrefix());
            redTeam.setPlayerSuffix(realTeam.getPlayerSuffix());
            redTeam.setNameTagVisibility(realTeam.getNameTagVisibility());
            redTeam.setCollisionRule(realTeam.getCollisionRule());
            redTeam.setAllowFriendlyFire(realTeam.isAllowFriendlyFire());
            redTeam.setSeeFriendlyInvisibles(realTeam.canSeeFriendlyInvisibles());
        }

        VersionCompat.setRed(redTeam);
        redTeam.getPlayers().add(name);
        return redTeam;
    }
}
