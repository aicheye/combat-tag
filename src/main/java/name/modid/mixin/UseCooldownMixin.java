package name.modid.mixin;

import name.modid.Config;
import name.modid.access.ServerPlayerAccess;

import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(UseCooldown.class)
public class UseCooldownMixin {

    @Unique
    private boolean inCombat(ServerPlayer player) {
        ServerPlayerAccess combatAccessor = (ServerPlayerAccess) player;
        return combatAccessor.combat_tag$inCombat();
    }

    @Inject(method = "apply", at = @At("RETURN"))
    public void set(ItemStack stack, LivingEntity user, CallbackInfo ci) {
        if (Config.ENABLE_TP_PUNISH) {
            if (user instanceof ServerPlayer player && inCombat(player)) {
                if (stack.getItem().equals(Items.ENDER_PEARL) || stack.getItem().equals(Items.CHORUS_FRUIT)) {
                    player.getCooldowns().addCooldown(stack, Config.COMBAT_TP_COOLDOWN);
                }
            }
        }
    }
}
