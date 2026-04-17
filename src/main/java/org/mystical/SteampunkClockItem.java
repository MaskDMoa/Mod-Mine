package org.mystical;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class SteampunkClockItem extends Item {

    public SteampunkClockItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            // Clear all effects
            player.removeAllEffects();

            // Apply cooldown of 150 seconds (3000 ticks)
            player.getCooldowns().addCooldown(this, 3000);

            // Play mechanical sound
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 1.0F, 0.5F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.IRON_GOLEM_REPAIR, SoundSource.PLAYERS, 0.5F, 1.5F);
        }

        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.mystical.steampunk_clock.desc")
                .withStyle(style -> style.withColor(0xAA55AA).withItalic(true)));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.mystical.steampunk_clock.effect")
                .withStyle(style -> style.withColor(0x55FFFF)));
        tooltip.add(Component.translatable("item.mystical.steampunk_clock.cooldown")
                .withStyle(style -> style.withColor(0xAAAAAA)));
    }
}
