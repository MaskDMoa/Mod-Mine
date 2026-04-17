package org.mystical;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * Summa Blasphemia - A cursed curio that reflects part of incoming damage back
 * to the attacker.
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

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.mystical.summa_blasphemia.desc")
                .withStyle(style -> style.withColor(0xAA55AA).withItalic(true)));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.mystical.summa_blasphemia.effect")
                .withStyle(style -> style.withColor(0x55FFFF)));
        tooltip.add(Component.translatable("item.mystical.summa_blasphemia.cursed")
                .withStyle(style -> style.withColor(0xAA0000)));
        tooltip.add(Component.translatable("item.mystical.summa_blasphemia.kept")
                .withStyle(style -> style.withColor(0xAA0000)));
    }
}
