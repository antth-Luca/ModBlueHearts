package io.github.antthluca.blue_hearts.entities.azaleeper;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.antthluca.blue_hearts.BlueHearts;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class AzaleeperRenderer extends MobRenderer<Azaleeper, AzaleeperRenderState, AzaleeperModel> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(BlueHearts.MODID, "azaleeper"), "main");

    private static final Identifier TEXTURE_LOCATION = Identifier.fromNamespaceAndPath(BlueHearts.MODID, "textures/entity/azaleeper/azaleeper.png");

    public AzaleeperRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new AzaleeperModel(ctx.bakeLayer(LAYER_LOCATION)), 0.4F);
    }

    @Override
    public AzaleeperRenderState createRenderState() {
        return new AzaleeperRenderState();
    }

    @Override
    public void extractRenderState(Azaleeper entity, AzaleeperRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);

        state.falling = entity.isFalling();
        if (state.falling) {
            float progress = (entity.getFallTicks() + partialTick) / Azaleeper.FLIP_DURATION;
            state.hang = 1.0F - Mth.clamp(progress, 0.0F, 1.0F);
        } else {
            state.hang = entity.isDeadOrDying() ? 0.0F : 1.0F;
        }

        state.warn = entity.getWarnTicks() > 0 ? entity.getWarnTicks() - partialTick : 0.0F;
    }

    @Override
    protected void setupRotations(AzaleeperRenderState state, PoseStack poseStack, float bodyRot, float scale) {
        super.setupRotations(state, poseStack, bodyRot, scale);

        float half = Azaleeper.HEIGHT / 2.0F;
        poseStack.translate(0.0F, half, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F * state.hang));
        poseStack.translate(0.0F, -half, 0.0F);
    }

    @Override
    protected float getWhiteOverlayProgress(AzaleeperRenderState state) {
        if (state.warn <= 0.0F && !state.falling) {
            return 0.0F;
        }
        return (int) (state.ageInTicks / 5.0F) % 2 == 0 ? 0.8F : 0.0F;
    }

    @Override
    protected float getShadowRadius(AzaleeperRenderState state) {
        return state.hang > 0.5F ? 0.0F : super.getShadowRadius(state);
    }

    @Override
    public Identifier getTextureLocation(AzaleeperRenderState state) {
        return TEXTURE_LOCATION;
    }
}
