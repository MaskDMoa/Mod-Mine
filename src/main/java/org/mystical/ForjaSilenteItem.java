package org.mystical;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;

import java.util.List;

public class ForjaSilenteItem extends PickaxeItem {

    // Properties
    public static final int ACTIVE_DURATION = 1200; // 60 seconds
    public static final int COOLDOWN_DURATION = 3000; // 150 seconds (activates again 90s after effect ends)

    public ForjaSilenteItem(Properties properties) {
        // Base tier: Stone level (cannot mine obsidian by default)
        super(Tiers.STONE, properties);
    }

    public static Properties createProperties() {
        return new Properties()
                .stacksTo(1)
                .durability(1561) // Diamond pickaxe durability
                .rarity(Rarity.EPIC)
                .attributes(ItemAttributeModifiers.builder()
                        // Default pickaxe damage and speed
                        .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(Mystical.MODID, "forja_damage"),
                                3.0,
                                AttributeModifier.Operation.ADD_VALUE
                        ), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED, new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(Mystical.MODID, "forja_speed"),
                                -2.8,
                                AttributeModifier.Operation.ADD_VALUE
                        ), EquipmentSlotGroup.MAINHAND)
                        // Custom required attributes
                        .add(Attributes.ARMOR, new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(Mystical.MODID, "forja_armor"),
                                10.0,
                                AttributeModifier.Operation.ADD_VALUE
                        ), EquipmentSlotGroup.OFFHAND)
                        .build());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                if (!player.getCooldowns().isOnCooldown(this)) {
                    activateAbility(level, player);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        return super.use(level, player, hand);
    }

    private void activateAbility(Level level, Player player) {
        // Apply Haste II for 60 seconds (amplifier 1)
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, ACTIVE_DURATION, 1, false, true, true));

        // Let the handler know this player's Forja Silente is active
        ForjaSilenteHandler.markActive(player, ACTIVE_DURATION);

        // Add Cooldown (Total 150 seconds = 60s active + 90s cooldown)
        player.getCooldowns().addCooldown(this, COOLDOWN_DURATION);

        // Sounds
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.8f, 0.5f);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.5f, -1.0f);

        // Visual message
        player.displayClientMessage(Component.translatable("chat.mystical.forja_silente_activate")
                .withStyle(style -> style.withColor(0xFF5555).withBold(true)), true);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        
        if (!level.isClientSide()) {
            // Dynamically add Mending if it doesn't have it
            if (!stack.isEnchanted()) {
                Holder<Enchantment> mending = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                        .getHolder(Enchantments.MENDING).orElse(null);
                
                if (mending != null && stack.getEnchantmentLevel(mending) == 0) {
                    stack.enchant(mending, 1);
                }
            }
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        // Gives it the enchanted glow permanently, assuming we hid enchantments by tooltips later
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.mystical.forja_silente.lore1")
                .withStyle(style -> style.withColor(0xAAAAAA).withItalic(false)));
        tooltip.add(Component.translatable("item.mystical.forja_silente.lore2")
                .withStyle(style -> style.withColor(0xAAAAAA).withItalic(false)));
        
        Component customLore3 = Component.literal("")
                .append(Component.literal("Roy").withStyle(style -> style.withColor(0x0fffff).withItalic(false)))
                .append(Component.translatable("item.mystical.forja_silente.lore3")
                        .withStyle(style -> style.withColor(0xAAAAAA).withItalic(false)));
        tooltip.add(customLore3);
        
        tooltip.add(Component.empty());
        
        tooltip.add(Component.translatable("item.mystical.forja_silente.ability")
                .withStyle(style -> style.withColor(0xFFAA00).withBold(true)));
        tooltip.add(Component.translatable("item.mystical.forja_silente.ability_desc")
                .withStyle(style -> style.withColor(0xAAAAAA)));
        tooltip.add(Component.translatable("item.mystical.forja_silente.ability_cooldown")
                .withStyle(style -> style.withColor(0xFF5555)));
                
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.mystical.forja_silente.normal_tier")
                .withStyle(style -> style.withColor(0xAAAAAA)));
        tooltip.add(Component.translatable("item.mystical.forja_silente.active_tier")
                .withStyle(style -> style.withColor(0xFF5555).withBold(true)));
    }
}
