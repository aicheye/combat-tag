package name.modid.mixin;

import name.modid.CombatColour;

import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public class PlayerListMixin {

    // A joining player has just been sent the real teams, so the colours go on top.
    @Inject(method = "updateEntireScoreboard", at = @At("RETURN"))
    private void sendColours(ServerScoreboard scoreboard, ServerPlayer player, CallbackInfo ci) {
        CombatColour.sendTo(player);
    }
}
