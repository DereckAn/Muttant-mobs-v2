package com.alexander.mutantmore.client;

import com.alexander.mutantmore.config.MutationCommonConfig;
import com.alexander.mutantmore.entities.MutationCloud;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;

/**
 * Port of EntityMutatingLayer: while a mutation cloud is working on a mob, a tinted dissolve overlay spreads over it.
 * Added to every living-entity renderer; the cloud's colour and progress ride on the render state (LivingEntityRendererMixin).
 */
public class MutatingLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
   private static final Identifier OVERLAY = Identifier.fromNamespaceAndPath("mutantmore", "textures/entities/mutating_overlay.png");
   /** The overlay texture doubles as its own dissolve mask (was RenderType.dragonExplosionAlpha). */
   private static final RenderType RENDER_TYPE = RenderTypes.entityCutoutDissolve(OVERLAY, OVERLAY);
   /** ARGB tint; alpha is the dissolve threshold, so lower alpha = more of the overlay shown. Absent when not mutating. */
   public static final RenderStateDataKey<Integer> TINT = RenderStateDataKey.create(() -> "mutantmore:mutating_tint");

   public MutatingLayer(RenderLayerParent<S, M> renderer) {
      super(renderer);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static void register() {
      LivingEntityRenderLayerRegistrationCallback.EVENT.register(
         (entityType, renderer, helper, context) -> helper.register(new MutatingLayer(renderer))
      );
   }

   /** Called at the end of LivingEntityRenderer.extractRenderState. */
   public static void extract(LivingEntity entity, LivingEntityRenderState state) {
      Integer tint = null;
      if (!MutationCommonConfig.classic_mutations.get()) {
         // ponytail: one small box query per living entity per frame; keep a target->cloud map if this ever shows in a profile
         for (MutationCloud cloud : entity.level().getEntitiesOfClass(MutationCloud.class, entity.getBoundingBox().inflate(1.0), c -> c.getTarget() == entity)) {
            MutationCloud.Colour colour = cloud.mutationColour();
            float alpha = 1.0F - cloud.getMutationProgress() / 1.25F;
            tint = ARGB.colorFromFloat(alpha, colour.r(), colour.g(), colour.b());
            break;
         }
      }
      state.setData(TINT, tint);
   }

   @Override
   public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
      Integer tint = state.getData(TINT);
      if (tint != null) {
         collector.submitModel(this.getParentModel(), state, poseStack, RENDER_TYPE, lightCoords, OverlayTexture.NO_OVERLAY, tint, null, state.outlineColor);
      }
   }
}
