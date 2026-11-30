package com.alexander.mutantmore.mixin.client;

import com.alexander.mutantmore.config.mutant_blaze.HeatClientConfig;
import com.alexander.mutantmore.heat.Heat;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Heat hearts (was HeatHeartsOverlay): at full heat the health hearts use the burning sprites. Containers and absorption hearts stay vanilla. */
@Mixin(targets = "net.minecraft.client.gui.Hud$HeartType")
public abstract class HeartTypeMixin {
   @Inject(method = "getSprite", at = @At("HEAD"), cancellable = true)
   private void mutantmore$heatHearts(boolean isHardcore, boolean isHalf, boolean isBlink, CallbackInfoReturnable<Identifier> cir) {
      String type = ((Enum<?>)(Object)this).name();
      if (type.equals("CONTAINER") || type.equals("ABSORBING")) {
         return;
      }
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && Heat.of(mc.player) >= 1.0 && HeatClientConfig.show_heat_hearts.get()) {
         cir.setReturnValue(Identifier.fromNamespaceAndPath(
            "mutantmore", "hud/heart/heat_" + (isHardcore ? "hardcore_" : "") + (isHalf ? "half" : "full") + (isBlink ? "_blinking" : "")
         ));
      }
   }
}
