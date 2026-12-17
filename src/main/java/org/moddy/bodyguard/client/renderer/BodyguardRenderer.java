package org.moddy.bodyguard.client.renderer;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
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
    protected @NotNull HumanoidModel.ArmPose getArmPose(@NotNull BodyguardEntity mob, @NotNull HumanoidArm arm) {
        ItemStack heldInArm = mob.getItemHeldByArm(arm);

        // 1. Bloqueando con escudo
        if (mob.isUsingItem() && mob.getUsedItemHand().asArm(mob.getMainArm()) == arm) {
            ItemStack usedItem = mob.getUseItem();
            if (usedItem.has(DataComponents.BLOCKS_ATTACKS)) {
                return HumanoidModel.ArmPose.BLOCK;
            }
            if (usedItem.getItem() instanceof BowItem) {
                return HumanoidModel.ArmPose.BOW_AND_ARROW;
            }
        }

        // 2. Ballesta cargando o cargada
        if (heldInArm.getItem() instanceof CrossbowItem) {
            if (mob.isChargingCrossbow()) {
                return HumanoidModel.ArmPose.CROSSBOW_CHARGE;
            }
            if (CrossbowItem.isCharged(heldInArm)) {
                return HumanoidModel.ArmPose.CROSSBOW_HOLD;
            }
        }

        // 3. Lanzando tridente
        if (mob.isChargingTrident() && heldInArm.getItem() instanceof TridentItem) {
            return HumanoidModel.ArmPose.THROW_TRIDENT;
        }

        return super.getArmPose(mob, arm);
    }

    @Override
    public @NotNull BodyguardRenderState createRenderState() {
        return new BodyguardRenderState();
    }

    @Override
    public void extractRenderState(@NotNull BodyguardEntity entity, @NotNull BodyguardRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.variant = entity.getVariant();
        state.isSitting = entity.isOrderedToSit();
    }

    @Override
    public @NotNull Identifier getTextureLocation(@NotNull BodyguardRenderState state) {
        return Identifier.fromNamespaceAndPath(Bodyguard.MODID, state.variant.getTexturePath());
    }
}
