package dev.kizuna.meridian.healing.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.kizuna.meridian.healing.fabric.InjuryFabric;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 主手废了的女巫拿不起药瓶：原版要喝药时凭空变一瓶放进主手，这一步跳过，喝完时手里是空的，也就没有药效。
 * 不跳的话，手废会把这瓶掉在地上，每喝一次掉一瓶。
 */
@Mixin(Witch.class)
public abstract class CrippledHandWitchMixin {
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/monster/Witch;setItemSlot(Lnet/minecraft/world/entity/EquipmentSlot;"
                    + "Lnet/minecraft/world/item/ItemStack;)V", ordinal = 1))
    private void meridian$crippledHandTakesNoPotion(Witch witch, EquipmentSlot slot, ItemStack potion,
            Operation<Void> original) {
        // aiStep 里第一次 setItemSlot 是喝完清手，第二次才是把新药瓶放进主手。
        if (!InjuryFabric.cannotHold(witch, slot)) {
            original.call(witch, slot, potion);
        }
    }
}
