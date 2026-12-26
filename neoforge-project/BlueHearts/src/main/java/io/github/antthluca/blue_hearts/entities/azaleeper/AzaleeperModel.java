// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports
package io.github.antthluca.blue_hearts.entities.azaleeper;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class AzaleeperModel extends EntityModel<AzaleeperRenderState> {
    private static final String HEAD_PART_NAME = "head";
    private static final String BODY_PART_NAME = "body";
    private static final String LEGS_PART_NAME = "legs";
    private static final String LEG_BL_PART_NAME = "back_left";
    private static final String LEG_BR_PART_NAME = "back_right";
    private static final String LEG_FL_PART_NAME = "front_left";
    private static final String LEG_FR_PART_NAME = "front_right";

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart backLeftLeg;
    private final ModelPart backRightLeg;
    private final ModelPart frontLeftLeg;
    private final ModelPart frontRightLeg;

    public AzaleeperModel(ModelPart root) {
        super(root);
        this.head = root.getChild(HEAD_PART_NAME);
        this.body = root.getChild(BODY_PART_NAME);
        ModelPart legs = root.getChild(LEGS_PART_NAME);
        this.backRightLeg = legs.getChild(LEG_BR_PART_NAME);
        this.backLeftLeg = legs.getChild(LEG_BL_PART_NAME);
        this.frontRightLeg = legs.getChild(LEG_FR_PART_NAME);
        this.frontLeftLeg = legs.getChild(LEG_FL_PART_NAME);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Head
        root.addOrReplaceChild(
            HEAD_PART_NAME,
            CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 8.0F, 10.0F)
                .texOffs(0, 18).addBox(-5.0F, -4.0F, -1.0F, 10.0F, 8.0F, 0.0F)
                .texOffs(3, 19).addBox(-5.5F, -5.0F, 0.0F, 1.0F, 5.0F, 7.0F)
                .texOffs(19, 19).addBox(4.5F, -5.0F, 0.0F, 1.0F, 5.0F, 7.0F),
            PartPose.offset(0.0F, 6.0F, 0.0F)
        );
        // Body
        root.addOrReplaceChild(
            BODY_PART_NAME,
            CubeListBuilder.create()
                    .texOffs(0, 34).addBox(-4.0F, 4.0F, -4.0F, 8.0F, 12.0F, 8.0F),
            PartPose.offset(0.0F, 6.0F, 0.0F)
        );
        // Legs
        PartDefinition legs = root.addOrReplaceChild(
            LEGS_PART_NAME,
            CubeListBuilder.create(),
            PartPose.offset(0.0F, 24.0F, 0.0F)
        );
        addLeg(legs, LEG_BR_PART_NAME, 0, -3.0F, 4.0F);
        addLeg(legs, LEG_BL_PART_NAME, 16, 3.0F, 4.0F);
        addLeg(legs, LEG_FR_PART_NAME, 0, -3.0F, -4.0F);
        addLeg(legs, LEG_FL_PART_NAME, 16, 3.0F, -4.0F);

        return LayerDefinition.create(mesh, 40, 64);
    }

    private static void addLeg(PartDefinition legs, String name, int u, float x, float z) {
        legs.addOrReplaceChild(
            name,
            CubeListBuilder.create()
                    .texOffs(u, 54).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
            PartPose.offset(x, -6.0F, z)
        );
    }

    @Override
    public void setupAnim(AzaleeperRenderState state) {
        super.setupAnim(state);

        // ATTENTION: The mob is turned upside down, so the X and Y axes are inverted.
        float direction = 1.0F - 2.0F * state.hang;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD * direction;
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD * direction;

        float age = state.ageInTicks;

        if (state.falling) {
            float kick = Mth.sin(age * 1.4F) * 0.6F;
            this.backLeftLeg.xRot = kick;
            this.frontRightLeg.xRot = kick;
            this.backRightLeg.xRot = -kick;
            this.frontLeftLeg.xRot = -kick;
        } else {
            this.body.zRot = Mth.sin(age * 0.05F) * 0.03F;
            this.head.zRot = Mth.sin(age * 0.05F + 1.0F) * 0.03F;
        }

        if (state.warn > 0.0F || state.falling) {
            float shake = Mth.sin(age * 3.0F) * 0.08F;
            this.head.zRot += shake;
            this.body.zRot -= shake * 0.5F;
        }
    }
}
