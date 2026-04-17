package org.mystical;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * Luminária Dourada — A mystical necklace curio with three abilities:
 * 
 * 1. Overthinking: Applies Glowing to all nearby entities (25 blocks)
 * 2. Saída de Emergência: Teleports player to safety at low HP (handled in LuminariaDouradaHandler)
 * 3. Ataque Surpresa: +30% damage on first attack (handled in LuminariaDouradaHandler)
 */
public class LuminariaDouradaItem extends Item implements ICurioItem {

    public LuminariaDouradaItem(Properties properties) {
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
        Level level = entity.level();

        if (level.isClientSide) return;

        // Overthinking: Apply Glowing to all entities within 25 blocks every 3 seconds
        if (entity.tickCount % 60 == 0) {
            AABB area = entity.getBoundingBox().inflate(25.0);
            List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, area);

            for (LivingEntity target : nearbyEntities) {
                if (target != entity) {
                    // Glowing for 4 seconds (80 ticks) - overlaps slightly with 3s interval
                    target.addEffect(new MobEffectInstance(
                            MobEffects.GLOWING, 80, 0, false, false, false
                    ));
                }
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.mystical.luminaria_dourada.desc").withStyle(style ->
                style.withColor(0xFFD700)));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.mystical.luminaria_dourada.overthinking").withStyle(style ->
                style.withColor(0xAAAAFF).withBold(true)));
        tooltip.add(Component.translatable("item.mystical.luminaria_dourada.overthinking_desc").withStyle(style ->
                style.withColor(0xAAAAAA)));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.mystical.luminaria_dourada.escape").withStyle(style ->
                style.withColor(0x55FF55).withBold(true)));
        tooltip.add(Component.translatable("item.mystical.luminaria_dourada.escape_desc").withStyle(style ->
                style.withColor(0xAAAAAA)));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.mystical.luminaria_dourada.surprise").withStyle(style ->
                style.withColor(0xFF5555).withBold(true)));
        tooltip.add(Component.translatable("item.mystical.luminaria_dourada.surprise_desc").withStyle(style ->
                style.withColor(0xAAAAAA)));
    }
}
