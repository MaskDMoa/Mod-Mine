package org.mystical;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Summa Blasphemia - A cursed curio that reflects part of incoming damage back to the attacker.
 * Cannot be unequipped and is kept on death.
 */
public class SummaBlasphemiaItem extends Item implements ICurioItem {

    // 30% of damage is reflected back to the attacker
    private static final float REFLECT_RATIO = 0.30f;

    public SummaBlasphemiaItem(Item.Properties properties) {
        super(properties);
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

    /**
     * Returns the ratio of damage to reflect back to the attacker.
     */
    public static float getReflectRatio() {
        return REFLECT_RATIO;
    }
}
