package dev.forzatzy.aurora.mixin;

import dev.forzatzy.aurora.ShieldSkin;
import net.minecraft.class_10509;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_600;
import net.minecraft.class_811;
import net.minecraft.class_9323;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_10509.class, remap = false)
abstract class ShieldHook {
   @Shadow
   @Final
   private class_600 field_55441;

   @Inject(
      method = "method_65707(Lnet/minecraft/class_9323;Lnet/minecraft/class_811;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;IIZI)V",
      at = @At("HEAD"),
      cancellable = true,
      remap = false,
      require = 1
   )
   private void jjth$skin(class_9323 var1, class_811 var2, class_4587 var3, class_11659 var4, int var5, int var6, boolean var7, int var8, CallbackInfo var9) {
      if (ShieldSkin.submit(this.field_55441, var1, var3, var4, var5, var6, var7, var8)) {
         var9.cancel();
      }
   }
}
