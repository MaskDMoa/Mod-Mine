package org.mystical;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Random;

@EventBusSubscriber(modid = Mystical.MODID)
public class MysticalHandlers {

    private static final Random RANDOM = new Random();

    @SubscribeEvent
    public static void onFishConsumed(LivingEntityUseItemEvent.Finish event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || !(entity instanceof Player player)) return;

        ItemStack consumed = event.getItem();
        
        // Check if wearing Coral Ring
        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            if (handler.findFirstCurio(Mystical.CORAL_RING.get()).isPresent()) {
                applyFishEffect(player, consumed);
            }
        });
    }

    private static void applyFishEffect(Player player, ItemStack fish) {
        if (fish.is(Items.COD) || fish.is(Items.COOKED_COD)) {
            player.addEffect(new MobEffectInstance(RANDOM.nextBoolean() ? MobEffects.MOVEMENT_SPEED : MobEffects.DIG_SPEED, 600, 1));
        } else if (fish.is(Items.SALMON) || fish.is(Items.COOKED_SALMON)) {
            player.addEffect(new MobEffectInstance(RANDOM.nextBoolean() ? MobEffects.DAMAGE_BOOST : MobEffects.JUMP, 600, 1));
        } else if (fish.is(Items.TROPICAL_FISH)) {
            player.addEffect(new MobEffectInstance(RANDOM.nextBoolean() ? MobEffects.NIGHT_VISION : MobEffects.INVISIBILITY, 1200, 0));
        } else if (fish.is(Items.PUFFERFISH)) {
            player.addEffect(new MobEffectInstance(RANDOM.nextBoolean() ? MobEffects.CONDUIT_POWER : MobEffects.DAMAGE_RESISTANCE, 600, 1));
        }
    }

    @SubscribeEvent
    public static void onDevonDamageTaken(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) return;

        // Check if wearing Devon's Face (Equipped on Head or Curio)
        boolean isWearingDevon = victim.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(Mystical.DEVON_FACE.get());
        
        if (!isWearingDevon) {
            isWearingDevon = CuriosApi.getCuriosInventory(victim)
                    .map(h -> h.findFirstCurio(Mystical.DEVON_FACE.get()).isPresent())
                    .orElse(false);
        }

        if (isWearingDevon) {
            // +15% damage received penalty
            float newDamage = event.getOriginalDamage() * 1.15f;
            event.setNewDamage(newDamage);
        }
    }
}
