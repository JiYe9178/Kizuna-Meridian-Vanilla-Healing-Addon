package dev.kizuna.meridian.healing.fabric.mixin;

import dev.kizuna.meridian.healing.fabric.InjuryFabric;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.behavior.ShowTradesToPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 主手废了的村民不亮出交易货物（玩家拿着东西走近时，原版把每样货物的成品复制一份轮流放进主手）。
 * 放进主手的那份是凭空变的，手废会把它掉在地上，等于白送。
 */
@Mixin(ShowTradesToPlayer.class)
public abstract class CrippledHandShowTradesToPlayerMixin {
    @Inject(method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;"
            + "Lnet/minecraft/world/entity/npc/villager/Villager;)Z", at = @At("HEAD"), cancellable = true)
    private void meridian$crippledHandSkips(ServerLevel level, Villager villager,
            CallbackInfoReturnable<Boolean> callback) {
        if (InjuryFabric.cannotHold(villager, EquipmentSlot.MAINHAND)) {
            callback.setReturnValue(false);
        }
    }
}
