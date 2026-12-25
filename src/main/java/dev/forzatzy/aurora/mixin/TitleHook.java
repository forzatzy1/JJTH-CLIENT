package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.TitleGarden;
import net.minecraft.class_11909;
import net.minecraft.class_332;
import net.minecraft.class_442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_442.class)
abstract class TitleHook {
   @Inject(method = "method_25394", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void jjth$garden(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (TitleGarden.render((class_442)(Object)this, var1, var2, var3)) {
         var5.cancel();
      }
   }

   @Inject(method = "method_25394", at = @At("TAIL"), require = 0, remap = false)
   private void jjth$switcher(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      TitleGarden.overlay((class_442)(Object)this, var1, var2, var3);
   }

   @Inject(method = "method_25402", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void jjth$titleClick(class_11909 var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (TitleGarden.click((class_442)(Object)this, var1, var2)) {
         var3.setReturnValue(true);
      }
   }

   @Inject(method = "method_25432", at = @At("HEAD"), require = 0, remap = false)
   private void jjth$removeTitle(CallbackInfo var1) {
      TitleGarden.remove((class_442)(Object)this);
   }
}
