package org.moddy.bodyguard.fabric;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import org.moddy.bodyguard.BodyguardConstants;
import org.moddy.bodyguard.client.model.BodyguardModel;
import org.moddy.bodyguard.client.renderer.BodyguardRenderer;
import org.moddy.bodyguard.client.screen.BodyguardScreen;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.menu.BodyguardMenu;
import org.slf4j.Logger;

public class BodyguardFabricClient implements ClientModInitializer {

    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitializeClient() {
        LOGGER.info("Registrando capa, renderizador y pantalla de Bodyguard (Fabric)");
        ModelLayerRegistry.registerModelLayer(BodyguardModel.LAYER_LOCATION, BodyguardModel::createBodyLayer);

        EntityRendererProvider<BodyguardEntity> rendererProvider = BodyguardRenderer::new;
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BodyguardConstants.BODYGUARD_ID, rendererProvider);

        MenuScreens.ScreenConstructor<BodyguardMenu, BodyguardScreen> screenConstructor = BodyguardScreen::new;
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, BodyguardConstants.BODYGUARD_MENU_ID, screenConstructor);
    }
}
