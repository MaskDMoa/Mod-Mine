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
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;
import java.util.UUID;


public class DevonFaceItem extends ArmorItem implements ICurioItem {

    public DevonFaceItem(Properties properties) {
        super(ArmorMaterials.LEATHER, Type.HELMET, properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof LivingEntity living) {
            if (living.getItemBySlot(EquipmentSlot.HEAD).is(stack.getItem())) {
                tickDevonEffects(level, living);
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
            tickDevonEffects(living.level(), living);
        }
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = HashMultimap.create();
        // Apply leather helmet armor value (1 armor point) when equipped as a Curio
        modifiers.put(Attributes.ARMOR, new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(Mystical.MODID, "devon_face_armor"),
                1.0, // Leather helmet = 1 armor point
                AttributeModifier.Operation.ADD_VALUE
        ));
        return modifiers;
    }

    private void tickDevonEffects(Level level, LivingEntity wearer) {
        // Constant Night Vision
        wearer.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, false, false, false));

        // Check for enemies or night
        boolean isNight = level.isNight();
        AABB area = wearer.getBoundingBox().inflate(10.0);
        List<LivingEntity> nearbyLiving = level.getEntitiesOfClass(LivingEntity.class, area);

        boolean enemyNearby = false;
        for (LivingEntity e : nearbyLiving) {
            if (e != wearer && (e instanceof Enemy || e instanceof Player)) {
                // Apply Glowing to others within 10 blocks every ~2s
                if (level.getGameTime() % 40 == 0) {
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false));
                }
                if (e instanceof Enemy) enemyNearby = true;
            }
        }

        // Strength I if night or enemy nearby
        if (isNight || enemyNearby) {
            wearer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 0, false, false, true));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.mystical.devon_face.desc")
                .withStyle(style -> style.withColor(0xAA55AA).withItalic(true)));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.mystical.devon_face.effect1")
                .withStyle(style -> style.withColor(0x55FFFF)));
        tooltip.add(Component.translatable("item.mystical.devon_face.effect2")
                .withStyle(style -> style.withColor(0x55FFFF)));
        tooltip.add(Component.translatable("item.mystical.devon_face.effect3")
                .withStyle(style -> style.withColor(0x55FFFF)));
        tooltip.add(Component.translatable("item.mystical.devon_face.penalty")
                .withStyle(style -> style.withColor(0xFF5555)));
    }
}
