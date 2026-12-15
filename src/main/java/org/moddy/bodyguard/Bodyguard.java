package org.moddy.bodyguard;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.slf4j.Logger;

@Mod(Bodyguard.MODID)
public class Bodyguard {

    public static final String MODID = "bodyguard_reinvented";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final ResourceKey<EntityType<?>> BODYGUARD_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "bodyguard"));

    public static final RegistryObject<EntityType<BodyguardEntity>> BODYGUARD =
            ENTITY_TYPES.register("bodyguard", () -> EntityType.Builder.of(BodyguardEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F)
                    .build(BODYGUARD_KEY));

    public Bodyguard(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();

        LOGGER.info("Cargando el mod Bodyguard...");

        ENTITY_TYPES.register(modBusGroup);
        FMLCommonSetupEvent.getBus(modBusGroup).addListener(this::commonSetup);
        EntityAttributeCreationEvent.BUS.addListener(this::registerAttributes);
    }

    private void registerAttributes(final EntityAttributeCreationEvent event) {
        event.put(BODYGUARD.get(), BodyguardEntity.createAttributes().build());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Configuracion comun de Bodyguard completada.");
    }
}