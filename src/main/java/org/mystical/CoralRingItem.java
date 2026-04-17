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

public class CoralRingItem extends Item implements ICurioItem {

    public CoralRingItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return true;
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true;
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (!entity.level().isClientSide && entity.tickCount % 40 == 0) {
            entity.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 100, 0, false, false, true));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.mystical.coral_ring.desc")
                .withStyle(style -> style.withColor(0xAA55AA).withItalic(true)));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.mystical.coral_ring.effect1")
                .withStyle(style -> style.withColor(0x55FFFF)));
        tooltip.add(Component.translatable("item.mystical.coral_ring.effect2")
                .withStyle(style -> style.withColor(0x55FFFF)));
    }
}
