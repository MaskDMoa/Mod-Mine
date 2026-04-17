package org.mystical;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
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
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import org.slf4j.Logger;

@Mod(Mystical.MODID)
public class Mystical {

    public static final String MODID = "mystical";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MODID);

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

    public static final DeferredItem<Item> CORAL_RING = ITEMS.register(
            "coral_ring",
            () -> new CoralRingItem(new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<Item> STEAMPUNK_CLOCK = ITEMS.register(
            "steampunk_clock",
            () -> new SteampunkClockItem(new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<Item> NATURE_CROWN = ITEMS.register(
            "nature_crown",
            () -> new NatureCrownItem(new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<Item> DEVON_FACE = ITEMS.register(
            "devon_face",
            () -> new DevonFaceItem(new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<Item> CELLPHONE = ITEMS.register(
            "cellphone",
            () -> new CellphoneItem(new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<Item> ODISSEU = ITEMS.register(
            "odisseu",
            () -> new OdisseuItem(OdisseuItem.createProperties())
    );

    public static final DeferredItem<Item> LUMINARIA_DOURADA = ITEMS.register(
            "luminaria_dourada",
            () -> new LuminariaDouradaItem(new Item.Properties().stacksTo(1))
    );

    public static final DeferredItem<Item> FORJA_SILENTE = ITEMS.register(
            "forja_silente",
            () -> new ForjaSilenteItem(ForjaSilenteItem.createProperties())
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> IS_TEMPORARY = DATA_COMPONENT_TYPES.register(
            "is_temporary",
            () -> DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build()
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<java.util.UUID>> SOULBOUND_UUID = DATA_COMPONENT_TYPES.register(
            "soulbound_uuid",
            () -> DataComponentType.<java.util.UUID>builder().persistent(net.minecraft.core.UUIDUtil.CODEC).networkSynchronized(net.minecraft.core.UUIDUtil.STREAM_CODEC).build()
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
                        output.accept(CORAL_RING.get());
                        output.accept(STEAMPUNK_CLOCK.get());
                        output.accept(NATURE_CROWN.get());
                        output.accept(DEVON_FACE.get());
                        output.accept(CELLPHONE.get());
                        output.accept(ODISSEU.get());
                        output.accept(LUMINARIA_DOURADA.get());
                        output.accept(FORJA_SILENTE.get());
                    }).build()
    );

    public Mystical(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        DATA_COMPONENT_TYPES.register(modEventBus);
        NeoForge.EVENT_BUS.register(this);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Mystical mod carregado!");
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        MysticalCommands.register(event);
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
                CuriosRendererRegistry.register(DEVON_FACE.get(), () -> new org.mystical.client.DevonFaceRenderer());
                CuriosRendererRegistry.register(NATURE_CROWN.get(), () -> new org.mystical.client.DawnCrownRenderer());
            });
            LOGGER.info("Mystical - cliente iniciado!");
        }
    }
}