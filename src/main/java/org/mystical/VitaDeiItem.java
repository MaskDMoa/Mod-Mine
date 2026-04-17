package org.mystical;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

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

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.mystical.vita_dei.desc")
                .withStyle(style -> style.withColor(0xAA55AA).withItalic(true)));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.mystical.vita_dei.effect")
                .withStyle(style -> style.withColor(0x55FFFF)));
        tooltip.add(Component.translatable("item.mystical.vita_dei.cursed")
                .withStyle(style -> style.withColor(0xAA0000)));
        tooltip.add(Component.translatable("item.mystical.vita_dei.kept")
                .withStyle(style -> style.withColor(0xAA0000)));
    }
}
