package dev.kizuna.meridian.healing.fabric.mixin;

import dev.kizuna.meridian.healing.fabric.InjuryFabric;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 归零的手用不了手里的东西：举盾、拉弓、喝药都起不了。留在手里的只有掉落率为 0 的那类，其余早就掉了。 */
@Mixin(LivingEntity.class)
public abstract class CrippledHandUseMixin {
    @Inject(method = "startUsingItem", at = @At("HEAD"), cancellable = true)
    private void meridian$crippledHandCannotUse(InteractionHand hand, CallbackInfo callback) {
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        if (InjuryFabric.cannotHold((LivingEntity) (Object) this, slot)) {
            callback.cancel();
        }
    }
}
