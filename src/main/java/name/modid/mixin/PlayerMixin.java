package name.modid.mixin;

import name.modid.Config;
import name.modid.access.ServerPlayerAccess;
import name.modid.events.PlayerAttackCallback;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {

    @Inject(method = "attack", at = @At("RETURN"))
    private void attack(Entity target, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) {
            PlayerAttackCallback.EVENT.invoker().onPlayerAttack(player, target);
        }
    }

    // Colours the name in text the server builds, such as chat.
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void getDisplayName(CallbackInfoReturnable<Component> cir) {
        if (Config.ENABLE_COMBAT_COLOUR && this instanceof ServerPlayerAccess player && player.combat_tag$inCombat()) {
            cir.setReturnValue(cir.getReturnValue().copy().withStyle(ChatFormatting.RED));
        }
    }
}
