package org.mystical;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Event handlers for Luminária Dourada abilities:
 * - Saída de Emergência: Teleport to safety when HP drops below 20%
 * - Ataque Surpresa: +30% damage to targets that haven't attacked you first
 */
@EventBusSubscriber(modid = Mystical.MODID)
public class LuminariaDouradaHandler {

    // Tracks which entities have attacked each player: Player UUID -> Set of Attacker UUIDs
    private static final Map<UUID, Map<UUID, Long>> ATTACKERS = new ConcurrentHashMap<>();

    // Cooldown for emergency teleport: Player UUID -> game tick when cooldown expires
    private static final Map<UUID, Long> TELEPORT_COOLDOWN = new ConcurrentHashMap<>();

    private static final int TELEPORT_COOLDOWN_TICKS = 1800; // 90 seconds
    private static final float LOW_HP_THRESHOLD = 0.20f; // 20% HP
    private static final int TELEPORT_MIN_DIST = 12;
    private static final int TELEPORT_MAX_DIST = 18;
    private static final long ATTACKER_MEMORY_TICKS = 6000; // 5 minutes

    // ===== ATAQUE SURPRESA =====

    /**
     * Track entities that attack the player (to know who attacked first).
     */
    @SubscribeEvent
    public static void trackAttackers(LivingDamageEvent.Post event) {
        Entity attacker = event.getSource().getEntity();
        if (attacker == null) return;

        if (event.getEntity() instanceof Player player && attacker instanceof LivingEntity) {
            if (!player.level().isClientSide) {
                long currentTick = player.level().getGameTime();
                ATTACKERS.computeIfAbsent(player.getUUID(), k -> new ConcurrentHashMap<>())
                        .put(attacker.getUUID(), currentTick);
            }
        }
    }

    /**
     * Ataque Surpresa: +30% damage if the target hasn't attacked the player first.
     */
    @SubscribeEvent
    public static void onSurpriseAttack(LivingDamageEvent.Pre event) {
        Entity sourceEntity = event.getSource().getEntity();
        if (!(sourceEntity instanceof Player player)) return;
        if (player.level().isClientSide) return;

        // Check if wearing Luminária Dourada
        boolean hasLuminaria = CuriosApi.getCuriosInventory(player)
                .map(h -> h.findFirstCurio(Mystical.LUMINARIA_DOURADA.get()).isPresent())
                .orElse(false);

        if (!hasLuminaria) return;

        LivingEntity target = event.getEntity();
        long currentTick = player.level().getGameTime();

        // Check if this target has attacked the player recently
        Map<UUID, Long> myAttackers = ATTACKERS.getOrDefault(player.getUUID(), Map.of());
        Long attackerTimestamp = myAttackers.get(target.getUUID());

        boolean targetAttackedFirst = attackerTimestamp != null
                && (currentTick - attackerTimestamp) < ATTACKER_MEMORY_TICKS;

        if (!targetAttackedFirst) {
            // Surprise attack! +30% damage
            event.setNewDamage(event.getOriginalDamage() * 1.30f);
        }
    }

    // ===== SAÍDA DE EMERGÊNCIA =====

    /**
     * Saída de Emergência: When HP drops below 20%, teleport to safety.
     */
    @SubscribeEvent
    public static void onEmergencyEscape(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide) return;

        // Check if wearing Luminária Dourada
        boolean hasLuminaria = CuriosApi.getCuriosInventory(player)
                .map(h -> h.findFirstCurio(Mystical.LUMINARIA_DOURADA.get()).isPresent())
                .orElse(false);

        if (!hasLuminaria) return;

        // Check if HP is below threshold
        float hpPercent = player.getHealth() / player.getMaxHealth();
        if (hpPercent >= LOW_HP_THRESHOLD) return;
        if (player.getHealth() <= 0) return; // Already dead

        // Check cooldown
        long currentTick = player.level().getGameTime();
        Long cooldownExpiry = TELEPORT_COOLDOWN.get(player.getUUID());
        if (cooldownExpiry != null && currentTick < cooldownExpiry) return;

        // Find safe spot and teleport
        Entity attacker = event.getSource().getEntity();
        BlockPos safeSpot = findSafeSpot(player.level(), player, attacker);

        if (safeSpot != null) {
            // Teleport
            player.teleportTo(safeSpot.getX() + 0.5, safeSpot.getY(), safeSpot.getZ() + 0.5);

            // Effects
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);

            if (player.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL,
                        player.getX(), player.getY() + 1, player.getZ(), 30, 0.5, 1, 0.5, 0.1);
            }

            player.displayClientMessage(Component.translatable("chat.mystical.luminaria_escape"), true);

            // Set cooldown
            TELEPORT_COOLDOWN.put(player.getUUID(), currentTick + TELEPORT_COOLDOWN_TICKS);
        }
    }

    /**
     * Finds a safe spot to teleport to, away from the attacker.
     */
    private static BlockPos findSafeSpot(net.minecraft.world.level.Level level, Player player, Entity attacker) {
        Vec3 awayDir;
        if (attacker != null) {
            awayDir = player.position().subtract(attacker.position()).normalize();
        } else {
            // Random direction if no attacker
            Random random = new Random();
            double angle = random.nextDouble() * Math.PI * 2;
            awayDir = new Vec3(Math.cos(angle), 0, Math.sin(angle));
        }

        // Try distances from max to min, with slight angle variations
        for (int dist = TELEPORT_MAX_DIST; dist >= TELEPORT_MIN_DIST; dist--) {
            for (int attempt = 0; attempt < 8; attempt++) {
                double angleOffset = (attempt - 4) * 0.25; // Rotate ±1 radian
                double rx = awayDir.x * Math.cos(angleOffset) - awayDir.z * Math.sin(angleOffset);
                double rz = awayDir.x * Math.sin(angleOffset) + awayDir.z * Math.cos(angleOffset);

                int targetX = (int) (player.getX() + rx * dist);
                int targetZ = (int) (player.getZ() + rz * dist);

                BlockPos safe = findSafeY(level, targetX, targetZ, (int) player.getY());
                if (safe != null) return safe;
            }
        }
        return null;
    }

    /**
     * Searches for a safe Y position (solid ground with 2 blocks of air above).
     */
    private static BlockPos findSafeY(net.minecraft.world.level.Level level, int x, int z, int startY) {
        for (int dy = 0; dy < 15; dy++) {
            // Check below first, then above
            BlockPos groundBelow = new BlockPos(x, startY - dy, z);
            if (isSafe(level, groundBelow)) return groundBelow.above();

            BlockPos groundAbove = new BlockPos(x, startY + dy, z);
            if (isSafe(level, groundAbove)) return groundAbove.above();
        }
        return null;
    }

    /**
     * Checks if a position has solid ground and 2 air blocks above.
     */
    private static boolean isSafe(net.minecraft.world.level.Level level, BlockPos groundPos) {
        if (groundPos.getY() < level.getMinBuildHeight() || groundPos.getY() > level.getMaxBuildHeight() - 2) {
            return false;
        }
        return level.getBlockState(groundPos).isSolidRender(level, groundPos)
                && level.getBlockState(groundPos.above(1)).isAir()
                && level.getBlockState(groundPos.above(2)).isAir();
    }
}
