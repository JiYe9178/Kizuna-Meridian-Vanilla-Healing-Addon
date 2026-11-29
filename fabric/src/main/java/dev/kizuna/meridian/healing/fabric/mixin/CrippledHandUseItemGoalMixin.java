package dev.kizuna.meridian.healing.fabric.mixin;

import dev.kizuna.meridian.healing.fabric.InjuryFabric;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.UseItemGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 主手废了的生物不起「把东西放进主手用掉」这个目标（流浪商人夜里喝隐身药水、白天喝牛奶）。
 * 原版每次起这个目标都凭空变出一瓶放进主手；手废了会把手里的东西掉在地上，于是每轮掉一瓶。
 */
@Mixin(UseItemGoal.class)
public abstract class CrippledHandUseItemGoalMixin {
    @Shadow @Final private Mob mob;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void meridian$crippledHandCannotUse(CallbackInfoReturnable<Boolean> callback) {
        // 原版这个目标固定用主手。
        if (InjuryFabric.cannotHold(mob, EquipmentSlot.MAINHAND)) {
            callback.setReturnValue(false);
        }
    }
}
