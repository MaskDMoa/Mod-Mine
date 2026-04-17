package org.mystical;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;
import java.util.Random;
import java.util.UUID;

public class NatureCrownItem extends ArmorItem implements ICurioItem {

    private static final Random RANDOM = new Random();

    public NatureCrownItem(Properties properties) {
        super(ArmorMaterials.LEATHER, Type.HELMET, properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof LivingEntity living) {
            // Check if wearer is wearing the crown in helmet slot
            if (living.getItemBySlot(EquipmentSlot.HEAD).is(stack.getItem())) {
                tickCrownEffects(level, living);
            }
        }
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
        LivingEntity living = slotContext.entity();
        if (!living.level().isClientSide) {
            tickCrownEffects(living.level(), living);
        }
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = HashMultimap.create();
        // Apply leather helmet armor value (1 armor point) when equipped as a Curio
        modifiers.put(Attributes.ARMOR, new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(Mystical.MODID, "nature_crown_armor"),
                1.0, // Leather helmet = 1 armor point
                AttributeModifier.Operation.ADD_VALUE
        ));
        return modifiers;
    }

    private void tickCrownEffects(Level level, LivingEntity living) {
        // Poison Immunity
        if (living.hasEffect(MobEffects.POISON)) {
            living.removeEffect(MobEffects.POISON);
        }

        // Beneficial aura every 300 ticks (15 seconds)
        if (level.getGameTime() % 300 == 0) {
            applyBeneficialAura(level, living);
        }
    }

    private void applyBeneficialAura(Level level, LivingEntity wearer) {
        AABB area = wearer.getBoundingBox().inflate(3.0);
        List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, area);

        for (LivingEntity target : nearbyEntities) {
            // Apply to wearer and nearby allies/entities
            MobEffectInstance effect = getRandomBeneficialEffect();
            target.addEffect(effect);
        }
    }

    private MobEffectInstance getRandomBeneficialEffect() {
        int r = RANDOM.nextInt(3);
        return switch (r) {
            case 0 -> new MobEffectInstance(MobEffects.REGENERATION, 60, 0); // Short regen
            case 1 -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0);
            default -> new MobEffectInstance(MobEffects.DIG_SPEED, 200, 0);
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.mystical.nature_crown.desc")
                .withStyle(style -> style.withColor(0xAA55AA).withItalic(true)));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.mystical.nature_crown.effect1")
                .withStyle(style -> style.withColor(0x55FFFF)));
        tooltip.add(Component.translatable("item.mystical.nature_crown.effect2")
                .withStyle(style -> style.withColor(0x55FFFF)));
        tooltip.add(Component.translatable("item.mystical.nature_crown.armor")
                .withStyle(style -> style.withColor(0xAAAAAA)));
    }
}
