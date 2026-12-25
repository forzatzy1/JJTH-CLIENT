package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.PauseCard;
import net.minecraft.class_332;
import net.minecraft.class_433;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_433.class)
abstract class Pause {
   @Inject(method = "method_25394", at = @At("TAIL"), remap = false, require = 0)
   private void jjth$preview(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      class_433 var6 = (class_433)(Object)this;
      if (var6.method_53558()) {
         PauseCard.draw(var1, var6.field_22789, var6.field_22790, var2, var3);
      }
   }
}
