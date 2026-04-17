package org.mystical;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * Handles the active state and soulbound effects for the Forja Silente pickaxe.
 */
@EventBusSubscriber(modid = Mystical.MODID)
public class ForjaSilenteHandler {

    private static final Map<UUID, Long> ACTIVE_PLAYERS = new ConcurrentHashMap<>();
    private static final Map<UUID, List<ItemStack>> SAVED_ITEMS = new ConcurrentHashMap<>();

    private static final ResourceLocation SCALE_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(Mystical.MODID, "forja_scale");

    public static void markActive(Player player, int durationTicks) {
        ACTIVE_PLAYERS.put(player.getUUID(), player.level().getGameTime() + durationTicks);
    }

    @SubscribeEvent
    public static void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;

        Long expiryTick = ACTIVE_PLAYERS.get(player.getUUID());
        if (expiryTick != null) {
            if (player.level().getGameTime() < expiryTick) {
                if (player.getMainHandItem().getItem() instanceof ForjaSilenteItem) {
                    event.setCanHarvest(true);
                }
            } else {
                ACTIVE_PLAYERS.remove(player.getUUID());
            }
        }
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        
        Long expiryTick = ACTIVE_PLAYERS.get(player.getUUID());
        if (expiryTick != null && player.level().getGameTime() < expiryTick) {
            if (player.getMainHandItem().getItem() instanceof ForjaSilenteItem) {
                // If mining obsidian, multiply speed to break it as fast as an ore
                if (event.getState().is(net.minecraft.world.level.block.Blocks.OBSIDIAN) ||
                    event.getState().is(net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN)) {
                    event.setNewSpeed(event.getOriginalSpeed() * 18.0f);
                } else {
                    // Small general boost for being in blazing forge mode
                    event.setNewSpeed(event.getOriginalSpeed() * 1.5f);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        
        // Check occasionally to apply soulbound tagging and scale effect
        if (player.tickCount % 10 != 0) return;

        boolean hasBoundPickaxe = false;
        
        // Track if they have the pickaxe for scale logic
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (processSoulboundItem(stack, player)) {
                if (stack.getItem() instanceof ForjaSilenteItem) hasBoundPickaxe = true;
            }
        }
        
        // Also check Curios inventory
        CuriosApi.getCuriosInventory(player).ifPresent(curios -> {
            for (Map.Entry<String, ICurioStacksHandler> entry : curios.getCurios().entrySet()) {
                IDynamicStackHandler handler = entry.getValue().getStacks();
                for (int i = 0; i < handler.getSlots(); i++) {
                    ItemStack stack = handler.getStackInSlot(i);
                    if (processSoulboundItem(stack, player)) {
                        if (stack.getItem() instanceof ForjaSilenteItem) {
                            // Can't easily drop straight from Curios if not owner, but we'll try
                        }
                    }
                }
            }
        });

        AttributeInstance scaleInstance = player.getAttribute(Attributes.SCALE);
        if (scaleInstance != null) {
            boolean hasModifier = scaleInstance.getModifier(SCALE_MODIFIER_ID) != null;
            
            if (hasBoundPickaxe && !hasModifier) {
                scaleInstance.addPermanentModifier(new AttributeModifier(SCALE_MODIFIER_ID, -0.3, AttributeModifier.Operation.ADD_VALUE));
            } else if (!hasBoundPickaxe && hasModifier) {
                scaleInstance.removeModifier(SCALE_MODIFIER_ID);
            }
        }
    }

    private static boolean processSoulboundItem(ItemStack stack, Player player) {
        if (stack.isEmpty()) return false;
        if (!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(Mystical.MODID)) return false;
        
        UUID owner = stack.get(Mystical.SOULBOUND_UUID);
        if (owner == null) {
            stack.set(Mystical.SOULBOUND_UUID, player.getUUID());
            owner = player.getUUID();
        }

        if (!owner.equals(player.getUUID())) {
            player.drop(stack.split(stack.getCount()), true, false);
            return false;
        }
        return true;
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide) {
            List<ItemStack> saved = new ArrayList<>();
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (!stack.isEmpty()) {
                    UUID owner = stack.get(Mystical.SOULBOUND_UUID);
                    if (owner != null && owner.equals(player.getUUID())) {
                        saved.add(stack.copy());
                        player.getInventory().setItem(i, ItemStack.EMPTY);
                    }
                }
            }
            
            CuriosApi.getCuriosInventory(player).ifPresent(curios -> {
                for (Map.Entry<String, ICurioStacksHandler> entry : curios.getCurios().entrySet()) {
                    IDynamicStackHandler handler = entry.getValue().getStacks();
                    for (int i = 0; i < handler.getSlots(); i++) {
                        ItemStack stack = handler.getStackInSlot(i);
                        if (!stack.isEmpty()) {
                            UUID owner = stack.get(Mystical.SOULBOUND_UUID);
                            if (owner != null && owner.equals(player.getUUID())) {
                                saved.add(stack.copy());
                                handler.setStackInSlot(i, ItemStack.EMPTY);
                            }
                        }
                    }
                }
            });
            
            if (!saved.isEmpty()) {
                SAVED_ITEMS.put(player.getUUID(), saved);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        
        Player oldPlayer = event.getOriginal();
        Player newPlayer = event.getEntity();
        
        List<ItemStack> saved = SAVED_ITEMS.remove(oldPlayer.getUUID());
        if (saved != null) {
            for (ItemStack stack : saved) {
                if (!newPlayer.getInventory().add(stack)) {
                    newPlayer.drop(stack, true, false);
                }
            }
        }
    }
}
