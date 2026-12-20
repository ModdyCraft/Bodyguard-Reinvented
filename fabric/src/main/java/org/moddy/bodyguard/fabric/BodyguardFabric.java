package org.moddy.bodyguard.fabric;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import org.moddy.bodyguard.BodyguardConstants;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.menu.BodyguardMenu;
import org.slf4j.Logger;

public class BodyguardFabric implements ModInitializer {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static EntityType<BodyguardEntity> BODYGUARD;
    public static Item BODYGUARD_SPAWN_EGG;
    public static MenuType<BodyguardMenu> BODYGUARD_MENU;

    @Override
    public void onInitialize() {
        LOGGER.info("Cargando el mod Bodyguard (Fabric)...");

        FabricBodyguardConfig.INSTANCE.load();

        BODYGUARD = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                BodyguardConstants.BODYGUARD_ID,
                EntityType.Builder.of(BodyguardEntity::new, MobCategory.CREATURE)
                        .sized(0.6F, 1.95F)
                        .build(BodyguardConstants.BODYGUARD_KEY)
        );

        BODYGUARD_SPAWN_EGG = Registry.register(
                BuiltInRegistries.ITEM,
                BodyguardConstants.BODYGUARD_SPAWN_EGG_ID,
                new SpawnEggItem(
                        new Item.Properties().setId(BodyguardConstants.BODYGUARD_SPAWN_EGG_KEY).spawns(BODYGUARD)
                )
        );

        BODYGUARD_MENU = Registry.register(
                BuiltInRegistries.MENU,
                BodyguardConstants.BODYGUARD_MENU_ID,
                new ExtendedMenuType<>(
                        (syncId, inventory, entityId) -> BodyguardMenu.fromEntityId(syncId, inventory, entityId),
                        ByteBufCodecs.VAR_INT
                )
        );

        FabricDefaultAttributeRegistry.register(BODYGUARD, BodyguardEntity.createAttributes());

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS)
                .register(entries -> entries.accept(BODYGUARD_SPAWN_EGG));

        LOGGER.info("Configuracion comun de Bodyguard (Fabric) completada.");
    }
}
