package dev.kizuna.meridian.healing.fabric;

import dev.kizuna.meridian.healing.fabric.mixin.MobGoalSelectorAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.ShowTradesToPlayer;
import net.minecraft.world.entity.ai.behavior.UseBonemeal;
import net.minecraft.world.entity.ai.goal.UseItemGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;

/**
 * 主手废掉时，正在用主手做的原版动作先停下：这些动作开头凭空变一件东西放进主手（流浪商人要喝的药、女巫的药瓶、
 * 村民亮给人看的货物和骨粉），停下时原版自己会把它收走。先停再查手，变出来的东西就不会当成手里的真东西掉在地上。
 * 真拿在手里的东西（兵器、从背囊换出来的物品）不在这些动作里，照常掉。
 */
final class CrippledHandActions {
    private CrippledHandActions() {
        // 只有静态方法。
    }

    static void interrupt(Mob mob, ServerLevel level) {
        for (WrappedGoal goal : ((MobGoalSelectorAccessor) mob).meridian$goalSelector().getAvailableGoals()) {
            if (goal.isRunning() && goal.getGoal() instanceof UseItemGoal<?>) {
                goal.stop();
            }
        }
        if (mob instanceof Witch witch && witch.isDrinkingPotion()) {
            // 女巫喝药不走目标，药瓶直接放在主手；喝完时手里是空的就没有药效。
            witch.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
        if (mob instanceof Villager villager) {
            for (var behavior : villager.getBrain().getRunningBehaviors()) {
                if (behavior instanceof ShowTradesToPlayer || behavior instanceof UseBonemeal) {
                    behavior.doStop(level, villager, level.getGameTime());
                }
            }
        }
    }
}
