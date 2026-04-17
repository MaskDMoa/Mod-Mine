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

public class MysticalCurioItem extends Item implements ICurioItem {

    private final int effectAmplifier;

    public MysticalCurioItem(int effectAmplifier) {
        super(new Item.Properties().stacksTo(1));
        this.effectAmplifier = effectAmplifier;
    }

    // Construtor extra para compatibilidade com o DeferredRegister
    public MysticalCurioItem(int effectAmplifier, Item.Properties properties) {
        super(properties);
        this.effectAmplifier = effectAmplifier;
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity entity = slotContext.entity();

        if (!entity.level().isClientSide && entity.tickCount % 40 == 0) {
            entity.addEffect(new MobEffectInstance(
                    MobEffects.REGENERATION,
                    60,
                    effectAmplifier,
                    false,
                    false
            ));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (effectAmplifier == 0) {
            tooltip.add(Component.translatable("item.mystical.regeneration_charm.desc")
                    .withStyle(style -> style.withColor(0xAA55AA).withItalic(true)));
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("item.mystical.regeneration_charm.effect")
                    .withStyle(style -> style.withColor(0x55FFFF)));
        } else {
            tooltip.add(Component.translatable("item.mystical.strong_regeneration_charm.desc")
                    .withStyle(style -> style.withColor(0xAA55AA).withItalic(true)));
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("item.mystical.strong_regeneration_charm.effect")
                    .withStyle(style -> style.withColor(0x55FFFF)));
        }
    }
}