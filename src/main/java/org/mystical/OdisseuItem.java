package org.mystical;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Odisseu — An epic crossbow that functions as both a melee and ranged weapon.
 * 
 * Active Ability "Ímpeto de Odisseu" (Shift + Right Click):
 * - Grants Strength II for 8 seconds
 * - Increases damage taken by 30% for 10 seconds (vulnerability)
 * - 30 second cooldown
 */
public class OdisseuItem extends CrossbowItem {

    public OdisseuItem(Properties properties) {
        super(properties);
    }

    public static Properties createProperties() {
        return new Properties()
                .stacksTo(1)
                .rarity(Rarity.EPIC)
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(Mystical.MODID, "odisseu_damage"),
                                5.0, // +5 = 6 total (1 base + 5)
                                AttributeModifier.Operation.ADD_VALUE
                        ), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED, new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(Mystical.MODID, "odisseu_speed"),
                                -2.8, // Slower than sword (-2.4) but faster than axe (-3.0)
                                AttributeModifier.Operation.ADD_VALUE
                        ), EquipmentSlotGroup.MAINHAND)
                        .build());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Shift + Right Click = Active Ability
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                if (!player.getCooldowns().isOnCooldown(this)) {
                    activateAbility(level, player);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        // Normal Right Click = Crossbow behavior
        return super.use(level, player, hand);
    }

    private void activateAbility(Level level, Player player) {
        // Grant Strength II for 8 seconds (160 ticks)
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 160, 1, false, true, true));

        // Mark player as vulnerable (+30% damage taken for 10 seconds)
        OdisseuHandler.markVulnerable(player, 200); // 200 ticks = 10 seconds

        // Cooldown: 30 seconds (600 ticks)
        player.getCooldowns().addCooldown(this, 600);

        // Visual/Audio feedback
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_PEARL_THROW, SoundSource.PLAYERS, 1.0f, 0.5f);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.3f, 1.5f);

        player.displayClientMessage(Component.translatable("chat.mystical.odisseu_activate"), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.mystical.odisseu.lore1").withStyle(style ->
                style.withColor(0x5555FF).withBold(true)));
        tooltip.add(Component.translatable("item.mystical.odisseu.lore2").withStyle(style ->
                style.withColor(0x5555FF).withBold(true)));
        tooltip.add(Component.translatable("item.mystical.odisseu.lore3").withStyle(style ->
                style.withColor(0x5555FF)));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.mystical.odisseu.ability").withStyle(style ->
                style.withColor(0xFFAA00).withBold(true)));
        tooltip.add(Component.translatable("item.mystical.odisseu.ability_desc").withStyle(style ->
                style.withColor(0xAAAAAA)));
        tooltip.add(Component.translatable("item.mystical.odisseu.ability_warn").withStyle(style ->
                style.withColor(0xFF5555)));
    }
}
