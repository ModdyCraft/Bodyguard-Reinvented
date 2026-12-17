package org.moddy.bodyguard.client.renderer;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.moddy.bodyguard.Bodyguard;
import org.moddy.bodyguard.client.model.BodyguardModel;
import org.moddy.bodyguard.entity.BodyguardEntity;

public class BodyguardRenderer extends HumanoidMobRenderer<BodyguardEntity, BodyguardRenderState, BodyguardModel> {

    public BodyguardRenderer(EntityRendererProvider.Context context) {
        super(context, new BodyguardModel(context.bakeLayer(BodyguardModel.LAYER_LOCATION)), 0.5F);

        // Capa para piezas de armadura (HumanoidMobRenderer ya agrega ItemInHandLayer)
        this.addLayer(new HumanoidArmorLayer<>(
                this,
                ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel::new),
                context.getEquipmentRenderer()
        ));
    }

    @Override
    public @NotNull BodyguardRenderState createRenderState() {
        return new BodyguardRenderState();
    }

    @Override
    public void extractRenderState(@NotNull BodyguardEntity entity, @NotNull BodyguardRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.variant = entity.getVariant();
    }

    @Override
    public @NotNull Identifier getTextureLocation(@NotNull BodyguardRenderState state) {
        String variantName = state.variant.getSerializedName().replace("_core", "");
        return Identifier.fromNamespaceAndPath(Bodyguard.MODID, "textures/entity/" + variantName + "_bodyguard.png");
    }
}