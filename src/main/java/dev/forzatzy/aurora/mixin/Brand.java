package dev.forzatzy.aurora.mixin;

import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_310.class)
abstract class Brand {
   @Inject(method = "method_24287", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
   private void jjth$title(CallbackInfoReturnable<String> var1) {
      String var2 = (String)var1.getReturnValue();
      if (var2 == null || !var2.startsWith("JJTH Client")) {
         var1.setReturnValue("JJTH Client");
      }
   }
}
