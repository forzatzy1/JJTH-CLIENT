package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.Gallery;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_972;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_972.class)
abstract class BackHook {
   @Inject(method = "method_4177", at = @At("HEAD"), cancellable = true, remap = false)
   private void aurora$back(class_4587 var1, class_11659 var2, int var3, class_10055 var4, float var5, float var6, CallbackInfo var7) {
      if (Gallery.cover(var4)) {
         var7.cancel();
      }
   }
}
