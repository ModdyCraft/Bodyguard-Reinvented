package org.moddy.bodyguard.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.moddy.bodyguard.BodyguardConstants;
import org.moddy.bodyguard.client.renderer.BodyguardRenderState;

public class BodyguardModel extends HumanoidModel<BodyguardRenderState> {

    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(BodyguardConstants.MODID, "bodyguard"), "main");

    // 10 píxeles: baja las piernas (pivote y=12 -> y=22) para que apoyen al ras del suelo (y=24)
    private static final float SITTING_Y_OFFSET = 10.0F;
    private static final float SITTING_Z_OFFSET = -0.5F;

    public BodyguardModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // Cabeza
        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        // Sombrero / Capa externa de la cabeza (debe ser hijo de "head" en HumanoidModel)
        head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

        // Cuerpo
        partdefinition.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        // Brazo Derecho
        partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(40, 32).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(-5.0F, 2.0F, 0.0F));

        // Brazo Izquierdo
        partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(48, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(5.0F, 2.0F, 0.0F));

        // Pierna Derecha
        partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(-1.9F, 12.0F, 0.0F));

        // Pierna Izquierda
        partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(0, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.25F)), PartPose.offset(1.9F, 12.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(@NotNull BodyguardRenderState renderState) {
        // Ejecuta las animaciones humanoides estándar (mirar, caminar, atacar, bloquear, arco/ballesta)
        super.setupAnim(renderState);

        // Modelo / pose dedicada cuando está sentado en el suelo (modo STAY)
        if (renderState.isSitting && !renderState.isPassenger) {
            applySittingPose(renderState);
        }
    }

    private void applySittingPose(BodyguardRenderState renderState) {
        float breath = Mth.sin(renderState.ageInTicks * 0.06F) * 0.03F;

        // Desplazar todo el cuerpo hacia el suelo manteniendo armadura alineada
        this.head.y += SITTING_Y_OFFSET;
        this.head.z += SITTING_Z_OFFSET;

        this.body.y += SITTING_Y_OFFSET;
        this.body.z += SITTING_Z_OFFSET;
        this.body.xRot = 0.08F + breath * 0.4F;

        this.rightArm.y += SITTING_Y_OFFSET;
        this.rightArm.z += SITTING_Z_OFFSET;
        this.leftArm.y += SITTING_Y_OFFSET;
        this.leftArm.z += SITTING_Z_OFFSET;

        // Piernas apoyadas completamente horizontales sobre el suelo y ligeramente abiertas
        this.rightLeg.y += SITTING_Y_OFFSET;
        this.rightLeg.z += 0.2F;
        this.rightLeg.xRot = -(float) (Math.PI / 2.0D);
        this.rightLeg.yRot = 0.24F;
        this.rightLeg.zRot = 0.05F;

        this.leftLeg.y += SITTING_Y_OFFSET;
        this.leftLeg.z += 0.2F;
        this.leftLeg.xRot = -(float) (Math.PI / 2.0D);
        this.leftLeg.yRot = -0.24F;
        this.leftLeg.zRot = -0.05F;

        // Brazos descansando sobre las rodillas si no están activos en combate (escudo/arco/ballesta/golpe)
        boolean swinging = renderState.swingAnimation > 0.0F;
        if (!swinging && isIdleArmPose(renderState.rightArmPose)) {
            this.rightArm.xRot = -0.78F + breath;
            this.rightArm.yRot = -0.10F;
            this.rightArm.zRot = 0.12F;
        }
        if (!swinging && isIdleArmPose(renderState.leftArmPose)) {
            this.leftArm.xRot = -0.78F - breath;
            this.leftArm.yRot = 0.10F;
            this.leftArm.zRot = -0.12F;
        }
    }

    private static boolean isIdleArmPose(ArmPose pose) {
        return pose == ArmPose.EMPTY || pose == ArmPose.ITEM;
    }
}
