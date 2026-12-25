package name.modid.mixin;

import name.modid.CombatColour;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.world.scores.PlayerTeam;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ServerScoreboard.class)
public class ServerScoreboardMixin {

    @Shadow
    @Final
    private MinecraftServer server;

    // Clients throw if told to remove a player from a team they do not have them on,
    // so put the player back on their real team first. The next tick recolours them.
    @Inject(method = "removePlayerFromTeam(Ljava/lang/String;Lnet/minecraft/world/scores/PlayerTeam;)V", at = @At("HEAD"))
    private void beforeLeave(String name, PlayerTeam team, CallbackInfo ci) {
        CombatColour.clear(server, name);
    }

    // The red team copies the real team's prefix and rules, so rebuild it when they change.
    @Inject(method = "onTeamChanged", at = @At("HEAD"))
    private void beforeChange(PlayerTeam team, CallbackInfo ci) {
        for (String name : List.copyOf(team.getPlayers())) {
            CombatColour.clear(server, name);
        }
    }
}
