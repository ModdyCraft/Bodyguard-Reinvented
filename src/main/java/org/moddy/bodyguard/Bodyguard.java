package org.moddy.bodyguard;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.moddy.bodyguard.config.BodyguardConfig;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.menu.BodyguardMenu;
import org.slf4j.Logger;

@Mod(Bodyguard.MODID)
public class Bodyguard {

    public static final String MODID = "bodyguard_reinvented";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, MODID);

    public static final ResourceKey<EntityType<?>> BODYGUARD_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "bodyguard"));

    public static final ResourceKey<Item> BODYGUARD_SPAWN_EGG_KEY =
            ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MODID, "bodyguard_spawn_egg"));

    public static final Identifier BODYGUARD_MENU_ID =
            Identifier.fromNamespaceAndPath(MODID, "bodyguard_menu");

    public static final RegistryObject<EntityType<BodyguardEntity>> BODYGUARD =
            ENTITY_TYPES.register("bodyguard", () -> EntityType.Builder.of(BodyguardEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F)
                    .build(BODYGUARD_KEY));

    public static final RegistryObject<Item> BODYGUARD_SPAWN_EGG =
            ITEMS.register("bodyguard_spawn_egg", () -> new SpawnEggItem(
                    new Item.Properties().setId(BODYGUARD_SPAWN_EGG_KEY).spawns(BODYGUARD.get())
            ));

    public static final RegistryObject<MenuType<BodyguardMenu>> BODYGUARD_MENU =
            MENUS.register("bodyguard_menu", () -> IForgeMenuType.create(BodyguardMenu::new));

    public Bodyguard(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();

        LOGGER.info("Cargando el mod Bodyguard...");

        ENTITY_TYPES.register(modBusGroup);
        ITEMS.register(modBusGroup);
        MENUS.register(modBusGroup);
        FMLCommonSetupEvent.getBus(modBusGroup).addListener(this::commonSetup);
        EntityAttributeCreationEvent.BUS.addListener(this::registerAttributes);
        BuildCreativeModeTabContentsEvent.BUS.addListener(this::addCreative);
        context.registerConfig(ModConfig.Type.COMMON, BodyguardConfig.SPEC);
    }

    private void registerAttributes(final EntityAttributeCreationEvent event) {
        event.put(BODYGUARD.get(), BodyguardEntity.createAttributes().build());
    }

    private void addCreative(final BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(BODYGUARD_SPAWN_EGG);
        }
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Configuracion comun de Bodyguard completada.");
    }
}
