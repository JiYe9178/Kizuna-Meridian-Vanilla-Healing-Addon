package dev.kizuna.meridian.healing.fabric.mixin;

import dev.kizuna.meridian.healing.fabric.InjuryFabric;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.behavior.UseBonemeal;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 主手废了的村民不给作物撒骨粉（原版在主手凭空放一份骨粉做样子，真正用掉的是背包里的）。
 * 放进主手的那份是凭空变的，手废会把它掉在地上，等于白送。
 */
@Mixin(UseBonemeal.class)
public abstract class CrippledHandUseBonemealMixin {
    @Inject(method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;"
            + "Lnet/minecraft/world/entity/npc/villager/Villager;)Z", at = @At("HEAD"), cancellable = true)
    private void meridian$crippledHandSkips(ServerLevel level, Villager villager,
            CallbackInfoReturnable<Boolean> callback) {
        if (InjuryFabric.cannotHold(villager, EquipmentSlot.MAINHAND)) {
            callback.setReturnValue(false);
        }
    }
}
