package org.mystical;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CellphoneItem extends Item {
    private static final Random RANDOM = new Random();
    private static List<Item> WEAPON_CACHE = null;

    public CellphoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            int chance = RANDOM.nextInt(100);

            if (chance < 70) {
                // Success: Give random weapon
                Item randomWeapon = getRandomWeapon();
                if (randomWeapon != null) {
                    ItemStack weaponStack = new ItemStack(randomWeapon);
                    // Mark as temporary using Data Components (Minecraft 1.21)
                    weaponStack.set(Mystical.IS_TEMPORARY.get(), true);
                    
                    if (!player.getInventory().add(weaponStack)) {
                        player.drop(weaponStack, false);
                    }
                    
                    player.displayClientMessage(Component.translatable("chat.mystical.cellphone_success", randomWeapon.getDescription()), true);
                    level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.0f, 1.0f);
                }
            } else if (chance < 90) {
                // Low Signal: Negative effects
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 0));
                player.displayClientMessage(Component.translatable("chat.mystical.cellphone_no_signal"), true);
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 1.0f, 1.0f);
            } else {
                // Explosion: Phone explodes
                level.explode(null, player.getX(), player.getY(), player.getZ(), 1.5f, false, Level.ExplosionInteraction.NONE);
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 300, 0));
                player.setRemainingFireTicks(60);
                player.displayClientMessage(Component.translatable("chat.mystical.cellphone_explode"), true);
            }

            player.getCooldowns().addCooldown(this, 2400); // 2 minutes (2400 ticks)
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private Item getRandomWeapon() {
        if (WEAPON_CACHE == null) {
            WEAPON_CACHE = new ArrayList<>();
            for (Item item : BuiltInRegistries.ITEM) {
                if (isWeapon(item) && item != Items.AIR) {
                    WEAPON_CACHE.add(item);
                }
            }
        }
        
        if (WEAPON_CACHE.isEmpty()) return null;
        return WEAPON_CACHE.get(RANDOM.nextInt(WEAPON_CACHE.size()));
    }

    private boolean isWeapon(Item item) {
        // Broad check for weapons including common modded classes
        return item instanceof SwordItem 
            || item instanceof AxeItem 
            || item instanceof TridentItem 
            || item instanceof BowItem 
            || item instanceof CrossbowItem
            || item.getClass().getSimpleName().contains("Mace") // Handles Mace for 1.21
            || item.getClass().getSimpleName().contains("Scythe")
            || item.getClass().getSimpleName().contains("Hammer");
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.mystical.cellphone.description"));
        tooltip.add(Component.translatable("item.mystical.cellphone.warning"));
    }
}
