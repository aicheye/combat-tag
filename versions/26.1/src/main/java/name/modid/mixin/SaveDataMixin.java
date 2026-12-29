package name.modid.mixin;

import name.modid.access.ServerPlayerAccess;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class SaveDataMixin implements ServerPlayerAccess {

    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void save(ValueOutput data, CallbackInfo ci) {
        data.putBoolean("CombatTag", combat_tag$inCombat());
        data.putBoolean("CombatTagWarned", combat_tag$isWarned());
        data.putInt("CombatTagTicks", combat_tag$getTicks());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void load(ValueInput data, CallbackInfo ci) {
        combat_tag$setCombat(data.getBooleanOr("CombatTag", false));
        combat_tag$setWarned(data.getBooleanOr("CombatTagWarned", false));
        combat_tag$setTicks(data.getIntOr("CombatTagTicks", 0));
    }
}
