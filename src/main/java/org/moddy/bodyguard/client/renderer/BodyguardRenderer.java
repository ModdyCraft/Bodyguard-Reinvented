package org.moddy.bodyguard.client.renderer;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.moddy.bodyguard.Bodyguard;
import org.moddy.bodyguard.client.model.BodyguardModel;
import org.moddy.bodyguard.entity.BodyguardEntity;

public class BodyguardRenderer extends HumanoidMobRenderer<BodyguardEntity, BodyguardModel<BodyguardEntity>> {

    public BodyguardRenderer(EntityRendererProvider.Context context) {
        super(context, new BodyguardModel<>(context.bakeLayer(BodyguardModel.LAYER_LOCATION)), 0.5f);

        // 1. Capa para espadas e ítems
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));

        // 2. Capa para piezas de armadura (1.21.1)
        this.addLayer(new HumanoidArmorLayer<>(
                this,
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                context.getModelManager()
        ));
    }

    @Override
    public EntityRenderState createRenderState() {
        return null;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull BodyguardEntity entity) {
        String variantName = entity.getVariant().getSerializedName().replace("_core", "");
        return ResourceLocation.fromNamespaceAndPath(Bodyguard.MODID, "textures/entity/" + variantName + "_bodyguard.png");
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return null;
    }
}