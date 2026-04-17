package org.mystical;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles the vulnerability debuff from Odisseu's active ability.
 * When a player activates "Ímpeto de Odisseu", they take 30% more damage for 10 seconds.
 */
@EventBusSubscriber(modid = Mystical.MODID)
public class OdisseuHandler {

    // Maps player UUID -> game tick when vulnerability expires
    private static final Map<UUID, Long> VULNERABLE_PLAYERS = new ConcurrentHashMap<>();

    /**
     * Mark a player as vulnerable for a duration.
     */
    public static void markVulnerable(Player player, int durationTicks) {
        VULNERABLE_PLAYERS.put(player.getUUID(), player.level().getGameTime() + durationTicks);
    }

    /**
     * Increases damage taken by 30% if the player is marked as vulnerable.
     */
    @SubscribeEvent
    public static void onDamageTaken(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide) return;

        Long expiryTick = VULNERABLE_PLAYERS.get(player.getUUID());
        if (expiryTick != null) {
            if (player.level().getGameTime() < expiryTick) {
                // +30% damage taken while vulnerable
                event.setNewDamage(event.getOriginalDamage() * 1.30f);
            } else {
                // Expired, clean up
                VULNERABLE_PLAYERS.remove(player.getUUID());
            }
        }
    }
}
