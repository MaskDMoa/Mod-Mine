package org.mystical;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Vita Dei - A divine curio that grants enhanced regeneration.
 * Cannot be unequipped and is kept on death.
 */
public class VitaDeiItem extends Item implements ICurioItem {

    public VitaDeiItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity entity = slotContext.entity();

        // Apply Regeneration II every 2 seconds (server-side only)
        if (!entity.level().isClientSide && entity.tickCount % 40 == 0) {
            entity.addEffect(new MobEffectInstance(
                    MobEffects.REGENERATION,
                    60,  // 3 seconds duration
                    1,   // Amplifier 1 = Regeneration II
                    false,
                    false
            ));
        }
    }

    @Override
    public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
        // Cannot be unequipped once worn
        return false;
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true;
    }
}
