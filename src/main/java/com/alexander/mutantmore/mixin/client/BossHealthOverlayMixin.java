package com.alexander.mutantmore.mixin.client;

import com.alexander.mutantmore.entities.AbstractMutant;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mutant boss bars use the original's custom background/progress textures instead of the vanilla bar (was CustomBossBarsOverlay). */
@Mixin(BossHealthOverlay.class)
public abstract class BossHealthOverlayMixin {
   private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath("mutantmore", "textures/gui/mutant_boss_bar_background.png");
   private static final Identifier PROGRESS = Identifier.fromNamespaceAndPath("mutantmore", "textures/gui/mutant_boss_bar_progress.png");

   @Inject(method = "extractBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/BossEvent;)V", at = @At("HEAD"), cancellable = true)
   private void mutantmore$mutantBar(GuiGraphicsExtractor graphics, int x, int y, BossEvent event, CallbackInfo ci) {
      if (!AbstractMutant.BOSS_BAR_TAG.equals(event.getName().getStyle().getInsertion())) {
         return;
      }

      // 182x11 textures, drawn one pixel higher than the 5px vanilla bar (the original's heightOffset)
      graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y - 1, 0.0F, 0.0F, 182, 11, 182, 11);
      int width = Mth.lerpDiscrete(event.getProgress(), 0, 182);
      if (width > 0) {
         graphics.blit(RenderPipelines.GUI_TEXTURED, PROGRESS, x, y - 1, 0.0F, 0.0F, width, 11, 182, 11);
      }
      ci.cancel();
   }
}
