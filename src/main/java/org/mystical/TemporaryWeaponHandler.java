package org.mystical;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

@EventBusSubscriber(modid = Mystical.MODID)
public class TemporaryWeaponHandler {

    @SubscribeEvent
    public static void onMeleeAttack(LivingDamageEvent.Post event) {
        if (event.getSource().getDirectEntity() instanceof Player player) {
            ItemStack mainHand = player.getMainHandItem();
            
            // Check if the item is marked as temporary
            if (mainHand.getOrDefault(Mystical.IS_TEMPORARY.get(), false)) {
                mainHand.setCount(0); // Destroy item after one use
            }
        }
    }

    @SubscribeEvent
    public static void onRangedUse(LivingEntityUseItemEvent.Stop event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player player && !entity.level().isClientSide) {
            ItemStack stack = event.getItem();
            
            // For Bows/Crossbows fired after charging
            if (stack.getOrDefault(Mystical.IS_TEMPORARY.get(), false)) {
                // We delay the removal slightly or check if it actually fired
                // In most cases, if they stop using a temporary bow, it's used up.
                stack.setCount(0);
            }
        }
    }

    @SubscribeEvent
    public static void onRangedFinish(LivingEntityUseItemEvent.Finish event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player player && !entity.level().isClientSide) {
            ItemStack stack = event.getItem();
            
            // For items that are "finished" (like maybe some modded weapons)
            if (stack.getOrDefault(Mystical.IS_TEMPORARY.get(), false)) {
                stack.setCount(0);
            }
        }
    }
}
