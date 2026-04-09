package org.mystical;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Event handler for Summa Blasphemia damage reflection.
 * Listens for damage events and reflects a portion back to the attacker.
 */
@EventBusSubscriber(modid = Mystical.MODID)
public class DamageReflectHandler {

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();
        Entity attacker = source.getEntity();

        // Only reflect if there is a living attacker (not environmental damage)
        if (attacker == null || !(attacker instanceof LivingEntity livingAttacker)) {
            return;
        }

        // Don't reflect reflected damage (prevent infinite loop)
        if (source.is(DamageTypes.THORNS)) {
            return;
        }

        // Check if the victim has Summa Blasphemia equipped in any curios slot
        CuriosApi.getCuriosInventory(victim).ifPresent(handler -> {
            boolean hasSummaBlasphemia = handler.findFirstCurio(Mystical.SUMMA_BLASPHEMIA.get()).isPresent();

            if (hasSummaBlasphemia) {
                float reflectedDamage = event.getNewDamage() * SummaBlasphemiaItem.getReflectRatio();
                if (reflectedDamage > 0) {
                    // Use THORNS damage type to prevent infinite reflection loops
                    livingAttacker.hurt(
                            victim.damageSources().thorns(victim),
                            reflectedDamage
                    );
                }
            }
        });
    }
}
