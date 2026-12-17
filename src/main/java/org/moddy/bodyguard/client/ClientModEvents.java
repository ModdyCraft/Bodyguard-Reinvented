package org.moddy.bodyguard.client;

import com.mojang.logging.LogUtils;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;
import org.moddy.bodyguard.Bodyguard;
import org.moddy.bodyguard.client.model.BodyguardModel;
import org.moddy.bodyguard.client.renderer.BodyguardRenderer;
import org.moddy.bodyguard.client.screen.BodyguardScreen;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.menu.BodyguardMenu;
import org.slf4j.Logger;

@Mod.EventBusSubscriber(modid = Bodyguard.MODID, value = Dist.CLIENT)
public class ClientModEvents {

    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        LOGGER.info("Registrando capa de renderizado de Bodyguard");
        event.registerLayerDefinition(BodyguardModel.LAYER_LOCATION, BodyguardModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerClientRegistries(RegisterEvent event) {
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
            LOGGER.info("Registrando renderizador de la entidad Bodyguard");
            EntityRendererProvider<BodyguardEntity> provider = BodyguardRenderer::new;
            helper.register(Bodyguard.BODYGUARD_KEY.identifier(), provider);
        });

        event.register(ClientRegistries.MENU_SCREEN, helper -> {
            LOGGER.info("Registrando pantalla de equipamiento de Bodyguard");
            MenuScreens.ScreenConstructor<BodyguardMenu, BodyguardScreen> screenConstructor = BodyguardScreen::new;
            helper.register(Bodyguard.BODYGUARD_MENU_ID, screenConstructor);
        });
    }
}
