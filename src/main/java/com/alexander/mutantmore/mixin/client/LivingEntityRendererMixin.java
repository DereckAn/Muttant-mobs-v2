package com.alexander.mutantmore.mixin.client;

import com.alexander.mutantmore.client.MutatingLayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
   // Puts the mutation overlay's tint on every living entity's render state.
   @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
   private void mutantmore$extractMutating(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
      MutatingLayer.extract(entity, state);
   }
}
