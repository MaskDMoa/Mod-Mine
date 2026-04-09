package org.mystical;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.fml.InterModComms;
import top.theillusivec4.curios.api.SlotTypeMessage;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

import org.slf4j.Logger;

@Mod(Mystical.MODID)
public class Mystical {

    public static final String MODID = "mystical";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredItem<Item> REGENERATION_CHARM = ITEMS.register(
            "regeneration_charm",
            () -> new MysticalCurioItem(0, new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<Item> STRONG_REGENERATION_CHARM = ITEMS.register(
            "strong_regeneration_charm",
            () -> new MysticalCurioItem(1, new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<Item> VITA_DEI = ITEMS.register(
            "vita_dei",
            () -> new VitaDeiItem(new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<Item> SUMMA_BLASPHEMIA = ITEMS.register(
            "summa_blasphemia",
            () -> new SummaBlasphemiaItem(new Item.Properties().stacksTo(1))
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MYSTICAL_TAB = CREATIVE_MODE_TABS.register(
            "mystical_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mystical"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> REGENERATION_CHARM.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(REGENERATION_CHARM.get());
                        output.accept(STRONG_REGENERATION_CHARM.get());
                        output.accept(VITA_DEI.get());
                        output.accept(SUMMA_BLASPHEMIA.get());
                    }).build()
    );

    public Mystical(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::onEnqueueIMC);
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        NeoForge.EVENT_BUS.register(this);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Mystical mod carregado!");
    }

    private void onEnqueueIMC(final InterModEnqueueEvent event) {
        InterModComms.sendTo(CuriosApi.MODID, SlotTypeMessage.REGISTER_TYPE, () -> 
            new SlotTypeMessage.Builder("charm").size(4).build()
        );
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("Mystical - servidor iniciado!");
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                CuriosRendererRegistry.register(SUMMA_BLASPHEMIA.get(), () -> new org.mystical.client.SummaBlasphemiaRenderer());
                CuriosRendererRegistry.register(VITA_DEI.get(), () -> new org.mystical.client.VitaDeiRenderer());
            });
            LOGGER.info("Mystical - cliente iniciado!");
        }
    }
}