package org.moddy.bodyguard.neoforge;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.moddy.bodyguard.BodyguardConstants;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.event.BodyguardSummonHandler;
import org.moddy.bodyguard.menu.BodyguardMenu;
import org.slf4j.Logger;

@Mod(BodyguardConstants.MODID)
public class BodyguardNeoForge {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, BodyguardConstants.MODID);

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, BodyguardConstants.MODID);

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, BodyguardConstants.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<BodyguardEntity>> BODYGUARD =
            ENTITY_TYPES.register("bodyguard", () -> EntityType.Builder.of(BodyguardEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F)
                    .build(BodyguardConstants.BODYGUARD_KEY));

    public static final DeferredHolder<Item, Item> BODYGUARD_SPAWN_EGG =
            ITEMS.register("bodyguard_spawn_egg", () -> new SpawnEggItem(
                    new Item.Properties().setId(BodyguardConstants.BODYGUARD_SPAWN_EGG_KEY).spawns(BODYGUARD.get())
            ));

    public static final DeferredHolder<MenuType<?>, MenuType<BodyguardMenu>> BODYGUARD_MENU =
            MENUS.register("bodyguard_menu", () -> IMenuTypeExtension.create(BodyguardMenu::new));

    public BodyguardNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Cargando el mod Bodyguard (NeoForge)...");

        ENTITY_TYPES.register(modEventBus);
        ITEMS.register(modEventBus);
        MENUS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::addCreative);

        NeoForge.EVENT_BUS.addListener(this::onBlockPlace);

        modContainer.registerConfig(ModConfig.Type.LOCAL, NeoForgeBodyguardConfig.SPEC, BodyguardConstants.MODID + "-common.toml");
    }

    private void registerAttributes(final EntityAttributeCreationEvent event) {
        event.put(BODYGUARD.get(), BodyguardEntity.createAttributes().build());
    }

    private void addCreative(final BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(BODYGUARD_SPAWN_EGG.get());
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Configuracion comun de Bodyguard (NeoForge) completada.");
    }

    private void onBlockPlace(final BlockEvent.EntityPlaceEvent event) {
        BodyguardSummonHandler.trySummon(
                event.getLevel(),
                event.getPos(),
                event.getPlacedBlock(),
                event.getEntity()
        );
    }
}
