package name.modid.mixin;

import name.modid.Config;
import name.modid.access.ServerPlayerAccess;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.protocol.game.ServerboundChatCommandSignedPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "performUnsignedChatCommand", at = @At("HEAD"), cancellable = true)
    private void onUnsignedCommand(String command, CallbackInfo ci) {
        blockInCombat(command, ci);
    }

    // Commands that carry chat text, such as /msg and /teammsg, arrive here instead.
    @Inject(method = "performSignedChatCommand", at = @At("HEAD"), cancellable = true)
    private void onSignedCommand(ServerboundChatCommandSignedPacket packet, LastSeenMessages lastSeen, CallbackInfo ci) {
        blockInCombat(packet.command(), ci);
    }

    @Unique
    private void blockInCombat(String command, CallbackInfo ci) {
        if (Config.COMMAND_BLACKLIST.isEmpty()) return;
        if (!((ServerPlayerAccess) player).combat_tag$inCombat()) return;

        String cmd = command.startsWith("/") ? command.substring(1) : command;
        String baseCommand = cmd.split(" ", 2)[0];

        for (String blacklisted : Config.COMMAND_BLACKLIST) {
            if (baseCommand.equalsIgnoreCase(blacklisted)) {
                player.sendSystemMessage(Component.literal(Config.COMMAND_BLACKLIST_MESSAGE).withStyle(ChatFormatting.RED), false);
                ci.cancel();
                return;
            }
        }
    }
}
