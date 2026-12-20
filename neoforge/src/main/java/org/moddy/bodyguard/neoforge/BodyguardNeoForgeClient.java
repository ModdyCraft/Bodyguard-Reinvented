package org.moddy.bodyguard.neoforge;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import org.moddy.bodyguard.BodyguardConstants;
import org.moddy.bodyguard.client.model.BodyguardModel;
import org.moddy.bodyguard.client.renderer.BodyguardRenderer;
import org.moddy.bodyguard.client.screen.BodyguardScreen;
import org.slf4j.Logger;

@Mod(value = BodyguardConstants.MODID, dist = Dist.CLIENT)
public class BodyguardNeoForgeClient {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS =
            DependentDeferredRegister.createEntityRenderers(BodyguardConstants.MODID);

    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS =
            DependentDeferredRegister.createMenuScreens(BodyguardConstants.MODID);

    static {
        ENTITY_RENDERERS.registerRenderer(BodyguardNeoForge.BODYGUARD, BodyguardRenderer::new);
        MENU_SCREENS.registerScreen(BodyguardNeoForge.BODYGUARD_MENU, BodyguardScreen::new);
    }

    public BodyguardNeoForgeClient(IEventBus modEventBus) {
        ENTITY_RENDERERS.register(modEventBus);
        MENU_SCREENS.register(modEventBus);
        modEventBus.addListener(this::registerLayers);
    }

    private void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        LOGGER.info("Registrando capa de renderizado de Bodyguard (NeoForge)");
        event.registerLayerDefinition(BodyguardModel.LAYER_LOCATION, BodyguardModel::createBodyLayer);
    }
}
