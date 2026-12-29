package name.modid.mixin;

import name.modid.CombatTag;
import name.modid.Config;
import name.modid.CombatBarManager;
import name.modid.CombatCooldownManager;
import name.modid.access.ServerPlayerAccess;
import name.modid.events.PlayerDamageCallback;
import name.modid.events.PlayerDeathCallback;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin implements ServerPlayerAccess {

    @Unique
    private boolean combat = false;
    @Unique
    private int ticksSinceCombat = 0;
    @Unique
    private boolean warned = false;

    @Unique
    public boolean combat_tag$inCombat() {
        return combat;
    }

    @Unique
    public void combat_tag$setCombat(boolean combat) {
        this.combat = combat;
        ticksSinceCombat = 0;
    }

    @Unique
    public int combat_tag$getTicks() {
        return ticksSinceCombat;
    }

    @Unique
    public void combat_tag$setTicks(int ticks) {
        ticksSinceCombat = ticks;
    }

    @Unique
    public float combat_tag$getProgress() {
        return ((float) Config.COMBAT_DURATION - ticksSinceCombat) / Config.COMBAT_DURATION;
    }

    @Unique
    public boolean combat_tag$isWarned() {
        return warned;
    }

    @Unique
    public void combat_tag$setWarned(boolean warned) {
        this.warned = warned;
    }

    // The game makes a new player object on respawn and when leaving the End.
    @Inject(method = "restoreFrom", at = @At("RETURN"))
    private void keepState(ServerPlayer old, boolean alive, CallbackInfo ci) {
        ServerPlayerAccess oldAccess = (ServerPlayerAccess) old;
        warned = oldAccess.combat_tag$isWarned();
        if (alive) {
            combat = oldAccess.combat_tag$inCombat();
            ticksSinceCombat = oldAccess.combat_tag$getTicks();
        }
        CombatBarManager.remove(old);
    }

    @Inject(method = "disconnect", at = @At("HEAD"))
    public void onDisconnect(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        MinecraftServer server = player.level().getServer();
        if (combat && server != null && !server.isShutdown() && !server.isCurrentlySaving() && !server.isPaused()) {
            CombatTag.logoutPunish(player);
        }
        CombatBarManager.remove(player);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    public void tick(CallbackInfo ci) {
        if (combat) {
            ticksSinceCombat++;
            if (ticksSinceCombat >= Config.COMBAT_DURATION) {
                CombatTag.removeCombatTag((ServerPlayer) (Object) this);
            }
        }
    }

    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void onDamage(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        PlayerDamageCallback.EVENT.invoker().onPlayerDamaged(player, source);
    }

    @Inject(method = "die", at = @At("RETURN"))
    private void onDeath(DamageSource source, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        PlayerDeathCallback.EVENT.invoker().onPlayerDeath(player, source);
    }

    @Inject(method = "completeUsingItem", at = @At("RETURN"))
    private void consumeItem(CallbackInfo ci) {
        if (combat) {
            ServerPlayer player = (ServerPlayer) (Object) this;
            CombatCooldownManager.consumeCooldowns(player);
        }
    }
}
