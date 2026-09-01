package org.moddy.bodyguard;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.moddy.bodyguard.client.model.BodyguardModel;
import org.moddy.bodyguard.client.renderer.BodyguardRenderer;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.slf4j.Logger;

@Mod(Bodyguard.MODID)
public class Bodyguard {

    public static final String MODID = "bodyguard_reinvented";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final RegistryObject<EntityType<BodyguardEntity>> BODYGUARD =
            ENTITY_TYPES.register("bodyguard", () -> EntityType.Builder.of(BodyguardEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F)
                    .build("bodyguard"));

    public Bodyguard(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        LOGGER.info("Cargando el mod Bodyguard...");

        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(this::commonSetup);

        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Configuracion comun de Bodyguard completada.");
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModEventBusEvents {

        @SubscribeEvent
        public static void registerAttributes(EntityAttributeCreationEvent event) {
            LOGGER.info("Registrando atributos para la entidad Bodyguard");
            event.put(BODYGUARD.get(), BodyguardEntity.createAttributes().build());
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            LOGGER.info("Registrando capa de renderizado de Bodyguard");
            event.registerLayerDefinition(BodyguardModel.LAYER_LOCATION, BodyguardModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            LOGGER.info("Registrando renderizador de la entidad Bodyguard");
            event.registerEntityRenderer(BODYGUARD.get(), BodyguardRenderer::new);
        }
    }
}